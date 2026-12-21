package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KgRedDeep
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.KgRedTintBg
import com.example.ui.theme.KgRedTintBorder
import com.example.ui.theme.OutfitFontFamily

// Premium Khel Galli App-Matched Palette (Crisp White Cards on Distinct Soft-Slate Canvas + Deep Readable Text)
val AdminTopBarBg = KgRedPrimary
val AdminCanvasBg = Color(0xFFE7ECF3)
val AdminCanvasBgBottom = Color(0xFFE2E8F0)
val AdminCardBg = Color(0xFFFFFFFF)
val AdminCardBgDeep = Color(0xFFEEF2F7)
val AdminFieldBg = Color(0xFFF1F5F9)
val AdminSidebarBg = Color(0xFFFFFFFF)
val AdminCardBorder = Color(0xFFCBD5E1)
val AdminCardBorderStrong = Color(0xFFB8C4D4)
val AdminTextPrimary = Color(0xFF0A0F1A)
val AdminTextMuted = Color(0xFF334155)
val AdminCoral = KgRedPrimary // Signature Khel Galli Red #D61F26
val AdminCoralSoft = KgRedTintBg // Soft Blush #FFF3F3
val AdminLogoutRed = Color(0xFFE51A2E)
val AdminMint = Color(0xFF15803D)
val AdminBlue = Color(0xFF1D4ED8)
val AdminAmber = Color(0xFFB45309)
val AdminCoinGold = Color(0xFFFACC15)
val AdminRedAccent = Color(0xFFDC2626)
val AdminGreenAccent = Color(0xFF059669)
val AdminSkyStrip = Color(0xFF0369A1)
val AdminPurple = Color(0xFF7E22CE)
val AdminTeal = Color(0xFF0F766E)
val AdminPink = Color(0xFFBE185D)

val AdminHeaderBrush: Brush
    get() = Brush.horizontalGradient(listOf(Color(0xFFB31217), KgRedPrimary, KgRedDeep))

val AdminBackgroundBrush: Brush
    get() = Brush.verticalGradient(listOf(Color(0xFFECEFF4), Color(0xFFE5EAF2), Color(0xFFDFE6F0)))

@Composable
fun AdminCoinDot(size: Dp = 16.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(AdminCoinGold)
            .border(1.dp, Color(0xFFD97706).copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "₹",
            color = Color(0xFF78350F),
            fontSize = (size.value * 0.58f).sp,
            fontWeight = FontWeight.Black,
            lineHeight = (size.value * 0.6f).sp
        )
    }
}

@Composable
fun AdminSectionDividerTitle(title: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(50))
                .background(AdminCoral)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            fontFamily = OutfitFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AdminTextPrimary
        )
    }
}

@Composable
fun AdminKpiAccentCard(
    value: String,
    label: String,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(94.dp)
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0xFF0F172A).copy(alpha = 0.14f),
                spotColor = Color(0xFF0F172A).copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCardBg)
            .border(1.5.dp, AdminCardBorderStrong, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        // Crisp colored left accent bar
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(5.dp)
                .background(accentColor)
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    fontFamily = OutfitFontFamily,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black,
                    color = AdminTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                    color = Color(0xFF1E293B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun AdminGridTile(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0
) {
    Box(
        modifier = modifier
            .height(108.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0xFF0F172A).copy(alpha = 0.12f),
                spotColor = Color(0xFF0F172A).copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(AdminCardBg)
            .border(1.5.dp, AdminCardBorderStrong, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("admin_tile_${label.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(50))
                    .background(KgRedPrimary)
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(iconTint.copy(alpha = 0.15f))
                    .border(1.dp, iconTint.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                color = Color(0xFF0A0F1A),
                fontSize = 11.8.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AdminSubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    actionLabel: String = "Dashboard"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AdminHeaderBrush)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("admin_sub_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.2f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                .clickable(onClick = onBack)
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("admin_back_dashboard_pill"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = actionLabel,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AdminSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AdminTextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = AdminTextMuted
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdminCoral,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.heightIn(min = 40.dp)
            ) {
                Text(actionLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminWhiteCard(
    modifier: Modifier = Modifier,
    topAccentColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color(0xFF0F172A).copy(alpha = 0.1f),
                spotColor = Color(0xFF0F172A).copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(AdminCardBg)
            .border(1.5.dp, AdminCardBorderStrong, RoundedCornerShape(14.dp))
    ) {
        if (topAccentColor != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(topAccentColor)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun AdminColorStatTile(
    title: String,
    value: String,
    subtitle: String? = null,
    showCoin: Boolean = false,
    icon: ImageVector,
    backgroundColor: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = Color(0xFF0F172A).copy(alpha = 0.1f),
                spotColor = Color(0xFF0F172A).copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(14.dp))
            .background(AdminCardBg)
            .border(1.5.dp, AdminCardBorderStrong, RoundedCornerShape(14.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(4.dp)
                .height(64.dp)
                .background(backgroundColor)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.uppercase(),
                    color = AdminTextMuted,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showCoin) {
                        AdminCoinDot(size = 13.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = value,
                        color = AdminTextPrimary,
                        fontFamily = OutfitFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = AdminTextMuted,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(backgroundColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = backgroundColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun AdminPillBadge(
    text: String,
    bgColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun adminDarkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = AdminFieldBg,
    focusedBorderColor = AdminCoral,
    unfocusedBorderColor = Color(0xFF94A3B8),
    focusedTextColor = AdminTextPrimary,
    unfocusedTextColor = AdminTextPrimary,
    focusedLabelColor = AdminCoral,
    unfocusedLabelColor = Color(0xFF334155),
    focusedPlaceholderColor = Color(0xFF475569),
    unfocusedPlaceholderColor = Color(0xFF475569),
    cursorColor = AdminCoral
)

@Composable
fun AdminSearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = 12.5.sp, color = AdminTextMuted) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdminCoral, modifier = Modifier.size(18.dp)) },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = AdminTextMuted, modifier = Modifier.size(16.dp))
                }
            }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = adminDarkFieldColors(),
        modifier = modifier.fillMaxWidth()
    )
}
