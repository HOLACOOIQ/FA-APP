package com.fa.promptgen

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fa.promptgen.data.AppViewModel
import com.fa.promptgen.data.PromptCategory
import com.fa.promptgen.ui.screens.SettingsScreen
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FAApp()
                }
            }
        }
    }
}

@Composable
fun FAApp(viewModel: AppViewModel = viewModel()) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<PromptCategory?>(null) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showImageSourceDialog by remember { mutableStateOf(false) }
    var cameraImageUri by remember { mutableStateOf<android.net.Uri?>(null) }

    fun runAnalysis(bitmap: Bitmap) {
        selectedBitmap = bitmap
        selectedCategory?.let { cat -> viewModel.analyzeImage(bitmap, cat) }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, it)
            runAnalysis(bitmap)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let { uri ->
                val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                runAnalysis(bitmap)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createCameraImageUri(context)
            cameraImageUri = uri
            cameraLauncher.launch(uri)
        }
    }

    fun launchCamera() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            val uri = createCameraImageUri(context)
            cameraImageUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var showSettings by remember { mutableStateOf(false) }

    if (showSettings) {
        SettingsScreen(settings = viewModel.settings, onBack = { showSettings = false })
        return
    }

    if (showImageSourceDialog) {
        ImageSourceDialog(
            onDismiss = { showImageSourceDialog = false },
            onPickGallery = {
                showImageSourceDialog = false
                imagePicker.launch("image/*")
            },
            onPickCamera = {
                showImageSourceDialog = false
                launchCamera()
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FA — مولد البرومت الاحترافي",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            IconButton(onClick = { showSettings = true }) {
                Text("⚙️")
            }
        }

        if (viewModel.isLoading) {
            LoadingView()
        } else if (viewModel.promptResult != null) {
            ResultView(
                variants = viewModel.promptResult!!.variants,
                onBack = {
                    viewModel.reset()
                    selectedCategory = null
                    selectedBitmap = null
                }
            )
        } else {
            CategoryGrid(onCategoryClick = { category ->
                selectedCategory = category
                showImageSourceDialog = true
            })
            viewModel.errorMessage?.let {
                Spacer(Modifier.height(12.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** ملف مؤقت داخل cache للتطبيق، يشارك عبر FileProvider حتى تقدر الكاميرا تكتب فيه */
private fun createCameraImageUri(context: android.content.Context): android.net.Uri {
    val imagesDir = File(context.cacheDir, "images").apply { mkdirs() }
    val file = File.createTempFile("camera_", ".jpg", imagesDir)
    return FileProvider.getUriForFile(context, "com.fa.promptgen.fileprovider", file)
}

@Composable
fun ImageSourceDialog(onDismiss: () -> Unit, onPickGallery: () -> Unit, onPickCamera: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر مصدر الصورة") },
        text = { Text("تريد تلتقط صورة جديدة أو تختارها من المعرض؟") },
        confirmButton = {
            TextButton(onClick = onPickCamera) { Text("📷 الكاميرا") }
        },
        dismissButton = {
            TextButton(onClick = onPickGallery) { Text("🖼️ المعرض") }
        }
    )
}

@Composable
fun CategoryGrid(onCategoryClick: (PromptCategory) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(PromptCategory.values().toList()) { category ->
            ElevatedCard(
                onClick = { onCategoryClick(category) },
                modifier = Modifier.fillMaxWidth().height(120.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = category.icon, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(text = category.displayNameAr, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text("جاري تحليل الصورة وتوليد البرومت...", textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun ResultView(variants: List<String>, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) { Text("⬅ رجوع") }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(variants) { prompt ->
                ElevatedCard(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(prompt)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard.setPrimaryClip(ClipData.newPlainText("prompt", prompt))
                        }) {
                            Text("نسخ")
                        }
                    }
                }
            }
        }
    }
}
