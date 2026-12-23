package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminAppLinksView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    val cfg = state.appConfig
    val uriHandler = LocalUriHandler.current

    var whatsappChatUrl by remember(cfg) { mutableStateOf(cfg.whatsappChatUrl) }
    var whatsappChannelUrl by remember(cfg) { mutableStateOf(cfg.whatsappChannelUrl) }
    var whatsappGroupUrl by remember(cfg) { mutableStateOf(cfg.whatsappGroupUrl) }
    var youtubeUrl by remember(cfg) { mutableStateOf(cfg.youtubeUrl) }
    var instagramUrl by remember(cfg) { mutableStateOf(cfg.instagramUrl) }
    var supportUrl by remember(cfg) { mutableStateOf(cfg.supportUrl) }
    var aiFallbackSupportUrl by remember(cfg) { mutableStateOf(cfg.aiFallbackSupportUrl) }
    var supportTelegram by remember(cfg) { mutableStateOf(cfg.supportTelegram) }
    var supportEmail by remember(cfg) { mutableStateOf(cfg.supportEmail) }
    var supportWhatsapp by remember(cfg) { mutableStateOf(cfg.supportWhatsapp) }
    var websiteUrl by remember(cfg) { mutableStateOf(cfg.websiteUrl) }
    var apkUrl by remember(cfg) { mutableStateOf(cfg.apkUrl) }
    var tutorialVideoUrl by remember(cfg) { mutableStateOf(cfg.tutorialVideoUrl) }
    var freeTaskVideoUrl by remember(cfg) { mutableStateOf(cfg.freeTaskVideoUrl) }
    var promoBannerLinkUrl by remember(cfg) { mutableStateOf(cfg.promoBannerLinkUrl) }

    val bannerLinksState = remember(state.banners) {
        mutableStateMapOf<String, String>().apply {
            state.banners.forEach { put(it.id, it.linkUrl) }
        }
    }

    fun testLink(raw: String) {
        val clean = raw.trim()
        if (clean.isEmpty()) {
            vm.showToast("Enter a link first")
            return
        }
        val normalized = if (clean.startsWith("http://") || clean.startsWith("https://")) clean else "https://$clean"
        try {
            uriHandler.openUri(normalized)
        } catch (_: Exception) {
            vm.showToast("Unable to open link")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Card
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(KgRedPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = KgRedPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Manage All App Links",
                            fontFamily = OutfitFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminTextPrimary
                        )
                        Text(
                            text = "Update every button, social, support & banner link in FireX24",
                            fontSize = 12.sp,
                            color = AdminTextMuted
                        )
                    }
                }
            }
        }

        // Social & WhatsApp Links
        item {
            LinkSectionCard(
                title = "WHATSAPP & SOCIAL LINKS",
                icon = Icons.Rounded.Share,
                accentColor = Color(0xFF16A34A),
                bgTint = Color(0xFFF0FDF4)
            ) {
                LinkInputField(
                    label = "WhatsApp Chat Link (Home Quick Button)",
                    value = whatsappChatUrl,
                    onValueChange = { whatsappChatUrl = it },
                    placeholder = "https://wa.me/91...",
                    onTest = { testLink(whatsappChatUrl) },
                    testTag = "app_links_whatsapp_chat"
                )
                LinkInputField(
                    label = "WhatsApp Channel Link (Banner & Updates)",
                    value = whatsappChannelUrl,
                    onValueChange = { whatsappChannelUrl = it },
                    placeholder = "https://whatsapp.com/channel/...",
                    onTest = { testLink(whatsappChannelUrl) },
                    testTag = "app_links_whatsapp_channel"
                )
                LinkInputField(
                    label = "WhatsApp Group Link (Free Match Task)",
                    value = whatsappGroupUrl,
                    onValueChange = { whatsappGroupUrl = it },
                    placeholder = "https://chat.whatsapp.com/...",
                    onTest = { testLink(whatsappGroupUrl) },
                    testTag = "app_links_whatsapp_group"
                )
                LinkInputField(
                    label = "YouTube Channel Link (Home Quick Button)",
                    value = youtubeUrl,
                    onValueChange = { youtubeUrl = it },
                    placeholder = "https://youtube.com/@firex24",
                    onTest = { testLink(youtubeUrl) },
                    testTag = "app_links_youtube"
                )
                LinkInputField(
                    label = "Instagram Profile Link (Follow Task)",
                    value = instagramUrl,
                    onValueChange = { instagramUrl = it },
                    placeholder = "https://instagram.com/firex24.official",
                    onTest = { testLink(instagramUrl) },
                    testTag = "app_links_instagram"
                )
            }
        }

        // Support Links
        item {
            LinkSectionCard(
                title = "SUPPORT & CONTACT LINKS",
                icon = Icons.Rounded.HeadsetMic,
                accentColor = Color(0xFF7E22CE),
                bgTint = Color(0xFFFAF5FF)
            ) {
                LinkInputField(
                    label = "Primary Support URL (Home & Profile Help Button)",
                    value = supportUrl,
                    onValueChange = { supportUrl = it },
                    placeholder = "https://t.me/firex24_support",
                    onTest = { testLink(supportUrl) },
                    testTag = "app_links_support_url"
                )
                LinkInputField(
                    label = "Backup / Fallback Support Link",
                    value = aiFallbackSupportUrl,
                    onValueChange = { aiFallbackSupportUrl = it },
                    placeholder = "https://...",
                    onTest = { testLink(aiFallbackSupportUrl) },
                    testTag = "app_links_fallback_support"
                )
                LinkInputField(
                    label = "Telegram Handle / Link",
                    value = supportTelegram,
                    onValueChange = { supportTelegram = it },
                    placeholder = "@firex24_support",
                    onTest = {
                        val t = supportTelegram.trim()
                        val url = when {
                            t.startsWith("http") -> t
                            t.startsWith("@") -> "https://t.me/${t.removePrefix("@")}"
                            else -> "https://t.me/$t"
                        }
                        testLink(url)
                    },
                    testTag = "app_links_telegram"
                )
                LinkInputField(
                    label = "Support WhatsApp Number",
                    value = supportWhatsapp,
                    onValueChange = { supportWhatsapp = it },
                    placeholder = "+91 98765 43210",
                    onTest = null,
                    testTag = "app_links_support_whatsapp"
                )
                LinkInputField(
                    label = "Support Email Address",
                    value = supportEmail,
                    onValueChange = { supportEmail = it },
                    placeholder = "support@firex24.app",
                    keyboardType = KeyboardType.Email,
                    onTest = null,
                    testTag = "app_links_support_email"
                )
            }
        }

        // Website, APK & Videos
        item {
            LinkSectionCard(
                title = "APP DOWNLOAD, WEBSITE & VIDEOS",
                icon = Icons.Rounded.Public,
                accentColor = Color(0xFF1D4ED8),
                bgTint = Color(0xFFEFF6FF)
            ) {
                LinkInputField(
                    label = "Official Website URL (Shared in Refer & Earn)",
                    value = websiteUrl,
                    onValueChange = { websiteUrl = it },
                    placeholder = "https://firex24.app",
                    onTest = { testLink(websiteUrl) },
                    testTag = "app_links_website"
                )
                LinkInputField(
                    label = "APK Download Link (Share & Update)",
                    value = apkUrl,
                    onValueChange = { apkUrl = it },
                    placeholder = "https://.../firex24.apk",
                    onTest = { testLink(apkUrl) },
                    testTag = "app_links_apk"
                )
                LinkInputField(
                    label = "How to Play / Tutorial Video URL",
                    value = tutorialVideoUrl,
                    onValueChange = { tutorialVideoUrl = it },
                    placeholder = "https://youtu.be/...",
                    onTest = { testLink(tutorialVideoUrl) },
                    testTag = "app_links_tutorial_video"
                )
                LinkInputField(
                    label = "Free Task Video URL (Like & Comment)",
                    value = freeTaskVideoUrl,
                    onValueChange = { freeTaskVideoUrl = it },
                    placeholder = "https://...",
                    onTest = { testLink(freeTaskVideoUrl) },
                    testTag = "app_links_free_task_video"
                )
            }
        }

        // Banner Click Links
        item {
            LinkSectionCard(
                title = "HOME BANNER & PROMO LINKS",
                icon = Icons.Rounded.Campaign,
                accentColor = Color(0xFFEA580C),
                bgTint = Color(0xFFFFF7ED)
            ) {
                LinkInputField(
                    label = "Home Promo Banner Click URL",
                    value = promoBannerLinkUrl,
                    onValueChange = { promoBannerLinkUrl = it },
                    placeholder = "https://whatsapp.com/channel/...",
                    onTest = { testLink(promoBannerLinkUrl) },
                    testTag = "app_links_promo_banner"
                )
                state.banners.forEach { banner ->
                    val label = "Slider: ${banner.title} ${banner.highlight}".trim().ifBlank { "Home Banner ${banner.order}" }
                    LinkInputField(
                        label = label,
                        value = bannerLinksState[banner.id] ?: banner.linkUrl,
                        onValueChange = { bannerLinksState[banner.id] = it },
                        placeholder = "https://... (leave blank to open Tournaments)",
                        onTest = { testLink(bannerLinksState[banner.id].orEmpty()) },
                        testTag = "app_links_banner_${banner.id}"
                    )
                }
            }
        }

        // Save All Links CTA
        item {
            Button(
                onClick = {
                    val updatedConfig = cfg.copy(
                        whatsappChatUrl = whatsappChatUrl.trim(),
                        whatsappChannelUrl = whatsappChannelUrl.trim(),
                        whatsappGroupUrl = whatsappGroupUrl.trim(),
                        youtubeUrl = youtubeUrl.trim(),
                        instagramUrl = instagramUrl.trim(),
                        supportUrl = supportUrl.trim(),
                        aiFallbackSupportUrl = aiFallbackSupportUrl.trim(),
                        supportTelegram = supportTelegram.trim(),
                        supportEmail = supportEmail.trim(),
                        supportWhatsapp = supportWhatsapp.trim(),
                        websiteUrl = websiteUrl.trim(),
                        apkUrl = apkUrl.trim(),
                        tutorialVideoUrl = tutorialVideoUrl.trim(),
                        freeTaskVideoUrl = freeTaskVideoUrl.trim(),
                        promoBannerLinkUrl = promoBannerLinkUrl.trim()
                    )
                    vm.updateAllAppLinks(
                        config = updatedConfig,
                        bannerLinks = bannerLinksState.mapValues { it.value.trim() }
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KgRedPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_all_app_links_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save All Links",
                    fontFamily = OutfitFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun LinkSectionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    bgTint: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, AdminCardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgTint)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    fontFamily = OutfitFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    letterSpacing = 0.5.sp
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
private fun LinkInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Uri,
    onTest: (() -> Unit)?,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = AdminTextMuted,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        fontSize = 12.5.sp,
                        color = AdminTextMuted.copy(alpha = 0.65f)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = adminDarkFieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier
                    .weight(1f)
                    .testTag(testTag)
            )
            if (onTest != null) {
                OutlinedIconButton(
                    onClick = onTest,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AdminCardBorderStrong),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTag}_test")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Test link",
                        tint = KgRedPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
