package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest

data class AdminContentSnapshot(
    val appConfig: AppConfig = AppConfig(),
    val adminExtra: AdminSettingsExtra = AdminSettingsExtra(),
    val banners: List<BannerItem> = SeedData.banners,
    val homeFeaturedModes: List<HomeFeaturedMode> = AdminSeedData.homeFeaturedModes,
    val gameModes: List<GameMode> = SeedData.gameModes,
    val matchBanners: List<MatchBannerItem> = SeedData.matchBanners,
    val gameHubs: List<GameHubItem> = SeedData.gameHubs,
    val topUpDeals: List<TopUpDeal> = SeedData.topUpDeals,
    val challenges: List<ChallengeItem> = SeedData.challenges,
    val ruleSections: List<RuleSection> = SeedData.ruleSections,
    val paymentMethods: List<PaymentMethodConfig> = AdminSeedData.paymentMethods,
    val redeemCodes: List<RedeemCodeItem> = AdminSeedData.redeemCodes,
    val earnTasks: List<EarnTaskItem> = AdminSeedData.earnTasks,
    val staffMembers: List<StaffMember> = AdminSeedData.staffMembers,
    val playerBadges: List<PlayerBadgeItem> = AdminSeedData.playerBadges,
    val leaderboard: List<LeaderboardEntry> = SeedData.leaderboard,
    val noteReviews: List<NoteReviewItem> = AdminSeedData.noteReviews,
    val supportTickets: List<SupportTicket> = SeedData.supportTickets,
    val disputes: List<DisputeItem> = AdminSeedData.disputes,
    val updatedAtMs: Long = 0L
)

data class PreparedAdminContent(
    val localSnapshot: AdminContentSnapshot,
    val remoteJson: String,
    val mediaToUpload: Map<String, String>
)

data class NormalizedMedia(
    val localUri: String,
    val remoteUri: String,
    val hash: String? = null,
    val base64: String? = null
)

/**
 * Persists all Admin-editable content (photos, sliders, home modes, categories,
 * rules, payment methods, staff, badges, and app settings) both locally in
 * SharedPreferences and in Firestore (under the existing app_config collection),
 * converting temporary Photo Picker content:// URIs into permanent cached files
 * and synced media documents.
 */
object AdminContentStore {
    private const val PREFS_NAME = "firex24_admin_content"
    private const val KEY_SNAPSHOT_JSON = "snapshot_json"
    private const val KEY_UPDATED_AT_MS = "updated_at_ms"
    private const val MEDIA_DIR = "admin_media"
    private const val MEDIA_SCHEME = "fxmedia://"
    private const val MAX_IMAGE_WIDTH_PX = 960
    private const val JPEG_QUALITY = 72

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val snapshotAdapter by lazy {
        moshi.adapter(AdminContentSnapshot::class.java)
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun mediaDir(context: Context): File =
        File(context.applicationContext.filesDir, MEDIA_DIR).apply { if (!exists()) mkdirs() }

    fun toJson(snapshot: AdminContentSnapshot): String = snapshotAdapter.toJson(snapshot)

    fun fromJson(json: String): AdminContentSnapshot? = try {
        snapshotAdapter.fromJson(json)
    } catch (_: Exception) {
        null
    }

    fun getLocalUpdatedAtMs(context: Context): Long =
        prefs(context).getLong(KEY_UPDATED_AT_MS, 0L)

    fun saveLocal(context: Context, snapshot: AdminContentSnapshot) {
        val json = toJson(snapshot)
        prefs(context).edit()
            .putString(KEY_SNAPSHOT_JSON, json)
            .putLong(KEY_UPDATED_AT_MS, snapshot.updatedAtMs)
            .apply()
    }

    fun loadLocal(context: Context): AdminContentSnapshot? {
        val json = prefs(context).getString(KEY_SNAPSHOT_JSON, null) ?: return null
        return fromJson(json)
    }

    fun prepareSnapshotForSync(context: Context, raw: AdminContentSnapshot): PreparedAdminContent {
        val uploads = linkedMapOf<String, String>()

        fun process(uri: String): Pair<String, String> {
            val normalized = normalizePhoto(context, uri)
            if (normalized.hash != null && normalized.base64 != null) {
                uploads.putIfAbsent(normalized.hash, normalized.base64)
            }
            return normalized.localUri to normalized.remoteUri
        }

        val (loginLocal, loginRemote) = process(raw.appConfig.loginBgUrl)
        val (homeLocal, homeRemote) = process(raw.appConfig.homeBgUrl)
        val (promoLocal, promoRemote) = process(raw.appConfig.promoBannerImageUrl)
        val (tournLocal, tournRemote) = process(raw.appConfig.tournamentsBgUrl)

        val localBanners = mutableListOf<BannerItem>()
        val remoteBanners = mutableListOf<BannerItem>()
        raw.banners.forEach { b ->
            val (l, r) = process(b.imageUrl)
            localBanners.add(b.copy(imageUrl = l))
            remoteBanners.add(b.copy(imageUrl = r))
        }

        val localModes = mutableListOf<HomeFeaturedMode>()
        val remoteModes = mutableListOf<HomeFeaturedMode>()
        raw.homeFeaturedModes.forEach { m ->
            val (l, r) = process(m.customImageUrl)
            localModes.add(m.copy(customImageUrl = l))
            remoteModes.add(m.copy(customImageUrl = r))
        }

        val localCats = mutableListOf<GameMode>()
        val remoteCats = mutableListOf<GameMode>()
        raw.gameModes.forEach { g ->
            val (l, r) = process(g.customImageUrl)
            localCats.add(g.copy(customImageUrl = l))
            remoteCats.add(g.copy(customImageUrl = r))
        }

        val localSnapshot = raw.copy(
            appConfig = raw.appConfig.copy(
                loginBgUrl = loginLocal,
                homeBgUrl = homeLocal,
                promoBannerImageUrl = promoLocal,
                tournamentsBgUrl = tournLocal
            ),
            banners = localBanners,
            homeFeaturedModes = localModes,
            gameModes = localCats
        )

        val remoteSnapshot = raw.copy(
            appConfig = raw.appConfig.copy(
                loginBgUrl = loginRemote,
                homeBgUrl = homeRemote,
                promoBannerImageUrl = promoRemote,
                tournamentsBgUrl = tournRemote
            ),
            banners = remoteBanners,
            homeFeaturedModes = remoteModes,
            gameModes = remoteCats
        )

        return PreparedAdminContent(
            localSnapshot = localSnapshot,
            remoteJson = toJson(remoteSnapshot),
            mediaToUpload = uploads
        )
    }

    suspend fun hydrateMediaUri(
        context: Context,
        rawUri: String,
        fetchMediaBase64: suspend (String) -> String?
    ): String {
        val clean = rawUri.trim()
        if (!clean.startsWith(MEDIA_SCHEME)) return clean
        val hash = clean.removePrefix(MEDIA_SCHEME).trim()
        if (hash.isBlank()) return ""
        val targetFile = File(mediaDir(context), "$hash.jpg")
        if (targetFile.exists() && targetFile.length() > 0L) {
            return Uri.fromFile(targetFile).toString()
        }
        val b64 = fetchMediaBase64(hash) ?: return ""
        return try {
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            if (bytes.isNotEmpty()) {
                targetFile.writeBytes(bytes)
                Uri.fromFile(targetFile).toString()
            } else ""
        } catch (_: Exception) {
            ""
        }
    }

    suspend fun hydrateRemoteJson(
        context: Context,
        remoteJson: String,
        fetchMediaBase64: suspend (String) -> String?
    ): AdminContentSnapshot? {
        val parsed = fromJson(remoteJson) ?: return null
        return parsed.copy(
            appConfig = parsed.appConfig.copy(
                loginBgUrl = hydrateMediaUri(context, parsed.appConfig.loginBgUrl, fetchMediaBase64),
                homeBgUrl = hydrateMediaUri(context, parsed.appConfig.homeBgUrl, fetchMediaBase64),
                promoBannerImageUrl = hydrateMediaUri(context, parsed.appConfig.promoBannerImageUrl, fetchMediaBase64),
                tournamentsBgUrl = hydrateMediaUri(context, parsed.appConfig.tournamentsBgUrl, fetchMediaBase64)
            ),
            banners = parsed.banners.map { it.copy(imageUrl = hydrateMediaUri(context, it.imageUrl, fetchMediaBase64)) },
            homeFeaturedModes = parsed.homeFeaturedModes.map { it.copy(customImageUrl = hydrateMediaUri(context, it.customImageUrl, fetchMediaBase64)) },
            gameModes = parsed.gameModes.map { it.copy(customImageUrl = hydrateMediaUri(context, it.customImageUrl, fetchMediaBase64)) }
        )
    }

    fun normalizePhoto(context: Context, rawUri: String): NormalizedMedia {
        val clean = rawUri.trim()
        if (clean.isEmpty()) return NormalizedMedia("", "")
        if (clean.startsWith("http://", true) || clean.startsWith("https://", true)) {
            return NormalizedMedia(clean, clean)
        }
        if (clean.startsWith(MEDIA_SCHEME)) {
            val hash = clean.removePrefix(MEDIA_SCHEME).trim()
            val file = File(mediaDir(context), "$hash.jpg")
            val local = if (file.exists()) Uri.fromFile(file).toString() else clean
            return NormalizedMedia(local, clean)
        }
        if (clean.startsWith("file://", true)) {
            return try {
                val path = Uri.parse(clean).path ?: return NormalizedMedia(clean, clean)
                val file = File(path)
                if (!file.exists()) return NormalizedMedia(clean, clean)
                val bytes = file.readBytes()
                val hash = sha256Short(bytes)
                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val cached = File(mediaDir(context), "$hash.jpg")
                if (!cached.exists()) cached.writeBytes(bytes)
                NormalizedMedia(
                    localUri = Uri.fromFile(cached).toString(),
                    remoteUri = "$MEDIA_SCHEME$hash",
                    hash = hash,
                    base64 = b64
                )
            } catch (_: Exception) {
                NormalizedMedia(clean, clean)
            }
        }
        // content:// URI from Photo Picker -> compress & persist permanently
        return try {
            val uri = Uri.parse(clean)
            val rawBytes = context.applicationContext.contentResolver
                .openInputStream(uri)?.use { it.readBytes() } ?: return NormalizedMedia(clean, clean)
            val compressed = compressToJpeg(rawBytes)
            val hash = sha256Short(compressed)
            val cachedFile = File(mediaDir(context), "$hash.jpg")
            if (!cachedFile.exists()) {
                cachedFile.writeBytes(compressed)
            }
            val b64 = Base64.encodeToString(compressed, Base64.NO_WRAP)
            NormalizedMedia(
                localUri = Uri.fromFile(cachedFile).toString(),
                remoteUri = "$MEDIA_SCHEME$hash",
                hash = hash,
                base64 = b64
            )
        } catch (_: Exception) {
            NormalizedMedia(clean, clean)
        }
    }

    private fun compressToJpeg(input: ByteArray): ByteArray {
        return try {
            val decoded = BitmapFactory.decodeByteArray(input, 0, input.size) ?: return input
            val scaled = if (decoded.width > MAX_IMAGE_WIDTH_PX) {
                val targetHeight = (decoded.height * (MAX_IMAGE_WIDTH_PX.toFloat() / decoded.width)).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(decoded, MAX_IMAGE_WIDTH_PX, targetHeight, true)
            } else decoded
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()
            val result = out.toByteArray()
            // Keep well under Firestore 1MB document limit even after Base64 expansion (~1.33x)
            if (result.size > 450_000) {
                val smaller = BitmapFactory.decodeByteArray(result, 0, result.size) ?: return result
                val out2 = ByteArrayOutputStream()
                smaller.compress(Bitmap.CompressFormat.JPEG, 50, out2)
                smaller.recycle()
                out2.toByteArray()
            } else result
        } catch (_: Exception) {
            input
        }
    }

    private fun sha256Short(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.take(10).joinToString("") { "%02x".format(it) }
    }
}
