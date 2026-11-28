package com.tesis_pro.tenderapp.data.auth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Pending delivery to the auth screen, not a persistent navigation argument. */
class AuthCallbackInbox {
    private val value = MutableStateFlow<String?>(null)
    val pending = value.asStateFlow()

    fun receive(uri: String?) {
        if (!uri.isNullOrBlank()) value.value = uri
    }

    fun consume(uri: String) {
        // A late acknowledgement must not discard a newer email link.
        value.compareAndSet(uri, null)
    }
}
