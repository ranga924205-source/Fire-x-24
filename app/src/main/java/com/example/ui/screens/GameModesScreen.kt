package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.KhelGalliDataState
import com.example.model.MatchStatus
import com.example.ui.components.artworkResFor
import com.example.ui.theme.*

private data class EsportsModeCardItem(
    val id: String,
    val filterKey: String,
    val barTitle: String,
    val artOverlayText: String,
    val artworkRes: Int,
    val customImageUrl: String,
    val matchCount: Int
)

@Composable
fun GameModesScreen(
    state: KhelGalliDataState,
    initialCategory: String? = null,
    onBack: () -> Unit,
    onSelectMode: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val matchedHomeMode = remember(state.homeFeaturedModes, initialCategory) {
        state.homeFeaturedModes.find { it.id == initialCategory }
            ?: state.homeFeaturedModes.find { it.category.equals(initialCategory, ignoreCase = true) }
    }
    val screenTitle = matchedHomeMode?.let { "${it.titleTop} ${it.titleBottom}".trim() }
        ?: if (initialCategory.equals("Clash Squad", ignoreCase = true)) "CLASH SQUAD" else "FREE FIRE"

    val cards = remember(state.tournaments, state.gameModes, matchedHomeMode, initialCategory) {
        val activeTournaments = state.tournaments.filter { it.status == MatchStatus.UPCOMING || it.status == MatchStatus.ONGOING }
        state.gameModes
            .filter { gm ->
                gm.isEnabled && when {
                    matchedHomeMode != null -> gm.homeModeId == matchedHomeMode.id
                    initialCategory.equals("Clash Squad", ignoreCase = true) -> gm.category.equals("Clash Squad", ignoreCase = true)
                    else -> true
                }
            }
            .sortedBy { it.order }
            .map { gm ->
                val count = activeTournaments.count { it.modeId == gm.id || it.mode.equals(gm.title, ignoreCase = true) }
                EsportsModeCardItem(
                    id = gm.id,
                    filterKey = gm.id,
                    barTitle = gm.title,
                    artOverlayText = gm.title,
                    artworkRes = artworkResFor(gm.artworkKey),
                    customImageUrl = gm.customImageUrl,
                    matchCount = count
                )
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KgWhite)
    ) {
        // Minimal Clean Header matching screenshot: "← FREE FIRE"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("modes_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = KgTextDark,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = screenTitle,
                fontFamily = OutfitFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgTextDark,
                letterSpacing = 0.4.sp
            )
        }

        // Clean 3-Column Mode Grid matching screenshot
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(cards, key = { it.id }) { item ->
                ScreenshotStyleModeCard(
                    item = item,
                    onClick = { onSelectMode(item.filterKey) }
                )
            }
        }
    }
}

@Composable
private fun ScreenshotStyleModeCard(
    item: EsportsModeCardItem,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = KgWhite,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color.Black.copy(alpha = 0.14f),
                spotColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("esports_mode_card_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Artwork Container
            val hasCustomImage = item.customImageUrl.isNotBlank()
            val context = LocalContext.current
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.96f)
                    .background(if (hasCustomImage) Color(0xFFF1F5F9) else KgRedDarkGlow)
            ) {
                if (hasCustomImage) {
                    // Render user-uploaded photo cleanly at full original quality & brightness
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(item.customImageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = item.barTitle,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(item.artworkRes),
                        contentDescription = item.barTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Dramatic crimson/black tint only for default bundled artwork
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF1F0305).copy(alpha = 0.42f),
                                        KgRedPrimary.copy(alpha = 0.28f),
                                        Color(0xFF140102).copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    // Top-left subtle KG mark
                    Text(
                        text = "KG",
                        color = KgWhite.copy(alpha = 0.92f),
                        fontFamily = OutfitFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        style = TextStyle(
                            shadow = Shadow(color = KgRedPrimary, offset = Offset(0f, 1f), blurRadius = 4f)
                        ),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    )
                    // Bottom bold italic overlay title on default artwork
                    Text(
                        text = item.artOverlayText,
                        color = KgWhite,
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            shadow = Shadow(color = KgRedPrimary, offset = Offset(0f, 2f), blurRadius = 6f)
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp, start = 4.dp, end = 4.dp)
                    )
                }

                // Top-right green-dot live match counter badge
                if (item.matchCount > 0) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(KgLiveGreen)
                        )
                        Text(
                            text = item.matchCount.toString(),
                            color = KgWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Bottom Solid Red Label Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(KgRedPrimary)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.barTitle,
                    color = KgWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
