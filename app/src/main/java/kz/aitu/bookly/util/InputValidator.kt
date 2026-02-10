package kz.aitu.bookly.util

import android.util.Patterns

object InputValidator {

    fun isEmailValid(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isPasswordValid(password: String): Boolean {
        // Firebase requires at least 6 characters
        return password.length >= 6
    }

    fun doPasswordsMatch(pass1: String, pass2: String): Boolean {
        return pass1 == pass2
    }
}
