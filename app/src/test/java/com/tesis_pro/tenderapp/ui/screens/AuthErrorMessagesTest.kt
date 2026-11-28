package com.tesis_pro.tenderapp.ui.screens

import com.tesis_pro.tenderapp.R
import com.tesis_pro.tenderapp.domain.repository.AuthErrorType
import org.junit.Assert.*
import org.junit.Test

class AuthErrorMessagesTest {
    @Test fun wrongPasswordUsesTranslatableCredentialsMessage() {
        assertEquals(R.string.auth_error_credentials, authErrorMessageResource(AuthErrorType.INVALID_CREDENTIALS, AuthMode.SIGN_IN))
    }
    @Test fun registrationAndRecoveryDoNotUseWrongPasswordMessage() {
        assertEquals(R.string.auth_error_registration, authErrorMessageResource(AuthErrorType.INVALID_CREDENTIALS, AuthMode.REGISTER))
        assertEquals(R.string.auth_error_recovery_request, authErrorMessageResource(AuthErrorType.INVALID_CREDENTIALS, AuthMode.RECOVER_PASSWORD))
    }
    @Test fun everyProviderCategoryHasALocalizedResource() {
        val expected = mapOf(
            AuthErrorType.EMAIL_NOT_CONFIRMED to R.string.auth_error_email_unconfirmed,
            AuthErrorType.RATE_LIMITED to R.string.auth_error_rate_limit,
            AuthErrorType.CONFIGURATION to R.string.auth_error_configuration,
            AuthErrorType.SERVICE_UNAVAILABLE to R.string.auth_error_connection,
            AuthErrorType.UNKNOWN to R.string.auth_error_unknown,
        )
        expected.forEach { (type, resource) -> assertEquals(resource, authErrorMessageResource(type, AuthMode.SIGN_IN)) }
    }
}
