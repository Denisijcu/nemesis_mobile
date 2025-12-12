package com.denisijcu.nemesismobile


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

object ScannerUtil {

    // Función suspendida para no bloquear la UI
    suspend fun scanLocalNetwork(): List<String> = withContext(Dispatchers.IO) {
        val activeDevices = mutableListOf<String>()
        val subnet = "192.168.1" // OJO: Esto idealmente se detecta dinámicamente, para MVP lo fijamos.

        // Escaneamos del 1 al 20 (Para prueba rápida, escanear 255 tarda mucho)
        for (i in 1..20) {
            val host = "$subnet.$i"
            try {
                val address = InetAddress.getByName(host)
                // isReachable intenta un Ping o conexión al puerto 7 (Echo)
                if (address.isReachable(200)) {
                    activeDevices.add("$host [ONLINE] - ${address.hostName}")
                }
            } catch (e: Exception) {
                // Ignorar errores de conexión
            }
        }
        return@withContext activeDevices
    }
}