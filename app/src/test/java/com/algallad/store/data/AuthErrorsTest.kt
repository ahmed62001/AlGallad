package com.algallad.store.data

import com.algallad.store.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthErrorsTest {

    private class FakeAuthCodeException(private val code: String) : Exception("internal detail") {
        @Suppress("unused")
        fun getErrorCode(): String = code
    }

    private class FakeWeakPasswordException(
        private val code: String,
        private val reasonText: String
    ) : Exception("weak") {
        @Suppress("unused")
        fun getErrorCode(): String = code

        @Suppress("unused")
        fun getReason(): String = reasonText
    }

    private class FakeFirebaseNetworkException : Exception()

    private class FakeTooManyRequestsException : Exception()

    @Test
    fun mapAuthError_mapsCodesAndScopes() {
        assertEquals(
            AuthUiError(R.string.err_email_invalid, AuthErrorScope.FIELD_EMAIL),
            mapAuthError(FakeAuthCodeException("ERROR_INVALID_EMAIL"))
        )
        assertEquals(
            AuthUiError(R.string.err_bad_credentials, AuthErrorScope.FORM),
            mapAuthError(FakeAuthCodeException("ERROR_INVALID_CREDENTIAL"))
        )
        assertEquals(
            AuthUiError(R.string.err_email_taken, AuthErrorScope.FIELD_EMAIL),
            mapAuthError(FakeAuthCodeException("ERROR_EMAIL_ALREADY_IN_USE"))
        )
        assertEquals(
            AuthUiError(R.string.err_user_disabled, AuthErrorScope.FORM),
            mapAuthError(FakeAuthCodeException("ERROR_USER_DISABLED"))
        )
        assertEquals(
            AuthUiError(R.string.err_network, AuthErrorScope.FORM),
            mapAuthError(FakeFirebaseNetworkException())
        )
        assertEquals(
            AuthUiError(R.string.err_too_many_requests, AuthErrorScope.FORM),
            mapAuthError(FakeTooManyRequestsException())
        )
        assertEquals(
            AuthUiError(R.string.err_password_weak, AuthErrorScope.FIELD_PASSWORD, "Needs symbol"),
            mapAuthError(FakeWeakPasswordException("ERROR_WEAK_PASSWORD", "Needs symbol"))
        )
        assertEquals(
            AuthUiError(R.string.err_generic, AuthErrorScope.FORM),
            mapAuthError(IllegalStateException("secret@example.com"))
        )
    }

    @Test
    fun validateLoginForm_checksEmailAndPassword() {
        assertEquals(
            AuthUiError(R.string.err_email_invalid, AuthErrorScope.FIELD_EMAIL),
            validateLoginForm("bad-email", "Secret1!")
        )
        assertEquals(
            AuthUiError(R.string.err_empty_password, AuthErrorScope.FIELD_PASSWORD),
            validateLoginForm("user@example.com", "")
        )
        assertNull(validateLoginForm("user@example.com", "any-pass"))
    }

    @Test
    fun validateRegisterForm_checksAllFields() {
        assertEquals(
            AuthUiError(R.string.err_email_invalid, AuthErrorScope.FIELD_EMAIL),
            validateRegisterForm("bad", "Abcdef1!", "Name", "01012345678", "Cairo")
        )
        assertEquals(
            AuthUiError(R.string.err_password_weak, AuthErrorScope.FIELD_PASSWORD),
            validateRegisterForm("user@example.com", "weak", "Name", "01012345678", "Cairo")
        )
        assertEquals(
            AuthUiError(R.string.err_fill_all, AuthErrorScope.FORM),
            validateRegisterForm("user@example.com", "Abcdef1!", "", "01012345678", "Cairo")
        )
        assertEquals(
            AuthUiError(R.string.err_phone_invalid, AuthErrorScope.FORM),
            validateRegisterForm("user@example.com", "Abcdef1!", "Name", "+201012345678", "Cairo")
        )
        assertNull(validateRegisterForm("user@example.com", "Abcdef1!", "Name", "01012345678", "Cairo"))
    }
}
