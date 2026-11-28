package com.tesis_pro.tenderapp.domain.repository

import com.tesis_pro.tenderapp.domain.model.AuthSession

interface AuthRepository {
    suspend fun updatePassword(accessToken: String, password: String): PasswordUpdateResult
    suspend fun signIn(
        email: String,
        password: String,
    ): AuthResult

    suspend fun signUp(
        email: String,
        password: String,
    ): AuthResult

    suspend fun requestPasswordRecovery(
        email: String,
    ): AuthResult
}

sealed interface PasswordUpdateResult {
    data object Updated : PasswordUpdateResult
    data object SessionExpired : PasswordUpdateResult
    data object Rejected : PasswordUpdateResult
    data object Unavailable : PasswordUpdateResult
}

sealed interface AuthResult {
    data class Success(
        val session: AuthSession,
    ) : AuthResult

    data class RegistrationPending(
        val email: String,
        val emailVerified: Boolean = false,
    ) : AuthResult

    data class PasswordRecoverySent(
        val email: String,
    ) : AuthResult

    data class Error(
        val type: AuthErrorType,
        val message: String,
    ) : AuthResult
}

enum class AuthErrorType {
    CONFIGURATION,
    INVALID_CREDENTIALS,
    EMAIL_NOT_CONFIRMED,
    RATE_LIMITED,
    SERVICE_UNAVAILABLE,
    UNKNOWN,
}
