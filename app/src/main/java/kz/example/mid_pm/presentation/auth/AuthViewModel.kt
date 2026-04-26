package kz.example.mid_pm.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import kz.example.mid_pm.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private val _loginFormState = MutableStateFlow(LoginFormState())
    val loginFormState: StateFlow<LoginFormState> = _loginFormState.asStateFlow()

    private val _signUpFormState = MutableStateFlow(SignUpFormState())
    val signUpFormState: StateFlow<SignUpFormState> = _signUpFormState.asStateFlow()

    init {
        checkAuthStatus()
        observeUserChanges()
    }

    private fun checkAuthStatus() {
        if (authRepository.isUserAuthenticated()) {
            val user = authRepository.getCurrentUser()
            _authUiState.value = if (user != null) {
                AuthUiState.Authenticated(user)
            } else {
                AuthUiState.Unauthenticated
            }
        }
    }

    private fun observeUserChanges() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _authUiState.value = if (user != null) {
                    AuthUiState.Authenticated(user)
                } else {
                    AuthUiState.Unauthenticated
                }
            }
        }
    }

    // ============= Login with Email =============
    fun onLoginEmailChanged(email: String) {
        _loginFormState.value = _loginFormState.value.copy(email = email, emailError = null)
    }

    fun onLoginPasswordChanged(password: String) {
        _loginFormState.value = _loginFormState.value.copy(password = password, passwordError = null)
    }

    fun loginWithEmail() {
        val currentState = _loginFormState.value

        // Валидация
        val emailError = validateEmail(currentState.email)
        val passwordError = validatePassword(currentState.password)

        if (emailError != null || passwordError != null) {
            _loginFormState.value = currentState.copy(
                emailError = emailError,
                passwordError = passwordError
            )
            return
        }

        _loginFormState.value = currentState.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val result = authRepository.loginWithEmail(currentState.email, currentState.password)
            result.onSuccess { user ->
                _loginFormState.value = LoginFormState()
                _authUiState.value = AuthUiState.Authenticated(user)
            }.onFailure { error ->
                _loginFormState.value = _loginFormState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Ошибка при входе"
                )
            }
        }
    }

    // ============= Sign Up with Email =============
    fun onSignUpEmailChanged(email: String) {
        _signUpFormState.value = _signUpFormState.value.copy(email = email, emailError = null)
    }

    fun onSignUpPasswordChanged(password: String) {
        _signUpFormState.value = _signUpFormState.value.copy(password = password, passwordError = null)
    }

    fun onSignUpConfirmPasswordChanged(confirmPassword: String) {
        _signUpFormState.value = _signUpFormState.value.copy(
            confirmPassword = confirmPassword,
            confirmPasswordError = null
        )
    }

    fun signUpWithEmail() {
        val currentState = _signUpFormState.value

        // Валидация
        val emailError = validateEmail(currentState.email)
        val passwordError = validatePassword(currentState.password)
        val confirmPasswordError = if (currentState.password != currentState.confirmPassword) {
            "Пароли не совпадают"
        } else null

        if (emailError != null || passwordError != null || confirmPasswordError != null) {
            _signUpFormState.value = currentState.copy(
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError
            )
            return
        }

        _signUpFormState.value = currentState.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val result = authRepository.registerWithEmail(currentState.email, currentState.password)
            result.onSuccess { user ->
                _signUpFormState.value = SignUpFormState()
                _authUiState.value = AuthUiState.Authenticated(user)
            }.onFailure { error ->
                _signUpFormState.value = _signUpFormState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Ошибка при регистрации"
                )
            }
        }
    }

    // ============= Social Auth =============

    fun loginWithGoogle(idToken: String) {
        _authUiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.loginWithGoogle(idToken)
            result.onSuccess { user ->
                _authUiState.value = AuthUiState.Authenticated(user)
            }.onFailure { error ->
                _authUiState.value = AuthUiState.Error(error.message ?: "Google login failed")
            }
        }
    }

    fun loginWithInstagram() {
        _authUiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.loginWithInstagram()
            result.onSuccess { user ->
                _authUiState.value = AuthUiState.Authenticated(user)
            }.onFailure { error ->
                _authUiState.value = AuthUiState.Error(error.message ?: "Instagram login failed")
            }
        }
    }

    // ============= Password Reset =============
    fun resetPassword(email: String) {
        _authUiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.resetPassword(email)
            result.onSuccess {
                _authUiState.value = AuthUiState.Error("Email для восстановления отправлен")
            }.onFailure { error ->
                _authUiState.value = AuthUiState.Error(error.message ?: "Password reset failed")
            }
        }
    }

    // ============= Logout =============
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authUiState.value = AuthUiState.Unauthenticated
            _loginFormState.value = LoginFormState()
            _signUpFormState.value = SignUpFormState()
        }
    }

    // ============= Validation =============
    private fun validateEmail(email: String): String? {
        return if (email.isBlank()) {
            "Email обязателен"
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            "Некорректный email"
        } else null
    }

    private fun validatePassword(password: String): String? {
        return if (password.isBlank()) {
            "Пароль обязателен"
        } else if (password.length < 6) {
            "Пароль должен быть минимум 6 символов"
        } else null
    }

    companion object {
        class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(authRepository) as T
            }
        }
    }
}



