package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.KhelGalliDataState
import com.example.model.HomeFeaturedMode
import com.example.ui.KhelGalliViewModel
import com.example.ui.components.artworkResFor
import com.example.ui.theme.KgAmber
import com.example.ui.theme.KgLiveGreen
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminHomeModesView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Home Modes",
                subtitle = "Control the 2 featured cards shown on the Home Screen"
            )
        }

        items(state.homeFeaturedModes, key = { it.id }) { mode ->
            HomeModeEditorCard(
                mode = mode,
                onSave = { updated -> vm.updateHomeFeaturedMode(updated) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeModeEditorCard(
    mode: HomeFeaturedMode,
    onSave: (HomeFeaturedMode) -> Unit
) {
    var titleTop by remember(mode.id, mode.titleTop) { mutableStateOf(mode.titleTop) }
    var titleBottom by remember(mode.id, mode.titleBottom) { mutableStateOf(mode.titleBottom) }
    var badgeText by remember(mode.id, mode.badgeText) { mutableStateOf(mode.badgeText) }
    var customImageUrl by remember(mode.id, mode.customImageUrl) { mutableStateOf(mode.customImageUrl) }
    var isEnabled by remember(mode.id, mode.isEnabled) { mutableStateOf(mode.isEnabled) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            customImageUrl = uri.toString()
        }
    }

    AdminWhiteCard(topAccentColor = if (isEnabled) KgRedPrimary else AdminCardBorder) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (mode.id == "home_mode_1") "Card 1 (Left)" else "Card 2 (Right)",
                    fontFamily = OutfitFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
                Text(
                    text = if (isEnabled) "Visible on Home Page" else "Hidden from Home Page",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isEnabled) Color(0xFF16A34A) else AdminTextMuted
                )
            }
            Switch(
                checked = isEnabled,
                onCheckedChange = { checked ->
                    isEnabled = checked
                    onSave(
                        mode.copy(
                            titleTop = titleTop.trim().ifEmpty { mode.titleTop },
                            titleBottom = titleBottom.trim().ifEmpty { mode.titleBottom },
                            badgeText = badgeText.trim(),
                            customImageUrl = customImageUrl.trim(),
                            isEnabled = checked
                        )
                    )
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = KgRedPrimary
                ),
                modifier = Modifier.testTag("home_mode_switch_${mode.id}")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live Preview Thumbnail
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, AdminCardBorder, RoundedCornerShape(14.dp))
        ) {
            if (customImageUrl.isNotBlank()) {
                AsyncImage(
                    model = customImageUrl,
                    contentDescription = "$titleTop $titleBottom preview",
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.62f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.48f)
                            )
                        )
                )
            } else {
                Image(
                    painter = painterResource(artworkResFor(mode.artworkKey)),
                    contentDescription = "$titleTop $titleBottom preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    KgRedPrimary.copy(alpha = 0.14f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
            }
            if (badgeText.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KgRedPrimary)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = KgLiveGreen, modifier = Modifier.size(12.dp))
                    Text(badgeText, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = titleTop.ifBlank { "TITLE" },
                    color = Color.White,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    lineHeight = 19.sp
                )
                Text(
                    text = titleBottom.ifBlank { "SUBTITLE" },
                    color = KgAmber,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = titleTop,
                onValueChange = { titleTop = it },
                label = { Text("Title Top") },
                singleLine = true,
                colors = adminDarkFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = titleBottom,
                onValueChange = { titleBottom = it },
                label = { Text("Title Bottom") },
                singleLine = true,
                colors = adminDarkFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = badgeText,
            onValueChange = { badgeText = it },
            label = { Text("Top Badge Text") },
            placeholder = { Text("e.g., FairPlay : ON") },
            singleLine = true,
            colors = adminDarkFieldColors(),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = customImageUrl,
                onValueChange = { customImageUrl = it },
                placeholder = { Text("Custom Image URL (optional)", fontSize = 12.sp, color = AdminTextMuted) },
                singleLine = true,
                colors = adminDarkFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Rounded.Upload, contentDescription = "Upload card image", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Upload", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                onSave(
                    mode.copy(
                        titleTop = titleTop.trim().ifEmpty { mode.titleTop },
                        titleBottom = titleBottom.trim().ifEmpty { mode.titleBottom },
                        badgeText = badgeText.trim(),
                        customImageUrl = customImageUrl.trim(),
                        isEnabled = isEnabled
                    )
                )
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("home_mode_save_${mode.id}")
        ) {
            Text("Save Card", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }
}
