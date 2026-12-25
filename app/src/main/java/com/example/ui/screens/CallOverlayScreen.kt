package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.CallSession
import com.example.data.PublicProfile
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.theme.DarkDlackPalette
import com.example.ui.i18n.isEnglish
import com.example.ui.i18n.tr
import com.example.ui.theme.LocalDlackColors
import kotlinx.coroutines.delay

@Composable
fun CallOverlayScreen(
    call: CallSession,
    currentUserId: String,
    profiles: List<PublicProfile>,
    onEndCall: (Long) -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val en = isEnglish
    val isVideo = call.callType == "video"
    val isPreview = call.status == "preview"
    val otherUid = if (call.callerId == currentUserId) call.receiverId else call.callerId
    val otherName = if (call.callerId == currentUserId) call.receiverName else call.callerName
    val otherInitial = if (call.callerId == currentUserId) call.receiverInitial else call.callerInitial
    val otherProfile = remember(profiles, otherUid) {
        profiles.firstOrNull { it.userId == otherUid }
    }

    var micMuted by remember { mutableStateOf(false) }
    var speakerOn by remember { mutableStateOf(isVideo) }
    var cameraEnabled by remember { mutableStateOf(isVideo) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var flipCount by remember { mutableLongStateOf(0L) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    val switchRotation by animateFloatAsState(
        targetValue = (flipCount * 180f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "cameraFlipRotation",
    )

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasAudioPermission = results[Manifest.permission.RECORD_AUDIO] ?: hasAudioPermission
        hasCameraPermission = results[Manifest.permission.CAMERA] ?: hasCameraPermission
    }

    LaunchedEffect(call.id) {
        val needed = buildList {
            if (!hasAudioPermission) add(Manifest.permission.RECORD_AUDIO)
            if (isVideo && !hasCameraPermission) add(Manifest.permission.CAMERA)
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    // Apply real speakerphone / mic mute audio settings safely
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    DisposableEffect(audioManager) {
        val previousMode = audioManager?.mode ?: AudioManager.MODE_NORMAL
        try {
            audioManager?.mode = AudioManager.MODE_IN_COMMUNICATION
        } catch (_: SecurityException) {
        }
        onDispose {
            try {
                audioManager?.isMicrophoneMute = false
                @Suppress("DEPRECATION")
                audioManager?.isSpeakerphoneOn = false
                audioManager?.mode = previousMode
            } catch (_: SecurityException) {
            }
        }
    }
    LaunchedEffect(speakerOn, micMuted) {
        try {
            @Suppress("DEPRECATION")
            audioManager?.isSpeakerphoneOn = speakerOn
            audioManager?.isMicrophoneMute = micMuted
        } catch (_: SecurityException) {
        }
    }

    // Run duration timer only when call is live/active
    LaunchedEffect(call.status) {
        if (call.status == "active") {
            while (true) {
                delay(1000L)
                elapsedSeconds += 1L
            }
        }
    }

    BackHandler { onEndCall(elapsedSeconds) }

    val formattedTime = remember(elapsedSeconds) {
        val m = elapsedSeconds / 60
        val s = elapsedSeconds % 60
        String.format("%02d:%02d", m, s)
    }

    val statusText = when (call.status) {
        "active" -> formattedTime
        "preview" -> if (isVideo) tr("معاينة الكاميرا والميكروفون", "Camera & mic preview") else tr("معاينة المكالمة الصوتية", "Audio call preview")
        else -> if (call.callerId == currentUserId) tr("جاري الاتصال...", "Calling...") else tr("مكالمة واردة...", "Incoming call...")
    }

    // Bind & cleanly switch CameraX whenever useFrontCamera, cameraEnabled, or permission changes
    LaunchedEffect(isVideo, cameraEnabled, hasCameraPermission, useFrontCamera, lifecycleOwner) {
        if (!isVideo || !cameraEnabled || !hasCameraPermission) {
            try {
                ProcessCameraProvider.getInstance(context).let { future ->
                    future.addListener(
                        {
                            runCatching { future.get().unbindAll() }
                        },
                        ContextCompat.getMainExecutor(context),
                    )
                }
            } catch (_: Exception) {
            }
            return@LaunchedEffect
        }

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preferred = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    val fallback = if (useFrontCamera) {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    } else {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    }
                    val chosenSelector = when {
                        cameraProvider.hasCamera(preferred) -> preferred
                        cameraProvider.hasCamera(fallback) -> {
                            useFrontCamera = !useFrontCamera
                            fallback
                        }
                        else -> {
                            cameraError = if (en) "No available camera found" else "لم يتم العثور على كاميرا متاحة"
                            return@addListener
                        }
                    }

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, chosenSelector, preview)
                    cameraError = null
                } catch (e: Exception) {
                    Log.e("CallOverlay", "CameraX preview bind/switch failed", e)
                    cameraError = if (en) "Unable to start camera" else "تعذر تشغيل الكاميرا"
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    // Ensure camera is always released when leaving the call overlay
    DisposableEffect(context) {
        onDispose {
            try {
                val future = ProcessCameraProvider.getInstance(context)
                future.addListener(
                    { runCatching { future.get().unbindAll() } },
                    ContextCompat.getMainExecutor(context),
                )
            } catch (_: Exception) {
            }
        }
    }

    val switchCameraAction: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (!cameraEnabled) {
            cameraEnabled = true
        }
        useFrontCamera = !useFrontCamera
        flipCount += 1L
    }

    CompositionLocalProvider(LocalDlackColors provides DarkDlackPalette) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0D1120), Color(0xFF06070B), Color(0xFF0A0C16))
                    )
                ),
        ) {
            // Live CameraX preview when video call & permission granted
            if (isVideo && cameraEnabled && hasCameraPermission) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize(),
                )
                // Dark scrim so labels & controls stay readable over live camera
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Black.copy(alpha = 0.12f),
                                    Color.Black.copy(alpha = 0.78f),
                                )
                            )
                        )
                )
                // Top quick switch button + active camera facing pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.52f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    ) {
                        Text(
                            text = if (useFrontCamera) tr("أمامية", "Front") else tr("خلفية", "Back"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    IconButton(
                        onClick = switchCameraAction,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.52f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .testTag("call_top_switch_camera_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cameraswitch,
                            contentDescription = tr("تبديل الكاميرا", "Switch camera"),
                            tint = Color.White,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(switchRotation),
                        )
                    }
                }
            }

            // Top callee header
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 36.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isPreview) {
                    Surface(
                        color = Color(0xCC232949),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFF7B8CFF).copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = tr(
                                "وضع المعاينة — اتصال مباشر حقيقي متاح مع المستخدمين المسجّلين",
                                "Preview mode — live calls work with registered users",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF0F2FF),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                if (!isVideo || !cameraEnabled || !hasCameraPermission) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color(0xFF7B8CFF).copy(alpha = 0.55f), CircleShape)
                            .padding(6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        DlackAvatarCircle(
                            initial = otherProfile?.avatarInitial ?: otherInitial.ifBlank { "م" },
                            avatarDataUrl = otherProfile?.avatarDataUrl,
                            size = 98.dp,
                            isGoldRing = otherProfile?.dlackPlus == true,
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }

                Text(
                    text = otherName.ifBlank { tr("مستخدم Dlack", "Dlack User") },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                    color = Color.White.copy(alpha = 0.82f),
                )
                cameraError?.let { err ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFF8A80),
                        textAlign = TextAlign.Center,
                    )
                }

                if ((!hasAudioPermission) || (isVideo && !hasCameraPermission)) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val req = buildList {
                                if (!hasAudioPermission) add(Manifest.permission.RECORD_AUDIO)
                                if (isVideo && !hasCameraPermission) add(Manifest.permission.CAMERA)
                            }
                            if (req.isNotEmpty()) permissionLauncher.launch(req.toTypedArray())
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF7B8CFF),
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = if (isVideo) tr("منح إذن الكاميرا والميكروفون", "Allow camera & microphone") else tr("منح إذن الميكروفون", "Allow microphone"),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Bottom call control dock
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CallControlCircle(
                        icon = if (micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        label = if (micMuted) tr("كتم", "Muted") else tr("ميكروفون", "Mic"),
                        active = micMuted,
                        onClick = { micMuted = !micMuted },
                        testTag = "call_mute_button",
                    )

                    CallControlCircle(
                        icon = if (speakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        label = tr("السماعة", "Speaker"),
                        active = speakerOn,
                        onClick = { speakerOn = !speakerOn },
                        testTag = "call_speaker_button",
                    )

                    if (isVideo) {
                        CallControlCircle(
                            icon = if (cameraEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                            label = tr("الكاميرا", "Camera"),
                            active = !cameraEnabled,
                            onClick = { cameraEnabled = !cameraEnabled },
                            testTag = "call_camera_toggle_button",
                        )
                        CallControlCircle(
                            icon = Icons.Filled.Cameraswitch,
                            label = if (useFrontCamera) tr("خلفية", "Back") else tr("أمامية", "Front"),
                            active = !useFrontCamera,
                            iconRotation = switchRotation,
                            onClick = switchCameraAction,
                            testTag = "call_switch_camera_button",
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                IconButton(
                    onClick = { onEndCall(elapsedSeconds) },
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .testTag("call_end_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CallEnd,
                        contentDescription = tr("إنهاء المكالمة", "End call"),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    iconRotation: Float = 0f,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                .testTag(testTag),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF0A0C16) else Color.White,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(iconRotation),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
        )
    }
}

@Composable
fun IncomingCallBanner(
    call: CallSession,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color(0xF0151822),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFF7B8CFF).copy(alpha = 0.55f)),
        shadowElevation = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DlackAvatarCircle(
                initial = call.callerInitial.ifBlank { "م" },
                size = 44.dp,
                hasActiveRing = true,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = call.callerName.ifBlank { tr("مستخدم Dlack", "Dlack User") },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
                Text(
                    text = if (call.callType == "video") tr("مكالمة فيديو واردة...", "Incoming video call...") else tr("مكالمة صوتية واردة...", "Incoming voice call..."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA2A8BC),
                )
            }
            IconButton(
                onClick = onDecline,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE53935))
                    .testTag("incoming_call_decline"),
            ) {
                Icon(
                    imageVector = Icons.Filled.CallEnd,
                    contentDescription = tr("رفض المكالمة", "Decline call"),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onAccept,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E))
                    .testTag("incoming_call_accept"),
            ) {
                Icon(
                    imageVector = if (call.callType == "video") Icons.Filled.Videocam else Icons.Filled.Call,
                    contentDescription = tr("قبول المكالمة", "Accept call"),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
