package com.tesis_pro.tenderapp.ui.screens

import com.tesis_pro.tenderapp.domain.model.AuthSession
import com.tesis_pro.tenderapp.domain.repository.*
import com.tesis_pro.tenderapp.data.auth.AuthCallbackInbox
import com.tesis_pro.tenderapp.data.notification.PostLoginPushRegistrar
import com.tesis_pro.tenderapp.data.notification.PushRegistrationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class AuthRecoveryViewModelTest {
    private class Store : AuthSessionStore {
        var current: AuthSession? = AuthSession("old@example.invalid", "old-token")
        override fun getSession() = current
        override fun getAccessToken() = current?.accessToken
        override fun saveSession(session: AuthSession) { current = session }
        override fun clearSession() { current = null }
    }
    private class Repo(var outcome: PasswordUpdateResult = PasswordUpdateResult.Updated) : AuthRepository {
        var updates = 0
        var suppliedToken: String? = null
        var suppliedPassword: String? = null
        override suspend fun signIn(email: String, password: String): AuthResult = error("Not sign-in")
        override suspend fun signUp(email: String, password: String): AuthResult = error("Not signup")
        override suspend fun requestPasswordRecovery(email: String): AuthResult = error("Not sending email")
        override suspend fun updatePassword(accessToken: String, password: String): PasswordUpdateResult {
            updates++; suppliedToken = accessToken; suppliedPassword = password
            return outcome
        }
    }
    private val store = Store()
    private val repo = Repo()
    private var pushCalls = 0
    private val vm = AuthViewModel(
        sessionTokenProvider = store, authSessionStore = store, authRepository = repo,
        postLoginPushRegistrar = object : PostLoginPushRegistrar {
            override suspend fun registerAfterLogin(session: AuthSession): PushRegistrationResult {
                pushCalls++; return PushRegistrationResult.Registered
            }
        },
        coroutineScope = CoroutineScope(Dispatchers.Unconfined),
    )
    private fun openRecovery() = vm.onAuthCallback(
        "com.tesispro.tenderapp://auth-callback#access_token=recovery-token&email=user%40example.invalid&type=recovery"
    )
    private fun fill() {
        vm.onPasswordChanged("New-password-123")
        vm.onPasswordConfirmationChanged("New-password-123")
    }

    @Test fun recoveryDoesNotCreateNormalSessionOrRegisterPush() {
        openRecovery()
        assertEquals(AuthMode.UPDATE_PASSWORD, vm.uiState.value.mode)
        assertNull(vm.uiState.value.signedInEmail)
        assertFalse(vm.uiState.value.smokeTokenConfigured)
        assertNull(store.current)
        assertEquals(0, pushCalls)
        assertFalse(vm.uiState.value.canSubmit)
    }
    @Test fun mismatchAndShortPasswordDoNotCallProvider() {
        openRecovery()
        vm.onPasswordChanged("123"); vm.onPasswordConfirmationChanged("123"); vm.submit()
        vm.onPasswordChanged("New-password-123"); vm.submit()
        assertFalse(vm.uiState.value.canSubmit)
        assertEquals(0, repo.updates)
    }
    @Test fun matchingPasswordUsesRecoveryTokenAndReturnsToSignInAfterSuccess() {
        openRecovery(); fill(); vm.submit()
        assertEquals("recovery-token", repo.suppliedToken)
        assertEquals("New-password-123", repo.suppliedPassword)
        assertEquals(AuthMode.SIGN_IN, vm.uiState.value.mode)
        assertEquals(AuthMessage.PasswordUpdated, vm.uiState.value.message)
        assertEquals("", vm.uiState.value.password)
        assertNull(store.current)
        assertNull(vm.uiState.value.signedInEmail)
        assertEquals(0, pushCalls)
    }
    @Test fun expiredRecoveryRequiresNewLink() {
        repo.outcome = PasswordUpdateResult.SessionExpired
        openRecovery(); fill(); vm.submit()
        assertEquals(AuthMode.SIGN_IN, vm.uiState.value.mode)
        assertEquals(AuthMessage.RecoveryExpired, vm.uiState.value.message)
        assertNull(store.current)
    }
    @Test fun providerRejectionKeepsRecoveryFormWithoutAuthenticating() {
        repo.outcome = PasswordUpdateResult.Rejected
        openRecovery(); fill(); vm.submit()
        assertEquals(AuthMode.UPDATE_PASSWORD, vm.uiState.value.mode)
        assertEquals(AuthMessage.PasswordRejected, vm.uiState.value.message)
        assertFalse(vm.uiState.value.isSubmitting)
        assertNull(store.current)
    }
    @Test fun unavailableProviderAllowsRetry() {
        repo.outcome = PasswordUpdateResult.Unavailable
        openRecovery(); fill(); vm.submit()
        assertEquals(AuthMessage.PasswordUpdateUnavailable, vm.uiState.value.message)
        repo.outcome = PasswordUpdateResult.Updated
        vm.submit()
        assertEquals(AuthMessage.PasswordUpdated, vm.uiState.value.message)
    }
    @Test fun cancelDiscardsRecoveryAndPassword() {
        openRecovery(); fill(); vm.signOut(); vm.submit()
        assertEquals(AuthMode.SIGN_IN, vm.uiState.value.mode)
        assertEquals("", vm.uiState.value.passwordConfirmation)
        assertEquals(0, repo.updates)
        assertNull(store.current)
    }
    @Test fun modeSwitchCannotSkipRecoveryForm() {
        openRecovery(); vm.onModeChanged(AuthMode.SIGN_IN)
        assertEquals(AuthMode.UPDATE_PASSWORD, vm.uiState.value.mode)
        assertNull(store.current)
    }
    @Test fun missingTokenCannotBecomeRecoverySession() {
        vm.signOut()
        vm.onAuthCallback("com.tesispro.tenderapp://auth-callback#type=recovery&error=access_denied")
        assertEquals(AuthMode.SIGN_IN, vm.uiState.value.mode)
        assertNull(store.current)
    }
    @Test fun successfulRecoveryIsNotReplayedOnNextVisitToAuth() {
        val inbox = AuthCallbackInbox()
        val link = "com.tesispro.tenderapp://auth-callback#access_token=recovery-token&email=user%40example.invalid&type=recovery"
        inbox.receive(link)
        inbox.pending.value?.let { vm.onAuthCallback(it); inbox.consume(it) }
        fill(); vm.submit()
        assertEquals(AuthMessage.PasswordUpdated, vm.uiState.value.message)
        val nextVisit = AuthViewModel(
            sessionTokenProvider = store, authSessionStore = store, authRepository = repo,
            coroutineScope = CoroutineScope(Dispatchers.Unconfined),
        )
        inbox.pending.value?.let(nextVisit::onAuthCallback)
        assertEquals(AuthMode.SIGN_IN, nextVisit.uiState.value.mode)
        assertNull(nextVisit.uiState.value.signedInEmail)
        assertNull(inbox.pending.value)
    }
    @Test fun canceledRecoveryIsNotReplayedOnNextVisitToAuth() {
        val inbox = AuthCallbackInbox()
        val link = "com.tesispro.tenderapp://auth-callback#access_token=recovery-token&email=user%40example.invalid&type=recovery"
        inbox.receive(link)
        inbox.pending.value?.let { vm.onAuthCallback(it); inbox.consume(it) }
        vm.signOut()
        inbox.pending.value?.let(vm::onAuthCallback)
        assertEquals(AuthMode.SIGN_IN, vm.uiState.value.mode)
        assertNull(store.current)
        assertEquals(0, repo.updates)
    }
    @Test fun invalidLinkDiscardsEarlierRecoveryAndAllowsNewRequest() {
        openRecovery()
        vm.onAuthCallback("com.tesispro.tenderapp://auth-callback#error=access_denied")
        assertEquals(AuthMessage.RecoveryExpired, vm.uiState.value.message)
        vm.onModeChanged(AuthMode.RECOVER_PASSWORD)
        assertEquals(AuthMode.RECOVER_PASSWORD, vm.uiState.value.mode)
    }
    @Test fun ordinaryCallbackDiscardsEarlierRecoveryContext() {
        openRecovery(); fill()
        vm.onAuthCallback("com.tesispro.tenderapp://auth-callback#access_token=login-token&email=user%40example.invalid&type=signup")
        assertEquals(AuthMode.SIGN_IN, vm.uiState.value.mode)
        assertEquals("", vm.uiState.value.password)
        vm.onModeChanged(AuthMode.RECOVER_PASSWORD)
        assertEquals(AuthMode.RECOVER_PASSWORD, vm.uiState.value.mode)
    }
}
