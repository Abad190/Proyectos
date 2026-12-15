package org.proven.ollamachat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import org.proven.ollamachat.ui.theme.OllamaChatTheme

class MainActivity : ComponentActivity() {

    private val viewModel: OllamaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OllamaChatTheme {
                Surface { PantallaPregunta(viewModel) }
            }
        }
    }
}