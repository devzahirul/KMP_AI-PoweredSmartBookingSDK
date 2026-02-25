package co.smrtbooking.sdk.platform

import co.smrtbooking.sdk.domain.repository.AuthRepository
import co.smrtbooking.sdk.domain.repository.AuthUser
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

actual fun createAuthRepository(): AuthRepository = FirebaseAuthRepository(FirebaseAuth.getInstance())

private class FirebaseAuthRepository(private val auth: FirebaseAuth) : AuthRepository {
    override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<AuthUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw IllegalStateException("No user")
        AuthUser(uid = user.uid, email = user.email)
    }

    override suspend fun signUpWithEmailAndPassword(email: String, password: String): Result<AuthUser> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw IllegalStateException("No user")
        AuthUser(uid = user.uid, email = user.email)
    }

    override suspend fun signOut(): Result<Unit> = runCatching {
        auth.signOut()
    }

    override fun currentUser(): AuthUser? {
        val user = auth.currentUser ?: return null
        return AuthUser(uid = user.uid, email = user.email)
    }
}
