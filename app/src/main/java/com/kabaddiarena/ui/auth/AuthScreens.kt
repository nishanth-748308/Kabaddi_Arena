package com.kabaddiarena.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kabaddiarena.ui.*
import com.kabaddiarena.viewmodel.KabaddiViewModel

@Composable
fun AuthScreen(
    viewModel: KabaddiViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface, KabaddiCard))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text("🤼", fontSize = 80.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "KABADDI-ARENA",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KabaddiOrange,
                letterSpacing = 4.sp
            )
            Text(
                "Track Every Raid. Analyze Every Move.",
                fontSize = 13.sp,
                color = KabaddiGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 48.dp)
            )
            Button(
                onClick = onNavigateToLogin,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KabaddiOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("LOGIN", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onNavigateToSignUp,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = KabaddiOrange)
            ) {
                Text("SIGN UP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun LoginScreen(
    viewModel: KabaddiViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onBack: () -> Unit
) {
    var emailOrMobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showForgotPassword by remember { mutableStateOf(false) }
    val authError by viewModel.authError.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = KabaddiOrange)
            }
            Spacer(Modifier.height(24.dp))
            Text("Welcome Back!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = KabaddiOrange)
            Text("Login to continue", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.height(40.dp))

            OutlinedTextField(
                value = emailOrMobile,
                onValueChange = { emailOrMobile = it },
                label = { Text("Email / Mobile Number") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = KabaddiOrange) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KabaddiOrange,
                    focusedLabelColor = KabaddiOrange
                )
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = KabaddiOrange) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = KabaddiOrange
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KabaddiOrange,
                    focusedLabelColor = KabaddiOrange
                )
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = { showForgotPassword = true },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Forgot Password?", color = KabaddiGold, fontSize = 13.sp)
            }

            authError?.let {
                Text(it, color = KabaddiRed, fontSize = 13.sp, modifier = Modifier.padding(8.dp))
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.login(emailOrMobile, password) { onLoginSuccess() }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KabaddiOrange),
                shape = RoundedCornerShape(12.dp),
                enabled = emailOrMobile.isNotBlank() && password.isNotBlank()
            ) {
                Text("LOGIN", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ", color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                TextButton(onClick = onNavigateToSignUp) {
                    Text("Sign Up", color = KabaddiOrange, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showForgotPassword) {
        AlertDialog(
            onDismissRequest = { showForgotPassword = false },
            title = { Text("Forgot Password", color = KabaddiOrange) },
            text = { Text("Please contact support or re-register with a new account.", color = MaterialTheme.colorScheme.onSurface) },
            confirmButton = {
                TextButton(onClick = { showForgotPassword = false }) {
                    Text("OK", color = KabaddiOrange)
                }
            },
            containerColor = KabaddiDarkSurface
        )
    }
}

@Composable
fun SignUpScreen(
    viewModel: KabaddiViewModel,
    onSignUpSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    val authError by viewModel.authError.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(KabaddiDark, KabaddiDarkSurface)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = KabaddiOrange)
            }
            Spacer(Modifier.height(16.dp))
            Text("Create Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = KabaddiOrange)
            Text("Join Kabaddi Arena", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
            Spacer(Modifier.height(32.dp))

            listOf(
                Triple(name, "Full Name", Icons.Default.Person),
                Triple(email, "Email Address", Icons.Default.Email),
                Triple(mobile, "Mobile Number", Icons.Default.Phone)
            ).forEachIndexed { index, (value, label, icon) ->
                OutlinedTextField(
                    value = value,
                    onValueChange = { v -> when(index) { 0 -> name = v; 1 -> email = v; 2 -> mobile = v } },
                    label = { Text(label) },
                    leadingIcon = { Icon(icon, contentDescription = null, tint = KabaddiOrange) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = if (index == 2) KeyboardType.Phone else KeyboardType.Text),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KabaddiOrange, focusedLabelColor = KabaddiOrange)
                )
                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = KabaddiOrange) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = KabaddiOrange)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KabaddiOrange, focusedLabelColor = KabaddiOrange)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = KabaddiOrange) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KabaddiOrange, focusedLabelColor = KabaddiOrange)
            )

            (localError ?: authError)?.let {
                Text(it, color = KabaddiRed, fontSize = 13.sp, modifier = Modifier.padding(8.dp))
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    when {
                        name.isBlank() || email.isBlank() || mobile.isBlank() || password.isBlank() ->
                            localError = "Please fill all fields."
                        password != confirmPassword -> localError = "Passwords do not match."
                        password.length < 6 -> localError = "Password must be at least 6 characters."
                        else -> {
                            localError = null
                            viewModel.signUp(name, email, mobile, password) { onSignUpSuccess() }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = KabaddiOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CREATE ACCOUNT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
