package com.example.githubworkflow.ui.auth

import android.util.Patterns

internal fun String.isValidEmail(): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(this).matches()
}
