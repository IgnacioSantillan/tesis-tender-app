package com.tesis_pro.tenderapp.data.auth

import com.tesis_pro.tenderapp.domain.repository.AuthErrorType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class SupabaseAuthErrorsTest {
    private fun error(status: Int, body: String) = HttpException(Response.error<Any>(status, body.toResponseBody()))
    @Test fun invalidPasswordHasCredentialsCategory() {
        assertEquals(AuthErrorType.INVALID_CREDENTIALS, authErrorType(error(400, """{"code":"invalid_credentials"}""")))
    }
    @Test fun unconfirmedEmailHasOwnCategory() {
        assertEquals(AuthErrorType.EMAIL_NOT_CONFIRMED, authErrorType(error(400, """{"code":"email_not_confirmed"}""")))
    }
    @Test fun emailRateLimitHasOwnCategory() {
        assertEquals(AuthErrorType.RATE_LIMITED, authErrorType(error(429, """{"error_code":"over_email_send_rate_limit"}""")))
    }
    @Test fun serverErrorIsNotReportedAsWrongPassword() {
        assertEquals(AuthErrorType.SERVICE_UNAVAILABLE, authErrorType(error(503, "upstream unavailable")))
    }
}
