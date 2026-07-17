package com.fa.promptgen.network

import android.graphics.Bitmap
import com.fa.promptgen.data.AIProvider
import com.fa.promptgen.data.PromptCategory
import com.fa.promptgen.data.SettingsStore

object AIProviderRepository {

    suspend fun generatePrompts(
        bitmap: Bitmap,
        category: PromptCategory,
        settings: SettingsStore
    ): List<String> {
        val provider = settings.selectedProvider

        return when (provider) {
            AIProvider.GEMINI -> GeminiService.generatePrompts(
                bitmap, category, apiKey = requireApiKey(settings, provider)
            )

            AIProvider.OPENROUTER -> OpenAiCompatibleService.generatePrompts(
                bitmap, category,
                baseUrl = "https://openrouter.ai/api/v1",
                model = provider.defaultModel,
                apiKey = requireApiKey(settings, provider)
            )

            AIProvider.HUGGINGFACE -> OpenAiCompatibleService.generatePrompts(
                bitmap, category,
                baseUrl = "https://router.huggingface.co/v1",
                model = provider.defaultModel,
                apiKey = requireApiKey(settings, provider)
            )

            AIProvider.OLLAMA_SELF_HOSTED -> OllamaService.generatePrompts(
                bitmap, category,
                endpoint = settings.ollamaEndpoint,
                model = provider.defaultModel
            )
        }
    }

    private fun requireApiKey(settings: SettingsStore, provider: AIProvider): String {
        val key = settings.getApiKey(provider)
        if (key.isBlank()) {
            throw Exception("لازم تدخل مفتاح API لمزود ${provider.displayNameAr} من شاشة الإعدادات أول")
        }
        return key
    }

    /** فحص اتصال خفيف وسريع لمزود معيّن، يستخدم بزر "اختبار الاتصال" بالإعدادات */
    suspend fun testConnection(provider: AIProvider, settings: SettingsStore): Boolean =
        when (provider) {
            AIProvider.GEMINI -> GeminiService.testConnection(requireApiKey(settings, provider))

            AIProvider.OPENROUTER -> OpenAiCompatibleService.testConnection(
                baseUrl = "https://openrouter.ai/api/v1",
                model = provider.defaultModel,
                apiKey = requireApiKey(settings, provider)
            )

            AIProvider.HUGGINGFACE -> OpenAiCompatibleService.testConnection(
                baseUrl = "https://router.huggingface.co/v1",
                model = provider.defaultModel,
                apiKey = requireApiKey(settings, provider)
            )

            AIProvider.OLLAMA_SELF_HOSTED -> OllamaService.testConnection(
                endpoint = settings.ollamaEndpoint,
                model = provider.defaultModel
            )
        }
}
