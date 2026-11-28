package com.tesis_pro.tenderapp.data.auth

import com.google.gson.JsonParser
import com.tesis_pro.tenderapp.domain.repository.AuthErrorType
import retrofit2.HttpException

internal fun authErrorType(exception: HttpException): AuthErrorType {
    val code = runCatching {
        val body = JsonParser.parseString(exception.response()?.errorBody()?.string().orEmpty()).asJsonObject
        (body.get("code") ?: body.get("error_code"))?.asString
    }.getOrNull()
    return when {
        code == "email_not_confirmed" -> AuthErrorType.EMAIL_NOT_CONFIRMED
        exception.code() == 429 || code in setOf("over_request_rate_limit", "over_email_send_rate_limit") -> AuthErrorType.RATE_LIMITED
        exception.code() in setOf(400,401,422) -> AuthErrorType.INVALID_CREDENTIALS
        else -> AuthErrorType.SERVICE_UNAVAILABLE
    }
}
