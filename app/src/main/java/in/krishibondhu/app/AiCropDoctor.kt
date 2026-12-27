package `in`.krishibondhu.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun AiCropDoctorScreen(languageCode: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val t: (String) -> String = { key -> uiText(languageCode, key) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cropContext by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { selectedUri = uri; capturedBitmap = null; answer = ""; error = "" }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) { capturedBitmap = bitmap; selectedUri = null; answer = ""; error = "" }
    }
    val hasPhoto = selectedUri != null || capturedBitmap != null

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Spa, null, tint = Leaf, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(t("ai_doctor"), style = MaterialTheme.typography.headlineSmall, color = Leaf, fontWeight = FontWeight.Bold)
                Text(t("plant_or_soil"), color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(t("scan_any"), color = Color.DarkGray)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            OutlinedButton(onClick = { gallery.launch("image/*") }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(5.dp)); Text(t("gallery"))
            }
            OutlinedButton(onClick = { camera.launch(null) }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.width(5.dp)); Text(t("camera"))
            }
        }
        when {
            capturedBitmap != null -> Image(capturedBitmap!!.asImageBitmap(), null, modifier = Modifier.fillMaxWidth().height(230.dp), contentScale = ContentScale.Crop)
            selectedUri != null -> AsyncImage(model = selectedUri, contentDescription = null, modifier = Modifier.fillMaxWidth().height(230.dp), contentScale = ContentScale.Crop)
        }
        OutlinedTextField(
            value = cropContext,
            onValueChange = { cropContext = it },
            label = { Text(t("crop_context")) },
            placeholder = { Text(t("crop_context_hint")) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            minLines = 2
        )
        Button(
            onClick = {
                scope.launch {
                    busy = true; error = ""; answer = ""
                    try {
                        answer = analyzeCropPhoto(context, selectedUri, capturedBitmap, languageCode, cropContext)
                    } catch (e: Exception) {
                        error = e.localizedMessage ?: "AI analysis could not be completed."
                    }
                    busy = false
                }
            },
            enabled = hasPhoto && !busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(t("analyze_image"))
        }
        Text(t("ai_disclaimer"), style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
        if (answer.isNotBlank()) {
            Card(Modifier.fillMaxWidth().padding(top = 14.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(t("analysis"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Leaf)
                    Spacer(Modifier.height(8.dp))
                    Text(answer, style = MaterialTheme.typography.bodyLarge, color = Color.DarkGray)
                }
            }
        }
    }
}

private suspend fun analyzeCropPhoto(
    context: Context,
    imageUri: Uri?,
    bitmap: Bitmap?,
    languageCode: String,
    cropContext: String
): String = withContext(Dispatchers.IO) {
    val baseUrl = BuildConfig.AI_API_BASE_URL.trim().trimEnd('/')
    if (baseUrl.isBlank()) error("AI service is not configured yet. Set AI_API_BASE_URL in gradle.properties and deploy ai-server/.")
    val sourceBitmap = bitmap ?: imageUri?.let { uri ->
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) error("Could not read the selected photo.")
        var sampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > 2560) sampleSize *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    } ?: error("Please select a photo first")
    val maxDimension = 1280
    val scale = minOf(1f, maxDimension.toFloat() / maxOf(sourceBitmap.width, sourceBitmap.height).toFloat())
    val scaled = if (scale < 1f) Bitmap.createScaledBitmap(sourceBitmap, (sourceBitmap.width * scale).toInt(), (sourceBitmap.height * scale).toInt(), true) else sourceBitmap
    val bytes = java.io.ByteArrayOutputStream().use { out ->
        scaled.compress(Bitmap.CompressFormat.JPEG, 78, out)
        out.toByteArray()
    }
    val imageBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
    val language = appLanguages.firstOrNull { it.code == languageCode }
    val idToken = FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token
        ?: error("Please sign in again before using AI Crop Doctor.")
    val payload = JSONObject().apply {
        put("imageBase64", imageBase64)
        put("mimeType", "image/jpeg")
        put("languageCode", languageCode)
        put("languageName", language?.englishName ?: "English")
        put("languageNativeName", language?.nativeName ?: "English")
        put("cropContext", cropContext.take(1000))
    }
    val connection = (URL("$baseUrl/api/crop-doctor/analyze").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 20000
        readTimeout = 120000
        doOutput = true
        setRequestProperty("Content-Type", "application/json; charset=utf-8")
        setRequestProperty("Authorization", "Bearer $idToken")
    }
    try {
        connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val status = connection.responseCode
        val body = (if (status in 200..299) connection.inputStream else connection.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (status !in 200..299) {
            val reason = runCatching { JSONObject(body).optString("error") }.getOrNull().orEmpty()
            error(reason.ifBlank { "AI service returned HTTP $status" })
        }
        JSONObject(body).optString("answer").takeIf { it.isNotBlank() } ?: error("AI returned an empty answer")
    } finally {
        connection.disconnect()
    }
}
