package com.fa.promptgen.data

import android.content.Context
import android.content.SharedPreferences

/**
 * تخزين بسيط ودائم للإعدادات على الجهاز (يبقى بعد إغلاق التطبيق).
 * كل مزود عنده مفتاح API خاص فيه محفوظ بشكل منفصل، حتى تقدر تبدل
 * بينهم بدون ما تدخل المفتاح كل مرة.
 */
class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("fa_settings", Context.MODE_PRIVATE)

    var selectedProvider: AIProvider
        get() = AIProvider.valueOf(
            prefs.getString(KEY_SELECTED_PROVIDER, AIProvider.OPENROUTER.name)!!
        )
        set(value) = prefs.edit().putString(KEY_SELECTED_PROVIDER, value.name).apply()

    fun getApiKey(provider: AIProvider): String =
        prefs.getString(apiKeyPrefsKey(provider), "") ?: ""

    fun setApiKey(provider: AIProvider, key: String) {
        prefs.edit().putString(apiKeyPrefsKey(provider), key).apply()
    }

    var ollamaEndpoint: String
        get() = prefs.getString(KEY_OLLAMA_ENDPOINT, "http://localhost:11434") ?: ""
        set(value) = prefs.edit().putString(KEY_OLLAMA_ENDPOINT, value).apply()

    private fun apiKeyPrefsKey(provider: AIProvider) = "api_key_${provider.name}"

    companion object {
        private const val KEY_SELECTED_PROVIDER = "selected_provider"
        private const val KEY_OLLAMA_ENDPOINT = "ollama_endpoint"
    }
}
