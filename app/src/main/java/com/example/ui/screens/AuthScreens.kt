package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onLoginSuccess: (email: String) -> Unit,
    onShowSnackbar: (String) -> Unit,
    // Inject custom database check or viewModel check
    onCheckLoginCredentials: suspend (String, String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VarnikaPrimaryBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant brand heading
            Text(
                text = "VARNIKA",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = VarnikaAccentCream,
                letterSpacing = 2.sp
            )
            Text(
                text = "Welcome to Gilded Simplicity",
                fontSize = 12.sp,
                color = VarnikaAccentSage,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            // Outer Card frame
            Card(
                colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Sign In",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = VarnikaTextOffWhite,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Email Field
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = VarnikaAccentSage) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = VarnikaTextOffWhite,
                            unfocusedTextColor = VarnikaTextOffWhite,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = VarnikaAccentSage,
                            unfocusedLabelColor = VarnikaTextMuted,
                            focusedIndicatorColor = VarnikaAccentSage,
                            unfocusedIndicatorColor = VarnikaAccentCream.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Field
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = VarnikaAccentSage) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = VarnikaAccentSage
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = VarnikaTextOffWhite,
                            unfocusedTextColor = VarnikaTextOffWhite,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = VarnikaAccentSage,
                            unfocusedLabelColor = VarnikaTextMuted,
                            focusedIndicatorColor = VarnikaAccentSage,
                            unfocusedIndicatorColor = VarnikaAccentCream.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Remember Me & Forgot Password
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = VarnikaAccentSage,
                                    uncheckedColor = VarnikaTextMuted,
                                    checkmarkColor = VarnikaPrimaryBg
                                )
                            )
                            Text("Remember me", fontSize = 13.sp, color = VarnikaTextMuted)
                        }

                        TextButton(onClick = onNavigateToForgotPassword) {
                            Text("Forgot password?", fontSize = 13.sp, color = VarnikaAccentSage)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Main Submit Button
                    Button(
                        onClick = {
                            if (email.isEmpty() || password.isEmpty()) {
                                onShowSnackbar("Please fill in all details.")
                                return@Button
                            }
                            isLoading = true
                            coroutineScope.launch {
                                val valid = onCheckLoginCredentials(email.trim(), password)
                                isLoading = false
                                if (valid) {
                                    onLoginSuccess(email.trim())
                                } else {
                                    onShowSnackbar("Invalid email or password combination.")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VarnikaAccentSage,
                            contentColor = VarnikaPrimaryBg
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_button"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = VarnikaPrimaryBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Or Divider
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(modifier = Modifier.weight(1f), color = VarnikaAccentCream.copy(alpha = 0.15f))
                Text("OR", fontSize = 12.sp, color = VarnikaTextMuted, modifier = Modifier.padding(horizontal = 12.dp))
                Divider(modifier = Modifier.weight(1f), color = VarnikaAccentCream.copy(alpha = 0.15f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Google login mock
            OutlinedButton(
                onClick = {
                    onShowSnackbar("Google Single-Sign-On initialised. Profile loaded.")
                    onLoginSuccess("design.lover@google.com")
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VarnikaAccentCream),
                border = BorderStroke(1.dp, VarnikaAccentCream.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("google_login_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Language, // Google placeholder icon in standard M3 Core
                        contentDescription = null,
                        tint = VarnikaAccentCream
                    )
                    Text("Continue with Google", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Link to register
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account?", fontSize = 14.sp, color = VarnikaTextMuted)
                TextButton(onClick = onNavigateToRegister) {
                    Text("Create Account", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSubmit: suspend (name: String, email: String, pass: String, style: String, budget: String) -> Boolean,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Dropdown choices matching designer profile creation
    val styleOptions = listOf("Japandi", "Classic Luxury", "Brutalist", "Mid-Century")
    var selectedStyle by remember { mutableStateOf("Japandi") }
    var expandedStyle by remember { mutableStateOf(false) }

    val budgetOptions = listOf("Modern Standard", "Premium Luxury", "Elite Executive")
    var selectedBudget by remember { mutableStateOf("Premium Luxury") }
    var expandedBudget by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VarnikaPrimaryBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "VARNIKA",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = VarnikaAccentCream,
                letterSpacing = 2.sp
            )
            Text(
                text = "Create Your Luxury Profile",
                fontSize = 11.sp,
                color = VarnikaAccentSage,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Register Portfolio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = VarnikaTextOffWhite,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Full Name
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = VarnikaAccentSage) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = VarnikaTextOffWhite,
                            unfocusedTextColor = VarnikaTextOffWhite,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = VarnikaAccentSage,
                            focusedIndicatorColor = VarnikaAccentSage,
                            unfocusedIndicatorColor = VarnikaAccentCream.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("name_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = VarnikaAccentSage) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = VarnikaTextOffWhite,
                            unfocusedTextColor = VarnikaTextOffWhite,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = VarnikaAccentSage,
                            focusedIndicatorColor = VarnikaAccentSage,
                            unfocusedIndicatorColor = VarnikaAccentCream.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("email_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (6+ chars)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = VarnikaAccentSage) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = VarnikaAccentSage
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = VarnikaTextOffWhite,
                            unfocusedTextColor = VarnikaTextOffWhite,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = VarnikaAccentSage,
                            focusedIndicatorColor = VarnikaAccentSage,
                            unfocusedIndicatorColor = VarnikaAccentCream.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_pwd_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        leadingIcon = { Icon(Icons.Default.LockClock, contentDescription = null, tint = VarnikaAccentSage) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = VarnikaTextOffWhite,
                            unfocusedTextColor = VarnikaTextOffWhite,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedLabelColor = VarnikaAccentSage,
                            focusedIndicatorColor = VarnikaAccentSage,
                            unfocusedIndicatorColor = VarnikaAccentCream.copy(alpha = 0.3f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_pwd_confirm_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Profile Creation Style Preference (Selection Box)
                    Text("Designer Preferences", fontSize = 12.sp, color = VarnikaAccentSage, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    // Stylist Selection Box
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expandedStyle = true },
                            border = BorderStroke(1.dp, VarnikaAccentSage.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = VarnikaAccentCream),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Vibe: $selectedStyle")
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                        DropdownMenu(
                            expanded = expandedStyle,
                            onDismissRequest = { expandedStyle = false },
                            scrollState = rememberScrollState(),
                            modifier = Modifier.background(VarnikaSecondaryBg)
                        ) {
                            styleOptions.forEach { style ->
                                DropdownMenuItem(
                                    text = { Text(style, color = VarnikaTextOffWhite) },
                                    onClick = {
                                        selectedStyle = style
                                        expandedStyle = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Main Register Button
                    Button(
                        onClick = {
                            if (name.trim().isEmpty() || email.trim().isEmpty() || password.isEmpty()) {
                                onShowSnackbar("Please fill out all fields.")
                                return@Button
                            }
                            if (password.length < 6) {
                                onShowSnackbar("Password must be at least 6 characters.")
                                return@Button
                            }
                            if (password != confirmPassword) {
                                onShowSnackbar("Passwords do not match!")
                                return@Button
                            }

                            isLoading = true
                            coroutineScope.launch {
                                val success = onRegisterSubmit(
                                    name.trim(),
                                    email.lowercase().trim(),
                                    password,
                                    selectedStyle,
                                    selectedBudget
                                )
                                isLoading = false
                                if (success) {
                                    onShowSnackbar("Profile created! Please Sign In.")
                                    onNavigateToLogin()
                                } else {
                                    onShowSnackbar("Registration failed. Email is already saved.")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VarnikaAccentSage,
                            contentColor = VarnikaPrimaryBg
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("register_button"),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = VarnikaPrimaryBg, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Create Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Link to Login
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already registered?", fontSize = 14.sp, color = VarnikaTextMuted)
                TextButton(onClick = onNavigateToLogin) {
                    Text("Sign In", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VarnikaAccentSage)
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onNavigateToLogin: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VarnikaPrimaryBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "VARNIKA",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = VarnikaAccentCream,
                letterSpacing = 2.sp
            )
            Text(
                text = "Restore Gilded Connection",
                fontSize = 12.sp,
                color = VarnikaAccentSage,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = VarnikaSecondaryBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Reset Password",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = VarnikaTextOffWhite,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (!isSubmitted) {
                        Text(
                            text = "Enter your registered email address below. We'll send you credentials recovery instruction directly.",
                            fontSize = 14.sp,
                            color = VarnikaTextMuted,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Registered Email") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = VarnikaAccentSage) },
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = VarnikaTextOffWhite,
                                unfocusedTextColor = VarnikaTextOffWhite,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedLabelColor = VarnikaAccentSage,
                                focusedIndicatorColor = VarnikaAccentSage,
                                unfocusedIndicatorColor = VarnikaAccentCream.copy(alpha = 0.3f)
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input")
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (email.trim().isEmpty()) {
                                    onShowSnackbar("Please type in your email address.")
                                    return@Button
                                }
                                isLoading = true
                                val handler = android.os.Handler(android.os.Looper.getMainLooper())
                                handler.postDelayed({
                                    isLoading = false
                                    isSubmitted = true
                                    onShowSnackbar("Reset instructions sent to ${email.trim()}.")
                                }, 1200)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VarnikaAccentSage,
                                contentColor = VarnikaPrimaryBg
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("forgot_password_submit"),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = VarnikaPrimaryBg, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Send Reset Instructions", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Success state
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = VarnikaAccentSage,
                                modifier = Modifier.size(60.dp).padding(bottom = 16.dp)
                            )

                            Text(
                                text = "Instructions Dispatch Successfully",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = VarnikaTextOffWhite,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "We have dispatched custom profile recovery credentials token link to $email. Please inspect your inbox.",
                                fontSize = 13.sp,
                                color = VarnikaTextMuted,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = onNavigateToLogin,
                modifier = Modifier.testTag("back_to_login_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = VarnikaAccentSage, modifier = Modifier.size(16.dp))
                    Text("Back to Sign In", color = VarnikaAccentSage, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}
