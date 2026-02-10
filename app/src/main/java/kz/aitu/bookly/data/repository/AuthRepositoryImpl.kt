package kz.aitu.bookly.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import kz.aitu.bookly.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override val currentUser: Flow<FirebaseUser?> = callbackFlow {
        trySend(firebaseAuth.currentUser)
        
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    override suspend fun signIn(email: String, pass: String): Result<Unit> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email.trim(), pass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthException(e)))
        }
    }

    override suspend fun signUp(email: String, pass: String): Result<Unit> {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email.trim(), pass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthException(e)))
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthException(e)))
        }
    }

    override suspend fun changePassword(oldPass: String, newPass: String): Result<Unit> {
        return try {
            val user = firebaseAuth.currentUser ?: throw Exception("User not logged in")
            val email = user.email ?: throw Exception("Email not found")
            
            val credential = EmailAuthProvider.getCredential(email, oldPass)
            user.reauthenticate(credential).await()
            
            user.updatePassword(newPass).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthException(e, isPasswordChange = true)))
        }
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    override fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    private fun mapAuthException(e: Exception, isPasswordChange: Boolean = false): String {
        return when (e) {
            is FirebaseNetworkException -> "No internet connection. Please check your network."
            is FirebaseAuthInvalidCredentialsException -> {
                if (isPasswordChange) "Incorrect current password."
                else "Invalid email or password."
            }
            is FirebaseAuthInvalidUserException -> "No account found with this email."
            is FirebaseAuthUserCollisionException -> "An account with this email already exists."
            else -> e.message ?: "An unexpected error occurred."
        }
    }
}
