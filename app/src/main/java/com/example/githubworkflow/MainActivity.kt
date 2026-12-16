package com.example.githubworkflow

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import com.example.githubworkflow.ui.auth.AuthDestination
import com.example.githubworkflow.ui.auth.HomeScreen
import com.example.githubworkflow.ui.auth.LoginScreen
import com.example.githubworkflow.ui.auth.SignUpScreen
import com.example.githubworkflow.ui.theme.GithubWorkflowTheme

private const val PREFS_NAME = "auth_prefs"
private const val KEY_DISPLAY_NAME = "display_name"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GithubWorkflowTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AuthApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AuthApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var destination by rememberSaveable {
        val savedName = sharedPrefs.getString(KEY_DISPLAY_NAME, null)
        val initialDestination = if (savedName != null) AuthDestination.Home else AuthDestination.Login
        mutableStateOf(initialDestination)
    }
    var displayName by rememberSaveable {
        mutableStateOf(sharedPrefs.getString(KEY_DISPLAY_NAME, "") ?: "")
    }

    when (destination) {
        AuthDestination.Login -> LoginScreen(
            onLogin = { email ->
                val name = email.substringBefore("@")
                displayName = name
                sharedPrefs.edit { putString(KEY_DISPLAY_NAME, name) }
                destination = AuthDestination.Home
            },
            onNavigateToSignUp = { destination = AuthDestination.SignUp },
            modifier = modifier
        )

        AuthDestination.SignUp -> SignUpScreen(
            onSignUp = { name, _ ->
                displayName = name
                sharedPrefs.edit { putString(KEY_DISPLAY_NAME, name) }
                destination = AuthDestination.Home
            },
            onNavigateToLogin = { destination = AuthDestination.Login },
            modifier = modifier
        )

        AuthDestination.Home -> HomeScreen(
            displayName = displayName,
            onSignOut = {
                displayName = ""
                sharedPrefs.edit { remove(KEY_DISPLAY_NAME) }
                destination = AuthDestination.Login
            },
            modifier = modifier
        )
    }
}
