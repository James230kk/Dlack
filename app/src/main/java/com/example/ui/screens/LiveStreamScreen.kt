package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.LiveChatMessage
import com.example.data.LiveStream
import com.example.ui.components.DlackAvatarCircle
import com.example.ui.components.DlackMotion
import com.example.ui.components.DlackPlusVerifiedBadge
import com.example.ui.components.PaletteBackdrop
import com.example.ui.components.RollingCounterText
import com.example.ui.components.pressScale
import com.example.ui.i18n.tr
import com.example.ui.theme.DlackCardPalettes
import com.example.ui.theme.DlackGold
import com.example.ui.theme.DlackIndigo
import com.example.ui.theme.DlackOutline
import com.example.ui.theme.DlackPlatinum
import com.example.ui.theme.DlackRose
import com.example.ui.theme.DlackSurface
import com.example.ui.theme.DlackSurfaceElevated
import com.example.ui.theme.DlackTextMuted
import com.example.ui.theme.DlackTextPrimary
import com.example.ui.theme.DlackTextSecondary
import com.example.ui.theme.DlackVoid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingHeart(
    val id: Long,
    val horizontalSeed: Float,
    val tint: Color,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartLiveSheet(
    onDismiss: () -> Unit,
    onGoLive: (title: String, palette: Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by rememberSaveable { mutableStateOf("") }
    var selectedPalette by rememberSaveable { mutableIntStateOf(2) }
    val haptic = LocalHapticFeedback.current
    val goLiveInteraction = remember { MutableInteractionSource() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DlackSurface,
        contentColor = DlackTextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DlackRose.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.RadioButtonChecked,
                        contentDescription = null,
                        tint = DlackRose,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = tr("بدء بث مباشر", "Go Live"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = DlackPlatinum,
                    )
                    Text(
                        text = tr("بث تفاعلي مع دردشة فورية وقلوب حية", "Interactive room with live chat & reactions"),
                        style = MaterialTheme.typography.bodySmall,
                        color = DlackTextSecondary,
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                placeholder = { Text(tr("عنوان البث (مثلاً: دردشة مع المتابعين)", "Stream title (e.g. Hanging out live)")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DlackRose,
                    unfocusedBorderColor = DlackOutline,
                    focusedTextColor = DlackTextPrimary,
                    unfocusedTextColor = DlackTextPrimary,
                    focusedContainerColor = DlackSurfaceElevated,
                    unfocusedContainerColor = DlackSurfaceElevated,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_title_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr("لون خلفية الغرفة", "Room Backdrop"),
                    style = MaterialTheme.typography.labelLarge,
                    color = DlackTextSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DlackCardPalettes.take(6).forEachIndexed { idx, colors ->
                        val selected = selectedPalette == idx
                        val ringScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1f,
                            animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
                            label = "livePaletteScale",
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .graphicsLayer {
                                    scaleX = ringScale
                                    scaleY = ringScale
                                }
                                .clip(CircleShape)
                                .background(Brush.linearGradient(colors))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) DlackPlatinum else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape,
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedPalette = idx
                                },
                        )
                    }
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onGoLive(title, selectedPalette.toLong())
                },
                interactionSource = goLiveInteraction,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DlackRose, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .pressScale(goLiveInteraction, 0.96f)
                    .testTag("start_live_confirm_button"),
            ) {
                Icon(Icons.Filled.RadioButtonChecked, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("ابدأ البث الآن", "Start Live Now"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
fun LiveStreamScreen(
    stream: LiveStream,
    currentUserId: String,
    messages: List<LiveChatMessage>,
    heartPulse: Long,
    onSendMessage: (String, () -> Unit) -> Unit,
    onSendHeart: () -> Unit,
    onLeave: () -> Unit,
) {
    val isHost = stream.hostId == currentUserId
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var useFrontCamera by rememberSaveable { mutableStateOf(true) }
    var isMuted by rememberSaveable { mutableStateOf(false) }
    var cameraFlipCount by remember { mutableIntStateOf(0) }
    var chatDraft by remember { mutableStateOf("") }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var showEndConfirm by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val floatingHearts = remember { mutableStateListOf<FloatingHeart>() }
    val rose = DlackRose
    val gold = DlackGold
    val indigo = DlackIndigo
    val heartPalette = remember(rose, gold, indigo) {
        listOf(rose, Color(0xFFFF6B8A), gold, indigo, Color(0xFFFF8A65))
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasCameraPermission = result[Manifest.permission.CAMERA] == true || hasCameraPermission
        hasMicPermission = result[Manifest.permission.RECORD_AUDIO] == true || hasMicPermission
    }

    LaunchedEffect(isHost) {
        if (isHost && (!hasCameraPermission || !hasMicPermission)) {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    LaunchedEffect(stream.id) {
        while (true) {
            delay(1000L)
            elapsedSeconds += 1L
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(heartPulse) {
        if (heartPulse > 0L) {
            val newHeart = FloatingHeart(
                id = heartPulse,
                horizontalSeed = Random.nextFloat(),
                tint = heartPalette[(heartPulse % heartPalette.size).toInt()],
            )
            floatingHearts.add(newHeart)
            if (floatingHearts.size > 14) {
                floatingHearts.removeAt(0)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { audioManager?.isMicrophoneMute = false }
        }
    }

    BackHandler {
        if (isHost) showEndConfirm = true else onLeave()
    }

    val livePulse = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by livePulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "liveDotAlpha",
    )
    val ringScale by livePulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1300, easing = DlackMotion.FluidEasing), RepeatMode.Reverse),
        label = "liveRingScale",
    )
    val flipRotation by animateFloatAsState(
        targetValue = cameraFlipCount * 180f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "liveCamFlip",
    )

    val mins = elapsedSeconds / 60L
    val secs = elapsedSeconds % 60L
    val timerText = remember(elapsedSeconds) { String.format("%02d:%02d", mins, secs) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Video Layer: Host gets real CameraX preview; Viewers get honest interactive live backdrop
        if (isHost && hasCameraPermission) {
            val previewView = remember(context) {
                PreviewView(context).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                }
            }
            LaunchedEffect(lifecycleOwner, useFrontCamera, hasCameraPermission) {
                val future = ProcessCameraProvider.getInstance(context)
                future.addListener(
                    {
                        runCatching {
                            val provider = future.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val selector = if (useFrontCamera) {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            }
                            provider.unbindAll()
                            provider.bindToLifecycle(lifecycleOwner, selector, preview)
                        }
                    },
                    ContextCompat.getMainExecutor(context),
                )
            }
            DisposableEffect(lifecycleOwner) {
                onDispose {
                    runCatching {
                        ProcessCameraProvider.getInstance(context).get().unbindAll()
                    }
                }
            }
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            PaletteBackdrop(
                paletteIndex = stream.accentPalette,
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 140.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .scale(ringScale)
                                .clip(CircleShape)
                                .border(2.5.dp, DlackRose.copy(alpha = 0.65f), CircleShape),
                        )
                        DlackAvatarCircle(
                            initial = stream.hostInitial,
                            avatarDataUrl = stream.hostAvatarDataUrl,
                            size = 108.dp,
                            isGoldRing = stream.hostDlackPlus,
                            hasActiveRing = !stream.hostDlackPlus,
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = stream.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = Color.Black.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Videocam,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (isHost) {
                                    tr("اسمح بالكاميرا لعرض بثك المباشر", "Allow camera to show your live preview")
                                } else {
                                    tr(
                                        "غرفة بث تفاعلية • بث الفيديو المباشر عبر خادم خارجي غير مفعل",
                                        "Interactive live room • Direct video relay not enabled",
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    if (isHost && !hasCameraPermission) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DlackIndigo, contentColor = DlackVoid),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(tr("تفعيل الكاميرا", "Enable Camera"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Top & Bottom cinema scrims
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.68f), Color.Transparent))
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)))
                ),
        )

        // Floating animated heart stream
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 92.dp)
                .width(96.dp)
                .height(260.dp),
        ) {
            floatingHearts.forEach { heart ->
                AnimatedFloatingHeart(
                    heart = heart,
                    onFinished = { floatingHearts.remove(heart) },
                )
            }
        }

        // Top HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Host pill
            Surface(
                color = Color.Black.copy(alpha = 0.48f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DlackAvatarCircle(
                        initial = stream.hostInitial,
                        avatarDataUrl = stream.hostAvatarDataUrl,
                        size = 34.dp,
                        isGoldRing = stream.hostDlackPlus,
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stream.hostName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (stream.hostDlackPlus) {
                                DlackPlusVerifiedBadge(size = 13.dp)
                            }
                        }
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // LIVE badge
                Surface(
                    color = DlackRose,
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(Color.White),
                        )
                        Text(
                            text = tr("مباشر", "LIVE"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                    }
                }

                // Viewer count pill
                Surface(
                    color = Color.Black.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = tr("المشاهدون", "Viewers"),
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        RollingCounterText(
                            count = stream.viewersCount,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }

                // Close / End
                IconButton(
                    onClick = { if (isHost) showEndConfirm = true else onLeave() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("live_close_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.48f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr("إغلاق البث", "Leave Live"),
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // Host camera & mic floating controls
        if (isHost) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp, bottom = 70.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        cameraFlipCount += 1
                        useFrontCamera = !useFrontCamera
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("live_flip_camera_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.52f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlipCameraAndroid,
                            contentDescription = tr("تبديل الكاميرا", "Switch camera"),
                            tint = Color.White,
                            modifier = Modifier
                                .size(21.dp)
                                .rotate(flipRotation),
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isMuted = !isMuted
                        runCatching { audioManager?.isMicrophoneMute = isMuted }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("live_mute_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (isMuted) DlackRose.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.52f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = tr("كتم الميكروفون", "Toggle mic"),
                            tint = Color.White,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }

        // Bottom live chat + input + heart button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .heightIn(max = 210.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    Surface(
                        color = Color.Black.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(220, easing = DlackMotion.FluidEasing),
                            placementSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(DlackIndigo.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = msg.senderInitial.ifBlank { "•" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                            Column {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DlackGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = chatDraft,
                    onValueChange = { chatDraft = it.take(300) },
                    placeholder = {
                        Text(
                            text = tr("اكتب تعليقاً مباشراً...", "Say something live..."),
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    trailingIcon = {
                        if (chatDraft.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    val text = chatDraft
                                    chatDraft = ""
                                    onSendMessage(text) {}
                                },
                                modifier = Modifier.testTag("live_send_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = tr("إرسال", "Send"),
                                    tint = DlackIndigo,
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Black.copy(alpha = 0.5f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.42f),
                        focusedBorderColor = Color.White.copy(alpha = 0.45f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_chat_input"),
                )

                // Floating heart reaction button
                val heartInteraction = remember { MutableInteractionSource() }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .pressScale(heartInteraction, 0.84f)
                            .clip(CircleShape)
                            .background(DlackRose.copy(alpha = 0.92f))
                            .clickable(
                                interactionSource = heartInteraction,
                                indication = null,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSendHeart()
                            }
                            .testTag("live_heart_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = tr("إرسال قلب", "Send heart"),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    if (stream.likesCount > 0L) {
                        RollingCounterText(
                            count = stream.likesCount,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // End live confirmation overlay for host
        AnimatedVisibility(
            visible = showEndConfirm,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.94f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = DlackSurface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, DlackOutline),
                shadowElevation = 20.dp,
                modifier = Modifier.padding(horizontal = 32.dp),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = tr("إنهاء البث المباشر؟", "End live stream?"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DlackPlatinum,
                    )
                    Text(
                        text = tr("سيتم إغلاق غرفة البث لجميع المشاهدين فوراً.", "The live room will close for everyone immediately."),
                        style = MaterialTheme.typography.bodySmall,
                        color = DlackTextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            color = DlackSurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showEndConfirm = false },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(tr("متابعة", "Stay"), color = DlackTextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Surface(
                            color = DlackRose,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showEndConfirm = false
                                    onLeave()
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(tr("إنهاء", "End"), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedFloatingHeart(
    heart: FloatingHeart,
    onFinished: () -> Unit,
) {
    val progress = remember(heart.id) { Animatable(0f) }
    val scale = remember(heart.id) { Animatable(0.2f) }

    LaunchedEffect(heart.id) {
        launch {
            scale.animateTo(
                targetValue = 1.15f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
            )
            scale.animateTo(0.85f, animationSpec = tween(1600))
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = LinearEasing),
        )
        onFinished()
    }

    val p = progress.value
    val yOffset = (-p * 230f).dp
    val xDrift = (sin((p * 6.2f + heart.horizontalSeed * 6.28f).toDouble()) * 22f + (heart.horizontalSeed - 0.5f) * 28f).dp
    val alpha = if (p < 0.7f) 1f else ((1f - p) / 0.3f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = heart.tint,
            modifier = Modifier
                .offset { IntOffset(xDrift.roundToPx(), yOffset.roundToPx()) }
                .graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .size(28.dp),
        )
    }
}
