package com.tesis_pro.tenderapp.ui.screens

import android.app.Application
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.*
import com.tesis_pro.tenderapp.data.auth.AuthCallbackInbox
import com.tesis_pro.tenderapp.domain.model.AuthSession
import com.tesis_pro.tenderapp.domain.repository.*
import com.tesis_pro.tenderapp.ui.theme.TenderAppTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "es", application = Application::class)
class AuthRecoveryComposeTest {
    @get:Rule val compose = createComposeRule()
    private val inbox = AuthCallbackInbox()
    private val store = object : AuthSessionStore {
        private var session: AuthSession? = null
        override fun getSession() = session
        override fun getAccessToken() = session?.accessToken
        override fun saveSession(session: AuthSession) { this.session = session }
        override fun clearSession() { session = null }
    }
    private val repo = object : AuthRepository {
        override suspend fun updatePassword(accessToken: String, password: String) = PasswordUpdateResult.Updated
        override suspend fun signIn(email: String, password: String): AuthResult =
            AuthResult.Success(AuthSession(email, "test-session", emailVerified = true))
        override suspend fun signUp(email: String, password: String): AuthResult = error("Unused")
        override suspend fun requestPasswordRecovery(email: String): AuthResult = error("Unused")
    }
    private val vm = AuthViewModel(
        sessionTokenProvider = store, authSessionStore = store, authRepository = repo,
        coroutineScope = CoroutineScope(Dispatchers.Main.immediate),
    )
    private val link = "com.tesispro.tenderapp://auth-callback#access_token=test-token&email=test%40example.invalid&type=recovery"

    private fun show(initialRoute: String) {
        compose.setContent {
            TenderAppTheme {
                val nav = rememberNavController()
                val pending by inbox.pending.collectAsState()
                AuthCallbackEffect(pending, vm,
                    openAuth = { nav.navigate("auth") { launchSingleTop = true } },
                    consumed = inbox::consume,
                )
                NavHost(navController = nav, startDestination = initialRoute) {
                    composable("home") {
                        Button(onClick = { nav.navigate("auth") }) { Text("Abrir ingreso") }
                    }
                    composable("auth") {
                        AuthScreen(viewModel = vm,
                            onBack = { nav.navigate("home") },
                            onContinue = { nav.navigate("home") { popUpTo("auth") { inclusive = true } } },
                        )
                    }
                }
            }
        }
    }
    @Test fun coldLinkOpensRecoveryAndSurvivesConsumption() {
        inbox.receive(link)
        show("auth")
        compose.onNodeWithText("Elegí una nueva contraseña").assertIsDisplayed()
        compose.runOnIdle {
            assertNull(inbox.pending.value)
            assertEquals(AuthMode.UPDATE_PASSWORD, vm.uiState.value.mode)
            assertNull(store.getSession())
        }
    }
    @Test fun warmLinkNavigatesFromAnotherScreenToRecovery() {
        show("home")
        compose.onNodeWithText("Abrir ingreso").assertIsDisplayed()
        compose.runOnIdle { inbox.receive(link) }
        compose.onNodeWithText("Elegí una nueva contraseña").assertIsDisplayed()
    }
    @Test fun savingThenSigningInAndReturningDoesNotRestartRecovery() {
        inbox.receive(link)
        show("auth")
        compose.onNodeWithText("Nueva contraseña").performTextInput("New-password-123")
        compose.onNodeWithText("Repetí la nueva contraseña").performTextInput("New-password-123")
        compose.onNodeWithText("Guardar contraseña").performScrollTo().performClick()
        compose.onNodeWithText("Te damos la bienvenida").assertIsDisplayed()
        compose.onNodeWithText("Contraseña").performTextInput("New-password-123")
        compose.onNodeWithText("Ingresar").performScrollTo().performClick()
        compose.onNodeWithText("Continuar al inicio").performScrollTo().performClick()
        compose.onNodeWithText("Abrir ingreso").performClick()
        compose.onNodeWithText("Te damos la bienvenida").assertIsDisplayed()
        compose.onNodeWithText("Elegí una nueva contraseña").assertDoesNotExist()
    }
    @Test fun invalidLinkShowsErrorRatherThanSilentlyOpeningOrdinaryLogin() {
        inbox.receive("com.tesispro.tenderapp://auth-callback#error=access_denied&error_code=otp_expired")
        show("home")
        compose.onNodeWithText("El enlace venció o la sesión no es válida. Solicitá un enlace nuevo.").assertExists()
        compose.runOnIdle { assertNull(store.getSession()) }
    }
}
