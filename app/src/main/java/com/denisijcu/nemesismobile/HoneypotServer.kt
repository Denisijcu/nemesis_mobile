package com.denisijcu.nemesismobile



import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ServerSocket
import java.net.Socket

class HoneypotServer(private val onTrafficCaptured: (String, String) -> Unit) {

    private var serverSocket: ServerSocket? = null
    private var isRunning = false

    // Inicia la trampa en el puerto 8080
    suspend fun startServer() = withContext(Dispatchers.IO) {
        try {
            serverSocket = ServerSocket(8080)
            isRunning = true

            while (isRunning) {
                // Aquí el código se pausa esperando que ALGUIEN REAL se conecte
                val clientSocket = serverSocket?.accept()
                clientSocket?.let { socket ->
                    handleConnection(socket)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleConnection(socket: Socket) {
        try {
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val ipOrigen = socket.inetAddress.hostAddress ?: "Unknown"

            // Leemos la primera línea del ataque (Ej: "GET /admin HTTP/1.1")
            val requestLine = reader.readLine() ?: ""
            // 👇👇 AGREGA ESTE FILTRO AQUÍ 👇👇
            if (requestLine.contains("favicon.ico")) {
                socket.close()
                return // ¡Abortar misión! Ignoramos esta petición basura.
            }
            // 👆👆 FIN DEL FILTRO 👆👆

            // Leemos headers interesantes (User-Agent, etc)
            var headers = ""
            var line = reader.readLine()
            while (!line.isNullOrEmpty()) {
                headers += "$line\n"
                line = reader.readLine()
            }

            val fullPayload = "$requestLine\n$headers"

            // 🔥 ¡CAPTURADO! Enviamos esto a la UI para que se lo mande a la Bestia
            onTrafficCaptured(ipOrigen, fullPayload)

            // Respondemos algo falso para confundir al atacante
            val output = socket.getOutputStream()
            val fakeResponse = "HTTP/1.1 403 Forbidden\r\nContent-Type: text/plain\r\n\r\nACCESS DENIED BY NEMESIS\r\n"
            output.write(fakeResponse.toByteArray())
            output.flush()

            socket.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopServer() {
        isRunning = false
        serverSocket?.close()
    }
}