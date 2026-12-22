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

    fun loadAccounts(): List<StoredAuthAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val emailVal = obj.getString("email")
                    val user = User(
                        id = obj.getString("id"),
                        firstName = obj.optString("firstName", ""),
                        lastName = obj.optString("lastName", ""),
                        username = obj.getString("username"),
                        email = emailVal,
                        phone = obj.getString("phone"),
                        ign = obj.optString("ign", obj.getString("username").uppercase()),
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
                    add(
                        StoredAuthAccount(
                            user = user,
                            phoneNormalized = obj.getString("phoneNormalized"),
                            saltBase64 = obj.getString("salt"),
                            passwordHashBase64 = obj.getString("passwordHash"),
                            promoCodeUsed = obj.optString("promoCodeUsed", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveAccounts(accounts: List<StoredAuthAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            val u = acc.user
            arr.put(
                JSONObject().apply {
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
                    put("isAdmin", u.isAdmin)
                    put("matchesPlayed", u.stats.matchesPlayed)
                    put("totalWins", u.stats.totalWins)
                    put("totalKills", u.stats.totalKills)
                    put("totalWinnings", u.stats.totalWinnings)
                    put("notificationsEnabled", u.notificationsEnabled)
                    put("phoneNormalized", acc.phoneNormalized)
                    put("salt", acc.saltBase64)
                    put("passwordHash", acc.passwordHashBase64)
                    put("promoCodeUsed", acc.promoCodeUsed)
                }
            )
        }
        prefs.edit().putString(KEY_ACCOUNTS_JSON, arr.toString()).apply()
    }

    fun getActiveSessionUser(): User? {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return null
        val activeId = prefs.getString(KEY_ACTIVE_USER_ID, null) ?: return null
        return loadAccounts().find { it.user.id == activeId }?.user
    }

    fun hasAnyRegisteredAccount(): Boolean = loadAccounts().isNotEmpty()

    fun setSession(userId: String?) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, userId != null)
            .apply {
                if (userId != null) putString(KEY_ACTIVE_USER_ID, userId)
                else remove(KEY_ACTIVE_USER_ID)
            }
            .apply()
    }

    fun updateStoredUser(updatedUser: User) {
        val accounts = loadAccounts()
        val idx = accounts.indexOfFirst { it.user.id == updatedUser.id }
        if (idx == -1) return
        val sanitized = updatedUser.copy(isAdmin = isAdminEmail(updatedUser.email))
        val next = accounts.toMutableList()
        next[idx] = next[idx].copy(
            user = sanitized,
            phoneNormalized = normalizePhone(sanitized.phone).ifEmpty { next[idx].phoneNormalized }
        )
        saveAccounts(next)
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
        setSession(newUser.id)
        return AuthResult.Success(newUser, isFirstAccount = isOwnerAdmin)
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
        setSession(resolvedUser.id)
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
