package com.fa.promptgen.network

import android.graphics.Bitmap
import com.fa.promptgen.data.PromptCategory
import com.fa.promptgen.data.PromptFormatting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object OllamaService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    suspend fun generatePrompts(
        bitmap: Bitmap,
        category: PromptCategory,
        endpoint: String,
        model: String
    ): List<String> = withContext(Dispatchers.IO) {

        val base64Image = ImageUtils.bitmapToBase64Jpeg(bitmap)

        val bodyJson = JSONObject().apply {
            put("model", model)
            put("prompt", PromptFormatting.fullInstruction(category))
            put("images", JSONArray().put(base64Image))
            put("stream", false)
        }

        val requestBody = bodyJson.toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val cleanEndpoint = endpoint.trimEnd('/')
        val request = Request.Builder()
            .url("$cleanEndpoint/api/generate")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw ApiException(response.code, bodyStr)
            }
            val json = JSONObject(bodyStr)
            val text = json.optString("response", "")
            PromptFormatting.parseVariants(text)
        }
    }

    /** يتأكد إن السيرفر يرد، بدون إرسال صورة (فحص خفيف وسريع) */
    suspend fun testConnection(endpoint: String, model: String): Boolean =
        withContext(Dispatchers.IO) {
            val bodyJson = JSONObject().apply {
                put("model", model)
                put("prompt", "Reply with just: OK")
                put("stream", false)
            }
            val requestBody = bodyJson.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val cleanEndpoint = endpoint.trimEnd('/')
            val request = Request.Builder()
                .url("$cleanEndpoint/api/generate")
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw ApiException(response.code, bodyStr)
                true
            }
        }
}
