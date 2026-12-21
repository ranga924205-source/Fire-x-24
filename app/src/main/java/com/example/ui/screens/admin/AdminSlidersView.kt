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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.KhelGalliDataState
import com.example.model.BannerItem
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedBright
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminSlidersView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    val sortedBanners = remember(state.banners) { state.banners.sortedBy { it.order } }

    var title by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var linkUrl by remember { mutableStateOf("") }
    var orderText by remember { mutableStateOf("0") }
    var deletingBanner by remember { mutableStateOf<BannerItem?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imageUrl = uri.toString()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Add Banner / Promo (matching Screenshot 2 in Home Page Red/White theme)
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = KgRedPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Add Banner / Promo",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Title", fontSize = 13.5.sp, color = AdminTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("slider_add_title")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        placeholder = { Text("Image URL", fontSize = 13.5.sp, color = AdminTextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = adminDarkFieldColors(),
                        modifier = Modifier.weight(1f).testTag("slider_add_image_url")
                    )
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        modifier = Modifier.height(52.dp).testTag("slider_add_upload_btn")
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = "Upload banner", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Upload", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                if (imageUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Banner preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    placeholder = { Text("Link URL (optional)", fontSize = 13.5.sp, color = AdminTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("slider_add_link_url")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = orderText,
                    onValueChange = { orderText = it.filter(Char::isDigit) },
                    placeholder = { Text("0", fontSize = 13.5.sp, color = AdminTextMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = adminDarkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("slider_add_order")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        vm.addSliderBanner(
                            title = title,
                            imageUrl = imageUrl,
                            linkUrl = linkUrl,
                            order = orderText.toIntOrNull() ?: 0
                        )
                        title = ""
                        imageUrl = ""
                        linkUrl = ""
                        orderText = "0"
                    },
                    enabled = title.isNotBlank() || imageUrl.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KgRedPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = AdminCardBorderStrong,
                        disabledContentColor = AdminTextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("slider_add_submit_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Banner",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Banner Preview Cards matching Screenshot 2
        items(sortedBanners, key = { it.id }) { banner ->
            AdminWhiteCard(contentPadding = PaddingValues(0.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .background(Color(0xFF1F0305))
                ) {
                    if (banner.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = banner.imageUrl,
                            contentDescription = banner.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val fallbackRes = if (banner.order % 2 == 0) {
                            R.drawable.img_mode_lw_1797776553213
                        } else {
                            R.drawable.img_hero_banner_1797776551117
                        }
                        Image(
                            painter = painterResource(fallbackRes),
                            contentDescription = banner.highlight,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            KgRedPrimary.copy(alpha = 0.45f),
                                            Color(0xFF140102).copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = banner.title,
                                color = Color.White,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp
                            )
                            Text(
                                text = banner.highlight,
                                color = KgRedBright,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 20.sp
                            )
                        }
                    }

                    if (!banner.isActive) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "HIDDEN",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = banner.title.ifBlank { banner.highlight },
                            fontFamily = OutfitFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Order ${banner.order} • ${if (banner.isActive) "Active" else "Hidden"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (banner.isActive) Color(0xFF16A34A) else AdminTextMuted
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (banner.isActive) Color(0xFFF1F5F9) else Color(0xFFDCFCE7))
                                .border(
                                    1.dp,
                                    if (banner.isActive) AdminCardBorderStrong else Color(0xFF86EFAC),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { vm.toggleHomeBanner(banner.id) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("slider_toggle_${banner.id}")
                        ) {
                            Text(
                                text = if (banner.isActive) "Hide" else "Show",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (banner.isActive) AdminTextPrimary else Color(0xFF15803D)
                            )
                        }

                        IconButton(
                            onClick = { deletingBanner = banner },
                            modifier = Modifier.size(38.dp).testTag("slider_delete_${banner.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete banner",
                                tint = KgRedPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    deletingBanner?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingBanner = null },
            containerColor = Color.White,
            title = { Text("Delete Banner?", fontWeight = FontWeight.ExtraBold, color = AdminTextPrimary) },
            text = { Text("Remove \"${target.title.ifBlank { target.highlight }}\" from Home sliders?", color = AdminTextMuted, fontSize = 13.5.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteHomeBanner(target.id)
                        deletingBanner = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) { Text("Delete", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deletingBanner = null }) { Text("Cancel", color = AdminTextMuted) }
            }
        )
    }
}
