package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaRecorder
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.theme.*
import com.example.ui.components.FormattedResponseText
import com.example.viewmodel.ChatMessage
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MessageSender
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    val isHighThinking by viewModel.isHighThinking.collectAsStateWithLifecycle()
    val isAnalyzingImage by viewModel.isAnalyzingImage.collectAsStateWithLifecycle()
    val isTranscribingAudio by viewModel.isTranscribingAudio.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Image analysis states
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageBase64 by remember { mutableStateOf<String?>(null) }

    // Audio recording states
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var audioFile by remember { mutableStateOf<File?>(null) }
    var recordingDuration by remember { mutableStateOf(0) }

    // Auto Scroll to bottom when messages list size changes
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    // Audio recording timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDuration = 0
            while (isRecording) {
                kotlinx.coroutines.delay(1000)
                recordingDuration++
            }
        }
    }

    // Audio permission launcher
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Trigger audio recording start
            startRecording(context, onStarted = { recorder, file ->
                mediaRecorder = recorder
                audioFile = file
                isRecording = true
            }, onError = { err ->
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
            })
        } else {
            Toast.makeText(context, "Izin perekaman mikrofon ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            selectedImageBase64 = convertUriToBase64(context, uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Asisten Produktivitas AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (isHighThinking) "Mode Berpikir Tinggi Aktif 🧠" else "Model Cepat & Responsif ⚡",
                            fontSize = 11.sp,
                            color = if (isHighThinking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    // High Thinking Mode Toggle
                    IconButton(
                        onClick = { viewModel.toggleHighThinking() },
                        modifier = Modifier.testTag("toggle_thinking_mode")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Toggle Berpikir Tinggi",
                            tint = if (isHighThinking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                    // Clear chat button
                    IconButton(
                        onClick = { viewModel.clearChat() },
                        modifier = Modifier.testTag("clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Hapus Percakapan",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.ime)
        ) {
            // Chat messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
            ) {
                items(chatMessages) { message ->
                    ChatMessageItem(message = message)
                }

                if (chatLoading) {
                    item {
                        AiLoadingIndicator()
                    }
                }
            }

            // Expandable Recording Overlay Banner
            AnimatedVisibility(
                visible = isRecording,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Red.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Merekam suara... ${formatDuration(recordingDuration)}",
                                color = Color.Red,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }

                        IconButton(
                            onClick = {
                                stopRecording(mediaRecorder, audioFile, onStopped = { file ->
                                    isRecording = false
                                    mediaRecorder = null
                                    
                                    // Start transcribing!
                                    val base64Audio = fileToBase64(file)
                                    if (base64Audio != null) {
                                        viewModel.addSystemMessage("Mengirim audio ke Gemini untuk transkripsi...")
                                        viewModel.transcribeVoiceRecording(base64Audio) { transcription ->
                                            viewModel.addSystemMessage("Transkripsi Selesai: \"$transcription\"")
                                            inputText = if (inputText.isEmpty()) transcription else "$inputText $transcription"
                                        }
                                    } else {
                                        Toast.makeText(context, "Gagal memproses file audio", Toast.LENGTH_SHORT).show()
                                    }
                                })
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Red)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Berhenti Rekam", tint = Color.White)
                        }
                    }
                }
            }

            // Image Thumbnail attachment preview
            AnimatedVisibility(
                visible = selectedImageUri != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .shadow(2.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected image preview",
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gambar terlampir (Membaca dengan Gemini Pro) 📷",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Ketik instruksi di bawah lalu kirim untuk menganalisis gambar.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                        IconButton(
                            onClick = {
                                selectedImageUri = null
                                selectedImageBase64 = null
                            }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus Lampiran")
                        }
                    }
                }
            }

            // Bottom Input Row Section (Super polished, floating effect)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Image Pick Button
                    IconButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.testTag("button_attach_image")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Lampirkan Gambar",
                            tint = AppleTeal
                        )
                    }

                    // 2. Microphone Audio Record Toggle
                    IconButton(
                        onClick = {
                            if (isRecording) {
                                // Stop and process
                                stopRecording(mediaRecorder, audioFile, onStopped = { file ->
                                    isRecording = false
                                    mediaRecorder = null
                                    
                                    val base64Audio = fileToBase64(file)
                                    if (base64Audio != null) {
                                        viewModel.addSystemMessage("Mengirim audio ke Gemini untuk transkripsi...")
                                        viewModel.transcribeVoiceRecording(base64Audio) { transcription ->
                                            viewModel.addSystemMessage("Transkripsi Selesai: \"$transcription\"")
                                            inputText = if (inputText.isEmpty()) transcription else "$inputText $transcription"
                                        }
                                    }
                                })
                            } else {
                                // Request permission first
                                val micPermission = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                )
                                if (micPermission == PackageManager.PERMISSION_GRANTED) {
                                    startRecording(context, onStarted = { recorder, file ->
                                        mediaRecorder = recorder
                                        audioFile = file
                                        isRecording = true
                                    }, onError = { err ->
                                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                    })
                                } else {
                                    requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier.testTag("button_voice_record")
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Rekam Suara",
                            tint = if (isRecording) Color.Red else AppleTeal
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // 3. Main Message Input
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (selectedImageUri != null) "Tanya tentang gambar..." else "Ketik pesan Anda...",
                                fontSize = 14.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // 4. Send button
                    IconButton(
                        onClick = {
                            val prompt = inputText.trim()
                            val base64Img = selectedImageBase64

                            if (prompt.isNotEmpty() || base64Img != null) {
                                if (base64Img != null) {
                                    val safePrompt = if (prompt.isEmpty()) "Analisis gambar ini dan buat daftar tugas jika ada" else prompt
                                    viewModel.addSystemMessage("Mengunggah dan menganalisis foto...")
                                    viewModel.analyzeTaskImage(base64Img, safePrompt) { analysis ->
                                        viewModel.sendMessageToAi("Berikut analisis gambar yang saya kirim:\n$analysis")
                                    }
                                    // Clear attachments
                                    selectedImageUri = null
                                    selectedImageBase64 = null
                                } else {
                                    viewModel.sendMessageToAi(prompt)
                                }
                                inputText = ""
                            }
                        },
                        enabled = inputText.trim().isNotEmpty() || selectedImageBase64 != null,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (inputText.trim().isNotEmpty() || selectedImageBase64 != null) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.3f)
                            )
                            .testTag("button_send_message")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatMessageItem(message: ChatMessage) {
    val isUser = message.sender == MessageSender.USER
    val isSystem = message.sender == MessageSender.SYSTEM

    if (isSystem) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message.text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = AppleTeal,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppleTeal.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                textAlign = TextAlign.Center
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
        ) {
            if (!isUser) {
                // AI Avatar Icon
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .align(Alignment.Top),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🧠", fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
            ) {
                Card(
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .widthIn(max = 280.dp)
                        .shadow(1.dp, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (isUser) {
                            Text(
                                text = message.text,
                                color = Color.White,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Normal
                            )
                        } else {
                            FormattedResponseText(
                                text = message.text,
                                textColor = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
                
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
                )
            }

            if (isUser) {
                Spacer(modifier = Modifier.width(8.dp))
                // User Avatar Icon
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AppleTeal.copy(alpha = 0.15f))
                        .align(Alignment.Top),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "👤", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun AiLoadingIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🧠", fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.shadow(1.dp, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Asisten sedang berpikir...",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// Helpers for Uri and file Base64 conversions
private fun convertUriToBase64(context: Context, uri: Uri): String? {
    return try {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        
        // Scale down to prevent out of memory and stay within safe token sizes
        val scaledBitmap = scaleBitmapDown(bitmap, 800)
        
        val outputStream = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val bytes = outputStream.toByteArray()
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val originalWidth = bitmap.width
    val originalHeight = bitmap.height
    var newWidth = originalWidth
    var newHeight = originalHeight

    if (originalWidth > originalHeight) {
        if (originalWidth > maxDimension) {
            newWidth = maxDimension
            newHeight = (newWidth * originalHeight) / originalWidth
        }
    } else {
        if (originalHeight > maxDimension) {
            newHeight = maxDimension
            newWidth = (newHeight * originalWidth) / originalHeight
        }
    }
    return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
}

private fun fileToBase64(file: File): String? {
    return try {
        val bytes = file.readBytes()
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun startRecording(
    context: Context,
    onStarted: (MediaRecorder, File) -> Unit,
    onError: (String) -> Unit
) {
    try {
        val file = File(context.cacheDir, "sehari_hari_record.m4a")
        if (file.exists()) {
            file.delete()
        }

        val recorder = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        onStarted(recorder, file)
    } catch (e: Exception) {
        onError("Gagal memulai perekaman mikrofon: ${e.message}")
    }
}

private fun stopRecording(
    recorder: MediaRecorder?,
    file: File?,
    onStopped: (File) -> Unit
) {
    try {
        recorder?.apply {
            stop()
            release()
        }
        if (file != null) {
            onStopped(file)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}
