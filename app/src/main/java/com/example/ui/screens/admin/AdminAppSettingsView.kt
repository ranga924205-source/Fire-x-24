package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun AdminAppSettingsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    val cfg = state.appConfig
    val initialMarquee = remember(cfg.marqueeText, state.announcements) {
        cfg.marqueeText.ifBlank { state.announcements.firstOrNull { it.isActive }?.text.orEmpty() }
    }

    var minWithdraw by remember(cfg) { mutableStateOf(cfg.minWithdrawal.toString()) }
    var newUserBonus by remember(cfg) { mutableStateOf(cfg.newUserBonus.toString()) }
    var referralBonus by remember(cfg) { mutableStateOf(cfg.referralBonus.toString()) }
    var marqueeText by remember(initialMarquee) { mutableStateOf(initialMarquee) }
    var youtubeUrl by remember(cfg) { mutableStateOf(cfg.youtubeUrl) }
    var apkUrl by remember(cfg) { mutableStateOf(cfg.apkUrl) }
    var supportUrl by remember(cfg) { mutableStateOf(cfg.supportUrl) }
    var aiFallbackSupportUrl by remember(cfg) { mutableStateOf(cfg.aiFallbackSupportUrl) }
    var whatsappChatUrl by remember(cfg) { mutableStateOf(cfg.whatsappChatUrl) }
    var whatsappGroupUrl by remember(cfg) { mutableStateOf(cfg.whatsappGroupUrl) }
    var whatsappChannelUrl by remember(cfg) { mutableStateOf(cfg.whatsappChannelUrl) }
    var instagramUrl by remember(cfg) { mutableStateOf(cfg.instagramUrl) }
    var tutorialVideoUrl by remember(cfg) { mutableStateOf(cfg.tutorialVideoUrl) }
    var freeTaskVideoUrl by remember(cfg) { mutableStateOf(cfg.freeTaskVideoUrl) }
    var appVersion by remember(cfg) { mutableStateOf(cfg.latestVersion) }
    var loginBgUrl by remember(cfg) { mutableStateOf(cfg.loginBgUrl) }
    var homeBgUrl by remember(cfg) { mutableStateOf(cfg.homeBgUrl) }
    var promoBannerImageUrl by remember(cfg) { mutableStateOf(cfg.promoBannerImageUrl) }
    var promoBannerLinkUrl by remember(cfg) { mutableStateOf(cfg.promoBannerLinkUrl) }
    var tournamentsBgUrl by remember(cfg) { mutableStateOf(cfg.tournamentsBgUrl) }
    var aboutUsText by remember(cfg) { mutableStateOf(cfg.aboutUsText) }
    var privacyPolicyText by remember(cfg) { mutableStateOf(cfg.privacyPolicyText) }
    var termsText by remember(cfg) { mutableStateOf(cfg.termsText) }

    val apkPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            apkUrl = uri.toString()
            vm.showToast("APK selected")
        }
    }
    val loginBgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            loginBgUrl = uri.toString()
            vm.showToast("Login background selected")
        }
    }
    val homeBgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            homeBgUrl = uri.toString()
            vm.showToast("Home background selected")
        }
    }
    val promoBannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            promoBannerImageUrl = uri.toString()
            vm.showToast("Promo banner image selected")
        }
    }
    val tournamentsBgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            tournamentsBgUrl = uri.toString()
            vm.showToast("Tournaments background selected")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = KgRedPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "App Settings",
                        fontFamily = OutfitFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Numeric Bonus & Limit Fields with Gold Coin
                CoinLabeledField(
                    label = "MIN WITHDRAW",
                    value = minWithdraw,
                    onValueChange = { minWithdraw = it.filter(Char::isDigit) },
                    testTag = "settings_min_withdraw_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                CoinLabeledField(
                    label = "NEW USER BONUS",
                    value = newUserBonus,
                    onValueChange = { newUserBonus = it.filter(Char::isDigit) },
                    testTag = "settings_new_user_bonus_input"
                )
                Spacer(modifier = Modifier.height(10.dp))
                CoinLabeledField(
                    label = "REFERRAL BONUS",
                    value = referralBonus,
                    onValueChange = { referralBonus = it.filter(Char::isDigit) },
                    testTag = "settings_referral_bonus_input"
                )

                Spacer(modifier = Modifier.height(10.dp))
                SettingsTextField(
                    label = "MARQUEE TEXT",
                    value = marqueeText,
                    onValueChange = { marqueeText = it },
                    placeholder = "Scrolling announcement text on Home",
                    testTag = "settings_marquee_input"
                )

                Spacer(modifier = Modifier.height(10.dp))
                SettingsTextField(
                    label = "YOUTUBE CHANNEL URL",
                    value = youtubeUrl,
                    onValueChange = { youtubeUrl = it },
                    placeholder = "https://youtube.com/@yourchannel",
                    keyboardType = KeyboardType.Uri,
                    testTag = "settings_youtube_input"
                )

                Spacer(modifier = Modifier.height(10.dp))
                SettingsUrlWithUpload(
                    label = "APK FILE",
                    value = apkUrl,
                    onValueChange = { apkUrl = it },
                    placeholder = "APK URL (or upload)",
                    buttonLabel = "Upload APK",
                    onUploadClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "*/*")) },
                    testTag = "settings_apk_input"
                )

                Spacer(modifier = Modifier.height(10.dp))
                SettingsTextField(
                    label = "SUPPORT URL (HELP BUTTON ON HOME)",
                    value = supportUrl,
                    onValueChange = { supportUrl = it },
                    placeholder = "https://t.me/yoursupport",
                    keyboardType = KeyboardType.Uri,
                    testTag = "settings_support_url_input"
                )

                Spacer(modifier = Modifier.height(10.dp))
                SettingsTextField(
                    label = "AI FALLBACK SUPPORT LINK",
                    value = aiFallbackSupportUrl,
                    onValueChange = { aiFallbackSupportUrl = it },
                    placeholder = "https://...",
                    keyboardType = KeyboardType.Uri,
                    testTag = "settings_ai_fallback_input"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Green-accented WHATSAPP LINKS section
                SettingsGroupBox(
                    title = "WHATSAPP LINKS",
                    accentColor = Color(0xFF16A34A),
                    bgColor = Color(0xFFF0FDF4)
                ) {
                    SettingsTextField(
                        label = "WHATSAPP CHAT URL (SMALL BUTTON ON HOME)",
                        value = whatsappChatUrl,
                        onValueChange = { whatsappChatUrl = it },
                        placeholder = "https://wa.me/91...",
                        keyboardType = KeyboardType.Uri,
                        testTag = "settings_whatsapp_chat_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsTextField(
                        label = "WHATSAPP GROUP URL (FOR FREE-TASK GATE)",
                        value = whatsappGroupUrl,
                        onValueChange = { whatsappGroupUrl = it },
                        placeholder = "https://chat.whatsapp.com/...",
                        keyboardType = KeyboardType.Uri,
                        testTag = "settings_whatsapp_group_input"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingsTextField(
                        label = "WHATSAPP CHANNEL URL (BIG BANNER ON MATCH PAGE)",
                        value = whatsappChannelUrl,
                        onValueChange = { whatsappChannelUrl = it },
                        placeholder = "https://whatsapp.com/channel/...",
                        keyboardType = KeyboardType.Uri,
                        testTag = "settings_whatsapp_channel_input"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Pink-accented INSTAGRAM section
                SettingsGroupBox(
                    title = "INSTAGRAM",
                    accentColor = Color(0xFFDB2777),
                    bgColor = Color(0xFFFDF2F8)
                ) {
                    SettingsTextField(
                        label = "INSTAGRAM PROFILE URL (FREE-TASK: FOLLOW)",
                        value = instagramUrl,
                        onValueChange = { instagramUrl = it },
                        placeholder = "https://instagram.com/yourpage",
                        keyboardType = KeyboardType.Uri,
                        testTag = "settings_instagram_input"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                SettingsTextField(
                    label = "TUTORIAL VIDEO URL",
                    value = tutorialVideoUrl,
                    onValueChange = { tutorialVideoUrl = it },
                    placeholder = "https://youtu.be/...",
                    keyboardType = KeyboardType.Uri,
                    testTag = "settings_tutorial_video_input"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Coral-accented FREE TOURNAMENT — SOCIAL TASKS section
                SettingsGroupBox(
                    title = "FREE TOURNAMENT — SOCIAL TASKS",
                    accentColor = KgRedPrimary,
                    bgColor = Color(0xFFFFF1F2)
                ) {
                    Text(
                        text = "Before joining a free match, users complete Follow IG + Join WhatsApp Group + Like/Comment video. Configure the links above.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = AdminTextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsTextField(
                        label = "VIDEO URL TO LIKE + COMMENT (YOUTUBE/INSTAGRAM REEL)",
                        value = freeTaskVideoUrl,
                        onValueChange = { freeTaskVideoUrl = it },
                        placeholder = "https://...",
                        keyboardType = KeyboardType.Uri,
                        testTag = "settings_free_task_video_input"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                SettingsTextField(
                    label = "APP VERSION",
                    value = appVersion,
                    onValueChange = { appVersion = it },
                    placeholder = "1.1",
                    testTag = "settings_app_version_input"
                )

                Spacer(modifier = Modifier.height(12.dp))

                SettingsUrlWithUpload(
                    label = "LOGIN PAGE BACKGROUND",
                    value = loginBgUrl,
                    onValueChange = { loginBgUrl = it },
                    placeholder = "Image URL",
                    buttonLabel = "Upload",
                    onUploadClick = { loginBgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    testTag = "settings_login_bg_input"
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsUrlWithUpload(
                    label = "HOME PAGE BACKGROUND",
                    value = homeBgUrl,
                    onValueChange = { homeBgUrl = it },
                    placeholder = "Image URL",
                    buttonLabel = "Upload",
                    onUploadClick = { homeBgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    testTag = "settings_home_bg_input"
                )

                Spacer(modifier = Modifier.height(12.dp))

                SettingsGroupBox(
                    title = "HOME PROMO BANNER (LONG BANNER SHOWN ON HOME)",
                    accentColor = Color(0xFFEA580C),
                    bgColor = Color(0xFFFFF7ED)
                ) {
                    SettingsUrlWithUpload(
                        label = null,
                        value = promoBannerImageUrl,
                        onValueChange = { promoBannerImageUrl = it },
                        placeholder = "Banner image URL",
                        buttonLabel = "Upload",
                        onUploadClick = { promoBannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        testTag = "settings_promo_banner_img_input"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsTextField(
                        label = null,
                        value = promoBannerLinkUrl,
                        onValueChange = { promoBannerLinkUrl = it },
                        placeholder = "https://whatsapp.com/channel/...",
                        keyboardType = KeyboardType.Uri,
                        testTag = "settings_promo_banner_link_input"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                SettingsUrlWithUpload(
                    label = "TOURNAMENTS PAGE BACKGROUND",
                    value = tournamentsBgUrl,
                    onValueChange = { tournamentsBgUrl = it },
                    placeholder = "Image URL or upload",
                    buttonLabel = "Upload",
                    onUploadClick = { tournamentsBgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    testTag = "settings_tournaments_bg_input"
                )

                Spacer(modifier = Modifier.height(12.dp))

                SettingsMultilineField(
                    label = "ABOUT US",
                    value = aboutUsText,
                    onValueChange = { aboutUsText = it },
                    placeholder = "Enter About Us content shown in Profile",
                    testTag = "settings_about_us_input"
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsMultilineField(
                    label = "PRIVACY POLICY",
                    value = privacyPolicyText,
                    onValueChange = { privacyPolicyText = it },
                    placeholder = "Enter Privacy Policy text shown in Profile",
                    testTag = "settings_privacy_policy_input"
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsMultilineField(
                    label = "TERMS & CONDITIONS",
                    value = termsText,
                    onValueChange = { termsText = it },
                    placeholder = "Enter Terms & Conditions text",
                    testTag = "settings_terms_input"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val updated = cfg.copy(
                            minWithdrawal = minWithdraw.toIntOrNull() ?: cfg.minWithdrawal,
                            newUserBonus = newUserBonus.toIntOrNull() ?: cfg.newUserBonus,
                            referralBonus = referralBonus.toIntOrNull() ?: cfg.referralBonus,
                            marqueeText = marqueeText.trim(),
                            youtubeUrl = youtubeUrl.trim(),
                            apkUrl = apkUrl.trim(),
                            supportUrl = supportUrl.trim(),
                            aiFallbackSupportUrl = aiFallbackSupportUrl.trim(),
                            whatsappChatUrl = whatsappChatUrl.trim(),
                            whatsappGroupUrl = whatsappGroupUrl.trim(),
                            whatsappChannelUrl = whatsappChannelUrl.trim(),
                            instagramUrl = instagramUrl.trim(),
                            tutorialVideoUrl = tutorialVideoUrl.trim(),
                            freeTaskVideoUrl = freeTaskVideoUrl.trim(),
                            latestVersion = appVersion.trim().ifBlank { cfg.latestVersion },
                            loginBgUrl = loginBgUrl.trim(),
                            homeBgUrl = homeBgUrl.trim(),
                            promoBannerImageUrl = promoBannerImageUrl.trim(),
                            promoBannerLinkUrl = promoBannerLinkUrl.trim(),
                            tournamentsBgUrl = tournamentsBgUrl.trim(),
                            aboutUsText = aboutUsText.trim(),
                            privacyPolicyText = privacyPolicyText.trim(),
                            termsText = termsText.trim()
                        )
                        vm.updateAppConfig(updated)
                        if (marqueeText.trim().isNotEmpty()) {
                            val active = state.announcements.firstOrNull { it.isActive }
                            if (active != null) {
                                vm.updateAnnouncement(active.id, marqueeText.trim(), setActive = true)
                            } else {
                                vm.saveAnnouncement(marqueeText.trim())
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KgRedPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_app_settings_button")
                ) {
                    Text(
                        text = "Save Settings",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CoinLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(bottom = 5.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = AdminTextMuted,
                letterSpacing = 0.4.sp
            )
            AdminCoinDot(14.dp)
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = adminDarkFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun SettingsTextField(
    label: String?,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AdminTextMuted,
                letterSpacing = 0.35.sp,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 12.5.sp, color = AdminTextMuted.copy(alpha = 0.7f)) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = adminDarkFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun SettingsUrlWithUpload(
    label: String?,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    buttonLabel: String,
    onUploadClick: () -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AdminTextMuted,
                letterSpacing = 0.35.sp,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, fontSize = 12.5.sp, color = AdminTextMuted.copy(alpha = 0.7f)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = adminDarkFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag(testTag)
            )
            Button(
                onClick = onUploadClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(buttonLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsMultilineField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = AdminTextMuted,
            letterSpacing = 0.35.sp,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 12.5.sp, color = AdminTextMuted.copy(alpha = 0.7f)) },
            minLines = 3,
            maxLines = 6,
            shape = RoundedCornerShape(10.dp),
            colors = adminDarkFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun SettingsGroupBox(
    title: String,
    accentColor: Color,
    bgColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            fontFamily = OutfitFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            letterSpacing = 0.4.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}
