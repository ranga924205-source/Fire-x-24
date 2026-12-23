package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdminNoticeBoardView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    val activeNotice = state.announcements.firstOrNull { it.isActive }
    var editingId by remember { mutableStateOf<String?>(activeNotice?.id) }
    var smallNoticeText by remember(activeNotice?.id) { mutableStateOf(activeNotice?.text ?: "") }
    var bigNoticeTitle by remember(activeNotice?.id) {
        mutableStateOf(activeNotice?.detailTitle?.ifBlank { activeNotice.text } ?: "")
    }
    var bigNoticeBody by remember(activeNotice?.id) {
        mutableStateOf(activeNotice?.detailBody ?: "")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Notice Board",
                subtitle = "Edit the small Home notice bar and the big Announcements page separately"
            )
        }

        // Separate Small Notice + Big Notice editor card
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = KgRedPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (editingId != null) "Edit Notice" else "New Notice",
                        fontFamily = OutfitFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AdminTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 1. Small Notice (Top Bar on Home)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, AdminCardBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "SMALL NOTICE (TOP BAR ON HOME)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgRedPrimary,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = smallNoticeText,
                        onValueChange = { smallNoticeText = it },
                        label = { Text("Short Scrolling Message") },
                        placeholder = { Text("e.g. Withdrawal Complete ✅ In Just 24 Hours") },
                        singleLine = false,
                        minLines = 2,
                        maxLines = 3,
                        colors = adminDarkFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notice_short_input")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Big Notice (Opened when tapping the Home announcement bar)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFF5F5))
                        .border(1.dp, KgRedPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "BIG NOTICE (ANNOUNCEMENTS PAGE ON CLICK)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgRedPrimary,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = bigNoticeTitle,
                        onValueChange = { bigNoticeTitle = it },
                        label = { Text("Big Notice Headline / Title") },
                        placeholder = { Text("e.g. Withdrawal Complete ✅ In 24 Hours 📌") },
                        singleLine = true,
                        colors = adminDarkFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notice_detail_title_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bigNoticeBody,
                        onValueChange = { bigNoticeBody = it },
                        label = { Text("Detailed Notice Message") },
                        placeholder = { Text("Write the full announcement shown after tapping the Home notice bar...") },
                        minLines = 3,
                        maxLines = 6,
                        colors = adminDarkFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notice_detail_body_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val targetId = editingId
                            if (targetId != null) {
                                vm.updateAnnouncement(
                                    id = targetId,
                                    text = smallNoticeText,
                                    detailTitle = bigNoticeTitle,
                                    detailBody = bigNoticeBody,
                                    setActive = true
                                )
                            } else {
                                vm.saveAnnouncement(
                                    text = smallNoticeText,
                                    detailTitle = bigNoticeTitle,
                                    detailBody = bigNoticeBody
                                )
                            }
                        },
                        enabled = smallNoticeText.isNotBlank() || bigNoticeTitle.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp)
                            .testTag("admin_save_notice_button")
                    ) {
                        Text(
                            text = if (editingId != null) "Save & Show on Home" else "Post to Home",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                    if (editingId != null) {
                        OutlinedButton(
                            onClick = {
                                editingId = null
                                smallNoticeText = ""
                                bigNoticeTitle = ""
                                bigNoticeBody = ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AdminCardBorderStrong),
                            modifier = Modifier.heightIn(min = 46.dp)
                        ) {
                            Text("New", color = AdminTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item {
            AdminSectionDividerTitle("Saved Notices (${state.announcements.size})")
        }

        if (state.announcements.isEmpty()) {
            item {
                AdminWhiteCard {
                    Text(
                        text = "No notices saved yet. Add one above to display on the Home page.",
                        fontSize = 12.5.sp,
                        color = AdminTextMuted
                    )
                }
            }
        } else {
            items(state.announcements, key = { it.id }) { ann ->
                AdminWhiteCard(topAccentColor = if (ann.isActive) AdminGreenAccent else AdminCardBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdminPillBadge(
                            text = if (ann.isActive) "LIVE ON HOME" else "IN LIST",
                            bgColor = if (ann.isActive) AdminGreenAccent.copy(alpha = 0.16f) else AdminFieldBg,
                            textColor = if (ann.isActive) AdminGreenAccent else AdminTextMuted
                        )
                        Switch(
                            checked = ann.isActive,
                            onCheckedChange = { vm.toggleAnnouncementActive(ann.id) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AdminGreenAccent
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Small: ${ann.text}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextPrimary
                    )
                    if (ann.detailTitle.isNotBlank() || ann.detailBody.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Big: ${ann.detailTitle.ifBlank { ann.text }}" +
                                if (ann.detailBody.isNotBlank()) " — ${ann.detailBody}" else "",
                            fontSize = 11.5.sp,
                            color = AdminTextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Updated: ${ann.updatedLabel}",
                        fontSize = 10.5.sp,
                        color = AdminTextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                editingId = ann.id
                                smallNoticeText = ann.text
                                bigNoticeTitle = ann.detailTitle.ifBlank { ann.text }
                                bigNoticeBody = ann.detailBody
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AdminBlue.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 38.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = AdminBlue, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Edit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = AdminBlue)
                        }
                        if (!ann.isActive) {
                            Button(
                                onClick = { vm.setActiveAnnouncement(ann.id) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AdminGreenAccent),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 38.dp)
                            ) {
                                Text("Show on Home", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            if (editingId == ann.id) {
                                editingId = null
                                smallNoticeText = ""
                                bigNoticeTitle = ""
                                bigNoticeBody = ""
                            }
                            vm.deleteAnnouncement(ann.id)
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete notice", tint = AdminRedAccent)
                        }
                    }
                }
            }
        }
    }
}
