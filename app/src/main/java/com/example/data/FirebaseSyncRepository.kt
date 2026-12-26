package com.example.data

import android.content.Context
import com.example.model.AppConfig
import com.example.model.MatchStatus
import com.example.model.PlayerSlot
import com.example.model.RefundItem
import com.example.model.Tournament
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Connects directly to the user's own Firebase project (fire-c75d5):
 * - Firebase Email + Password Authentication
 * - Cloud Firestore (default database)
 * - Firebase Cloud Messaging token persistence
 */
class FirebaseSyncRepository(private val appContext: Context? = null) {
    private fun ensureReady() {
        appContext?.let { FirebaseInitHelper.ensureInitialized(it) }
    }

    private val db: FirebaseFirestore
        get() {
            ensureReady()
            return FirebaseFirestore.getInstance()
        }

    private val auth: FirebaseAuth
        get() {
            ensureReady()
            return FirebaseAuth.getInstance()
        }

    val currentFirebaseUser: FirebaseUser?
        get() = try {
            auth.currentUser
        } catch (_: Throwable) {
            null
        }

    private fun requireUserId(): String =
        currentFirebaseUser?.uid ?: throw IllegalStateException("Please sign in first.")

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120).ifEmpty {
            "doc_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        }

    fun signOut() {
        try {
            auth.signOut()
        } catch (_: Exception) {
        }
    }

    suspend fun refreshVerificationStatus(firebaseUser: FirebaseUser): Boolean {
        return try {
            firebaseUser.reload().await()
            val refreshed = auth.currentUser ?: firebaseUser
            if (refreshed.isEmailVerified) {
                refreshed.getIdToken(true).await()
            }
            refreshed.isEmailVerified
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            firebaseUser.isEmailVerified
        }
    }

    suspend fun resendEmailVerification(): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in first."))
        return try {
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(mapAuthError(e)))
        }
    }

    suspend fun createAccountWithEmail(
        firstName: String,
        lastName: String,
        username: String,
        phone: String,
        email: String,
        password: String
    ): Result<Pair<FirebaseUser, FsUserProfile>> {
        val cleanFirst = firstName.trim()
        val cleanLast = lastName.trim()
        val cleanUsername = username.trim().take(40)
        val cleanEmail = email.trim().lowercase()
        val phoneNorm = AuthAccountStore.normalizePhone(phone)
        val formattedPhone = if (phoneNorm.length == 10) {
            "+91 ${phoneNorm.substring(0, 5)} ${phoneNorm.substring(5)}"
        } else {
            phone.trim().take(20)
        }

        if (cleanFirst.isEmpty() || cleanLast.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter both first name and last name."))
        }
        if (cleanUsername.length < 3) {
            return Result.failure(IllegalArgumentException("Username must be at least 3 characters."))
        }
        if (phoneNorm.length != 10) {
            return Result.failure(IllegalArgumentException("Please enter a valid 10-digit phone number."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }

        return try {
            val authResult = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(IllegalStateException("Account creation failed. Please try again."))

            val fullName = "$cleanFirst $cleanLast".trim()
            try {
                firebaseUser.updateProfile(
                    UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName)
                        .build()
                ).await()
            } catch (_: Exception) {
            }

            try {
                firebaseUser.sendEmailVerification()
            } catch (_: Exception) {
            }

            val uid = sanitizeDocId(firebaseUser.uid)
            val referralSuffix = uid.take(4).uppercase()
            val prefix = cleanUsername.replace(Regex("[^A-Za-z0-9]"), "").uppercase().take(4).ifEmpty { "FX" }
            val isVerifiedAdmin = AuthAccountStore.isAdminEmail(cleanEmail) && firebaseUser.isEmailVerified
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "username" to cleanUsername,
                "firstName" to cleanFirst.take(50),
                "lastName" to cleanLast.take(50),
                "email" to cleanEmail,
                "phone" to formattedPhone.take(20),
                "ign" to cleanUsername.uppercase().take(40),
                "referralCode" to "$prefix$referralSuffix".take(24),
                "walletDeposit" to 0.0,
                "walletWinnings" to 0.0,
                "walletBonus" to 0.0,
                "role" to if (isVerifiedAdmin) "admin" else "user",
                "banned" to false,
                "notificationsEnabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val profile = FsUserProfile(
                id = uid,
                userId = uid,
                username = cleanUsername,
                firstName = cleanFirst.take(50),
                lastName = cleanLast.take(50),
                email = cleanEmail,
                phone = formattedPhone.take(20),
                ign = cleanUsername.uppercase().take(40),
                referralCode = "$prefix$referralSuffix".take(24),
                role = if (isVerifiedAdmin) "admin" else "user"
            )
            try {
                db.collection("users").document(uid).set(payload).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, "users/$uid")
            }
            Result.success(firebaseUser to profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(mapAuthError(e)))
        }
    }

    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<Pair<FirebaseUser, FsUserProfile>> {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid Gmail / email address."))
        }
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your password."))
        }
        return try {
            val authResult = auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(IllegalStateException("Login failed. Please try again."))
            refreshVerificationStatus(firebaseUser)
            val refreshedUser = auth.currentUser ?: firebaseUser
            val profile = ensureUserProfileExists(refreshedUser).getOrElse {
                val fallbackName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: cleanEmail.substringBefore("@").ifEmpty { "Player" }
                FsUserProfile(
                    id = firebaseUser.uid,
                    userId = firebaseUser.uid,
                    username = fallbackName.replace(" ", "_").take(40),
                    firstName = fallbackName.substringBefore(" ").take(50),
                    lastName = fallbackName.substringAfter(" ", "").take(50),
                    email = cleanEmail,
                    ign = fallbackName.uppercase().take(40)
                )
            }
            if (profile.banned) {
                auth.signOut()
                return Result.failure(IllegalStateException("This account has been suspended. Contact support."))
            }
            val safeProfile = if (profile.email.isBlank()) profile.copy(email = cleanEmail) else profile
            Result.success(refreshedUser to safeProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(mapAuthError(e)))
        }
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter your registered Gmail / email address."))
        }
        return try {
            auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(mapAuthError(e)))
        }
    }

    private fun mapAuthError(e: Exception): String {
        val code = (e as? FirebaseAuthException)?.errorCode
        return when (code) {
            "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
            "ERROR_USER_NOT_FOUND" -> "No account found with this email. Please Sign Up."
            "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Incorrect email or password. Please try again."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "This email is already registered. Please Login."
            "ERROR_WEAK_PASSWORD" -> "Password is too weak. Use at least 6 characters."
            "ERROR_USER_DISABLED" -> "This account has been disabled. Contact support."
            "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please wait a moment and try again."
            "ERROR_NETWORK_REQUEST_FAILED" -> "Network error. Check your internet connection."
            "ERROR_OPERATION_NOT_ALLOWED" -> "Email/Password sign-in is disabled in Firebase Console. Enable it in Authentication → Sign-in method."
            "ERROR_INVALID_API_KEY" -> "Invalid Firebase API key. Please check google-services.json."
            "ERROR_APP_NOT_AUTHORIZED" -> "This app is not authorized for Firebase project fire-c75d5."
            else -> e.localizedMessage?.takeIf { it.isNotBlank() } ?: "Authentication failed. Please try again."
        }
    }

    fun observeAppConfig(): Flow<FsAppConfig?> {
        val path = "app_config/$CONFIG_DOC_ID"
        return db.collection("app_config")
            .document(CONFIG_DOC_ID)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(FsAppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.GET, path)
                emit(null)
            }
    }

    fun observeAnnouncements(): Flow<List<FsAnnouncement>> {
        val path = "announcements"
        return db.collection(path)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(FsAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    fun observeUserProfile(userId: String): Flow<FsUserProfile?> {
        val safeId = sanitizeDocId(userId)
        val path = "users/$safeId"
        return db.collection("users")
            .document(safeId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(FsUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.GET, path)
                emit(null)
            }
    }

    suspend fun ensureUserProfileExists(firebaseUser: FirebaseUser): Result<FsUserProfile> {
        val uid = sanitizeDocId(firebaseUser.uid)
        val email = firebaseUser.email?.trim()?.lowercase().orEmpty()
        val displayName = firebaseUser.displayName?.trim().orEmpty().ifEmpty {
            email.substringBefore("@").ifEmpty { "Player" }
        }
        val firstName = displayName.substringBefore(" ").take(50)
        val lastName = displayName.substringAfter(" ", "").take(50)
        val username = displayName.replace(" ", "_").take(40).ifEmpty { "Player" }
        val isVerifiedOwnerAdmin =
            AuthAccountStore.isAdminEmail(email) && firebaseUser.isEmailVerified
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val parsed = existing.toObject(
                    FsUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: FsUserProfile(userId = uid, username = username, email = email)
                val safeParsed = if (parsed.email.isBlank() && email.isNotBlank()) parsed.copy(email = email) else parsed
                Result.success(safeParsed)
            } else {
                val referralSuffix = uid.take(4).uppercase()
                val prefix = username.replace(Regex("[^A-Za-z0-9]"), "").uppercase().take(4).ifEmpty { "FX" }
                val payload = hashMapOf<String, Any>(
                    "userId" to uid,
                    "username" to username,
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "email" to email,
                    "phone" to "",
                    "ign" to username.uppercase().take(40),
                    "referralCode" to "$prefix$referralSuffix".take(24),
                    "walletDeposit" to 0.0,
                    "walletWinnings" to 0.0,
                    "walletBonus" to 0.0,
                    "role" to if (isVerifiedOwnerAdmin) "admin" else "user",
                    "banned" to false,
                    "notificationsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(
                    FsUserProfile(
                        id = uid,
                        userId = uid,
                        username = username,
                        firstName = firstName,
                        lastName = lastName,
                        email = email,
                        ign = username.uppercase().take(40),
                        referralCode = "$prefix$referralSuffix".take(24),
                        role = if (isVerifiedOwnerAdmin) "admin" else "user"
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfile(username: String, phone: String, ign: String): Result<Unit> {
        val uid = try {
            sanitizeDocId(requireUserId())
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                hashMapOf<String, Any>(
                    "username" to username.trim().take(40).ifEmpty { "Player" },
                    "phone" to phone.trim().take(20),
                    "ign" to ign.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveFcmToken(userId: String, token: String): Result<Unit> {
        val safeId = sanitizeDocId(userId)
        val path = "users/$safeId"
        return try {
            db.collection("users").document(safeId).update(
                hashMapOf<String, Any>(
                    "fcmToken" to token,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createPendingWalletRequest(
        type: String,
        amount: Double,
        method: String,
        title: String,
        note: String = ""
    ): Result<Unit> {
        val uid = try {
            sanitizeDocId(requireUserId())
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "users/$uid/transactions/$txId"
        return try {
            val data = hashMapOf<String, Any>(
                "userId" to uid,
                "title" to title.trim().take(100).ifEmpty { type },
                "type" to type,
                "status" to "PENDING",
                "amount" to amount.coerceAtLeast(1.0),
                "method" to method.trim().take(80).ifEmpty { "UPI" },
                "note" to note.trim().take(240),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("transactions").document(txId)
                .set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAppConfigOnce(): FsAppConfig? {
        val path = "app_config/$CONFIG_DOC_ID"
        return try {
            val snap = db.collection("app_config").document(CONFIG_DOC_ID).get().await()
            snap.toObject(FsAppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    suspend fun syncAppConfig(
        config: AppConfig,
        updatedAtMs: Long = System.currentTimeMillis()
    ): Result<Unit> {
        val path = "app_config/$CONFIG_DOC_ID"
        return try {
            val data = hashMapOf<String, Any>(
                "appName" to "FireX24",
                "supportUrl" to config.supportUrl.trim().take(500),
                "aiFallbackSupportUrl" to config.aiFallbackSupportUrl.trim().take(500),
                "whatsappChatUrl" to config.whatsappChatUrl.trim().take(500),
                "whatsappGroupUrl" to config.whatsappGroupUrl.trim().take(500),
                "whatsappChannelUrl" to config.whatsappChannelUrl.trim().take(500),
                "telegramUrl" to config.supportTelegram.trim().take(500),
                "supportWhatsapp" to config.supportWhatsapp.trim().take(120),
                "supportEmail" to config.supportEmail.trim().take(200),
                "supportPhone" to config.supportPhone.trim().take(60),
                "instagramUrl" to config.instagramUrl.trim().take(500),
                "youtubeUrl" to config.youtubeUrl.trim().take(500),
                "websiteUrl" to config.websiteUrl.trim().take(500),
                "apkUrl" to config.apkUrl.trim().take(500),
                "tutorialVideoUrl" to config.tutorialVideoUrl.trim().take(500),
                "freeTaskVideoUrl" to config.freeTaskVideoUrl.trim().take(500),
                "promoBannerLinkUrl" to config.promoBannerLinkUrl.trim().take(500),
                "marqueeText" to config.marqueeText.trim().take(400),
                "latestVersion" to config.latestVersion.trim().take(30),
                "updateMessage" to config.updateMessage.trim().take(500),
                "forceUpdate" to config.forceUpdate,
                "maintenanceMode" to config.maintenanceMode,
                "minWithdrawal" to config.minWithdrawal,
                "newUserBonus" to config.newUserBonus,
                "referralBonus" to config.referralBonus,
                "updatedAtMs" to updatedAtMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document(CONFIG_DOC_ID).set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeAdminContentJson(): Flow<Pair<String, Long>?> {
        val path = "app_config/$CONTENT_STATE_DOC_ID"
        return db.collection("app_config")
            .document(CONTENT_STATE_DOC_ID)
            .snapshots()
            .map { snapshot ->
                val json = snapshot.getString("json") ?: return@map null
                val updatedMs = snapshot.getLong("updatedAtMs") ?: 0L
                json to updatedMs
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.GET, path)
                emit(null)
            }
    }

    suspend fun fetchAdminContentJsonOnce(): Pair<String, Long>? {
        val path = "app_config/$CONTENT_STATE_DOC_ID"
        return try {
            val snap = db.collection("app_config").document(CONTENT_STATE_DOC_ID).get().await()
            val json = snap.getString("json") ?: return null
            val updatedMs = snap.getLong("updatedAtMs") ?: 0L
            json to updatedMs
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    suspend fun saveAdminContentJson(json: String, updatedAtMs: Long): Result<Unit> {
        val path = "app_config/$CONTENT_STATE_DOC_ID"
        return try {
            val data = hashMapOf<String, Any>(
                "json" to json,
                "updatedAtMs" to updatedAtMs,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document(CONTENT_STATE_DOC_ID).set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun uploadAdminMedia(hash: String, base64: String): Result<Unit> {
        val docId = "media_${sanitizeDocId(hash)}"
        val path = "app_config/$docId"
        return try {
            val docRef = db.collection("app_config").document(docId)
            val existing = runCatching { docRef.get().await() }.getOrNull()
            if (existing != null && existing.exists()) {
                return Result.success(Unit)
            }
            val data = hashMapOf<String, Any>(
                "mime" to "image/jpeg",
                "data" to base64,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAdminMedia(hash: String): String? {
        val docId = "media_${sanitizeDocId(hash)}"
        val path = "app_config/$docId"
        return try {
            val snap = db.collection("app_config").document(docId).get().await()
            snap.getString("data")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    suspend fun publishAnnouncement(
        id: String,
        text: String,
        detailTitle: String,
        detailBody: String,
        active: Boolean
    ): Result<Unit> {
        val safeId = sanitizeDocId(id)
        val path = "announcements/$safeId"
        return try {
            val data = hashMapOf<String, Any>(
                "text" to text.trim().take(300).ifEmpty { "FireX24 Notice" },
                "detailTitle" to detailTitle.trim().take(120),
                "detailBody" to detailBody.trim().take(3000),
                "active" to active,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("announcements").document(safeId).set(data).await()
            if (active) {
                runCatching {
                    val others = db.collection("announcements").get().await().documents
                    val batch = db.batch()
                    var hasUpdates = false
                    others.forEach { doc ->
                        if (doc.id != safeId && doc.getBoolean("active") == true) {
                            batch.update(doc.reference, "active", false)
                            hasUpdates = true
                        }
                    }
                    if (hasUpdates) batch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setActiveAnnouncementRemote(activeId: String): Result<Unit> {
        val safeId = sanitizeDocId(activeId)
        val path = "announcements/$safeId"
        return try {
            val docs = db.collection("announcements").get().await().documents
            val batch = db.batch()
            docs.forEach { doc ->
                batch.update(doc.reference, "active", doc.id == safeId)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setAnnouncementActiveFlagRemote(id: String, active: Boolean): Result<Unit> {
        val safeId = sanitizeDocId(id)
        val path = "announcements/$safeId"
        return try {
            if (active) {
                return setActiveAnnouncementRemote(safeId)
            }
            db.collection("announcements").document(safeId).update("active", false).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncementRemote(id: String): Result<Unit> {
        val safeId = sanitizeDocId(id)
        val path = "announcements/$safeId"
        return try {
            db.collection("announcements").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeBroadcastNotifications(): Flow<List<FsBroadcastNotification>> {
        val path = BROADCAST_COLLECTION
        return db.collection(path)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(
                        FsBroadcastNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun sendBroadcastNotification(
        title: String,
        message: String,
        type: String,
        targetMatchId: String = "",
        targetUserIds: List<String> = emptyList(),
        targetUserEmails: List<String> = emptyList()
    ): Result<String> {
        val docId = "bc_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "$BROADCAST_COLLECTION/$docId"
        val senderEmail = auth.currentUser?.email.orEmpty().take(120)
        val cleanMatchId = targetMatchId.trim().take(80)
        val cleanUserIds = targetUserIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(100)
        val cleanEmails = targetUserEmails.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct().take(100)
        return try {
            val data = hashMapOf<String, Any>(
                "title" to title.trim().take(100),
                "message" to message.trim().take(600),
                "type" to type.trim().uppercase().take(30),
                "sentBy" to senderEmail,
                "createdAt" to FieldValue.serverTimestamp()
            )
            // Omit targeting fields for normal general broadcasts so existing rules stay compatible.
            if (cleanMatchId.isNotEmpty() || cleanUserIds.isNotEmpty() || cleanEmails.isNotEmpty()) {
                data["targetMatchId"] = cleanMatchId
                data["targetUserIds"] = cleanUserIds
                data["targetUserEmails"] = cleanEmails
            }
            db.collection(BROADCAST_COLLECTION).document(docId).set(data).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeTournaments(): Flow<List<FsTournament>> {
        val path = TOURNAMENTS_COLLECTION
        return db.collection(path)
            .orderBy("matchNumber", Query.Direction.DESCENDING)
            .limit(80)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(
                        FsTournament::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun fetchTournamentsOnce(): List<FsTournament> {
        val path = TOURNAMENTS_COLLECTION
        return try {
            val snap = db.collection(path)
                .orderBy("matchNumber", Query.Direction.DESCENDING)
                .limit(80)
                .get()
                .await()
            snap.documents.mapNotNull {
                it.toObject(FsTournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            emptyList()
        }
    }

    /**
     * Atomically appends player slots inside a Firestore transaction so concurrent
     * players joining the same match NEVER overwrite each other or double-book a slot.
     */
    suspend fun joinMatchSlotsTransaction(
        matchId: String,
        newSlots: List<PlayerSlot>,
        joiningUserId: String,
        fallbackMatch: Tournament?
    ): Result<Unit> {
        val safeId = sanitizeDocId(matchId)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        val docRef = db.collection(TOURNAMENTS_COLLECTION).document(safeId)
        return try {
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) {
                    val base = fallbackMatch
                        ?: throw IllegalStateException("Match not found on server.")
                    val merged = (base.players.filterNot { p -> newSlots.any { it.slot == p.slot } } + newSlots)
                        .sortedBy { it.slot }
                    tx.set(docRef, tournamentToMap(base.copy(players = merged)))
                    return@runTransaction null
                }

                val statusStr = snap.getString("status").orEmpty().uppercase()
                if (statusStr.isNotBlank() && statusStr != MatchStatus.UPCOMING.name) {
                    throw IllegalStateException("This match is no longer open for joining.")
                }

                val maxPlayers = (snap.getLong("maxPlayers") ?: 100L).toInt().coerceAtLeast(2)
                @Suppress("UNCHECKED_CAST")
                val existingRaw = (snap.get("players") as? List<Map<String, Any?>>) ?: emptyList()
                val existing = existingRaw.mapNotNull { row ->
                    val slotNum = (row["slot"] as? Number)?.toInt() ?: return@mapNotNull null
                    hashMapOf<String, Any>(
                        "userId" to (row["userId"]?.toString().orEmpty()),
                        "username" to (row["username"]?.toString().orEmpty()),
                        "ign" to (row["ign"]?.toString().orEmpty()),
                        "slot" to slotNum
                    )
                }.toMutableList()

                if (existing.any { it["userId"] == joiningUserId }) {
                    throw IllegalStateException("You have already joined this match.")
                }

                val takenSlots = existing.map { (it["slot"] as Number).toInt() }.toSet()
                for (slot in newSlots) {
                    if (slot.slot !in 1..maxPlayers) {
                        throw IllegalStateException("Invalid slot #${slot.slot}.")
                    }
                    if (slot.slot in takenSlots) {
                        throw IllegalStateException("Slot #${slot.slot} was just taken by another player!")
                    }
                }

                newSlots.forEach { slot ->
                    existing.add(
                        hashMapOf(
                            "userId" to slot.userId,
                            "username" to slot.username,
                            "ign" to slot.ign,
                            "slot" to slot.slot
                        )
                    )
                }
                existing.sortBy { (it["slot"] as Number).toInt() }
                tx.update(
                    docRef,
                    mapOf(
                        "players" to existing,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Partial update for Room ID & Password so Admin/Staff updates go live immediately
     * without ever overwriting players who joined moments earlier.
     */
    suspend fun updateTournamentRoomCreds(
        matchId: String,
        roomId: String,
        roomPassword: String,
        fallbackMatch: Tournament? = null
    ): Result<Unit> {
        val safeId = sanitizeDocId(matchId)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        val docRef = db.collection(TOURNAMENTS_COLLECTION).document(safeId)
        return try {
            docRef.update(
                hashMapOf<String, Any>(
                    "roomId" to roomId.trim().take(60),
                    "roomPassword" to roomPassword.trim().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val isMissing = e.message?.contains("NOT_FOUND", ignoreCase = true) == true
            if (isMissing && fallbackMatch != null) {
                return syncTournament(fallbackMatch.copy(roomId = roomId.trim(), roomPassword = roomPassword.trim()))
            }
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTournamentStatus(matchId: String, status: MatchStatus): Result<Unit> {
        val safeId = sanitizeDocId(matchId)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        return try {
            db.collection(TOURNAMENTS_COLLECTION).document(safeId).update(
                hashMapOf<String, Any>(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addTournamentRefundedKeys(matchId: String, keys: List<String>): Result<Unit> {
        val safeId = sanitizeDocId(matchId)
        val clean = keys.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (clean.isEmpty()) return Result.success(Unit)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        return try {
            db.collection(TOURNAMENTS_COLLECTION).document(safeId).update(
                hashMapOf<String, Any>(
                    "refundedUserIds" to FieldValue.arrayUnion(*clean.toTypedArray()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun fillTournamentSlotTransaction(
        matchId: String,
        username: String,
        ign: String
    ): Result<Unit> {
        val safeId = sanitizeDocId(matchId)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        val docRef = db.collection(TOURNAMENTS_COLLECTION).document(safeId)
        return try {
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) throw IllegalStateException("Match not found")
                val maxPlayers = (snap.getLong("maxPlayers") ?: 100L).toInt().coerceAtLeast(2)
                @Suppress("UNCHECKED_CAST")
                val existing = ((snap.get("players") as? List<Map<String, Any?>>) ?: emptyList()).mapNotNull { row ->
                    val slotNum = (row["slot"] as? Number)?.toInt() ?: return@mapNotNull null
                    hashMapOf<String, Any>(
                        "userId" to row["userId"]?.toString().orEmpty(),
                        "username" to row["username"]?.toString().orEmpty(),
                        "ign" to row["ign"]?.toString().orEmpty(),
                        "slot" to slotNum
                    )
                }.toMutableList()
                val taken = existing.map { (it["slot"] as Number).toInt() }.toSet()
                val freeSlot = (1..maxPlayers).firstOrNull { it !in taken }
                    ?: throw IllegalStateException("Match is already full")
                existing.add(
                    hashMapOf(
                        "userId" to "manual_${UUID.randomUUID().toString().take(6)}",
                        "username" to username.trim(),
                        "ign" to ign.trim(),
                        "slot" to freeSlot
                    )
                )
                existing.sortBy { (it["slot"] as Number).toInt() }
                tx.update(docRef, mapOf("players" to existing, "updatedAt" to FieldValue.serverTimestamp()))
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeTournamentSlotTransaction(matchId: String, slot: Int): Result<Unit> {
        val safeId = sanitizeDocId(matchId)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        val docRef = db.collection(TOURNAMENTS_COLLECTION).document(safeId)
        return try {
            db.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction null
                @Suppress("UNCHECKED_CAST")
                val existing = ((snap.get("players") as? List<Map<String, Any?>>) ?: emptyList()).mapNotNull { row ->
                    val slotNum = (row["slot"] as? Number)?.toInt() ?: return@mapNotNull null
                    if (slotNum == slot) return@mapNotNull null
                    hashMapOf<String, Any>(
                        "userId" to row["userId"]?.toString().orEmpty(),
                        "username" to row["username"]?.toString().orEmpty(),
                        "ign" to row["ign"]?.toString().orEmpty(),
                        "slot" to slotNum
                    )
                }.sortedBy { (it["slot"] as Number).toInt() }
                tx.update(docRef, mapOf("players" to existing, "updatedAt" to FieldValue.serverTimestamp()))
                null
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun tournamentToMap(match: Tournament): HashMap<String, Any> = hashMapOf(
        "matchNumber" to match.matchNumber,
        "gameId" to match.gameId.take(40),
        "title" to match.title.trim().take(120),
        "entryFee" to match.entryFee,
        "prizeLabel" to match.prizeLabel.take(60),
        "maxPlayers" to match.maxPlayers,
        "modeId" to match.modeId.take(60),
        "mode" to match.mode.take(80),
        "section" to match.section.take(80),
        "map" to match.map.take(60),
        "timeLabel" to match.timeLabel.take(80),
        "status" to match.status.name,
        "prizeType" to match.prizeType.name,
        "perKillAmount" to match.perKillAmount,
        "prizePool" to match.prizePool,
        "prizeDistribution" to match.prizeDistribution.mapKeys { it.key.toString() }.mapValues { it.value.toLong() },
        "roomId" to match.roomId.trim().take(60),
        "roomPassword" to match.roomPassword.trim().take(60),
        "description" to match.description.take(2000),
        "artworkKey" to match.artworkKey.take(30),
        "fakeJoinedCount" to match.fakeJoinedCount,
        "matchTypeLabel" to match.matchTypeLabel.take(40),
        "bannerImageUrl" to match.bannerImageUrl.take(500),
        "resultImageUrl" to match.resultImageUrl.take(500),
        "resultScreenshots" to match.resultScreenshots.take(10),
        "resultNote" to match.resultNote.take(600),
        "customRules" to match.customRules.take(30),
        "players" to match.players.map {
            hashMapOf(
                "userId" to it.userId,
                "username" to it.username,
                "ign" to it.ign,
                "slot" to it.slot
            )
        },
        "results" to match.results.map {
            hashMapOf(
                "rank" to it.rank,
                "username" to it.username,
                "ign" to it.ign,
                "kills" to it.kills,
                "winnings" to it.winnings
            )
        },
        "isReopened" to match.isReopened,
        "refundedUserIds" to match.refundedUserIds.distinct().take(100),
        "autoRenewed" to match.autoRenewed,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    suspend fun syncTournament(match: Tournament): Result<Unit> {
        val safeId = sanitizeDocId(match.id)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        return try {
            db.collection(TOURNAMENTS_COLLECTION).document(safeId).set(tournamentToMap(match)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically writes the completed match (staying in Results) AND the newly
     * auto-created next-day match (Upcoming) in a single Firestore batch so
     * clients never observe a half-updated list.
     */
    suspend fun commitMatchResultAndNextDayBatch(
        completedMatch: Tournament,
        nextDayMatch: Tournament?
    ): Result<Unit> {
        val completedId = sanitizeDocId(completedMatch.id)
        val path = "$TOURNAMENTS_COLLECTION/$completedId"
        return try {
            val batch = db.batch()
            val completedRef = db.collection(TOURNAMENTS_COLLECTION).document(completedId)
            batch.set(completedRef, tournamentToMap(completedMatch))
            if (nextDayMatch != null) {
                val nextId = sanitizeDocId(nextDayMatch.id)
                val nextRef = db.collection(TOURNAMENTS_COLLECTION).document(nextId)
                batch.set(nextRef, tournamentToMap(nextDayMatch))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTournamentRemote(matchId: String): Result<Unit> {
        val safeId = sanitizeDocId(matchId)
        val path = "$TOURNAMENTS_COLLECTION/$safeId"
        return try {
            db.collection(TOURNAMENTS_COLLECTION).document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeRefunds(): Flow<List<FsRefundItem>> {
        val path = REFUNDS_COLLECTION
        return db.collection(path)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(80)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull {
                    it.toObject(
                        FsRefundItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun createRefundRemote(refund: RefundItem): Result<Unit> {
        val safeId = sanitizeDocId(refund.id)
        val path = "$REFUNDS_COLLECTION/$safeId"
        return try {
            val data = hashMapOf<String, Any>(
                "userId" to refund.userId.take(120),
                "username" to refund.username.take(80),
                "matchTitle" to refund.matchTitle.take(160),
                "matchId" to refund.matchId.take(80),
                "matchNumber" to refund.matchNumber,
                "amount" to refund.amount,
                "reason" to refund.reason.take(300),
                "status" to refund.status.take(30),
                "timestamp" to refund.timestamp.take(60),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection(REFUNDS_COLLECTION).document(safeId).set(data).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val CONFIG_DOC_ID = "global"
        const val CONTENT_STATE_DOC_ID = "content_state"
        const val BROADCAST_COLLECTION = "broadcast_notifications"
        const val TOURNAMENTS_COLLECTION = "tournaments"
        const val REFUNDS_COLLECTION = "refunds"
    }
}
