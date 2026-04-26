package kz.example.mid_pm.presentation.auth

import android.app.Activity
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthenticationSuccess: () -> Unit
) {
    val authUiState by viewModel.authUiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(authUiState) {
        when (authUiState) {
            is AuthUiState.Authenticated -> onAuthenticationSuccess()
            is AuthUiState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar((authUiState as AuthUiState.Error).message)
                }
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            when (authUiState) {
                is AuthUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    AuthContent(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AuthContent(viewModel: AuthViewModel) {
    var isLoginMode by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoginMode) {
            LoginSection(viewModel) {
                isLoginMode = false
            }
        } else {
            SignUpSection(viewModel) {
                isLoginMode = true
            }
        }
    }
}

@Composable
private fun LoginSection(
    viewModel: AuthViewModel,
    onSignUpClick: () -> Unit
) {
    val loginFormState by viewModel.loginFormState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Text(
        text = "Вход",
        style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(bottom = 32.dp)
    )

    // Email field
    OutlinedTextField(
        value = loginFormState.email,
        onValueChange = { viewModel.onLoginEmailChanged(it) },
        label = { Text("Email") },
        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true,
        isError = loginFormState.emailError != null,
        supportingText = { loginFormState.emailError?.let { Text(it) } }
    )

    // Password field
    OutlinedTextField(
        value = loginFormState.password,
        onValueChange = { viewModel.onLoginPasswordChanged(it) },
        label = { Text("Пароль") },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = null
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        isError = loginFormState.passwordError != null,
        supportingText = { loginFormState.passwordError?.let { Text(it) } }
    )

    // Login button
    Button(
        onClick = { viewModel.loginWithEmail() },
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(bottom = 16.dp),
        enabled = !loginFormState.isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        if (loginFormState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White
            )
        } else {
            Text("Вход", fontSize = 16.sp)
        }
    }

    loginFormState.error?.let {
        Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Social login buttons
    SocialLoginButtons(viewModel)

    Spacer(modifier = Modifier.height(24.dp))

    // Sign up link
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Нет аккаунта? ")
        Text(
            text = "Зарегистрируйтесь",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onSignUpClick() }
        )
    }
}

@Composable
private fun SignUpSection(
    viewModel: AuthViewModel,
    onLoginClick: () -> Unit
) {
    val signUpFormState by viewModel.signUpFormState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Text(
        text = "Регистрация",
        style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(bottom = 32.dp)
    )

    // Email field
    OutlinedTextField(
        value = signUpFormState.email,
        onValueChange = { viewModel.onSignUpEmailChanged(it) },
        label = { Text("Email") },
        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true,
        isError = signUpFormState.emailError != null,
        supportingText = { signUpFormState.emailError?.let { Text(it) } }
    )

    // Password field
    OutlinedTextField(
        value = signUpFormState.password,
        onValueChange = { viewModel.onSignUpPasswordChanged(it) },
        label = { Text("Пароль") },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = null
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        isError = signUpFormState.passwordError != null,
        supportingText = { signUpFormState.passwordError?.let { Text(it) } }
    )

    // Confirm Password field
    OutlinedTextField(
        value = signUpFormState.confirmPassword,
        onValueChange = { viewModel.onSignUpConfirmPasswordChanged(it) },
        label = { Text("Подтвердите пароль") },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                Icon(
                    if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = null
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        isError = signUpFormState.confirmPasswordError != null,
        supportingText = { signUpFormState.confirmPasswordError?.let { Text(it) } }
    )

    // Sign up button
    Button(
        onClick = { viewModel.signUpWithEmail() },
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(bottom = 16.dp),
        enabled = !signUpFormState.isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        if (signUpFormState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White
            )
        } else {
            Text("Регистрация", fontSize = 16.sp)
        }
    }

    signUpFormState.error?.let {
        Text(
            text = it,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(bottom = 16.dp),
            textAlign = TextAlign.Center
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Social login buttons
    SocialLoginButtons(viewModel)

    Spacer(modifier = Modifier.height(24.dp))

    // Login link
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Уже есть аккаунт? ")
        Text(
            text = "Войдите",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onLoginClick() }
        )
    }
}

@Composable
private fun SocialLoginButtons(viewModel: AuthViewModel) {
    val context = LocalContext.current
    val activity = context as? Activity

    // Google Sign In
    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken("YOUR_GOOGLE_WEB_CLIENT_ID")
        .requestEmail()
        .build()

    val googleSignInClient = remember {
        if (activity != null) {
            GoogleSignIn.getClient(activity, gso)
        } else null
    }

    Text(
        text = "Или продолжите с",
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        textAlign = TextAlign.Center,
        color = Color.Gray
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Instagram Button
        SocialButton(
            text = "Instagram",
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            onClick = {
                viewModel.loginWithInstagram()
            }
        )

        // Google Button
        SocialButton(
            text = "Google",
            modifier = Modifier.weight(1f).padding(start = 8.dp),
            onClick = {
                if (googleSignInClient != null && activity != null) {
                    val signInIntent = googleSignInClient.signInIntent
                    activity.startActivityForResult(signInIntent, 9001)
                }
            }
        )
    }
}

@Composable
private fun SocialButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 14.sp
        )
    }
}

