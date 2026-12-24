package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuthAccountStore
import com.example.data.AuthResult
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.KgRedPrimary
import com.example.ui.theme.OutfitFontFamily

private val AuthHeadingDark = Color(0xFF0F172A)
private val AuthSubtitleGray = Color(0xFF5A6577)
private val AuthPlaceholderGray = Color(0xFF8C96A6)
private val AuthFieldBorder = Color(0xFFE0E5EC)
private val AuthIconRed = Color(0xFFD63B3F)
private val AuthDisabledButton = Color(0xFFE9A7AA)
private val AuthErrorBg = Color(0xFFFFF1F2)
private val AuthErrorBorder = Color(0xFFFECDD3)

@Composable
fun AuthScreen(
    startOnSignUp: Boolean = true,
    onSignUp: (
        firstName: String,
        lastName: String,
        username: String,
        phone: String,
        email: String,
        password: String,
        promoCode: String
    ) -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onSendResetEmail: (email: String, onComplete: (Result<Unit>) -> Unit) -> Unit,
    isAuthLoading: Boolean = false,
    authErrorMessage: String? = null,
    onClearError: () -> Unit = {}
) {
    var isSignUp by remember(startOnSignUp) { mutableStateOf(startOnSignUp) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isSignUp != startOnSignUp) {
        onClearError()
        isSignUp = startOnSignUp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        AnimatedContent(
            targetState = isSignUp,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(tween(240)) { -it / 4 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(240)) { it / 4 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(180)))
                }
            },
            label = "auth_mode_transition"
        ) { signUpMode ->
            if (signUpMode) {
                SignUpForm(
                    onSubmit = onSignUp,
                    onOpenTerms = { showTermsDialog = true },
                    onOpenPrivacy = { showPrivacyDialog = true },
                    onSwitchToLogin = { onClearError(); isSignUp = false },
                    isAuthLoading = isAuthLoading,
                    authErrorMessage = authErrorMessage,
                    onClearError = onClearError
                )
            } else {
                LoginForm(
                    onSubmit = onSignIn,
                    onForgotPassword = { showForgotDialog = true },
                    onSwitchToSignUp = { onClearError(); isSignUp = true },
                    isAuthLoading = isAuthLoading,
                    authErrorMessage = authErrorMessage,
                    onClearError = onClearError
                )
            }
        }
    }

    if (showTermsDialog) {
        PolicyInfoDialog(
            title = "Terms and Conditions",
            body = "By creating a FIREx24 account, you agree to play fairly using only official mobile game clients. Hacks, emulators, teaming, or multiple accounts in the same match will lead to permanent suspension and forfeiture of winnings. Match prizes are credited to your in-app wallet after result verification.",
            onDismiss = { showTermsDialog = false }
        )
    }

    if (showPrivacyDialog) {
        PolicyInfoDialog(
            title = "Privacy Policy",
            body = "Your name, username, phone number, and email are used solely to manage your tournament profile, verify match slots, and secure your account. Passwords are stored securely as salted cryptographic hashes on your device and are never saved in plain text.",
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            onDismiss = { showForgotDialog = false },
            onSendResetEmail = onSendResetEmail
        )
    }
}

@Composable
private fun SignUpForm(
    onSubmit: (
        firstName: String,
        lastName: String,
        username: String,
        phone: String,
        email: String,
        password: String,
        promoCode: String
    ) -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onSwitchToLogin: () -> Unit,
    isAuthLoading: Boolean,
    authErrorMessage: String?,
    onClearError: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val displayedError = authErrorMessage ?: errorMessage

    val isReady = remember(firstName, lastName, username, phone, email, password) {
        firstName.trim().isNotEmpty() &&
            lastName.trim().isNotEmpty() &&
            username.trim().length >= 3 &&
            AuthAccountStore.normalizePhone(phone).length == 10 &&
            email.trim().contains("@") &&
            email.trim().contains(".") &&
            password.length >= 6
    }

    val buttonColor by animateColorAsState(
        targetValue = if (isReady) KgRedPrimary else AuthDisabledButton,
        animationSpec = tween(200),
        label = "signup_btn_color"
    )

    fun attemptSignUp() {
        if (isAuthLoading) return
        focusManager.clearFocus()
        errorMessage = null
        onClearError()
        onSubmit(firstName, lastName, username, phone, email, password, promoCode)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(34.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Welcome to,",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                color = AuthHeadingDark
            )
            Text(
                text = "Sign Up",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 33.sp,
                lineHeight = 38.sp,
                color = AuthHeadingDark
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Create your FIREx24 account and join the\ntournaments.",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                color = AuthSubtitleGray
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // First Name & Last Name row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AuthInputField(
                value = firstName,
                onValueChange = { firstName = it; errorMessage = null },
                placeholder = "First Name",
                leadingIcon = Icons.Rounded.Person,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("signup_first_name_input")
            )
            AuthInputField(
                value = lastName,
                onValueChange = { lastName = it; errorMessage = null },
                placeholder = "Last Name",
                leadingIcon = Icons.Rounded.Person,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("signup_last_name_input")
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        AuthInputField(
            value = username,
            onValueChange = { username = it.filter { ch -> ch != ' ' }; errorMessage = null },
            placeholder = "Username",
            leadingIcon = Icons.Rounded.Person,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_username_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthInputField(
            value = phone,
            onValueChange = {
                phone = it.filter(Char::isDigit).take(10)
                errorMessage = null
            },
            placeholder = "Phone Number",
            leadingIcon = Icons.Rounded.Phone,
            prefixText = "+91",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_phone_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthInputField(
            value = email,
            onValueChange = { email = it; errorMessage = null },
            placeholder = "Email",
            leadingIcon = Icons.Rounded.Email,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_email_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthInputField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            placeholder = "Password",
            leadingIcon = Icons.Rounded.Lock,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingText = if (showPassword) "Hide" else "Show",
            onTrailingClick = { showPassword = !showPassword },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_password_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthInputField(
            value = promoCode,
            onValueChange = { promoCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(16); errorMessage = null },
            placeholder = "Promo Code (Optional)",
            leadingIcon = null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { attemptSignUp() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_promo_input")
        )

        AnimatedVisibility(visible = displayedError != null) {
            displayedError?.let { msg ->
                AuthErrorBanner(message = msg, modifier = Modifier.padding(top = 14.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "By Registering, I agree to FIREx24's",
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            color = AuthSubtitleGray,
            textAlign = TextAlign.Center
        )

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Terms and Conditions",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = KgRedPrimary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenTerms)
                    .padding(horizontal = 4.dp, vertical = 10.dp)
                    .testTag("signup_terms_link")
            )
            Text(
                text = "and",
                fontFamily = InterFontFamily,
                fontSize = 12.5.sp,
                color = AuthSubtitleGray
            )
            Text(
                text = "Privacy Policy.",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = KgRedPrimary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenPrivacy)
                    .padding(horizontal = 4.dp, vertical = 10.dp)
                    .testTag("signup_privacy_link")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { attemptSignUp() },
            enabled = !isAuthLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                contentColor = Color.White,
                disabledContainerColor = AuthDisabledButton,
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("signup_submit_button")
        ) {
            if (isAuthLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "SIGN UP",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.7.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onSwitchToLogin)
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag("switch_to_login_button")
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AuthSubtitleGray, fontWeight = FontWeight.Normal)) {
                        append("Already have an account?  ")
                    }
                    withStyle(SpanStyle(color = KgRedPrimary, fontWeight = FontWeight.Bold)) {
                        append("Login")
                    }
                },
                fontFamily = InterFontFamily,
                fontSize = 14.5.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun LoginForm(
    onSubmit: (email: String, password: String) -> Unit,
    onForgotPassword: () -> Unit,
    onSwitchToSignUp: () -> Unit,
    isAuthLoading: Boolean,
    authErrorMessage: String?,
    onClearError: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val displayedError = authErrorMessage ?: errorMessage

    val isReady = remember(email, password) {
        val clean = email.trim()
        clean.contains("@") && clean.contains(".") && password.isNotEmpty()
    }

    val buttonColor by animateColorAsState(
        targetValue = if (isReady) KgRedPrimary else AuthDisabledButton,
        animationSpec = tween(200),
        label = "login_btn_color"
    )

    fun attemptLogin() {
        if (isAuthLoading) return
        focusManager.clearFocus()
        errorMessage = null
        onClearError()
        onSubmit(email, password)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(34.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Welcome to,",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                color = AuthHeadingDark
            )
            Text(
                text = "Login",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 33.sp,
                lineHeight = 38.sp,
                color = AuthHeadingDark
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Sign in with your Gmail to keep your tournaments rolling.",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                color = AuthSubtitleGray
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        AuthInputField(
            value = email,
            onValueChange = {
                email = it.replace(" ", "")
                errorMessage = null
            },
            placeholder = "Gmail Address",
            leadingIcon = Icons.Rounded.Email,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_email_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthInputField(
            value = password,
            onValueChange = { password = it; errorMessage = null },
            placeholder = "Password",
            leadingIcon = Icons.Rounded.Lock,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingText = if (showPassword) "Hide" else "Show",
            onTrailingClick = { showPassword = !showPassword },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { attemptLogin() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Forgot Password?",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = KgRedPrimary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onForgotPassword)
                    .padding(horizontal = 6.dp, vertical = 14.dp)
                    .testTag("login_forgot_password_button")
            )
        }

        AnimatedVisibility(visible = displayedError != null) {
            displayedError?.let { msg ->
                AuthErrorBanner(message = msg, modifier = Modifier.padding(bottom = 14.dp))
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = { attemptLogin() },
            enabled = !isAuthLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                contentColor = Color.White,
                disabledContainerColor = AuthDisabledButton,
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_button")
        ) {
            if (isAuthLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "LOGIN",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.7.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onSwitchToSignUp)
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag("switch_to_signup_button")
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = AuthSubtitleGray, fontWeight = FontWeight.Normal)) {
                        append("Don't have an account?  ")
                    }
                    withStyle(SpanStyle(color = KgRedPrimary, fontWeight = FontWeight.Bold)) {
                        append("Sign Up")
                    }
                },
                fontFamily = InterFontFamily,
                fontSize = 14.5.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector?,
    modifier: Modifier = Modifier,
    prefixText: String? = null,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) KgRedPrimary else AuthFieldBorder,
        animationSpec = tween(160),
        label = "auth_field_border"
    )
    val borderWidth = if (isFocused) 1.5.dp else 1.2.dp

    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(BorderStroke(borderWidth, borderColor), RoundedCornerShape(12.dp))
            .padding(start = 15.dp, end = if (trailingText != null) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = placeholder,
                tint = AuthIconRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        if (prefixText != null) {
            Text(
                text = prefixText,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = KgRedPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    color = AuthPlaceholderGray,
                    maxLines = 1
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                cursorBrush = SolidColor(KgRedPrimary),
                textStyle = TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = AuthHeadingDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
            )
        }

        if (trailingText != null && onTrailingClick != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = onTrailingClick
                    )
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = trailingText,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    color = AuthHeadingDark
                )
            }
        }
    }
}

@Composable
private fun AuthErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AuthErrorBg)
            .border(1.dp, AuthErrorBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = "Error",
            tint = KgRedPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = message,
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF9F1239)
        )
    }
}

@Composable
private fun PolicyInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                color = AuthHeadingDark
            )
        },
        text = {
            Text(
                text = body,
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = AuthSubtitleGray
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Got it", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    )
}

@Composable
private fun ForgotPasswordDialog(
    onDismiss: () -> Unit,
    onSendResetEmail: (email: String, onComplete: (Result<Unit>) -> Unit) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSending by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Reset Password",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                color = AuthHeadingDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter your registered Gmail address and we will send you a Firebase password reset link.",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = AuthSubtitleGray
                )
                AuthInputField(
                    value = email,
                    onValueChange = { email = it.replace(" ", ""); errorMsg = null },
                    placeholder = "Registered Gmail",
                    leadingIcon = Icons.Rounded.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { AuthErrorBanner(message = it) }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSending,
                onClick = {
                    isSending = true
                    errorMsg = null
                    onSendResetEmail(email) { res ->
                        isSending = false
                        res.fold(
                            onSuccess = { onDismiss() },
                            onFailure = { err -> errorMsg = err.message ?: "Failed to send reset link." }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KgRedPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("reset_password_confirm_btn")
            ) {
                Text(
                    if (isSending) "Sending..." else "Send Link",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AuthSubtitleGray, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
