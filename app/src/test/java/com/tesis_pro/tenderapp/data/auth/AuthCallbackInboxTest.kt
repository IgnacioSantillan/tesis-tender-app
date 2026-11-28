package com.tesis_pro.tenderapp.data.auth

import org.junit.Assert.*
import org.junit.Test

class AuthCallbackInboxTest {
    @Test fun consumedLinkIsNotAvailableWhenAuthScreenIsOpenedAgain() {
        val inbox = AuthCallbackInbox()
        inbox.receive("recovery-1")
        assertEquals("recovery-1", inbox.pending.value)
        inbox.consume("recovery-1")
        assertNull(inbox.pending.value)
        // Returning from Settings has no new incoming link.
        inbox.receive(null)
        assertNull(inbox.pending.value)
    }
    @Test fun newEmailLinkIsAvailableAfterPreviousOneWasConsumed() {
        val inbox = AuthCallbackInbox()
        inbox.receive("recovery-1"); inbox.consume("recovery-1")
        inbox.receive("recovery-2")
        assertEquals("recovery-2", inbox.pending.value)
    }
    @Test fun lateConsumptionDoesNotDiscardNewerLink() {
        val inbox = AuthCallbackInbox()
        inbox.receive("first"); inbox.receive("second"); inbox.consume("first")
        assertEquals("second", inbox.pending.value)
    }
    @Test fun ordinaryLaunchDoesNotOverwritePendingLink() {
        val inbox = AuthCallbackInbox()
        inbox.receive("link"); inbox.receive(null); inbox.receive(" ")
        assertEquals("link", inbox.pending.value)
    }
}
