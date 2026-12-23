package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuthResult
import com.example.data.KhelGalliDataState
import com.example.ui.theme.*

@Composable
fun ProfileDetailsScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit,
    onChangePassword: (currentPassword: String, newPassword: String, confirmPassword: String) -> AuthResult
) {
    BackHandler(onBack = onBack)

    val user = state.currentUser
    val nameParts = remember(user.firstName, user.lastName, user.username) {
        if (user.firstName.isNotBlank() || user.lastName.isNotBlank()) {
            user.firstName to user.lastName
        } else {
            val split = user.username.trim().split(Regex("\\s+"), limit = 2)
            (split.getOrNull(0) ?: user.username) to (split.getOrNull(1) ?: "")
        }
    }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrent by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5FA))
    ) {
        // Crisp white header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KgWhite)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = KgTextDark,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Edit Profile",
                fontFamily = OutfitFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KgTextDark
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Card 1: Profile Information (Read-only name, email & mobile number)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color.Black.copy(alpha = 0.07f),
                        spotColor = Color.Black.copy(alpha = 0.07f)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(KgWhite)
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(KgRedTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            tint = KgRedPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Profile Information",
                        fontFamily = OutfitFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgRedPrimary
                    )
                }

                // First Name & Last Name side-by-side (locked)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReadOnlyInfoField(
                        label = "First Name",
                        value = nameParts.first.ifBlank { "-" },
                        icon = null,
                        modifier = Modifier.weight(1f)
                    )
                    ReadOnlyInfoField(
                        label = "Last Name",
                        value = nameParts.second.ifBlank { "-" },
                        icon = null,
                        modifier = Modifier.weight(1f)
                    )
                }

                ReadOnlyInfoField(
                    label = "Email Address",
                    value = user.email.ifBlank { "-" },
                    icon = Icons.Rounded.MailOutline
                )

                ReadOnlyInfoField(
                    label = "Mobile Number",
                    value = user.phone.ifBlank { "-" },
                    icon = Icons.Rounded.Phone
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Name, email & mobile number cannot be changed.",
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // Card 2: Security — Change Password (styled in app's crimson-red & white theme)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color.Black.copy(alpha = 0.07f),
                        spotColor = Color.Black.copy(alpha = 0.07f)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(KgWhite)
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(KgRedTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = KgRedPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Security",
                            fontFamily = OutfitFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KgRedPrimary
                        )
                        Text(
                            text = "Change Password",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                PasswordFieldBlock(
                    label = "Current Password",
                    placeholder = "Enter current password",
                    value = currentPassword,
                    onValueChange = {
                        currentPassword = it
                        errorMessage = null
                        successMessage = null
                    },
                    visible = showCurrent,
                    onToggleVisible = { showCurrent = !showCurrent },
                    testTag = "current_password_input"
                )

                PasswordFieldBlock(
                    label = "New Password",
                    placeholder = "Enter new password",
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMessage = null
                        successMessage = null
                    },
                    visible = showNew,
                    onToggleVisible = { showNew = !showNew },
                    testTag = "new_password_input"
                )

                PasswordFieldBlock(
                    label = "Confirm New Password",
                    placeholder = "Confirm new password",
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                        successMessage = null
                    },
                    visible = showConfirm,
                    onToggleVisible = { showConfirm = !showConfirm },
                    testTag = "confirm_password_input"
                )

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage.orEmpty(),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = KgRedPrimary
                    )
                }

                if (!successMessage.isNullOrBlank()) {
                    Text(
                        text = successMessage.orEmpty(),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF15803D)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(KgRedPrimary)
                        .clickable {
                            when (val res = onChangePassword(currentPassword, newPassword, confirmPassword)) {
                                is AuthResult.Success -> {
                                    currentPassword = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                    errorMessage = null
                                    successMessage = "Password updated successfully!"
                                }
                                is AuthResult.Error -> {
                                    successMessage = null
                                    errorMessage = res.message
                                }
                            }
                        }
                        .testTag("update_password_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = KgWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Update Password",
                        fontFamily = OutfitFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KgWhite
                    )
                }
            }

            Spacer(modifier = Modifier.navigationBarsPadding().height(8.dp))
        }
    }
}

@Composable
private fun ReadOnlyInfoField(
    label: String,
    value: String,
    icon: ImageVector?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF8FAFC))
                .border(1.2.dp, Color(0xFFD5DCE4), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = value,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PasswordFieldBlock(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 14.sp,
                    color = Color(0xFF64748B)
                )
            },
            singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onToggleVisible) {
                    Icon(
                        imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (visible) "Hide password" else "Show password",
                        tint = Color(0xFF64748B)
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = KgRedPrimary,
                unfocusedBorderColor = Color(0xFFD5DCE4),
                focusedContainerColor = KgWhite,
                unfocusedContainerColor = KgWhite,
                focusedTextColor = Color(0xFF0F172A),
                unfocusedTextColor = Color(0xFF0F172A),
                cursorColor = KgRedPrimary
            )
        )
    }
}
