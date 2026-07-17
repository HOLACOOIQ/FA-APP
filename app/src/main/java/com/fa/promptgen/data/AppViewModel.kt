package com.fa.promptgen.data

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fa.promptgen.network.AIProviderRepository
import com.fa.promptgen.network.ErrorMapper
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    val settings = SettingsStore(application)

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var promptResult by mutableStateOf<PromptResult?>(null)
        private set

    fun analyzeImage(bitmap: Bitmap, category: PromptCategory) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            promptResult = null
            try {
                val variants = AIProviderRepository.generatePrompts(bitmap, category, settings)
                promptResult = PromptResult(category, variants)
            } catch (e: Exception) {
                errorMessage = ErrorMapper.friendlyMessage(e, settings.selectedProvider.displayNameAr)
            } finally {
                isLoading = false
            }
        }
    }

    fun reset() {
        promptResult = null
        errorMessage = null
        isLoading = false
    }
}
