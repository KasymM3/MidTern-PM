package kz.example.mid_pm.data.repository

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(private val firebaseAuth: FirebaseAuth) : AuthRepository {

    private val _currentUser = MutableStateFlow<FirebaseUser?>(firebaseAuth.currentUser)
    override val currentUser: Flow<FirebaseUser?> = _currentUser.asStateFlow()

    init {
        // Слушаем изменения аутентификации
        firebaseAuth.addAuthStateListener { auth ->
            _currentUser.value = auth.currentUser
        }
    }

    override suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser> = try {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser> = try {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun loginWithGoogle(idToken: String): Result<FirebaseUser> = try {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun loginWithInstagram(): Result<FirebaseUser> = try {
        val provider = OAuthProvider.newBuilder("instagram.com").apply {
            addCustomParameter("scopes", "user_profile,user_media")
        }.build()

        // Note: This method requires being called from an Activity context
        // In production, this should be called from MainActivity with startActivityForSignInWithProvider
        // For now, returning an error to indicate Instagram login needs UI interaction
        Result.failure(Exception("Instagram login must be initiated from UI context"))
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun resetPassword(email: String): Result<Unit> = try {
        firebaseAuth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun logout() {
        firebaseAuth.signOut()
    }

    override fun isUserAuthenticated(): Boolean = firebaseAuth.currentUser != null

    override fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser

    override suspend fun reauthenticateWithPassword(password: String): Result<Unit> = try {
        val user = firebaseAuth.currentUser
        val email = user?.email
        if (email != null) {
            val credential = EmailAuthProvider.getCredential(email, password)
            user.reauthenticate(credential).await()
            Result.success(Unit)
        } else {
            Result.failure(Exception("No user email found"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun changePassword(newPassword: String): Result<Unit> = try {
        firebaseAuth.currentUser?.updatePassword(newPassword)?.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateEmail(newEmail: String): Result<Unit> = try {
        firebaseAuth.currentUser?.updateEmail(newEmail)?.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteAccount(): Result<Unit> = try {
        firebaseAuth.currentUser?.delete()?.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

