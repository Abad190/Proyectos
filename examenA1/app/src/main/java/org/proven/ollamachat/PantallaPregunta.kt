package org.proven.ollamachat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaPregunta(viewModel: OllamaViewModel) {
    val estado by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = estado.pregunta,
            onValueChange = viewModel::onPreguntaChange,
            label = { Text("Pregunta") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = viewModel::preguntar,
            enabled = !estado.carregant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pregunta")
        }

        when {
            estado.carregant -> Text("Pensant...")
            estado.error != null -> Text(
                text = estado.error!!,
                color = MaterialTheme.colorScheme.error
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(estado.resposta)
            }
        }

        // Opcional: historial
        if (estado.historial.isNotEmpty()) {
            HorizontalDivider()
            Text("Historial", style = MaterialTheme.typography.titleMedium)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.historial) { m ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(m.pregunta, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(m.resposta)
                        }
                    }
                }
            }
        }
    }
}