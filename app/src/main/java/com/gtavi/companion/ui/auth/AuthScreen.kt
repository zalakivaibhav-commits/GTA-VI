package com.gtavi.companion.ui.auth

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.gtavi.companion.R
import com.gtavi.companion.ui.theme.*

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as Activity

    // Navigate away when authenticated
    LaunchedEffect(state.step) {
        if (state.step == AuthStep.AUTHENTICATED) {
            onAuthenticated()
        }
    }

    // Google Sign-In launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { token ->
                viewModel.signInWithGoogle(token)
            }
        } catch (e: ApiException) {
            // User cancelled or error
        }
    }

    // Animated background
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val animOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "bgOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A0015),
                        Color(0xFF1A0030),
                        Color(0xFF2D0050),
                        Color(0xFF0A0015)
                    ),
                    start = Offset(0f, animOffset * 800f),
                    end = Offset(800f, (1f - animOffset) * 800f)
                )
            )
    ) {
        // Glow orbs decorations
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-60).dp, y = (-80).dp)
                .blur(120.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPink.copy(alpha = 0.3f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 80.dp, y = 120.dp)
                .blur(100.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanAccent.copy(alpha = 0.25f), Color.Transparent)
                    )
                )
        )

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Back button (when not on choose method)
            AnimatedVisibility(
                visible = state.step == AuthStep.PHONE_INPUT || state.step == AuthStep.OTP_INPUT
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    IconButton(onClick = { viewModel.goBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OnBackground
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.15f))

            // Logo & Title
            Text(
                "VI",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 72.sp,
                    letterSpacing = 8.sp
                ),
                color = NeonPink
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "GTA-VI COMPANION",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                ),
                color = OnBackground
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Compete. Earn. Win Prizes.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceMuted
            )

            Spacer(Modifier.weight(0.12f))

            // Content card with glassmorphism
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.06f)
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        slideInHorizontally { it / 3 } + fadeIn() togetherWith
                                slideOutHorizontally { -it / 3 } + fadeOut()
                    },
                    label = "authStep"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (step) {
                            AuthStep.CHOOSE_METHOD -> ChooseMethodContent(
                                onGoogleClick = {
                                    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                        .requestIdToken(context.getString(R.string.default_web_client_id))
                                        .requestEmail()
                                        .build()
                                    val client = GoogleSignIn.getClient(context, gso)
                                    googleSignInLauncher.launch(client.signInIntent)
                                },
                                onPhoneClick = { viewModel.goToPhoneInput() }
                            )
                            AuthStep.PHONE_INPUT -> PhoneInputContent(
                                phoneNumber = state.phoneNumber,
                                onPhoneChanged = { viewModel.onPhoneNumberChanged(it) },
                                onSendCode = { viewModel.sendVerificationCode(activity) },
                                isLoading = state.isLoading,
                                error = state.error
                            )
                            AuthStep.OTP_INPUT -> OtpInputContent(
                                otpCode = state.otpCode,
                                onOtpChanged = { viewModel.onOtpChanged(it) },
                                onVerify = { viewModel.verifyOtp() },
                                isLoading = state.isLoading,
                                error = state.error,
                                phoneNumber = state.phoneNumber
                            )
                            AuthStep.LOADING -> LoadingContent()
                            AuthStep.AUTHENTICATED -> { /* Will navigate away */ }
                        }
                    }
                }
            }

            // Error banner
            AnimatedVisibility(visible = state.error != null && state.step == AuthStep.CHOOSE_METHOD) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = WrongRed.copy(alpha = 0.15f))
                ) {
                    Text(
                        state.error ?: "",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = WrongRed
                    )
                }
            }

            Spacer(Modifier.weight(0.08f))

            // Skip as guest
            TextButton(
                onClick = { viewModel.skipAuth() },
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text(
                    "Continue as Guest",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceMuted
                )
            }

            // Legal footer
            Text(
                "By continuing, you agree to our Terms of Service and Privacy Policy",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = OnSurfaceDisabled,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

// ── Choose Method Content ─────────────────────────────────────────────────────

@Composable
private fun ChooseMethodContent(
    onGoogleClick: () -> Unit,
    onPhoneClick: () -> Unit
) {
    Text(
        "Sign In",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = OnBackground
    )
    Spacer(Modifier.height(4.dp))
    Text(
        "Access all features and sync your progress",
        style = MaterialTheme.typography.bodySmall,
        color = OnSurfaceMuted,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(28.dp))

    // Google Sign-In button
    Button(
        onClick = onGoogleClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF1F1F1F)
        )
    ) {
        Icon(
            Icons.Filled.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = Color(0xFF4285F4)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            "Continue with Google",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }

    Spacer(Modifier.height(14.dp))

    // Divider
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = OnSurfaceDisabled.copy(alpha = 0.3f)
        )
        Text(
            "  or  ",
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceDisabled
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = OnSurfaceDisabled.copy(alpha = 0.3f)
        )
    }

    Spacer(Modifier.height(14.dp))

    // Phone Sign-In button
    OutlinedButton(
        onClick = onPhoneClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NeonPink.copy(alpha = 0.6f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = OnBackground
        )
    ) {
        Icon(
            Icons.Filled.Phone,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = NeonPink
        )
        Spacer(Modifier.width(12.dp))
        Text(
            "Continue with Phone",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

// ── Phone Input Content ───────────────────────────────────────────────────────

@Composable
private fun PhoneInputContent(
    phoneNumber: String,
    onPhoneChanged: (String) -> Unit,
    onSendCode: () -> Unit,
    isLoading: Boolean,
    error: String?
) {
    Icon(
        Icons.Filled.Phone,
        contentDescription = null,
        modifier = Modifier.size(40.dp),
        tint = NeonPink
    )
    Spacer(Modifier.height(16.dp))
    Text(
        "Enter Phone Number",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = OnBackground
    )
    Spacer(Modifier.height(4.dp))
    Text(
        "We'll send you a verification code via SMS",
        style = MaterialTheme.typography.bodySmall,
        color = OnSurfaceMuted,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(24.dp))

    OutlinedTextField(
        value = phoneNumber,
        onValueChange = onPhoneChanged,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Phone number (with country code)") },
        placeholder = { Text("+91 98765 43210") },
        leadingIcon = {
            Icon(Icons.Filled.Phone, contentDescription = null, tint = NeonPink)
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onSendCode() }),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonPink,
            unfocusedBorderColor = OnSurfaceDisabled.copy(alpha = 0.4f),
            cursorColor = NeonPink,
            focusedTextColor = OnBackground,
            unfocusedTextColor = OnBackground,
            focusedLabelColor = NeonPink,
            unfocusedLabelColor = OnSurfaceMuted
        )
    )

    if (error != null) {
        Spacer(Modifier.height(8.dp))
        Text(error, style = MaterialTheme.typography.bodySmall, color = WrongRed)
    }

    Spacer(Modifier.height(20.dp))

    Button(
        onClick = onSendCode,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        enabled = !isLoading && phoneNumber.length >= 10,
        colors = ButtonDefaults.buttonColors(
            containerColor = NeonPink,
            contentColor = Color.White,
            disabledContainerColor = NeonPink.copy(alpha = 0.3f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                "Send Verification Code",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

// ── OTP Input Content ─────────────────────────────────────────────────────────

@Composable
private fun OtpInputContent(
    otpCode: String,
    onOtpChanged: (String) -> Unit,
    onVerify: () -> Unit,
    isLoading: Boolean,
    error: String?,
    phoneNumber: String
) {
    Icon(
        Icons.Filled.Sms,
        contentDescription = null,
        modifier = Modifier.size(40.dp),
        tint = CyanAccent
    )
    Spacer(Modifier.height(16.dp))
    Text(
        "Verify Code",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = OnBackground
    )
    Spacer(Modifier.height(4.dp))
    Text(
        "Enter the 6-digit code sent to $phoneNumber",
        style = MaterialTheme.typography.bodySmall,
        color = OnSurfaceMuted,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(24.dp))

    OutlinedTextField(
        value = otpCode,
        onValueChange = { if (it.length <= 6) onOtpChanged(it) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Verification Code") },
        placeholder = { Text("123456") },
        leadingIcon = {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = CyanAccent)
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onVerify() }),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyanAccent,
            unfocusedBorderColor = OnSurfaceDisabled.copy(alpha = 0.4f),
            cursorColor = CyanAccent,
            focusedTextColor = OnBackground,
            unfocusedTextColor = OnBackground,
            focusedLabelColor = CyanAccent,
            unfocusedLabelColor = OnSurfaceMuted
        )
    )

    if (error != null) {
        Spacer(Modifier.height(8.dp))
        Text(error, style = MaterialTheme.typography.bodySmall, color = WrongRed)
    }

    Spacer(Modifier.height(20.dp))

    Button(
        onClick = onVerify,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        enabled = !isLoading && otpCode.length == 6,
        colors = ButtonDefaults.buttonColors(
            containerColor = CyanAccent,
            contentColor = Color(0xFF0A0015),
            disabledContainerColor = CyanAccent.copy(alpha = 0.3f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color(0xFF0A0015),
                strokeWidth = 2.dp
            )
        } else {
            Text(
                "Verify & Sign In",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

// ── Loading Content ───────────────────────────────────────────────────────────

@Composable
private fun LoadingContent() {
    Spacer(Modifier.height(24.dp))
    CircularProgressIndicator(
        modifier = Modifier.size(48.dp),
        color = NeonPink,
        strokeWidth = 3.dp
    )
    Spacer(Modifier.height(16.dp))
    Text(
        "Signing you in...",
        style = MaterialTheme.typography.bodyMedium,
        color = OnSurfaceMuted
    )
    Spacer(Modifier.height(24.dp))
}
