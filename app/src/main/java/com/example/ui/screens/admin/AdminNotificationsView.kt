package com.example.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KhelGalliDataState
import com.example.model.AppNotification
import com.example.model.NotificationType
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedDeep
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.KgRedTintBorder
import com.example.ui.theme.OutfitFontFamily

private data class NotifCategoryOption(val type: NotificationType, val label: String)

private val notifCategories = listOf(
    NotifCategoryOption(NotificationType.GENERAL, "General"),
    NotifCategoryOption(NotificationType.TOURNAMENT, "Tournament"),
    NotifCategoryOption(NotificationType.ROOM_CREDS, "Room ID"),
    NotifCategoryOption(NotificationType.OFFER, "Offer"),
    NotifCategoryOption(NotificationType.WALLET, "Wallet"),
    NotifCategoryOption(NotificationType.ALERT, "Alert")
)

private val notifSeverities = listOf("info", "success", "warning", "error")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminNotificationsView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var selectedCategory by remember { mutableStateOf(notifCategories.first()) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var selectedSeverity by remember { mutableStateOf("info") }
    var severityMenuExpanded by remember { mutableStateOf(false) }

    var linkText by remember { mutableStateOf("") }

    var sendToAllUsers by remember { mutableStateOf(true) }
    var userSearch by remember { mutableStateOf("") }
    var selectedUserIds by remember { mutableStateOf(setOf<String>()) }

    val filteredUsers = remember(state.allUsers, userSearch) {
        val q = userSearch.trim()
        if (q.isEmpty()) state.allUsers
        else state.allUsers.filter {
            it.username.contains(q, ignoreCase = true) ||
                it.email.contains(q, ignoreCase = true) ||
                it.ign.contains(q, ignoreCase = true)
        }
    }

    val canSend = title.isNotBlank() &&
        message.isNotBlank() &&
        (sendToAllUsers || selectedUserIds.isNotEmpty())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBackgroundBrush),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Main Composer Card matching screenshot layout in FireX24 Admin palette
        item {
            AdminWhiteCard(contentPadding = PaddingValues(16.dp)) {
                // Header: Bell icon + "Send Notification + Push"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = AdminCoral,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Send Notification + Push",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = AdminTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Category dropdown ("General")
                Box(modifier = Modifier.fillMaxWidth()) {
                    DropdownFieldBox(
                        value = selectedCategory.label,
                        onClick = { categoryMenuExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_category_dropdown")
                    )
                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false },
                        containerColor = AdminCardBg
                    ) {
                        notifCategories.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        option.label,
                                        fontWeight = if (option == selectedCategory) FontWeight.Bold else FontWeight.Medium,
                                        color = if (option == selectedCategory) AdminCoral else AdminTextPrimary
                                    )
                                },
                                onClick = {
                                    selectedCategory = option
                                    categoryMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Title input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Title", color = AdminTextMuted) },
                    colors = adminDarkFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notif_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Message input
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    placeholder = { Text("Message", color = AdminTextMuted) },
                    colors = adminDarkFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notif_message_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Two-column row: Severity dropdown + optional Link field
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        DropdownFieldBox(
                            value = selectedSeverity,
                            onClick = { severityMenuExpanded = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_notif_severity_dropdown")
                        )
                        DropdownMenu(
                            expanded = severityMenuExpanded,
                            onDismissRequest = { severityMenuExpanded = false },
                            containerColor = AdminCardBg
                        ) {
                            notifSeverities.forEach { sev ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            sev,
                                            fontWeight = if (sev == selectedSeverity) FontWeight.Bold else FontWeight.Medium,
                                            color = if (sev == selectedSeverity) AdminCoral else AdminTextPrimary
                                        )
                                    },
                                    onClick = {
                                        selectedSeverity = sev
                                        severityMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = linkText,
                        onValueChange = { linkText = it },
                        placeholder = {
                            Text(
                                "Link (optional, e.g. /wallet)",
                                color = AdminTextMuted,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = adminDarkFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_notif_link_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Audience pills: All users | Selected users
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AudiencePill(
                        label = "All users",
                        selected = sendToAllUsers,
                        tag = "admin_notif_all_users_pill",
                        onClick = { sendToAllUsers = true }
                    )
                    AudiencePill(
                        label = if (!sendToAllUsers && selectedUserIds.isNotEmpty()) {
                            "Selected users (${selectedUserIds.size})"
                        } else {
                            "Selected users"
                        },
                        selected = !sendToAllUsers,
                        tag = "admin_notif_selected_users_pill",
                        onClick = { sendToAllUsers = false }
                    )
                }

                // Expandable user picker when "Selected users" is chosen
                AnimatedVisibility(visible = !sendToAllUsers) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AdminFieldBg)
                            .border(1.dp, AdminCardBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = userSearch,
                            onValueChange = { userSearch = it },
                            placeholder = { Text("Search username or email", fontSize = 12.sp, color = AdminTextMuted) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = AdminCoral,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = adminDarkFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${selectedUserIds.size} selected",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AdminTextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = {
                                        selectedUserIds = filteredUsers.map { it.id }.toSet()
                                    }
                                ) {
                                    Text("Select all", fontSize = 11.5.sp, color = AdminCoral, fontWeight = FontWeight.Bold)
                                }
                                TextButton(onClick = { selectedUserIds = emptySet() }) {
                                    Text("Clear", fontSize = 11.5.sp, color = AdminTextMuted, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        val shownUsers = filteredUsers.take(15)
                        if (shownUsers.isEmpty()) {
                            Text(
                                "No matching users found.",
                                fontSize = 11.5.sp,
                                color = AdminTextMuted,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            shownUsers.forEach { u ->
                                val isChecked = u.id in selectedUserIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isChecked) AdminCoralSoft else AdminCardBg)
                                        .clickable {
                                            selectedUserIds = if (isChecked) {
                                                selectedUserIds - u.id
                                            } else {
                                                selectedUserIds + u.id
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            selectedUserIds = if (checked) {
                                                selectedUserIds + u.id
                                            } else {
                                                selectedUserIds - u.id
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = AdminCoral)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            u.username,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AdminTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            u.email.ifBlank { u.ign },
                                            fontSize = 11.sp,
                                            color = AdminTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Full-width "Send Notification + Push" button
                Button(
                    onClick = {
                        val targetIds = if (sendToAllUsers) {
                            emptyList()
                        } else {
                            selectedUserIds.toList()
                        }
                        val targetEmails = if (sendToAllUsers) {
                            emptyList()
                        } else {
                            state.allUsers
                                .filter { it.id in selectedUserIds }
                                .mapNotNull { it.email.trim().lowercase().takeIf(String::isNotBlank) }
                                .distinct()
                        }
                        vm.sendNotification(
                            title = title,
                            message = message,
                            type = selectedCategory.type,
                            severity = selectedSeverity,
                            link = linkText,
                            selectedUserIds = targetIds,
                            selectedUserEmails = targetEmails
                        )
                        title = ""
                        message = ""
                        linkText = ""
                        selectedUserIds = emptySet()
                    },
                    enabled = canSend,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminCoral,
                        contentColor = Color.White,
                        disabledContainerColor = AdminCoral.copy(alpha = 0.4f),
                        disabledContentColor = Color.White.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("admin_send_broadcast_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Send Notification + Push",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                }
            }
        }

        // "Recent" Section Title
        item {
            Text(
                text = "Recent",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = AdminTextMuted,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        // Recent Notification History Cards
        items(state.notifications, key = { it.id }) { n ->
            RecentNotificationCard(n)
        }
    }
}

@Composable
private fun DropdownFieldBox(
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = AdminFieldBg,
        border = BorderStroke(1.dp, AdminCardBorder),
        modifier = modifier.heightIn(min = 52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = AdminTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Select option",
                tint = AdminTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AudiencePill(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) AdminCoral else AdminCardBg,
        border = BorderStroke(1.dp, if (selected) AdminCoral else AdminCardBorder),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else AdminTextMuted
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecentNotificationCard(n: AppNotification) {
    val categoryText = n.resolvedCategory
    val severityText = n.resolvedSeverity
    val severityColor = when (severityText) {
        "success" -> AdminGreenAccent
        "warning" -> AdminAmber
        "error" -> AdminRedAccent
        else -> AdminTextMuted
    }
    val audienceText = when {
        n.isBroadcast -> "(broadcast)"
        n.targetMatchId == "selected_users" -> {
            val count = maxOf(n.targetUserIds.size, n.targetUserEmails.size)
            if (count > 0) "(selected • $count)" else "(selected)"
        }
        else -> {
            val count = maxOf(n.targetUserIds.size, n.targetUserEmails.size)
            if (count > 0) "(match • $count)" else "(match players)"
        }
    }
    val audienceColor = if (n.isBroadcast) AdminCoral else AdminGreenAccent

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AdminCardBg,
        border = BorderStroke(1.dp, if (n.isBroadcast) KgRedTintBorder else AdminCardBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(AdminCardBg, AdminCardBg)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = n.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = AdminTextPrimary
                )
                Text(
                    text = "• $severityText",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = severityColor
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AdminCardBgDeep)
                        .border(0.5.dp, AdminCardBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = categoryText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AdminTextMuted
                    )
                }
                Text(
                    text = audienceText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = audienceColor
                )
            }

            Text(
                text = n.message,
                fontSize = 12.sp,
                color = AdminTextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (n.link.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = AdminCoral,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = n.link,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AdminCoral,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Text(
                    text = n.timestampLabel,
                    fontSize = 10.5.sp,
                    color = AdminTextMuted.copy(alpha = 0.8f)
                )
            }
        }
    }
}
