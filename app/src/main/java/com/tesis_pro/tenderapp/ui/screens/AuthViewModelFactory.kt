package com.tesis_pro.tenderapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tesis_pro.tenderapp.data.auth.BuildConfigSessionTokenProvider
import com.tesis_pro.tenderapp.data.auth.CompositeSessionTokenProvider
import com.tesis_pro.tenderapp.data.auth.SecureAuthSessionStore
import com.tesis_pro.tenderapp.data.notification.*

/** Called above NavHost, so navigation cannot discard a pending recovery. */
@Composable
internal fun rememberAuthViewModel(): AuthViewModel {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AuthViewModel::class.java))
                val store = SecureAuthSessionStore(context)
                val preferences = SharedPreferencesNotificationPreferencesRepository(context)
                return AuthViewModel(
                    sessionTokenProvider = CompositeSessionTokenProvider(store, BuildConfigSessionTokenProvider()),
                    authSessionStore = store,
                    postLoginPushRegistrar = RetryingPostLoginPushRegistrar(
                        delegate = AndroidPostLoginPushRegistrar(
                            tokenProvider = FirebasePushTokenProvider(tokenStore = FirebasePushTokenStore(context)),
                            notificationOptInProvider = { preferences.currentPreferences().notificationsEnabled },
                        ),
                        retryScheduler = WorkManagerPushRegistrationRetryScheduler(context),
                    ),
                ) as T
            }
        }
    }
    return viewModel(factory = factory)
}
