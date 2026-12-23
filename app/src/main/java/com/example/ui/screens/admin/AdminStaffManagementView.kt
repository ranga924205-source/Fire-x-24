package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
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
import com.example.model.ADMIN_SECTION_PERMISSIONS
import com.example.model.StaffMember
import com.example.ui.KhelGalliViewModel
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminStaffManagementView(state: KhelGalliDataState, vm: KhelGalliViewModel) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var staffName by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var selectedPermissions by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedCategories by remember { mutableStateOf<Set<String>>(emptySet()) }
    var activityTarget by remember { mutableStateOf<StaffMember?>(null) }

    val availableCategories = remember(state.gameModes, state.tournaments) {
        val fromModes = state.gameModes.map { it.title.trim().uppercase() }
        val fromMatches = state.tournaments.map { it.section.trim().uppercase() }
        (fromModes + fromMatches).filter { it.isNotBlank() }.distinct().sorted()
    }

    fun clearForm() {
        editingId = null
        staffName = ""
        staffEmail = ""
        selectedPermissions = emptySet()
        selectedCategories = emptySet()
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
                title = "Manage Staff",
                subtitle = "Assign any user by Gmail, choose exact panel powers & allowed match categories"
            )
        }

        // Add / Edit Staff Card matching the user's screenshots
        item {
            AdminWhiteCard(topAccentColor = KgRedPrimary) {
                Text(
                    text = if (editingId != null) "Edit Staff Access" else "Add New Staff",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = staffName,
                    onValueChange = { staffName = it },
                    label = { Text("Staff Name (optional)") },
                    placeholder = { Text("Auto-fills from Gmail/user if blank") },
                    singleLine = true,
                    colors = adminDarkFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = staffEmail,
                    onValueChange = { staffEmail = it },
                    label = { Text("Gmail") },
                    placeholder = { Text("staff@gmail.com") },
                    singleLine = true,
                    colors = adminDarkFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("staff_email_input")
                )

                // Quick-pick registered users
                val candidateUsers = state.allUsers.filter { !com.example.data.AuthAccountStore.isAdminEmail(it.email) }.take(8)
                if (candidateUsers.isNotEmpty() && editingId == null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Quick Pick Registered Player",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextMuted
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        candidateUsers.forEach { u ->
                            val picked = staffEmail.equals(u.email, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (picked) AdminCoralSoft else AdminFieldBg)
                                    .border(1.dp, if (picked) KgRedPrimary else AdminCardBorder, RoundedCornerShape(50))
                                    .clickable {
                                        staffName = u.username
                                        staffEmail = u.email
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = u.username,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (picked) KgRedPrimary else AdminTextPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section Permissions Checkboxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Section Permissions (tick only what they can access)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "All",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminGreenAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    selectedPermissions = ADMIN_SECTION_PERMISSIONS.map { it.label }.toSet()
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                        Text(
                            text = "Clear",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminRedAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { selectedPermissions = emptySet() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, AdminCardBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ADMIN_SECTION_PERMISSIONS.forEach { perm ->
                        val checked = perm.label in selectedPermissions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedPermissions = if (checked) {
                                        selectedPermissions - perm.label
                                    } else {
                                        selectedPermissions + perm.label
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(21.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (checked) AdminGreenAccent else Color.White)
                                    .border(
                                        1.5.dp,
                                        if (checked) AdminGreenAccent else Color(0xFF64748B),
                                        RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (checked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = perm.label,
                                fontSize = 13.5.sp,
                                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                                color = AdminTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Allowed Match Categories Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Allowed Match Categories (staff sees only these)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AdminTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (selectedCategories.size == availableCategories.size && availableCategories.isNotEmpty()) "Clear" else "All",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgRedPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                selectedCategories = if (selectedCategories.size == availableCategories.size) {
                                    emptySet()
                                } else {
                                    availableCategories.toSet()
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, AdminCardBorder, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableCategories.forEach { cat ->
                        val active = cat in selectedCategories
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) KgRedPrimary else Color.White)
                                .border(
                                    1.2.dp,
                                    if (active) KgRedPrimary else AdminCardBorderStrong,
                                    RoundedCornerShape(50)
                                )
                                .clickable {
                                    selectedCategories = if (active) {
                                        selectedCategories - cat
                                    } else {
                                        selectedCategories + cat
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) Color.White else AdminTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val ok = vm.addOrUpdateStaffMember(
                                id = editingId,
                                name = staffName,
                                email = staffEmail,
                                permissions = selectedPermissions,
                                allowedCategories = selectedCategories
                            )
                            if (ok) clearForm()
                        },
                        enabled = staffEmail.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("add_staff_button")
                    ) {
                        Text(
                            text = if (editingId != null) "Save Staff" else "Add Staff",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    if (editingId != null) {
                        OutlinedButton(
                            onClick = { clearForm() },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AdminCardBorderStrong),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Cancel", color = AdminTextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Existing Staff List matching screenshot
        item {
            AdminSectionDividerTitle("Existing Staff (${state.staffMembers.size})")
        }

        items(state.staffMembers, key = { it.id }) { st ->
            AdminWhiteCard(topAccentColor = if (st.isActive) AdminGreenAccent else AdminCardBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = st.name,
                            fontFamily = OutfitFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = st.email,
                            fontSize = 12.5.sp,
                            color = AdminTextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AdminPillBadge(
                                text = st.role.ifBlank { "staff" },
                                bgColor = AdminBlue.copy(alpha = 0.14f),
                                textColor = AdminBlue
                            )
                            if (!st.isActive) {
                                AdminPillBadge(
                                    text = "INACTIVE",
                                    bgColor = AdminRedAccent.copy(alpha = 0.14f),
                                    textColor = AdminRedAccent
                                )
                            }
                        }
                    }

                    // Activity / Edit / Remove buttons matching screenshot
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        OutlinedButton(
                            onClick = { activityTarget = st },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AdminCardBorderStrong),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 32.dp)
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = AdminTextPrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Activity", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                        }
                        Button(
                            onClick = {
                                editingId = st.id
                                staffName = st.name
                                staffEmail = st.email
                                selectedPermissions = st.permissions
                                selectedCategories = st.allowedCategories
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AdminCoralSoft),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 32.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = KgRedPrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = KgRedPrimary)
                        }
                        Button(
                            onClick = { vm.removeStaffMember(st.id) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AdminRedAccent),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 32.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    }
                }

                if (st.allowedCategories.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        st.allowedCategories.sorted().forEach { cat ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFFF1F2))
                                    .border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KgRedPrimary
                                )
                            }
                        }
                    }
                }

                if (st.permissions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        st.permissions.sorted().forEach { perm ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFECFDF5))
                                    .border(1.dp, Color(0xFF6EE7B7), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = perm,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AdminGreenAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activityTarget?.let { target ->
        val logs = state.staffActivities.filter { it.staffName.equals(target.name, ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { activityTarget = null },
            containerColor = AdminCardBg,
            title = {
                Text(
                    text = "Activity • ${target.name}",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminTextPrimary
                )
            },
            text = {
                if (logs.isEmpty()) {
                    Text("No recorded activity for ${target.name} yet.", color = AdminTextMuted, fontSize = 13.sp)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        logs.take(12).forEach { log ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, AdminCardBorder, RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Text(log.action, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = AdminTextPrimary)
                                Text(log.timestamp, fontSize = 11.sp, color = AdminTextMuted)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { activityTarget = null },
                    colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary)
                ) {
                    Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
