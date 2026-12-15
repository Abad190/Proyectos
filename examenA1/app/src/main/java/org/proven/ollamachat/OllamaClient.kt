package org.proven.ollamachat

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object OllamaClient {
    // Emulador -> 10.0.2.2 | Móvil físico -> http://IP_DE_TU_PC:11434
    const val BASE_URL = "http://10.0.2.2:11434"

    // Pon aquí un modelo que tengas (comprueba con `ollama list`)
    const val MODEL = "llama3.2"

    /** POST /api/generate fuera del hilo principal. Devuelve el campo "response". */
    suspend fun generar(prompt: String): String = withContext(Dispatchers.IO) {
        val conn = URL("$BASE_URL/api/generate").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.connectTimeout = 10_000
            conn.readTimeout = 120_000
            conn.doOutput = true

            val body = JSONObject()
                .put("model", MODEL)
                .put("prompt", prompt)
                .put("stream", false)
                .toString()
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code !in 200..299) {
                val detalle = conn.errorStream?.bufferedReader()?.use { it.readText() }
                throw IOException("HTTP $code ${detalle.orEmpty()}")
            }

            val texto = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(texto).getString("response")
        } finally {
            conn.disconnect()
        }
    }
}