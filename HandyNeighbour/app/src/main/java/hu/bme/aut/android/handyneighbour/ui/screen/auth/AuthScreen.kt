package hu.bme.aut.android.handyneighbour.ui.screen.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.util.TableInfo
import hu.bme.aut.android.handyneighbour.ui.common.NormalTextField
import hu.bme.aut.android.handyneighbour.ui.common.PasswordTextField
import hu.bme.aut.android.handyneighbour.ui.util.UiEvent

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthScreen(
    onSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.Success -> onSuccess()
                is UiEvent.Failure -> {
                    snackbarHostState.showSnackbar(event.message.asString(context))
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF6366F1), Color(0xFF9333EA))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .widthIn(440.dp)
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (state.mode == AuthMode.LOGIN) "Welcome Back" else "Create Account",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111827)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3F4F6), RoundedCornerShape(10.dp))
                        .padding(4.dp)
                ) {
                    AuthTabButton(
                        text = "Login",
                        isActive = state.mode == AuthMode.LOGIN,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.onEvent(AuthScreenEvent.ModeChanged(AuthMode.LOGIN)) }
                    )
                    AuthTabButton(
                        text = "Register",
                        isActive = state.mode == AuthMode.REGISTER,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.onEvent(AuthScreenEvent.ModeChanged(AuthMode.REGISTER)) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Global Messages
                state.globalError?.let {
                    AuthMessage(text = it, isError = true)
                }
                state.successMessage?.let {
                    AuthMessage(text = it, isError = false)
                }

                // Form with slide animation
                AnimatedContent(
                    targetState = state.mode,
                    transitionSpec = {
                        if (targetState == AuthMode.REGISTER) {
                            slideInHorizontally { it } + fadeIn() with slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() with slideOutHorizontally { it } + fadeOut()
                        }
                    }
                ) { mode ->
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (mode == AuthMode.REGISTER) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                AuthInput(
                                    value = state.firstName,
                                    onValueChange = { viewModel.onEvent(AuthScreenEvent.FirstNameChanged(it)) },
                                    placeholder = "First Name",
                                    error = state.firstNameError,
                                    modifier = Modifier.fillMaxWidth(),
                                    leadingIcon = Icons.Default.Person
                                )
                                AuthInput(
                                    value = state.lastName,
                                    onValueChange = { viewModel.onEvent(AuthScreenEvent.LastNameChanged(it)) },
                                    placeholder = "Last Name",
                                    error = state.lastNameError,
                                    modifier = Modifier.fillMaxWidth(),
                                    leadingIcon = Icons.Default.Person
                                )
                            }
                        }

                        AuthInput(
                            value = state.email,
                            onValueChange = { viewModel.onEvent(AuthScreenEvent.EmailChanged(it)) },
                            placeholder = "Email",
                            error = state.emailError,
                            keyboardType = KeyboardType.Email,
                            leadingIcon = Icons.Default.Email
                        )

                        if (mode == AuthMode.REGISTER) {
                            AuthInput(
                                value = state.phone,
                                onValueChange = { viewModel.onEvent(AuthScreenEvent.PhoneChanged(it)) },
                                placeholder = "Phone",
                                error = state.phoneError,
                                keyboardType = KeyboardType.Phone,
                                leadingIcon = Icons.Default.Phone
                            )
                        }

                        PasswordTextField(
                            value = state.password,
                            onValueChange = { viewModel.onEvent(AuthScreenEvent.PasswordChanged(it)) },
                            label = "Password",
                            isVisible = state.passwordVisibility,
                            onVisibilityChanged = { viewModel.onEvent(AuthScreenEvent.TogglePasswordVisibility) },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Key, null) },
                            onDone = { viewModel.onEvent(AuthScreenEvent.Submit) }
                        )
                        state.passwordError?.let { ErrorText(it) }

                        if (mode == AuthMode.REGISTER) {
                            PasswordTextField(
                                value = state.confirmPassword,
                                onValueChange = { viewModel.onEvent(AuthScreenEvent.ConfirmPasswordChanged(it)) },
                                label = "Confirm Password",
                                isVisible = state.confirmPasswordVisibility,
                                onVisibilityChanged = { viewModel.onEvent(AuthScreenEvent.ToggleConfirmPasswordVisibility) },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Default.Key, null) },
                                onDone = { viewModel.onEvent(AuthScreenEvent.Submit) }
                            )
                            state.confirmPasswordError?.let { ErrorText(it) }
                        }

                        Button(
                            onClick = { viewModel.onEvent(AuthScreenEvent.Submit) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            enabled = !state.isLoading
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.height(24.dp))
                            } else {
                                Text(
                                    text = if (mode == AuthMode.LOGIN) "Login" else "Register",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row {
                    Text(
                        text = if (state.mode == AuthMode.LOGIN) "Don't have an account?" else "Already have an account?",
                        color = Color(0xFF6B7280),
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (state.mode == AuthMode.LOGIN) "Register" else "Login",
                        color = Color(0xFF6366F1),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.clickable {
                            viewModel.onEvent(AuthScreenEvent.ModeChanged(
                                if (state.mode == AuthMode.LOGIN) AuthMode.REGISTER else AuthMode.LOGIN
                            ))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AuthTabButton(text: String, isActive: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .testTag("auth_tab_$text")
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = if (isActive) Color.White else Color.Transparent,
        shadowElevation = if (isActive) 4.dp else 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 16.sp,
                color = if (isActive) Color.Black else Color(0xFF6B7280)
            )
        }
    }
}

@Composable
fun AuthInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String?,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(modifier = modifier) {
        NormalTextField(
            value = value,
            onValueChange = onValueChange,
            label = placeholder,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(leadingIcon, null) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            onDone = {}
        )
        error?.let { ErrorText(it) }
    }
}

@Composable
fun ErrorText(text: String) {
    Text(
        text = text,
        color = Color(0xFFEF4444),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}

@Composable
fun AuthMessage(text: String, isError: Boolean) {
    val bgColor = if (isError) Color(0xFFFEF2F2) else Color(0xFFF0FDF4)
    val contentColor = if (isError) Color(0xFFB91C1C) else Color(0xFF15803D)
    val borderColor = if (isError) Color(0xFFFEE2E2) else Color(0xFFDCFCE7)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
            .background(bgColor, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isError) Icons.Default.Info else Icons.Default.Info,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.height(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, color = contentColor, fontSize = 14.sp)
    }
}
