package com.facestyle.analyzer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.PointF
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.face.FaceDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Ink = Color(0xFF0B1020)
private val Panel = Color(0xFF151D31)
private val Accent = Color(0xFF83E7D2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FaceStyleApp(this) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FaceStyleApp(activity: ComponentActivity) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var result by remember { mutableStateOf<FaceAnalysis?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val analyzer = remember { FaceAnalyzer(activity) }

    DisposableEffect(Unit) { onDispose { analyzer.close() } }

    fun analyze(uri: Uri) {
        scope.launch {
            busy = true; error = null; result = null
            try {
                val loaded = withContext(Dispatchers.IO) {
                    activity.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                } ?: throw IllegalArgumentException("Could not open that image.")
                bitmap = loaded
                result = withContext(Dispatchers.Default) { analyzer.analyze(loaded) }
            } catch (t: Exception) {
                error = t.message ?: "Analysis failed. Please try another photo."
            } finally { busy = false }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) analyze(uri)
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Accent, secondary = Color(0xFFB7A5FF), background = Ink,
        surface = Panel, onSurface = Color(0xFFEAF0FF)
    )) {
        Scaffold(containerColor = Ink, topBar = {
            TopAppBar(
                title = { Column { Text("FACE / STYLE", fontWeight = FontWeight.Black); Text("PERSONAL STYLE LAB", style = MaterialTheme.typography.labelSmall, color = Accent) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink, titleContentColor = Color.White)
            )
        }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Understand your features.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("A private, photo-based style report with facial landmarks and haircut ideas.", color = Color.LightGray)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { picker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(8.dp)); Text("Choose photo")
                        }
                        OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.AddAPhoto, null); Spacer(Modifier.width(8.dp)); Text("Scan photo")
                        }
                    }
                }
                if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Mapping facial landmarks…", color = Accent) }
                error?.let { msg -> item { Text(msg, color = MaterialTheme.colorScheme.error) } }
                bitmap?.let { photo ->
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                            Box(Modifier.fillMaxWidth().heightIn(min = 280.dp), contentAlignment = Alignment.Center) {
                                Image(photo.asImageBitmap(), contentDescription = "Selected face photo", modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp))
                                result?.let { analysis ->
                                    LandmarkOverlay(analysis.landmarkPoints, photo.width, photo.height, Modifier.fillMaxWidth().heightIn(max = 440.dp))
                                }
                            }
                        }
                    }
                }
                result?.let { analysis ->
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("YOUR FACE PROFILE", color = Accent, style = MaterialTheme.typography.labelLarge)
                                Text(analysis.shape.shape.displayName, color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                Text(analysis.shape.note, color = Color.LightGray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Style presentation score", color = Color.White, modifier = Modifier.weight(1f))
                                    Text("${analysis.styleScore}/100", color = Accent, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Text("Experimental score based on analysis availability; not an attractiveness rating.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("STYLE DIRECTIONS", color = Accent, fontWeight = FontWeight.Bold)
                                analysis.recommendations.forEachIndexed { index, tip ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text("0${index + 1}", color = Accent, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(12.dp)); Text(tip, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("WHAT THIS SCAN CAN'T TELL", color = Color(0xFFFFD28A), fontWeight = FontWeight.Bold)
                                analysis.limitations.forEach { Text("• $it", color = Color.LightGray, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Face, null, tint = Accent)
                        Spacer(Modifier.width(8.dp))
                        Text("Photos are processed on-device and are not uploaded by this starter app.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    Text("For best results: use a clear, front-facing image, even lighting, a neutral expression, and keep hair away from the face.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun LandmarkOverlay(points: List<PointF>, imageWidth: Int, imageHeight: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (imageWidth <= 0 || imageHeight <= 0) return@Canvas
        val scale = minOf(size.width / imageWidth, size.height / imageHeight)
        val drawnWidth = imageWidth * scale
        val drawnHeight = imageHeight * scale
        val left = (size.width - drawnWidth) / 2f
        val top = (size.height - drawnHeight) / 2f
        points.forEach { point ->
            val x = left + point.x * scale
            val y = top + point.y * scale
            drawCircle(color = Accent.copy(alpha = 0.85f), radius = 3.1.dp.toPx(), center = Offset(x, y))
        }
    }
}
