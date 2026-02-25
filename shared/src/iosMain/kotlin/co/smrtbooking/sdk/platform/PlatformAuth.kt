package co.smrtbooking.sdk.platform

import co.smrtbooking.sdk.domain.repository.AuthRepository
import co.smrtbooking.sdk.domain.repository.AuthUser

actual fun createAuthRepository(): AuthRepository = StubAuthRepository()

private class StubAuthRepository : AuthRepository {
    override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<AuthUser> =
        Result.failure(UnsupportedOperationException("Firebase Auth: use Android or add iOS Firebase"))
    override suspend fun signUpWithEmailAndPassword(email: String, password: String): Result<AuthUser> =
        Result.failure(UnsupportedOperationException("Firebase Auth: use Android or add iOS Firebase"))
    override suspend fun signOut(): Result<Unit> = Result.success(Unit)
    override fun currentUser(): AuthUser? = null
}
