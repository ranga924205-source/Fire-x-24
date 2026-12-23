package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.example.model.User
import com.example.model.UserStats
import com.example.model.Wallet
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

data class StoredAuthAccount(
    val user: User,
    val phoneNormalized: String,
    val saltBase64: String,
    val passwordHashBase64: String,
    val promoCodeUsed: String = ""
)

sealed interface AuthResult {
    data class Success(val user: User, val isFirstAccount: Boolean = false) : AuthResult
    data class Error(val message: String) : AuthResult
}

/**
 * Local SharedPreferences-backed account store for Sign Up, Login, Session persistence,
 * and Password Reset (salted SHA-256 hashes, no plaintext password storage).
 */
class AuthAccountStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun parseUserFromJson(obj: JSONObject): User {
        val emailVal = obj.optString("email", "")
        val usernameVal = obj.optString("username", "Player")
        return User(
            id = obj.optString("id", "user_${UUID.randomUUID().toString().take(8)}"),
            firstName = obj.optString("firstName", ""),
            lastName = obj.optString("lastName", ""),
            username = usernameVal,
            email = emailVal,
            phone = obj.optString("phone", ""),
            ign = obj.optString("ign", usernameVal.uppercase()),
            referralCode = obj.optString("referralCode", "FX24"),
            wallet = Wallet(
                deposit = obj.optDouble("walletDeposit", 0.0),
                winnings = obj.optDouble("walletWinnings", 0.0),
                bonus = obj.optDouble("walletBonus", 0.0)
            ),
            isKycVerified = obj.optBoolean("isKycVerified", false),
            isBanned = obj.optBoolean("isBanned", false),
            isAdmin = isAdminEmail(emailVal),
            stats = UserStats(
                matchesPlayed = obj.optInt("matchesPlayed", 0),
                totalWins = obj.optInt("totalWins", 0),
                totalKills = obj.optInt("totalKills", 0),
                totalWinnings = obj.optInt("totalWinnings", 0)
            ),
            notificationsEnabled = obj.optBoolean("notificationsEnabled", true)
        )
    }

    private fun userToJson(u: User): JSONObject {
        return JSONObject().apply {
            put("id", u.id)
            put("firstName", u.firstName)
            put("lastName", u.lastName)
            put("username", u.username)
            put("email", u.email)
            put("phone", u.phone)
            put("ign", u.ign)
            put("referralCode", u.referralCode)
            put("walletDeposit", u.wallet.deposit)
            put("walletWinnings", u.wallet.winnings)
            put("walletBonus", u.wallet.bonus)
            put("isKycVerified", u.isKycVerified)
            put("isBanned", u.isBanned)
            put("isAdmin", isAdminEmail(u.email))
            put("matchesPlayed", u.stats.matchesPlayed)
            put("totalWins", u.stats.totalWins)
            put("totalKills", u.stats.totalKills)
            put("totalWinnings", u.stats.totalWinnings)
            put("notificationsEnabled", u.notificationsEnabled)
        }
    }

    fun loadAccounts(): List<StoredAuthAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    try {
                        val user = parseUserFromJson(obj)
                        if (user.id.isBlank()) continue
                        add(
                            StoredAuthAccount(
                                user = user,
                                phoneNormalized = obj.optString("phoneNormalized", normalizePhone(user.phone)),
                                saltBase64 = obj.optString("salt", ""),
                                passwordHashBase64 = obj.optString("passwordHash", ""),
                                promoCodeUsed = obj.optString("promoCodeUsed", "")
                            )
                        )
                    } catch (_: Exception) {
                        // Skip only malformed record so valid accounts stay intact
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveAccounts(accounts: List<StoredAuthAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            val obj = userToJson(acc.user).apply {
                put("phoneNormalized", acc.phoneNormalized)
                put("salt", acc.saltBase64)
                put("passwordHash", acc.passwordHashBase64)
                put("promoCodeUsed", acc.promoCodeUsed)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_ACCOUNTS_JSON, arr.toString()).commit()
    }

    fun getActiveSessionUser(): User? {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return null
        val activeId = prefs.getString(KEY_ACTIVE_USER_ID, null)
        val activeEmail = prefs.getString(KEY_ACTIVE_USER_EMAIL, null)
        val accounts = loadAccounts()

        val found = accounts.find { !activeId.isNullOrBlank() && it.user.id == activeId }?.user
            ?: accounts.find { !activeEmail.isNullOrBlank() && it.user.email.equals(activeEmail, ignoreCase = true) }?.user
        if (found != null) {
            return found.copy(isAdmin = isAdminEmail(found.email))
        }

        // Fallback to active user snapshot so session never drops unexpectedly
        val snapshotRaw = prefs.getString(KEY_ACTIVE_USER_SNAPSHOT, null) ?: return null
        return try {
            parseUserFromJson(JSONObject(snapshotRaw))
        } catch (_: Exception) {
            null
        }
    }

    fun hasAnyRegisteredAccount(): Boolean = loadAccounts().isNotEmpty()

    fun setSession(user: User?) {
        val editor = prefs.edit()
        if (user != null) {
            val sanitized = user.copy(isAdmin = isAdminEmail(user.email))
            editor
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_ACTIVE_USER_ID, sanitized.id)
                .putString(KEY_ACTIVE_USER_EMAIL, sanitized.email.trim().lowercase())
                .putString(KEY_ACTIVE_USER_SNAPSHOT, userToJson(sanitized).toString())
        } else {
            editor
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .remove(KEY_ACTIVE_USER_ID)
                .remove(KEY_ACTIVE_USER_EMAIL)
                .remove(KEY_ACTIVE_USER_SNAPSHOT)
        }
        editor.commit()
    }

    fun updateStoredUser(updatedUser: User) {
        val sanitized = updatedUser.copy(isAdmin = isAdminEmail(updatedUser.email))
        val accounts = loadAccounts()
        val idx = accounts.indexOfFirst { it.user.id == sanitized.id }
        if (idx != -1) {
            val next = accounts.toMutableList()
            next[idx] = next[idx].copy(
                user = sanitized,
                phoneNormalized = normalizePhone(sanitized.phone).ifEmpty { next[idx].phoneNormalized }
            )
            saveAccounts(next)
        }
        val activeId = prefs.getString(KEY_ACTIVE_USER_ID, null)
        if (prefs.getBoolean(KEY_IS_LOGGED_IN, false) && activeId == sanitized.id) {
            prefs.edit()
                .putString(KEY_ACTIVE_USER_EMAIL, sanitized.email.trim().lowercase())
                .putString(KEY_ACTIVE_USER_SNAPSHOT, userToJson(sanitized).toString())
                .commit()
        }
    }

    fun registerAccount(
        firstName: String,
        lastName: String,
        username: String,
        phone: String,
        email: String,
        password: String,
        promoCode: String,
        welcomeBonus: Double,
        existingUsernames: Set<String>
    ): AuthResult {
        val cleanFirst = firstName.trim()
        val cleanLast = lastName.trim()
        val cleanUsername = username.trim()
        val cleanEmail = email.trim().lowercase()
        val phoneNorm = normalizePhone(phone)

        if (cleanFirst.isEmpty() || cleanLast.isEmpty()) {
            return AuthResult.Error("Please enter both first name and last name.")
        }
        if (cleanUsername.length < 3) {
            return AuthResult.Error("Username must be at least 3 characters.")
        }
        if (phoneNorm.length != 10) {
            return AuthResult.Error("Please enter a valid 10-digit phone number.")
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return AuthResult.Error("Please enter a valid email address.")
        }
        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters.")
        }

        val accounts = loadAccounts()
        if (accounts.any { it.phoneNormalized == phoneNorm }) {
            return AuthResult.Error("An account with this phone number already exists. Please login.")
        }
        if (accounts.any { it.user.username.equals(cleanUsername, ignoreCase = true) } ||
            existingUsernames.any { it.equals(cleanUsername, ignoreCase = true) }
        ) {
            return AuthResult.Error("This username is already taken. Try another one.")
        }
        if (accounts.any { it.user.email.equals(cleanEmail, ignoreCase = true) }) {
            return AuthResult.Error("This email is already registered. Please login.")
        }

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = hashPassword(password, salt)

        val isOwnerAdmin = isAdminEmail(cleanEmail)
        val formattedPhone = "+91 ${phoneNorm.substring(0, 5)} ${phoneNorm.substring(5)}"
        val referralSuffix = UUID.randomUUID().toString().take(4).uppercase()
        val cleanHandle = cleanUsername.replace(Regex("[^A-Za-z0-9]"), "").uppercase().take(4).ifEmpty { "FX" }

        val newUser = User(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            firstName = cleanFirst,
            lastName = cleanLast,
            username = cleanUsername,
            email = cleanEmail,
            phone = formattedPhone,
            ign = cleanUsername.uppercase(),
            referralCode = "$cleanHandle$referralSuffix",
            wallet = Wallet(deposit = 0.0, winnings = 0.0, bonus = welcomeBonus),
            isKycVerified = false,
            isBanned = false,
            isAdmin = isOwnerAdmin,
            stats = UserStats()
        )

        val stored = StoredAuthAccount(
            user = newUser,
            phoneNormalized = phoneNorm,
            saltBase64 = saltB64,
            passwordHashBase64 = hashB64,
            promoCodeUsed = promoCode.trim().uppercase()
        )
        saveAccounts(accounts + stored)
        setSession(newUser)
        return AuthResult.Success(newUser, isFirstAccount = isOwnerAdmin)
    }

    fun authenticateByEmail(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return AuthResult.Error("Please enter a valid Gmail / email address.")
        }
        if (password.isEmpty()) {
            return AuthResult.Error("Please enter your password.")
        }
        val accounts = loadAccounts()
        val match = accounts.find { it.user.email.equals(cleanEmail, ignoreCase = true) }
            ?: return AuthResult.Error("No account found with this Gmail. Please Sign Up.")

        if (match.user.isBanned) {
            return AuthResult.Error("This account has been suspended. Contact support.")
        }
        if (match.saltBase64.isBlank() || match.passwordHashBase64.isBlank()) {
            return AuthResult.Error("Account credentials are invalid. Please reset your password.")
        }
        val salt = Base64.decode(match.saltBase64, Base64.NO_WRAP)
        val candidateHash = hashPassword(password, salt)
        if (!MessageDigest.isEqual(
                candidateHash.toByteArray(Charsets.UTF_8),
                match.passwordHashBase64.toByteArray(Charsets.UTF_8)
            )
        ) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }
        val resolvedUser = match.user.copy(isAdmin = isAdminEmail(match.user.email))
        setSession(resolvedUser)
        return AuthResult.Success(resolvedUser)
    }

    fun authenticate(phone: String, password: String): AuthResult {
        val phoneNorm = normalizePhone(phone)
        if (phoneNorm.length != 10) {
            return AuthResult.Error("Please enter a valid 10-digit phone number.")
        }
        if (password.isEmpty()) {
            return AuthResult.Error("Please enter your password.")
        }
        val accounts = loadAccounts()
        val match = accounts.find { it.phoneNormalized == phoneNorm }
            ?: return AuthResult.Error("No account found with this phone number. Please Sign Up.")

        if (match.user.isBanned) {
            return AuthResult.Error("This account has been suspended. Contact support.")
        }
        val salt = Base64.decode(match.saltBase64, Base64.NO_WRAP)
        val candidateHash = hashPassword(password, salt)
        if (!MessageDigest.isEqual(
                candidateHash.toByteArray(Charsets.UTF_8),
                match.passwordHashBase64.toByteArray(Charsets.UTF_8)
            )
        ) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }
        val resolvedUser = match.user.copy(isAdmin = isAdminEmail(match.user.email))
        setSession(resolvedUser)
        return AuthResult.Success(resolvedUser)
    }

    fun resetPassword(phone: String, email: String, newPassword: String): AuthResult {
        val phoneNorm = normalizePhone(phone)
        val cleanEmail = email.trim().lowercase()
        if (phoneNorm.length != 10) {
            return AuthResult.Error("Enter your registered 10-digit phone number.")
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return AuthResult.Error("Enter your registered email address.")
        }
        if (newPassword.length < 6) {
            return AuthResult.Error("New password must be at least 6 characters.")
        }
        val accounts = loadAccounts()
        val idx = accounts.indexOfFirst {
            it.phoneNormalized == phoneNorm && it.user.email.equals(cleanEmail, ignoreCase = true)
        }
        if (idx == -1) {
            return AuthResult.Error("Phone number and email do not match any account.")
        }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = hashPassword(newPassword, salt)
        val next = accounts.toMutableList()
        next[idx] = next[idx].copy(saltBase64 = saltB64, passwordHashBase64 = hashB64)
        saveAccounts(next)
        return AuthResult.Success(next[idx].user)
    }

    fun changePassword(userId: String, currentPassword: String, newPassword: String): AuthResult {
        if (currentPassword.isEmpty()) {
            return AuthResult.Error("Please enter your current password.")
        }
        if (newPassword.length < 6) {
            return AuthResult.Error("New password must be at least 6 characters.")
        }
        val accounts = loadAccounts()
        val idx = accounts.indexOfFirst { it.user.id == userId }
        if (idx == -1) {
            return AuthResult.Error("Account not found. Please log in again.")
        }
        val existing = accounts[idx]
        val oldSalt = Base64.decode(existing.saltBase64, Base64.NO_WRAP)
        val candidateHash = hashPassword(currentPassword, oldSalt)
        if (!MessageDigest.isEqual(
                candidateHash.toByteArray(Charsets.UTF_8),
                existing.passwordHashBase64.toByteArray(Charsets.UTF_8)
            )
        ) {
            return AuthResult.Error("Current password is incorrect.")
        }
        if (currentPassword == newPassword) {
            return AuthResult.Error("New password must be different from your current password.")
        }
        val newSalt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val newSaltB64 = Base64.encodeToString(newSalt, Base64.NO_WRAP)
        val newHashB64 = hashPassword(newPassword, newSalt)
        val next = accounts.toMutableList()
        next[idx] = existing.copy(saltBase64 = newSaltB64, passwordHashBase64 = newHashB64)
        saveAccounts(next)
        return AuthResult.Success(next[idx].user)
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val digest = md.digest(password.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    companion object {
        const val OWNER_ADMIN_EMAIL = "ranga924205@gmail.com"
        private const val PREFS_NAME = "firex24_auth_prefs"
        private const val KEY_ACCOUNTS_JSON = "accounts_json"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
        private const val KEY_ACTIVE_USER_EMAIL = "active_user_email"
        private const val KEY_ACTIVE_USER_SNAPSHOT = "active_user_snapshot"
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        fun isAdminEmail(email: String): Boolean {
            return email.trim().equals(OWNER_ADMIN_EMAIL, ignoreCase = true)
        }

        fun normalizePhone(input: String): String {
            val digits = input.filter(Char::isDigit)
            return if (digits.length > 10) digits.takeLast(10) else digits
        }
    }
}
