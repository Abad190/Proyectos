package org.proven.ollamachat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Mensaje(val pregunta: String, val resposta: String)

data class UiState(
    val pregunta: String = "",
    val resposta: String = "",
    val carregant: Boolean = false,
    val error: String? = null,
    val historial: List<Mensaje> = emptyList() // opcional
)

class OllamaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun onPreguntaChange(nueva: String) {
        _uiState.update { it.copy(pregunta = nueva) }
    }

    fun preguntar() {
        val pregunta = _uiState.value.pregunta.trim()
        if (pregunta.isEmpty() || _uiState.value.carregant) return

        _uiState.update { it.copy(carregant = true, error = null, resposta = "") }

        viewModelScope.launch {
            try {
                val resposta = OllamaClient.generar(pregunta)
                _uiState.update {
                    it.copy(
                        carregant = false,
                        resposta = resposta,
                        historial = listOf(Mensaje(pregunta, resposta)) + it.historial
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        carregant = false,
                        error = "No s'ha pogut connectar: ${e.message ?: e.javaClass.simpleName}"
                    )
                }
            }
        }
    }
}