package com.tesis_pro.tenderapp.data.auth

import com.tesis_pro.tenderapp.data.auth.dto.*
import com.tesis_pro.tenderapp.domain.repository.PasswordUpdateResult
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class PasswordUpdateRepositoryTest {
    private class Api(var failure: Exception? = null) : SupabaseAuthApi {
        var key: String? = null
        var bearer: String? = null
        var password: String? = null
        override suspend fun updatePassword(apiKey: String, authorization: String, request: SupabasePasswordUpdateRequestDto): SupabaseUserDto {
            key = apiKey; bearer = authorization; password = request.password
            failure?.let { throw it }
            return SupabaseUserDto("user-1", "user@example.invalid", null, null)
        }
        override suspend fun signInWithPassword(apiKey: String, authorization: String, grantType: String, request: SupabasePasswordSignInRequestDto): SupabaseSessionResponseDto = error("Unexpected login")
        override suspend fun signUpWithPassword(apiKey: String, authorization: String, redirectTo: String?, request: SupabasePasswordSignUpRequestDto): SupabaseSessionResponseDto = error("Unexpected signup")
        override suspend fun requestPasswordRecovery(apiKey: String, authorization: String, redirectTo: String?, request: SupabasePasswordRecoveryRequestDto) { error("Unexpected recovery request") }
    }
    private val api = Api()
    private val repository = SupabaseAuthRepository(
        config = SupabaseAuthConfig("https://example.supabase.co", "sb_publishable_test", "com.tesispro.tenderapp://auth-callback"),
        apiFactory = { api },
    )
    @Test fun sendsPasswordWithRecoveryBearerAndPublicKey() = runBlocking {
        assertEquals(PasswordUpdateResult.Updated, repository.updatePassword("recovery-token", "New-password-123"))
        assertEquals("Bearer recovery-token", api.bearer)
        assertEquals("sb_publishable_test", api.key)
        assertEquals("New-password-123", api.password)
    }
    @Test fun expiredAndForbiddenTokensRequireNewLink() = runBlocking {
        for (code in listOf(401,403)) {
            api.failure = HttpException(Response.error<Any>(code,"{}".toResponseBody()))
            assertEquals(PasswordUpdateResult.SessionExpired, repository.updatePassword("expired", "New-password-123"))
        }
    }
    @Test fun rejectedPasswordDoesNotReportSuccess() = runBlocking {
        api.failure = HttpException(Response.error<Any>(422,"{}".toResponseBody()))
        assertEquals(PasswordUpdateResult.Rejected, repository.updatePassword("token", "rejected"))
    }
    @Test fun networkFailureDoesNotReportSuccess() = runBlocking {
        api.failure = IOException("offline")
        assertEquals(PasswordUpdateResult.Unavailable, repository.updatePassword("token", "New-password-123"))
    }
    @Test fun missingRecoveryTokenDoesNotCallApi() = runBlocking {
        assertEquals(PasswordUpdateResult.SessionExpired, repository.updatePassword("", "New-password-123"))
        assertNull(api.bearer)
    }
}
