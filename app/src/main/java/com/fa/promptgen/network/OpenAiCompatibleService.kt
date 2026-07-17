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

/**
 * يخدم أي API متوافق مع صيغة OpenAI Chat Completions مع دعم الصور
 * (image_url بصيغة data URI). يشتغل مع OpenRouter و Hugging Face Router.
 */
object OpenAiCompatibleService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    suspend fun generatePrompts(
        bitmap: Bitmap,
        category: PromptCategory,
        baseUrl: String,
        model: String,
        apiKey: String
    ): List<String> = withContext(Dispatchers.IO) {

        val base64Image = ImageUtils.bitmapToBase64Jpeg(bitmap)
        val dataUri = "data:image/jpeg;base64,$base64Image"

        val contentArray = JSONArray().apply {
            put(JSONObject().apply {
                put("type", "text")
                put("text", PromptFormatting.fullInstruction(category))
            })
            put(JSONObject().apply {
                put("type", "image_url")
                put("image_url", JSONObject().put("url", dataUri))
            })
        }

        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "user")
                put("content", contentArray)
            })
        }

        val bodyJson = JSONObject().apply {
            put("model", model)
            put("messages", messages)
        }

        val requestBody = bodyJson.toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            val bodyStr = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw ApiException(response.code, bodyStr)
            }
            val json = JSONObject(bodyStr)
            val text = json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")

            PromptFormatting.parseVariants(text)
        }
    }

    /** طلب نصي بسيط وسريع، يستخدم فقط للتأكد إن المفتاح والاتصال شغالين */
    suspend fun testConnection(baseUrl: String, model: String, apiKey: String): Boolean =
        withContext(Dispatchers.IO) {
            val messages = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", "Reply with just: OK")
                })
            }
            val bodyJson = JSONObject().apply {
                put("model", model)
                put("messages", messages)
                put("max_tokens", 5)
            }
            val requestBody = bodyJson.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url("$baseUrl/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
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
