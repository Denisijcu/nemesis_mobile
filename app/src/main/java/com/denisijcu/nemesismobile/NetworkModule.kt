package com.denisijcu.nemesismobile

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// --- 1. MODELOS DE DATOS ---

// Respuesta del estado del servidor (/status)
data class ServerResponse(
    val status: String,
    val threats: Int,
    val message: String
)
// 1. La respuesta del Agente
data class AgentReportResponse(
    val status: String,
    val report: String,
    val agent: String
)
// Lo que enviamos desde el móvil para analizar (/api/analyze_traffic)
data class MobileTrafficData(
    val ip: String,
    val payload: String // El texto malicioso o URL
)

// Lo que responde la Bestia tras el análisis
data class AnalysisResponse(
    val status: String,
    val verdict: String, // "SAFE" o "THREAT"
    val confidence: Double,
    val type: String,
    val evidence_hash: String? = null
)

// --- 2. LA INTERFAZ DE COMANDOS ---

interface NemesisApi {
    // Verificar si el servidor está vivo
    @GET("/status")
    suspend fun getServerStatus(): ServerResponse

    // ESTA ES LA LÍNEA NUEVA QUE TE FALTABA 👇
    // Enviar el ataque para análisis
    @POST("/api/analyze_traffic")
    suspend fun analyzeTraffic(@Body data: MobileTrafficData): AnalysisResponse

    @POST("/api/tactical_analysis")
    suspend fun askAgent(@Body data: MobileTrafficData): AgentReportResponse
}

// --- 3. EL CLIENTE RETROFIT (SINGLETON) ---

object RetrofitClient {
    private var retrofit: Retrofit? = null
    private var currentUrl: String = ""

    // Esta función obtiene la API, creando una nueva si la URL cambió
    fun getApi(baseUrl: String): NemesisApi {
        // Aseguramos que la URL termine en "/" (Retrofit lo exige)
        val safeUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        // Si no existe, o la URL cambió, reconstruimos el cliente
        if (retrofit == null || currentUrl != safeUrl) {
            currentUrl = safeUrl
            retrofit = Retrofit.Builder()
                .baseUrl(safeUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(NemesisApi::class.java)
    }
}