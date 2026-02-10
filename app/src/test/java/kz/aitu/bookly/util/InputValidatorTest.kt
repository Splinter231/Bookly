package kz.aitu.bookly.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorTest {

    @Test
    fun `valid email returns true`() {
        assertTrue(InputValidator.isEmailValid("test@example.com"))
    }

    @Test
    fun `invalid email returns false`() {
        assertFalse(InputValidator.isEmailValid("invalid-email"))
        assertFalse(InputValidator.isEmailValid("test@"))
    }

    @Test
    fun `short password returns false`() {
        assertFalse(InputValidator.isPasswordValid("12345"))
    }

    @Test
    fun `valid password returns true`() {
        assertTrue(InputValidator.isPasswordValid("123456"))
    }

    @Test
    fun `matching passwords return true`() {
        assertTrue(InputValidator.doPasswordsMatch("pass123", "pass123"))
    }
}
