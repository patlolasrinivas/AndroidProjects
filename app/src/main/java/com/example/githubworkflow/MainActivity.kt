package com.example.githubworkflow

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.githubworkflow.ui.auth.AuthDestination
import com.example.githubworkflow.ui.auth.HomeScreen
import com.example.githubworkflow.ui.auth.LoginScreen
import com.example.githubworkflow.ui.auth.SignUpScreen
import com.example.githubworkflow.ui.theme.GithubWorkflowTheme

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
    var destination by rememberSaveable { mutableStateOf(AuthDestination.Login) }
    var displayName by rememberSaveable { mutableStateOf("") }

    when (destination) {
        AuthDestination.Login -> LoginScreen(
            onLogin = { email ->
                displayName = email.substringBefore("@")
                destination = AuthDestination.Home
            },
            onNavigateToSignUp = { destination = AuthDestination.SignUp },
            modifier = modifier
        )

        AuthDestination.SignUp -> SignUpScreen(
            onSignUp = { name, _ ->
                displayName = name
                destination = AuthDestination.Home
            },
            onNavigateToLogin = { destination = AuthDestination.Login },
            modifier = modifier
        )

        AuthDestination.Home -> HomeScreen(
            displayName = displayName,
            onSignOut = {
                displayName = ""
                destination = AuthDestination.Login
            },
            modifier = modifier
        )
    }
}
