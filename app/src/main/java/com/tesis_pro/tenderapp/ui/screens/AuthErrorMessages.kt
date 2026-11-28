package com.tesis_pro.tenderapp.ui.screens

import androidx.annotation.StringRes
import com.tesis_pro.tenderapp.R
import com.tesis_pro.tenderapp.domain.repository.AuthErrorType

@StringRes
internal fun authErrorMessageResource(type: AuthErrorType, mode: AuthMode): Int = when (type) {
    AuthErrorType.INVALID_CREDENTIALS -> when (mode) {
        AuthMode.SIGN_IN -> R.string.auth_error_credentials
        AuthMode.REGISTER -> R.string.auth_error_registration
        else -> R.string.auth_error_recovery_request
    }
    AuthErrorType.EMAIL_NOT_CONFIRMED -> R.string.auth_error_email_unconfirmed
    AuthErrorType.RATE_LIMITED -> R.string.auth_error_rate_limit
    AuthErrorType.CONFIGURATION -> R.string.auth_error_configuration
    AuthErrorType.SERVICE_UNAVAILABLE -> R.string.auth_error_connection
    AuthErrorType.UNKNOWN -> R.string.auth_error_unknown
}
