package kz.example.mid_pm.data.repository

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<FirebaseUser?>

    // Email Auth
    suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser>
    suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser>
    suspend fun resetPassword(email: String): Result<Unit>

    // Third-party Auth
    suspend fun loginWithGoogle(idToken: String): Result<FirebaseUser>
    suspend fun loginWithInstagram(): Result<FirebaseUser>

    // Account Management
    suspend fun reauthenticateWithPassword(password: String): Result<Unit>
    suspend fun changePassword(newPassword: String): Result<Unit>
    suspend fun updateEmail(newEmail: String): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>

    // User State
    suspend fun logout()
    fun isUserAuthenticated(): Boolean
    fun getCurrentUser(): FirebaseUser?
}

