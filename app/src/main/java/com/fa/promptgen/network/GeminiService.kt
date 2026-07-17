package com.fa.promptgen.network

import android.graphics.Bitmap
import com.fa.promptgen.data.PromptCategory
import com.fa.promptgen.data.PromptFormatting
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

object GeminiService {

    suspend fun generatePrompts(bitmap: Bitmap, category: PromptCategory, apiKey: String): List<String> {
        val model = GenerativeModel(modelName = "gemini-2.0-flash", apiKey = apiKey)

        val inputContent = content {
            image(bitmap)
            text(PromptFormatting.fullInstruction(category))
        }

        val response = model.generateContent(inputContent)
        return PromptFormatting.parseVariants(response.text ?: "")
    }

    suspend fun testConnection(apiKey: String): Boolean {
        val model = GenerativeModel(modelName = "gemini-2.0-flash", apiKey = apiKey)
        val response = model.generateContent(content { text("Reply with just: OK") })
        return !response.text.isNullOrBlank()
    }
}
