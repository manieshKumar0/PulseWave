package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CollaborativePlaylistDoc
import com.example.data.model.Track
import com.example.data.model.TrackSourceType
import com.example.data.model.UserProfile
import com.example.data.remote.YouTubeMusicClient
import com.example.media.AudioSpectrumBus
import com.example.media.AudioVisualizerFrame
import com.example.ui.theme.CoralWave
import com.example.ui.theme.LocalThemeLightFraction
import com.example.ui.theme.MintElectric
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.UltravioletPulse
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun PulseWaveBrandLogo(
    size: Dp = 36.dp,
    showBackdrop: Boolean = true,
    modifier: Modifier = Modifier
) {
    val corner = (size * 0.28f).coerceAtLeast(8.dp)
    if (showBackdrop) {
        Surface(
            modifier = modifier
                .size(size)
                .testTag("pulsewave_brand_logo"),
            shape = RoundedCornerShape(corner),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                    )
                )
            )
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_pulsewave_logo),
                contentDescription = "PulseWave logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding((size * 0.14f).coerceAtLeast(3.dp))
            )
        }
    } else {
        Image(
            painter = painterResource(id = R.drawable.ic_pulsewave_logo),
            contentDescription = "PulseWave logo",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .testTag("pulsewave_brand_logo")
        )
    }
}

@Composable
fun PulseScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    titleTestTag: String? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Normal,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                letterSpacing = 0.sp
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = if (trailingAction != null) 48.dp else 0.dp)
                .let { base -> if (titleTestTag != null) base.testTag(titleTestTag) else base }
        )
        if (trailingAction != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailingAction()
            }
        }
    }
}

@Composable
fun ObsidianGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    accentTint: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 620f),
        label = "glass_card_press_scale"
    )
    val baseModifier = if (onClick != null) {
        modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = accentTint),
                onClick = onClick
            )
    } else {
        modifier.clip(shape)
    }

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentTint.copy(alpha = 0.36f),
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.48f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
                )
            )
        ),
        tonalElevation = 4.dp
    ) {
        Column(content = content)
    }
}

fun Modifier.dynamicAmbientGlow(
    primaryGlow: Color,
    secondaryGlow: Color = UltravioletPulse,
    intensity: Float = 0.28f
): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                primaryGlow.copy(alpha = intensity),
                Color.Transparent
            ),
            center = Offset(size.width * 0.2f, size.height * 0.14f),
            radius = size.maxDimension * 0.72f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                secondaryGlow.copy(alpha = intensity * 0.7f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.85f, size.height * 0.78f),
            radius = size.maxDimension * 0.65f
        )
    )
}

@Composable
fun TrackArtworkThumb(
    artworkUrl: String,
    title: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
            modifier = Modifier.size(24.dp)
        )
        if (artworkUrl.isNotBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = "$title artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun MiniPlayerBar(
    track: Track,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    hasPrevious: Boolean = true,
    onSkipPrevious: () -> Unit = {},
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    onArtistClick: ((String) -> Unit)? = null,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero,
    enableBackdropBlur: Boolean = false,
    beatEnergy: Float = 0.25f
) {
    val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val capsuleShape = RoundedCornerShape(32.dp)
    val lightBlend = LocalThemeLightFraction.current
    val canUseBlur = enableBackdropBlur && backdropLayer != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val backdropBaseColor = MaterialTheme.colorScheme.background

    var miniOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val dragOffsetX = remember { Animatable(0f) }
    val currentOnSkipNext by rememberUpdatedState(onSkipNext)
    val currentOnSkipPrevious by rememberUpdatedState(onSkipPrevious)
    val currentHasPrevious by rememberUpdatedState(hasPrevious)

    val cardInteraction = remember { MutableInteractionSource() }
    val isCardPressed by cardInteraction.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isCardPressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 560f),
        label = "mini_capsule_press_scale"
    )

    val playInteraction = remember { MutableInteractionSource() }
    val isPlayPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (isPlayPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 580f),
        label = "mini_play_press_scale"
    )

    val vinylAngle = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                val target = vinylAngle.value + 360f
                vinylAngle.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 9000, easing = LinearEasing)
                )
            }
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val ringTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    miniOriginInRoot = coords.positionInRoot()
                }
            }
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
                translationX = dragOffsetX.value
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount ->
                        scope.launch {
                            dragOffsetX.snapTo((dragOffsetX.value + dragAmount * 0.65f).coerceIn(-76f, 76f))
                        }
                    },
                    onDragEnd = {
                        scope.launch {
                            val offset = dragOffsetX.value
                            if (offset <= -44f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentOnSkipNext()
                            } else if (offset >= 44f && currentHasPrevious) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentOnSkipPrevious()
                            }
                            dragOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
                            )
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetX.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
                            )
                        }
                    }
                )
            }
            .testTag("mini_player_bar"),
        shape = capsuleShape,
        color = if (canUseBlur) Color.Transparent else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.30f + (0.60f * lightBlend)),
                    primaryColor.copy(alpha = 0.28f - (0.04f * lightBlend)),
                    androidx.compose.ui.graphics.lerp(
                        Color.White.copy(alpha = 0.12f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.26f),
                        lightBlend
                    )
                )
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (canUseBlur && backdropLayer != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(capsuleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .layout { measurable, constraints ->
                                val padPx = 28.dp.roundToPx()
                                val paddedW = (constraints.maxWidth + padPx * 2).coerceAtLeast(1)
                                val paddedH = (constraints.maxHeight + padPx * 2).coerceAtLeast(1)
                                val placeable = measurable.measure(
                                    Constraints.fixed(paddedW, paddedH)
                                )
                                layout(constraints.maxWidth, constraints.maxHeight) {
                                    placeable.place(-padPx, -padPx)
                                }
                            }
                            .blur(
                                radius = 28.dp,
                                edgeTreatment = BlurredEdgeTreatment.Rectangle
                            )
                            .clipToBounds()
                            .drawBehind {
                                drawRect(color = backdropBaseColor)
                                val padPx = 28.dp.toPx()
                                val dx = miniOriginInRoot.x - backdropOriginInRoot.x - padPx
                                val dy = miniOriginInRoot.y - backdropOriginInRoot.y - padPx
                                translate(left = -dx, top = -dy) {
                                    drawLayer(backdropLayer)
                                }
                            }
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(capsuleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.13f + (0.27f * lightBlend)),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.34f - (0.14f * lightBlend)),
                                    androidx.compose.ui.graphics.lerp(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.44f),
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.26f),
                                        lightBlend
                                    )
                                )
                            )
                        )
                        .drawBehind {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = 0.18f - (0.06f * lightBlend)),
                                        Color.Transparent
                                    ),
                                    center = Offset(34.dp.toPx(), size.height * 0.5f),
                                    radius = size.height * 1.9f
                                )
                            )
                        }
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f + (0.58f * lightBlend)),
                                    Color.Transparent,
                                    androidx.compose.ui.graphics.lerp(
                                        Color.Black.copy(alpha = 0.14f),
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                        lightBlend
                                    )
                                )
                            ),
                            shape = capsuleShape
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(capsuleShape)
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = onOpenNowPlaying
                    )
                    .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Orbital spinning vinyl disc framed by a live radial progress halo
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 2.6.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        drawArc(
                            color = ringTrackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        if (progress > 0.002f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        primaryColor,
                                        secondaryColor,
                                        primaryColor
                                    )
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .graphicsLayer { rotationZ = vinylAngle.value }
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        TrackArtworkThumb(
                            artworkUrl = track.displayArtworkUri,
                            title = track.title,
                            modifier = Modifier.fillMaxSize(),
                            cornerRadius = 20.dp
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(0.8.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(1.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MiniWaveformBars(
                            isPlaying = isPlaying,
                            positionMs = positionMs,
                            bpm = track.bpm,
                            beatEnergy = beatEnergy,
                            color = primaryColor
                        )
                        Spacer(Modifier.width(5.dp))
                        val clickableMiniArtist = YouTubeMusicClient.extractPrimaryArtistName(track.artist)
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = if (onArtistClick != null && clickableMiniArtist.isNotBlank()) {
                                Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onArtistClick(clickableMiniArtist) }
                                    .padding(horizontal = 2.dp, vertical = 1.dp)
                                    .testTag("mini_player_artist_button")
                            } else {
                                Modifier
                            }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSkipPrevious,
                        enabled = hasPrevious,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mini_player_previous")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous track",
                            modifier = Modifier.size(20.dp),
                            tint = if (hasPrevious) {
                                LocalContentColor.current.copy(alpha = 0.85f)
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.30f)
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = null,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePlay()
                                }
                            )
                            .testTag("mini_player_play_pause"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .graphicsLayer {
                                    scaleX = playScale
                                    scaleY = playScale
                                }
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer.copy(
                                        alpha = if (isPlaying) 0.92f else 0.78f
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    color = primaryColor.copy(alpha = if (isPlaying) 0.32f else 0.20f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = isPlaying,
                                transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.78f, animationSpec = tween(160)))
                                        .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.78f, animationSpec = tween(120)))
                                },
                                label = "mini_play_pause_icon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    tint = primaryColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onSkipNext,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mini_player_next")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            modifier = Modifier.size(20.dp),
                            tint = LocalContentColor.current.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniWaveformBars(
    isPlaying: Boolean,
    positionMs: Long,
    bpm: Int,
    beatEnergy: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val restingHeights = remember { floatArrayOf(0.28f, 0.48f, 0.28f) }
    val smoothedBars = remember { floatArrayOf(0.28f, 0.48f, 0.28f) }
    var frameTick by remember { mutableLongStateOf(0L) }

    val currentPositionMs by rememberUpdatedState(positionMs)
    val currentBpm by rememberUpdatedState(bpm)
    val currentEnergy by rememberUpdatedState(beatEnergy)

    LaunchedEffect(isPlaying) {
        var lastNanos = 0L
        while (true) {
            var keepRunning = false
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) {
                    0.016f
                } else {
                    ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.004f, 0.05f)
                }
                lastNanos = frameNanos

                val liveFrame = if (isPlaying) {
                    AudioSpectrumBus.sampleNow(isPlaying = true)
                } else {
                    AudioVisualizerFrame.EMPTY
                }

                val attackAlpha = 1f - exp(-dt * 28f)
                val decayAlpha = 1f - exp(-dt * 10f)

                val beatPeriodMs = (60_000.0 / currentBpm.coerceIn(60, 200)).toFloat()
                val songSec = currentPositionMs / 1000f
                val songBeatPhase = ((currentPositionMs % beatPeriodMs.toLong().coerceAtLeast(1L)) / beatPeriodMs).coerceIn(0f, 1f)
                val songPulse = ((cos(songBeatPhase * 2f * PI.toFloat()) * 0.5f + 0.5f).pow(2)).coerceIn(0f, 1f)

                for (i in 0..2) {
                    val target = when {
                        !isPlaying -> restingHeights[i]
                        liveFrame.isLive -> when (i) {
                            0 -> (0.20f + liveFrame.bassEnergy * 0.82f + liveFrame.beatImpulse * 0.34f).coerceIn(0.20f, 1f)
                            1 -> (0.22f + liveFrame.midEnergy * 1.05f + liveFrame.overallEnergy * 0.22f).coerceIn(0.22f, 1f)
                            else -> (0.20f + liveFrame.highEnergy * 1.25f + liveFrame.beatImpulse * 0.20f).coerceIn(0.20f, 1f)
                        }
                        else -> {
                            val energyScale = currentEnergy.coerceIn(0.15f, 1f)
                            val bandWave = when (i) {
                                0 -> 0.32f + 0.68f * songPulse
                                1 -> 0.38f + 0.62f * (0.5f + 0.5f * sin(songSec * 5.2f + 1.1f))
                                else -> 0.28f + 0.72f * (0.5f + 0.5f * sin(songSec * 8.4f + 2.4f))
                            }
                            (0.22f + energyScale * 0.75f * bandWave).coerceIn(0.22f, 0.98f)
                        }
                    }

                    val cur = smoothedBars[i]
                    val alpha = if (target >= cur) attackAlpha else decayAlpha
                    val next = cur + (target - cur) * alpha
                    smoothedBars[i] = next
                    if (isPlaying || abs(next - restingHeights[i]) > 0.01f) {
                        keepRunning = true
                    }
                }
                frameTick = frameNanos
            }
            if (!keepRunning) break
        }
    }

    Canvas(modifier = modifier.size(width = 13.dp, height = 12.dp)) {
        frameTick
        val barWidth = size.width / 5f
        val gap = barWidth
        for (i in 0..2) {
            val fraction = smoothedBars[i].coerceIn(0.20f, 1f)
            val barH = (size.height * fraction).coerceAtLeast(barWidth)
            val x = i * (barWidth + gap)
            val y = (size.height - barH) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun TrackRowItem(
    track: Track,
    isActive: Boolean,
    downloadProgress: Float?,
    onPlay: () -> Unit,
    onToggleLike: () -> Unit,
    onDownloadClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
    onArtistClick: ((String) -> Unit)? = null,
    showLikeButton: Boolean = true,
    showDownloadButton: Boolean = true
) {
    ObsidianGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_row_${track.id}"),
        cornerRadius = 18.dp,
        accentTint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        onClick = onPlay
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackArtworkThumb(
                artworkUrl = track.displayArtworkUri,
                title = track.title,
                modifier = Modifier.size(54.dp),
                cornerRadius = 14.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val clickableArtist = YouTubeMusicClient.extractPrimaryArtistName(track.artist)
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (onArtistClick != null && clickableArtist.isNotBlank()) {
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onArtistClick(clickableArtist) }
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                            .testTag("track_artist_${track.id}")
                    } else {
                        Modifier
                    }
                )
                val badgeText = track.genre.trim()
                if (badgeText.isNotEmpty() || track.isDownloaded || track.sourceType == TrackSourceType.CLOUD_SAF) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (badgeText.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    maxLines = 1
                                )
                            }
                        }
                        if (track.isDownloaded) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Downloaded offline",
                                tint = MintElectric,
                                modifier = Modifier.size(14.dp)
                            )
                        } else if (track.sourceType == TrackSourceType.CLOUD_SAF) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = "Cloud storage track",
                                tint = UltravioletPulse,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            val haptics = LocalHapticFeedback.current
            if (showLikeButton) {
                val likeScale by animateFloatAsState(
                    targetValue = if (track.isLiked) 1.15f else 1.0f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
                    label = "row_like_scale"
                )

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleLike()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("track_like_${track.id}")
                ) {
                    Icon(
                        imageVector = if (track.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (track.isLiked) "Unlike track" else "Like track",
                        tint = if (track.isLiked) CoralWave else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.graphicsLayer {
                            scaleX = likeScale
                            scaleY = likeScale
                        }
                    )
                }
            }

            if (showDownloadButton && (track.canDownloadOffline || track.isDownloaded)) {
                IconButton(
                    onClick = {
                        if (downloadProgress == null) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDownloadClick()
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("track_download_${track.id}")
                ) {
                    when {
                        downloadProgress != null -> ContinuousDownloadIndicator(
                            progress = downloadProgress,
                            size = 22.dp
                        )
                        track.isDownloaded -> Icon(
                            imageVector = Icons.Rounded.DownloadDone,
                            contentDescription = "Remove offline download",
                            tint = MintElectric
                        )
                        else -> Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Download offline"
                        )
                    }
                }
            }

            IconButton(
                onClick = onShareClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Share track"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareMusicSheet(
    track: Track,
    activeSoundscapeName: String,
    friends: List<UserProfile>,
    playlists: List<CollaborativePlaylistDoc>,
    activeRoomId: String?,
    onShareToFeed: (caption: String, lyricQuote: String) -> Unit,
    onSendToFriendDm: (UserProfile, String) -> Unit,
    onAddToPlaylist: (CollaborativePlaylistDoc) -> Unit,
    onQueueInPulseRoom: () -> Unit,
    onDismiss: () -> Unit
) {
    var caption by remember { mutableStateOf("On heavy repeat right now with $activeSoundscapeName") }
    var lyricQuote by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Share \"${track.title}\"",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${track.artist} · ${track.genre}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Feed Caption / Note") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )
            OutlinedTextField(
                value = lyricQuote,
                onValueChange = { lyricQuote = it },
                label = { Text("Optional Lyric Highlight") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )

            Button(
                onClick = {
                    onShareToFeed(caption, lyricQuote)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_to_feed_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Post to Profile Feed")
            }

            if (activeRoomId != null) {
                OutlinedButton(
                    onClick = {
                        onQueueInPulseRoom()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Add to Active PulseRoom Queue")
                }
            }

            if (friends.isNotEmpty()) {
                Text(
                    text = "Send Directly in DM",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                friends.take(4).forEach { friend ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                onSendToFriendDm(friend, caption)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(friend.displayName, style = MaterialTheme.typography.titleMedium)
                            Text("@${friend.handle}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send DM", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (playlists.isNotEmpty()) {
                Text(
                    text = "Add to Collaborative Playlist",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                playlists.take(4).forEach { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable {
                                onAddToPlaylist(pl)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.title, style = MaterialTheme.typography.titleMedium)
                            Text("${pl.trackItems.size} tracks · ${pl.collaboratorUids.size} collaborators", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Add to playlist", tint = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleGLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.20f
        val inset = stroke / 2f
        val arcSize = Size(w - stroke, h - stroke)
        val topLeft = Offset(inset, inset)

        // Blue top-right & horizontal bar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -15f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Green bottom-left
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 90f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Yellow left
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 185f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Red top
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 245f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Center-right horizontal crossbar of the G
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.50f, h * 0.50f),
            end = Offset(w - inset * 0.35f, h * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun GoogleSignInGateCard(
    title: String,
    subtitle: String,
    isSigningIn: Boolean = false,
    onSignInClick: () -> Unit,
    buttonTestTag: String = "gate_sign_in_button",
    modifier: Modifier = Modifier
) {
    ObsidianGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        accentTint = UltravioletPulse
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onSignInClick,
                enabled = !isSigningIn,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag(buttonTestTag)
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Signing in with Google...")
                } else {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            GoogleGLogo(modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("Sign in with Google", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GoogleSignInRequiredDialog(
    featureTitle: String,
    isSigningIn: Boolean,
    onDismiss: () -> Unit,
    onSignInWithGoogle: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    GoogleGLogo(modifier = Modifier.size(24.dp))
                }
            }
        },
        title = {
            Text(
                text = "Sign in to unlock $featureTitle",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "You're currently listening in Guest Mode. Sign in with your Google account to use Cloud Drive sync, Social Feed, PulseRooms, collaborative playlists, and shared lyric notes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onSignInWithGoogle,
                enabled = !isSigningIn,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("guest_prompt_sign_in_button")
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Signing in...")
                } else {
                    Text("Sign in with Google")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("guest_prompt_cancel_button")
            ) {
                Text("Keep Listening")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDismissMusicCard(
    itemKey: Any,
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    dismissLabel: String = "Remove",
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    key(itemKey) {
        var dismissTriggered by remember { mutableStateOf(false) }
        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                if (enabled && (value == SwipeToDismissBoxValue.StartToEnd ||
                        value == SwipeToDismissBoxValue.EndToStart) && !dismissTriggered
                ) {
                    dismissTriggered = true
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    latestOnDismiss()
                    true
                } else {
                    false
                }
            },
            positionalThreshold = { totalDistance -> totalDistance * 0.35f }
        )

        LaunchedEffect(dismissTriggered) {
            if (dismissTriggered) {
                delay(700L)
                dismissTriggered = false
                dismissState.reset()
            }
        }

        SwipeToDismissBox(
            state = dismissState,
            modifier = modifier.clip(RoundedCornerShape(cornerRadius)),
            enableDismissFromStartToEnd = enabled,
            enableDismissFromEndToStart = enabled,
            gesturesEnabled = enabled,
            backgroundContent = {
                val direction = dismissState.dismissDirection
                val isActiveSwipe = dismissState.targetValue != SwipeToDismissBoxValue.Settled ||
                    direction != SwipeToDismissBoxValue.Settled
                val bgColor by animateColorAsState(
                    targetValue = when {
                        dismissState.targetValue != SwipeToDismissBoxValue.Settled ->
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.92f)
                        isActiveSwipe ->
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                        else -> Color.Transparent
                    },
                    label = "swipe_dismiss_bg_color"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) 1.15f else 0.9f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                    label = "swipe_dismiss_icon_scale"
                )
                val alignment = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(cornerRadius))
                        .background(bgColor)
                        .padding(horizontal = 20.dp),
                    contentAlignment = alignment
                ) {
                    if (isActiveSwipe) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (direction == SwipeToDismissBoxValue.StartToEnd) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = dismissLabel,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                                )
                                Text(
                                    text = dismissLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            } else {
                                Text(
                                    text = dismissLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = dismissLabel,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                                )
                            }
                        }
                    }
                }
            },
            content = { content() }
        )
    }
}

@Composable
fun ContinuousDownloadIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    accentColor: Color = MintElectric
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "continuous_download_progress"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "continuous_download_motion")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "download_orbit_angle"
    )
    val arrowFlowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "download_arrow_flow"
    )
    val trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)

    Canvas(modifier = modifier.size(size)) {
        val strokeWidth = (this.size.minDimension * 0.12f).coerceAtLeast(2.dp.toPx())
        val inset = strokeWidth / 2f
        val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        // Subtle track ring
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Determinate fill arc
        val progressSweep = (animatedProgress * 360f).coerceAtLeast(18f)
        drawArc(
            color = accentColor.copy(alpha = 0.36f),
            startAngle = -90f,
            sweepAngle = progressSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Continuously orbiting bright sweep arc
        drawArc(
            color = accentColor,
            startAngle = orbitAngle - 90f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Animated downward flowing arrow inside the ring
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val arrowRadius = this.size.minDimension * 0.20f
        val travel = this.size.minDimension * 0.12f
        val shiftY = (arrowFlowPhase - 0.5f) * 2f * travel
        val arrowAlpha = when {
            arrowFlowPhase < 0.2f -> arrowFlowPhase / 0.2f
            arrowFlowPhase > 0.8f -> (1f - arrowFlowPhase) / 0.2f
            else -> 1f
        }.coerceIn(0f, 1f)
        val arrowStroke = (strokeWidth * 0.85f).coerceAtLeast(1.5.dp.toPx())

        // Vertical stem
        drawLine(
            color = accentColor.copy(alpha = arrowAlpha),
            start = Offset(cx, cy - arrowRadius * 0.9f + shiftY),
            end = Offset(cx, cy + arrowRadius * 0.75f + shiftY),
            strokeWidth = arrowStroke,
            cap = StrokeCap.Round
        )
        // Chevron head
        val headPath = Path().apply {
            moveTo(cx - arrowRadius * 0.72f, cy + arrowRadius * 0.12f + shiftY)
            lineTo(cx, cy + arrowRadius * 0.82f + shiftY)
            lineTo(cx + arrowRadius * 0.72f, cy + arrowRadius * 0.12f + shiftY)
        }
        drawPath(
            path = headPath,
            color = accentColor.copy(alpha = arrowAlpha),
            style = Stroke(width = arrowStroke, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun DownloadShimmerProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    accentColor: Color = MintElectric
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "shimmer_bar_progress"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer_bar_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_wave_phase"
    )
    val trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.20f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(3.5.dp)
            .clip(RoundedCornerShape(999.dp))
    ) {
        drawRect(color = trackColor)

        val fillWidth = (this.size.width * animatedProgress).coerceAtLeast(this.size.width * 0.08f)
        drawRoundRect(
            color = accentColor.copy(alpha = 0.85f),
            size = Size(fillWidth, this.size.height),
            cornerRadius = CornerRadius(this.size.height / 2f, this.size.height / 2f)
        )

        // Continuous traveling highlight wave along the bar
        val waveCenter = this.size.width * wavePhase
        val waveWidth = (this.size.width * 0.34f).coerceAtLeast(24.dp.toPx())
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.65f),
                    Color.Transparent
                ),
                startX = waveCenter - waveWidth / 2f,
                endX = waveCenter + waveWidth / 2f
            ),
            size = Size(fillWidth, this.size.height)
        )
    }
}

fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}


