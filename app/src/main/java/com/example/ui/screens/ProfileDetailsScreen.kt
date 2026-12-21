package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.KhelGalliDataState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*

@Composable
fun ProfileDetailsScreen(
    state: KhelGalliDataState,
    onBack: () -> Unit,
    onSave: (username: String, phone: String, ign: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var username by remember { mutableStateOf(state.currentUser.username) }
    var phone by remember { mutableStateOf(state.currentUser.phone) }
    var ign by remember { mutableStateOf(state.currentUser.ign) }

    Column(modifier = Modifier.fillMaxSize().background(KgBackground)) {
        SubScreenTopBar(title = "Edit Profile", subtitle = "Manage your player identity", onBack = onBack)
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = KgPurple,
                unfocusedBorderColor = KgBorderLight,
                focusedTextColor = KgWhite,
                unfocusedTextColor = KgWhite,
                focusedLabelColor = KgPurpleSoft,
                unfocusedLabelColor = KgTextMuted
            )
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Display Username") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = colors)
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = colors)
            OutlinedTextField(value = ign, onValueChange = { ign = it }, label = { Text("Free Fire IGN") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = colors)
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { onSave(username, phone, ign) },
                enabled = username.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KgPurple),
                modifier = Modifier.fillMaxWidth().height(52.dp).navigationBarsPadding()
            ) {
                Text("SAVE CHANGES", fontWeight = FontWeight.Black)
            }
        }
    }
}
