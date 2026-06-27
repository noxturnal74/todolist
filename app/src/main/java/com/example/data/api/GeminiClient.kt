package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null,
    val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    val mimeType: String,
    val data: String // Base64 encoded
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val thinkingConfig: GeminiThinkingConfig? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiThinkingConfig(
    val thinkingLevel: String
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent? = null
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val requestAdapter = moshi.adapter(GeminiRequest::class.java)
    private val responseAdapter = moshi.adapter(GeminiResponse::class.java)

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Sends a request to Gemini API and returns the response.
     * @param contents The list of content turns (for multi-turn chat and multimodal files).
     * @param useProModel If true, uses gemini-3.1-pro-preview, otherwise uses gemini-3.5-flash.
     * @param enableHighThinking If true and useProModel is true, enables thinking config with HIGH thinking level.
     * @param systemInstruction Optional system instruction to guide the chatbot.
     */
    suspend fun generateContent(
        contents: List<GeminiContent>,
        useProModel: Boolean = false,
        enableHighThinking: Boolean = false,
        systemInstruction: String? = null
    ): String = withContext(Dispatchers.IO) {
        val modelName = if (useProModel) "gemini-3.1-pro-preview" else "gemini-3.5-flash"
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API Key is missing or default placeholder!")
            return@withContext "Error: Kunci API Gemini belum dikonfigurasi. Silakan atur GEMINI_API_KEY di panel Secrets AI Studio."
        }

        val genConfig = if (useProModel && enableHighThinking) {
            GeminiGenerationConfig(
                thinkingConfig = GeminiThinkingConfig(thinkingLevel = "high")
                // Note: Do not set maxOutputTokens here as mandated by "Enable high thinking" guidelines
            )
        } else {
            null
        }

        val sysInstructionContent = systemInstruction?.let {
            GeminiContent(parts = listOf(GeminiPart(text = it)))
        }

        val geminiRequest = GeminiRequest(
            contents = contents,
            generationConfig = genConfig,
            systemInstruction = sysInstructionContent
        )

        val jsonRequest = requestAdapter.toJson(geminiRequest)
        Log.d(TAG, "Sending request to $modelName: $jsonRequest")

        val requestBody = jsonRequest.toRequestBody("application/json".toMediaType())
        val url = "$BASE_URL$modelName:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                val bodyString = response.body?.string()
                Log.d(TAG, "Response code: ${response.code}, body: $bodyString")

                if (!response.isSuccessful || bodyString == null) {
                    return@withContext "Error: API call failed with code ${response.code}. ${response.message}"
                }

                val geminiResponse = responseAdapter.fromJson(bodyString)
                val textResponse = geminiResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                return@withContext textResponse ?: "Error: Tidak ada balasan teks dari model."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API call", e)
            return@withContext "Error: ${e.message ?: "Koneksi gagal"}"
        }
    }
}
