package com.fa.promptgen.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.fa.promptgen.data.AIProvider
import com.fa.promptgen.data.SettingsStore
import com.fa.promptgen.network.AIProviderRepository
import com.fa.promptgen.network.ErrorMapper
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(settings: SettingsStore, onBack: () -> Unit) {
    var selected by remember { mutableStateOf(settings.selectedProvider) }

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        TextButton(onClick = onBack) { Text("⬅ رجوع") }

        Text(
            text = "اختر مزوّد الذكاء الاصطناعي",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(AIProvider.values().toList()) { provider ->
                ProviderCard(
                    provider = provider,
                    isSelected = selected == provider,
                    currentApiKey = settings.getApiKey(provider),
                    currentEndpoint = settings.ollamaEndpoint,
                    onSelect = {
                        selected = provider
                        settings.selectedProvider = provider
                    },
                    onApiKeyChange = { newKey -> settings.setApiKey(provider, newKey) },
                    onEndpointChange = { newEndpoint -> settings.ollamaEndpoint = newEndpoint },
                    settings = settings
                )
            }
        }
    }
}

private enum class TestState { IDLE, TESTING, SUCCESS, FAILED }

@Composable
private fun ProviderCard(
    provider: AIProvider,
    isSelected: Boolean,
    currentApiKey: String,
    currentEndpoint: String,
    onSelect: () -> Unit,
    onApiKeyChange: (String) -> Unit,
    onEndpointChange: (String) -> Unit,
    settings: SettingsStore
) {
    var apiKeyField by remember(provider) { mutableStateOf(currentApiKey) }
    var endpointField by remember(provider) { mutableStateOf(currentEndpoint) }
    var testState by remember(provider) { mutableStateOf(TestState.IDLE) }
    var testErrorMsg by remember(provider) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = isSelected, onClick = onSelect)
                Spacer(Modifier.width(8.dp))
                Text(provider.displayNameAr, style = MaterialTheme.typography.titleMedium)
            }

            Text(
                text = provider.infoAr,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 40.dp, top = 4.dp)
            )

            if (provider.needsApiKey) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiKeyField,
                    onValueChange = {
                        apiKeyField = it
                        onApiKeyChange(it)
                        testState = TestState.IDLE
                    },
                    label = { Text("مفتاح API") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().padding(start = 40.dp),
                    singleLine = true
                )
            }

            if (provider.needsCustomEndpoint) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = endpointField,
                    onValueChange = {
                        endpointField = it
                        onEndpointChange(it)
                        testState = TestState.IDLE
                    },
                    label = { Text("رابط السيرفر (مثال: http://192.168.1.5:11434)") },
                    modifier = Modifier.fillMaxWidth().padding(start = 40.dp),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.padding(start = 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    enabled = testState != TestState.TESTING,
                    onClick = {
                        scope.launch {
                            testState = TestState.TESTING
                            testErrorMsg = null
                            try {
                                AIProviderRepository.testConnection(provider, settings)
                                testState = TestState.SUCCESS
                            } catch (e: Exception) {
                                testState = TestState.FAILED
                                testErrorMsg = ErrorMapper.friendlyMessage(e, provider.displayNameAr)
                            }
                        }
                    }
                ) {
                    Text("اختبار الاتصال")
                }
                Spacer(Modifier.width(10.dp))
                when (testState) {
                    TestState.TESTING -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    TestState.SUCCESS -> Text("✅ شغال", color = MaterialTheme.colorScheme.primary)
                    TestState.FAILED -> Text("❌ فشل", color = MaterialTheme.colorScheme.error)
                    TestState.IDLE -> {}
                }
            }
            testErrorMsg?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 40.dp, top = 4.dp)
                )
            }
        }
    }
}
