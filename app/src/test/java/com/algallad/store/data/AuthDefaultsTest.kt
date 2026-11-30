package com.algallad.store.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AuthDefaultsTest {

    @Test
    fun initialMode_guestsStartOnRegister() {
        assertEquals(AuthDefaults.MODE_REGISTER, AuthDefaults.initialMode(hasSession = false))
    }

    @Test
    fun initialMode_signedInStartOnLogin() {
        assertEquals(AuthDefaults.MODE_LOGIN, AuthDefaults.initialMode(hasSession = true))
    }
}
