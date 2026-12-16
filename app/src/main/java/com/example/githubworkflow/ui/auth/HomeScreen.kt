package com.example.githubworkflow.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.githubworkflow.R
import com.example.githubworkflow.ui.theme.GithubWorkflowTheme

@Composable
fun HomeScreen(
    displayName: String,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val welcomeText = if (displayName.isNotBlank()) {
        stringResource(R.string.home_welcome, displayName)
    } else {
        stringResource(R.string.home_welcome, "User")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = welcomeText,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(stringResource(R.string.sign_out_button))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    GithubWorkflowTheme {
        HomeScreen(
            displayName = "Alex",
            onSignOut = {},
        )
    }
}
