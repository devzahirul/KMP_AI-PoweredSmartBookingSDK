package co.smrtbooking.sdk.domain.repository

data class AuthUser(val uid: String, val email: String?)

interface AuthRepository {
    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<AuthUser>
    suspend fun signUpWithEmailAndPassword(email: String, password: String): Result<AuthUser>
    suspend fun signOut(): Result<Unit>
    fun currentUser(): AuthUser?
}
