package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun AuthScreen(
    onLoginSuccess: (email: String, username: String?) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("player@khelgalli.app") }
    var password by remember { mutableStateOf("••••••••") }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = KgPurple,
        unfocusedBorderColor = KgBorderLight,
        focusedTextColor = KgWhite,
        unfocusedTextColor = KgWhite,
        focusedLabelColor = KgPurpleSoft,
        unfocusedLabelColor = KgTextMuted
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KgBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF1B2B4A), Color(0xFF060C18))))
                    .border(2.dp, KgPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("KHEL", color = KgWhite, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontSize = 14.sp)
                    Text("GALLI", color = KgAmber, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontSize = 13.sp)
                }
            }
            Text(
                text = if (isSignUp) "CREATE ACCOUNT" else "WELCOME BACK",
                style = MaterialTheme.typography.headlineMedium,
                fontStyle = FontStyle.Italic,
                color = KgWhite
            )
            Text(
                text = "Local demo sign-in (Firebase Auth is web-configured in original repo)",
                style = MaterialTheme.typography.bodySmall,
                color = KgTextMuted
            )

            if (isSignUp) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Gamer Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = colors
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = colors
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = colors
            )

            Button(
                onClick = { onLoginSuccess(email, if (isSignUp) username else null) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KgPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_submit_button")
            ) {
                Text(if (isSignUp) "SIGN UP & ENTER" else "LOGIN TO ARENA", fontWeight = FontWeight.Black)
            }

            TextButton(onClick = { isSignUp = !isSignUp }) {
                Text(
                    text = if (isSignUp) "Already have an account? Log In" else "New to Khel Galli? Sign Up",
                    color = KgAmber,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
