package com.euforia.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.euforia.app.data.firebase.EuforiaFirebaseManager
import com.euforia.app.ui.components.EuforiaMark
import com.euforia.app.ui.theme.EuforiaAccent
import com.euforia.app.ui.theme.EuforiaBg
import com.euforia.app.ui.theme.EuforiaBrand
import com.euforia.app.ui.theme.EuforiaBrandStrong
import com.euforia.app.ui.theme.EuforiaCard
import com.euforia.app.ui.theme.EuforiaDanger
import com.euforia.app.ui.theme.EuforiaEmerald
import com.euforia.app.ui.theme.EuforiaLineStrong
import com.euforia.app.ui.theme.EuforiaMuted
import com.euforia.app.ui.theme.EuforiaSurface
import com.euforia.app.ui.theme.EuforiaText
import com.euforia.app.ui.theme.EuforiaTheme

class AuthActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val forceAuth = intent.getBooleanExtra(EXTRA_FORCE_AUTH, false)
        if (!forceAuth && EuforiaFirebaseManager.isLoggedInOrGuest(this)) {
            navigateToMain()
            return
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            EuforiaTheme {
                AuthScreen(
                    onAuthenticated = { navigateToMain() },
                    onContinueAsGuest = {
                        EuforiaFirebaseManager.continueAsGuest(this)
                        navigateToMain()
                    }
                )
            }
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    companion object {
        const val EXTRA_FORCE_AUTH = "force_auth"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthScreen(
    onAuthenticated: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var isRegisterMode by remember { mutableStateOf(false) }

    // Form fields
    var fullName by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var agreeTerms by remember { mutableStateOf(true) }

    val roles = remember {
        listOf("Corporate / Pabrik", "Event Organizer", "Brand & Marketing", "Agency / Partner")
    }
    var selectedRole by remember { mutableStateOf(roles.first()) }
    var roleMenuExpanded by remember { mutableStateOf(false) }

    var isSubmitting by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EuforiaBrand,
        unfocusedBorderColor = EuforiaLineStrong,
        focusedLabelColor = EuforiaBrand,
        unfocusedLabelColor = EuforiaMuted,
        focusedTextColor = EuforiaText,
        unfocusedTextColor = EuforiaText,
        cursorColor = EuforiaBrand
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (isSubmitting) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "authBtnScale"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = EuforiaBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            EuforiaBrandStrong.copy(alpha = 0.18f),
                            EuforiaBg,
                            EuforiaBg
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                EuforiaMark(size = 72.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "EUFORIA",
                    color = EuforiaText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "Event Organizer, Multimedia & Broadcasting",
                    color = EuforiaMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Animated Login / Register Pill Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EuforiaSurface)
                        .border(1.dp, EuforiaLineStrong, RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    listOf(false to "Masuk", true to "Daftar Akun").forEach { (registerTab, label) ->
                        val active = isRegisterMode == registerTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) EuforiaBrandStrong else Color.Transparent
                                )
                                .clickable {
                                    isRegisterMode = registerTab
                                    feedbackMessage = null
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else EuforiaMuted,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedVisibility(
                    visible = feedbackMessage != null,
                    enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(180)) + fadeOut(tween(180))
                ) {
                    feedbackMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = if (isError) EuforiaDanger else EuforiaEmerald,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EuforiaCard)
                                .border(
                                    1.dp,
                                    (if (isError) EuforiaDanger else EuforiaEmerald).copy(alpha = 0.45f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        )
                    }
                }

                // Animated Form Content
                AnimatedContent(
                    targetState = isRegisterMode,
                    transitionSpec = {
                        val direction = if (targetState) 1 else -1
                        (slideInHorizontally(tween(280)) { it * direction / 3 } + fadeIn(tween(280)))
                            .togetherWith(
                                slideOutHorizontally(tween(220)) { -it * direction / 3 } + fadeOut(tween(220))
                            )
                    },
                    label = "authFormTransition"
                ) { register ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (register) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Nama Lengkap") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = EuforiaBrand)
                                },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = companyName,
                                onValueChange = { companyName = it },
                                label = { Text("Nama Perusahaan / Pabrik") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Business, contentDescription = null, tint = EuforiaBrand)
                                },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            ExposedDropdownMenuBox(
                                expanded = roleMenuExpanded,
                                onExpandedChange = { roleMenuExpanded = !roleMenuExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedRole,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Kategori Klien") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleMenuExpanded)
                                    },
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = roleMenuExpanded,
                                    onDismissRequest = { roleMenuExpanded = false },
                                    containerColor = EuforiaCard
                                ) {
                                    roles.forEach { role ->
                                        DropdownMenuItem(
                                            text = { Text(role, color = EuforiaText) },
                                            onClick = {
                                                selectedRole = role
                                                roleMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = EuforiaBrand)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = EuforiaBrand)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password",
                                        tint = EuforiaMuted
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (register) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Konfirmasi Password") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = EuforiaBrand)
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { agreeTerms = !agreeTerms }
                        ) {
                            Checkbox(
                                checked = agreeTerms,
                                onCheckedChange = { agreeTerms = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = EuforiaBrandStrong,
                                    uncheckedColor = EuforiaMuted
                                )
                            )
                            Text(
                                text = if (register) {
                                    "Saya menyetujui Syarat & Ketentuan serta Kebijakan Privasi EUFORIA"
                                } else {
                                    "Ingat sesi login di perangkat ini"
                                },
                                color = EuforiaMuted,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        feedbackMessage = null
                        if (email.isBlank() || !email.contains("@")) {
                            isError = true
                            feedbackMessage = "Masukkan alamat email yang valid."
                            return@Button
                        }
                        if (password.length < 6) {
                            isError = true
                            feedbackMessage = "Password minimal 6 karakter."
                            return@Button
                        }
                        if (isRegisterMode) {
                            if (fullName.isBlank() || companyName.isBlank()) {
                                isError = true
                                feedbackMessage = "Lengkapi nama lengkap dan nama perusahaan/pabrik."
                                return@Button
                            }
                            if (password != confirmPassword) {
                                isError = true
                                feedbackMessage = "Konfirmasi password tidak cocok."
                                return@Button
                            }
                            if (!agreeTerms) {
                                isError = true
                                feedbackMessage = "Setujui syarat & ketentuan untuk mendaftar."
                                return@Button
                            }
                            isSubmitting = true
                            EuforiaFirebaseManager.registerUser(
                                context = context,
                                fullName = fullName,
                                companyName = companyName,
                                email = email,
                                password = password,
                                role = selectedRole
                            ) { success, message, _ ->
                                isSubmitting = false
                                isError = !success
                                feedbackMessage = message
                                if (success) onAuthenticated()
                            }
                        } else {
                            isSubmitting = true
                            EuforiaFirebaseManager.loginUser(
                                context = context,
                                email = email,
                                password = password
                            ) { success, message, _ ->
                                isSubmitting = false
                                isError = !success
                                feedbackMessage = message
                                if (success) onAuthenticated()
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .scale(buttonScale),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EuforiaBrandStrong,
                        contentColor = Color.White
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = if (isRegisterMode) "Daftar & Masuk" else "Masuk ke EUFORIA",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Jelajahi sebagai Tamu", color = EuforiaAccent, fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Data akun tersimpan di SQLite & siap sinkron otomatis ke Firebase.",
                    color = EuforiaMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
