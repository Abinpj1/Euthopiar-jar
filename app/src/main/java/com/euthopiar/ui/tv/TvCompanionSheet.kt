package com.euthopiar.ui.tv

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CastConnected
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.euthopiar.data.tv.TvCompanionManager
import com.euthopiar.data.tv.TvConnectionState
import com.euthopiar.data.tv.TvHandoffPayload
import com.euthopiar.data.tv.TvRemoteCommand
import com.euthopiar.ui.components.AppBottomSheet
import com.euthopiar.ui.components.LocalSnackbarController
import com.euthopiar.ui.icons.LucideIcons
import com.euthopiar.ui.player.formatTimecode
import com.euthopiar.data.preferences.GlassStyle
import com.euthopiar.ui.theme.AppFontFamily
import com.euthopiar.ui.theme.AppGlassTypography
import com.euthopiar.ui.theme.Dimens
import com.euthopiar.ui.theme.EuthopiarColors
import com.euthopiar.ui.theme.EuthopiarGlassTokens
import com.euthopiar.ui.theme.EuthopiarMotionTokens
import com.euthopiar.ui.theme.LocalAmoledMode
import com.euthopiar.ui.theme.LocalGlassStyle
import com.euthopiar.ui.theme.LocalReduceMotion
import com.euthopiar.ui.theme.Motion
import com.euthopiar.ui.theme.ShapeFull
import com.euthopiar.ui.theme.ShapeM
import com.euthopiar.ui.theme.ShapeS
import com.euthopiar.ui.theme.appleFrostedEdgeIllumination
import com.euthopiar.ui.theme.liquidGlassButtonEdgeOverlay
import com.euthopiar.ui.theme.pressable
import com.euthopiar.ui.theme.tabularNumbers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TvCompanionSheet(
    pendingHandoff: TvHandoffPayload? = null,
    onHandoffSent: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val snackbarController = LocalSnackbarController.current

    AppBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.spacing24)
                .padding(bottom = Dimens.spacing32)
        ) {
            TvCompanionPanel(
                pendingHandoff = pendingHandoff,
                onHandoffSent = {
                    onHandoffSent?.invoke()
                },
                onShowMessage = { msg -> snackbarController.show(msg) }
            )
        }
    }
}

@Composable
fun TvCompanionPanel(
    pendingHandoff: TvHandoffPayload? = null,
    onHandoffSent: (() -> Unit)? = null,
    onShowMessage: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val reduceMotion = LocalReduceMotion.current
    val coroutineScope = rememberCoroutineScope()

    val tvManager = remember { TvCompanionManager.getInstance(context) }
    val connectionState by tvManager.connectionState.collectAsState()
    val discoveredTvs by tvManager.discoveredTvs.collectAsState()
    val connectedTv by tvManager.connectedTv.collectAsState()
    val savedTv by tvManager.savedTv.collectAsState()
    val nowPlaying by tvManager.nowPlaying.collectAsState()
    val isDiscovering by tvManager.isDiscovering.collectAsState()
    val lastError by tvManager.lastError.collectAsState()

    var hostInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var keyboardText by remember { mutableStateOf("") }
    var actionFeedback by remember { mutableStateOf<String?>(null) }
    var isActionError by remember { mutableStateOf(false) }
    var isSendingHandoff by remember { mutableStateOf(false) }
    var isPushingAddons by remember { mutableStateOf(false) }
    var isPushingDebrid by remember { mutableStateOf(false) }

    LaunchedEffect(savedTv) {
        if (hostInput.isBlank() && savedTv != null) {
            hostInput = "${savedTv!!.host}:${savedTv!!.port}"
        }
    }

    LaunchedEffect(Unit) {
        if (connectionState == TvConnectionState.DISCONNECTED) {
            tvManager.refreshDiscovery()
        }
    }

    val isConnected = connectionState == TvConnectionState.CONNECTED && connectedTv != null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacing16)
    ) {
        AnimatedContent(
            targetState = isConnected,
            transitionSpec = {
                if (reduceMotion) {
                    EnterTransition.None.togetherWith(ExitTransition.None)
                } else {
                    fadeIn(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint))
                        .togetherWith(fadeOut(tween(Motion.DurationExit, easing = Motion.EaseOutQuint)))
                }
            },
            label = "tvCompanionState"
        ) { connected ->
            if (!connected) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing16)
                ) {
                    // Header row + mDNS refresh (guarded with weight(1f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = Dimens.spacing12),
                            verticalArrangement = Arrangement.spacedBy(Dimens.spacing4)
                        ) {
                            Text(
                                text = "Euthopiar TV",
                                style = AppGlassTypography.sheetTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Pair on the same Wi-Fi network",
                                style = AppGlassTypography.sheetSubtitle,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(Dimens.minTouchTarget)
                                .pressable(
                                    enabled = !isDiscovering,
                                    scaleDown = EuthopiarMotionTokens.PressScaleCompact,
                                    role = Role.Button,
                                    onClickLabel = "Scan for Euthopiar TV",
                                    onClick = { tvManager.refreshDiscovery() }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(Dimens.spacing40)
                                    .clip(CircleShape)
                                    .background(EuthopiarColors.SurfaceSubtle)
                                    .border(EuthopiarGlassTokens.HairlineWidth, EuthopiarGlassTokens.HairlineBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDiscovering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(Dimens.iconS),
                                        color = Color.White,
                                        strokeWidth = 1.8.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = "Scan for Euthopiar TV",
                                        tint = Color.White,
                                        modifier = Modifier.size(Dimens.iconM)
                                    )
                                }
                            }
                        }
                    }

                    if (savedTv != null) {
                        val saved = savedTv!!
                        HorizontalDivider(
                            thickness = EuthopiarGlassTokens.HairlineWidth,
                            color = EuthopiarGlassTokens.HairlineDivider
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tv,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(Dimens.iconL)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = saved.name,
                                        style = TextStyle(
                                            fontFamily = AppFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = EuthopiarColors.TextWhite96
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${saved.host}:${saved.port}",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = EuthopiarColors.TextWhite54
                                        ).tabularNumbers(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                        .pressable(
                                            enabled = connectionState != TvConnectionState.CONNECTING,
                                            scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                                            role = Role.Button,
                                            onClick = {
                                                coroutineScope.launch {
                                                    actionFeedback = null
                                                    val res = tvManager.reconnectSavedTv()
                                                    if (res.isSuccess && pendingHandoff != null) {
                                                        val handoffRes = tvManager.playOnTv(pendingHandoff)
                                                        handoffRes.fold(
                                                            onSuccess = {
                                                                isActionError = false
                                                                actionFeedback = "Playing \"${pendingHandoff.title}\" on ${saved.name}"
                                                                onShowMessage?.invoke(actionFeedback!!)
                                                                onHandoffSent?.invoke()
                                                            },
                                                            onFailure = { err ->
                                                                isActionError = true
                                                                actionFeedback = err.message
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        )
                                        .clip(CircleShape)
                                        .background(Color.White, CircleShape)
                                        .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing12),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (connectionState == TvConnectionState.CONNECTING) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(Dimens.iconS),
                                            color = EuthopiarColors.TextDark,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = if (pendingHandoff != null) "Reconnect & Play" else "Reconnect",
                                            style = AppGlassTypography.primaryButton,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = Dimens.minTouchTarget, minHeight = Dimens.minTouchTarget)
                                        .pressable(
                                            scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                                            role = Role.Button,
                                            onClick = { tvManager.disconnect(forgetSaved = true) }
                                        )
                                        .clip(CircleShape)
                                        .background(EuthopiarColors.SurfaceSubtle, CircleShape)
                                        .border(EuthopiarGlassTokens.HairlineWidth, EuthopiarGlassTokens.HairlineBorder, CircleShape)
                                        .padding(horizontal = Dimens.spacing20, vertical = Dimens.spacing12),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Forget",
                                        style = AppGlassTypography.secondaryButton,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = EuthopiarGlassTokens.HairlineWidth,
                        color = EuthopiarGlassTokens.HairlineDivider
                    )

                    // Discovered Euthopiar TVs on LAN
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                    ) {
                        Text(
                            text = "Nearby TVs on Wi-Fi",
                            style = AppGlassTypography.sectionTitle.copy(fontSize = 14.sp)
                        )

                        if (discoveredTvs.isEmpty()) {
                            Text(
                                text = if (isDiscovering) {
                                    "Scanning Wi-Fi for Euthopiar TV…"
                                } else {
                                    "No TV detected automatically. Enter the IP address and 6-digit PIN shown on your TV."
                                },
                                style = AppGlassTypography.caption
                            )
                        } else {
                            discoveredTvs.forEachIndexed { idx, tv ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        thickness = EuthopiarGlassTokens.HairlineWidth,
                                        color = EuthopiarGlassTokens.HairlineDivider
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                        .pressable(
                                            scaleDown = 0.98f,
                                            role = Role.Button,
                                            onClick = {
                                                hostInput = "${tv.host}:${tv.port}"
                                                try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                            }
                                        )
                                        .padding(vertical = Dimens.spacing8),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tv,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(Dimens.iconM)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tv.name,
                                            style = TextStyle(
                                                fontFamily = AppFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp,
                                                color = EuthopiarColors.TextWhite96
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${tv.host}:${tv.port}",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp,
                                                color = EuthopiarColors.TextWhite54
                                            ).tabularNumbers(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = if (hostInput == "${tv.host}:${tv.port}") "Selected" else "Select",
                                        style = TextStyle(
                                            fontFamily = AppFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            color = Color.White
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = EuthopiarGlassTokens.HairlineWidth,
                        color = EuthopiarGlassTokens.HairlineDivider
                    )

                    // Manual IP & PIN pairing section
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                    ) {
                        Text(
                            text = "Pair with TV PIN",
                            style = AppGlassTypography.sectionTitle.copy(fontSize = 14.sp)
                        )

                        TvCompanionInputField(
                            value = hostInput,
                            onValueChange = { hostInput = it },
                            placeholder = "TV IP address (e.g. 192.168.1.42:47831)",
                            keyboardType = KeyboardType.Uri
                        )

                        TvCompanionInputField(
                            value = pinInput,
                            onValueChange = { next -> pinInput = next.filter { !it.isWhitespace() }.take(8) },
                            placeholder = "6-digit pairing PIN from TV",
                            keyboardType = KeyboardType.Number,
                            useMonospace = true
                        )

                        val canPair = hostInput.isNotBlank() && pinInput.isNotBlank() && connectionState != TvConnectionState.CONNECTING
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = Dimens.buttonHeight)
                                .pressable(
                                    enabled = canPair,
                                    scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                                    role = Role.Button,
                                    onClick = {
                                        coroutineScope.launch {
                                            actionFeedback = null
                                            val pairRes = tvManager.pairWithTv(hostInput, pinInput)
                                            pairRes.fold(
                                                onSuccess = { tv ->
                                                    pinInput = ""
                                                    isActionError = false
                                                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                    if (pendingHandoff != null) {
                                                        val playRes = tvManager.playOnTv(pendingHandoff)
                                                        playRes.fold(
                                                            onSuccess = {
                                                                isActionError = false
                                                                actionFeedback = "Paired and playing on ${tv.name}"
                                                                onShowMessage?.invoke(actionFeedback!!)
                                                                onHandoffSent?.invoke()
                                                            },
                                                            onFailure = { err ->
                                                                isActionError = true
                                                                actionFeedback = err.message
                                                            }
                                                        )
                                                    } else {
                                                        actionFeedback = "Paired with ${tv.name}"
                                                        onShowMessage?.invoke(actionFeedback!!)
                                                    }
                                                },
                                                onFailure = { err ->
                                                    isActionError = true
                                                    actionFeedback = err.message ?: "Pairing failed"
                                                }
                                            )
                                        }
                                    }
                                )
                                .clip(CircleShape)
                                .background(if (canPair) Color.White else EuthopiarColors.SurfaceSelected, CircleShape)
                                .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing12),
                            contentAlignment = Alignment.Center
                        ) {
                            if (connectionState == TvConnectionState.CONNECTING) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(Dimens.iconS),
                                    color = EuthopiarColors.TextDark,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (pendingHandoff != null) "Pair & Play on TV" else "Pair TV",
                                    style = AppGlassTypography.primaryButton.copy(
                                        color = if (canPair) EuthopiarColors.TextDark else EuthopiarColors.TextWhite42
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                val tv = connectedTv!!

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacing16)
                ) {
                    // Connected TV Status Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(Dimens.spacing8)
                                .clip(CircleShape)
                                .background(EuthopiarColors.Success)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tv.name,
                                style = TextStyle(
                                    fontFamily = AppFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = EuthopiarColors.TextWhite96
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tv.host}:${tv.port} · Connected",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = EuthopiarColors.TextWhite54
                                ).tabularNumbers(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = Dimens.minTouchTarget, minHeight = Dimens.minTouchTarget)
                                .pressable(
                                    scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                                    role = Role.Button,
                                    onClick = { tvManager.disconnect(forgetSaved = false) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(EuthopiarColors.SurfaceSubtle, CircleShape)
                                    .border(EuthopiarGlassTokens.HairlineWidth, EuthopiarGlassTokens.HairlineBorder, CircleShape)
                                    .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing8),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Disconnect",
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.5.sp,
                                        color = EuthopiarColors.TextWhite88
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Prominent Handoff CTA when launched from Details or Player
                    if (pendingHandoff != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = Dimens.buttonHeight)
                                .pressable(
                                    enabled = !isSendingHandoff,
                                    scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                                    role = Role.Button,
                                    onClick = {
                                        coroutineScope.launch {
                                            isSendingHandoff = true
                                            actionFeedback = null
                                            val res = tvManager.playOnTv(pendingHandoff)
                                            isSendingHandoff = false
                                            res.fold(
                                                onSuccess = {
                                                    isActionError = false
                                                    try { haptic.performHapticFeedback(HapticFeedbackType.LongPress) } catch (_: Exception) {}
                                                    actionFeedback = "Sent \"${pendingHandoff.title}\" to ${tv.name}"
                                                    onShowMessage?.invoke(actionFeedback!!)
                                                    onHandoffSent?.invoke()
                                                },
                                                onFailure = { err ->
                                                    isActionError = true
                                                    actionFeedback = err.message ?: "Unable to start playback on TV"
                                                }
                                            )
                                        }
                                    }
                                )
                                .clip(CircleShape)
                                .background(Color.White, CircleShape)
                                .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing12),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSendingHandoff) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(Dimens.iconS),
                                    color = EuthopiarColors.TextDark,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CastConnected,
                                        contentDescription = null,
                                        tint = EuthopiarColors.TextDark,
                                        modifier = Modifier.size(Dimens.iconM)
                                    )
                                    Text(
                                        text = "Play \"${pendingHandoff.title}\" on TV",
                                        style = AppGlassTypography.primaryButton,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = EuthopiarGlassTokens.HairlineWidth,
                        color = EuthopiarGlassTokens.HairlineDivider
                    )

                    // Now Playing & Playback Transport Remote
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing16)
                    ) {
                        val activeTitle = nowPlaying?.title?.takeIf { it.isNotBlank() }
                        if (activeTitle != null) {
                            val np = nowPlaying!!
                            Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacing8)) {
                                Text(
                                    text = activeTitle,
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = EuthopiarColors.TextWhite96
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (np.seasonNumber != null && np.episodeNumber != null) {
                                    val epLabel = np.episodeTitle?.takeIf { it.isNotBlank() }
                                    Text(
                                        text = buildString {
                                            append("S${np.seasonNumber}:E${np.episodeNumber}")
                                            if (epLabel != null) append(" · $epLabel")
                                        },
                                        style = AppGlassTypography.caption.tabularNumbers(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (np.durationMs > 0L) {
                                    val fraction = (np.positionMs.toFloat() / np.durationMs.toFloat()).coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(Dimens.spacing4)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                    ) {
                                        if (fraction > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(Dimens.spacing4)
                                                    .graphicsLayer {
                                                        scaleX = fraction
                                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                                    }
                                                    .clip(CircleShape)
                                                    .background(Color.White)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = formatTimecode(np.positionMs),
                                            style = AppGlassTypography.caption.copy(fontSize = 11.5.sp).tabularNumbers()
                                        )
                                        Text(
                                            text = formatTimecode(np.durationMs),
                                            style = AppGlassTypography.caption.copy(fontSize = 11.5.sp).tabularNumbers()
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Nothing actively playing on TV",
                                style = AppGlassTypography.caption.copy(fontSize = 13.sp)
                            )
                        }

                        // Primary transport row (-10s / Play-Pause / +10s)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RemoteIconPill(
                                icon = Icons.Outlined.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("seek_relative", valueMs = -10_000L)) }
                            )

                            val isTvPlaying = nowPlaying?.isPlaying == true
                            Box(
                                modifier = Modifier
                                    .size(Dimens.spacing56)
                                    .pressable(
                                        scaleDown = EuthopiarMotionTokens.PressScaleCompact,
                                        role = Role.Button,
                                        onClickLabel = if (isTvPlaying) "Pause TV" else "Play TV",
                                        onClick = {
                                            tvManager.sendCommandAsync(
                                                TvRemoteCommand(if (isTvPlaying) "pause" else "play")
                                            )
                                        }
                                    )
                                    .clip(CircleShape)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isTvPlaying) LucideIcons.Pause else LucideIcons.Play,
                                    contentDescription = if (isTvPlaying) "Pause TV" else "Play TV",
                                    tint = EuthopiarColors.TextDark,
                                    modifier = Modifier.size(Dimens.iconL)
                                )
                            }

                            RemoteIconPill(
                                icon = Icons.Outlined.Forward10,
                                contentDescription = "Forward 10 seconds",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("seek_relative", valueMs = 10_000L)) }
                            )
                        }

                        // Episode & Stop controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                        ) {
                            RemoteActionPill(
                                icon = Icons.Outlined.SkipPrevious,
                                label = "Prev ep",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("prev_episode")) },
                                modifier = Modifier.weight(1f)
                            )
                            RemoteActionPill(
                                icon = Icons.Outlined.Stop,
                                label = "Stop",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("stop")) },
                                modifier = Modifier.weight(1f)
                            )
                            RemoteActionPill(
                                icon = Icons.Outlined.SkipNext,
                                label = "Next ep",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("next_episode")) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Volume controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                        ) {
                            RemoteActionPill(
                                icon = LucideIcons.VolumeDown,
                                label = "Vol -",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("volume_down")) },
                                modifier = Modifier.weight(1f)
                            )
                            RemoteActionPill(
                                icon = LucideIcons.VolumeMute,
                                label = "Mute",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("volume_mute")) },
                                modifier = Modifier.weight(1f)
                            )
                            RemoteActionPill(
                                icon = LucideIcons.VolumeUp,
                                label = "Vol +",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("volume_up")) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = EuthopiarGlassTokens.HairlineWidth,
                        color = EuthopiarGlassTokens.HairlineDivider
                    )

                    // D-Pad + System Keys
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                    ) {
                        RemoteIconPill(
                            icon = Icons.Outlined.KeyboardArrowUp,
                            contentDescription = "D-Pad Up",
                            onClick = { tvManager.sendCommandAsync(TvRemoteCommand("dpad_up")) }
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing16),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RemoteIconPill(
                                icon = Icons.Outlined.KeyboardArrowLeft,
                                contentDescription = "D-Pad Left",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("dpad_left")) }
                            )
                            Box(
                                modifier = Modifier
                                    .size(Dimens.spacing56)
                                    .pressable(
                                        scaleDown = EuthopiarMotionTokens.PressScaleCompact,
                                        role = Role.Button,
                                        onClickLabel = "Select",
                                        onClick = { tvManager.sendCommandAsync(TvRemoteCommand("dpad_center")) }
                                    )
                                    .clip(CircleShape)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "OK",
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = EuthopiarColors.TextDark
                                    )
                                )
                            }
                            RemoteIconPill(
                                icon = Icons.Outlined.KeyboardArrowRight,
                                contentDescription = "D-Pad Right",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("dpad_right")) }
                            )
                        }
                        RemoteIconPill(
                            icon = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "D-Pad Down",
                            onClick = { tvManager.sendCommandAsync(TvRemoteCommand("dpad_down")) }
                        )

                        Spacer(modifier = Modifier.height(Dimens.spacing4))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                        ) {
                            RemoteActionPill(
                                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                                label = "Back",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("back")) },
                                modifier = Modifier.weight(1f)
                            )
                            RemoteActionPill(
                                icon = Icons.Outlined.Home,
                                label = "Home",
                                onClick = { tvManager.sendCommandAsync(TvRemoteCommand("home")) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = EuthopiarGlassTokens.HairlineWidth,
                        color = EuthopiarGlassTokens.HairlineDivider
                    )

                    // Phone Keyboard Bar for TV Search & URL fields
                    val inputActive = nowPlaying?.activeInputFocused == true
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimens.spacing8)
                    ) {
                        Text(
                            text = if (inputActive) {
                                "TV text field active"
                            } else {
                                "Send text to TV"
                            },
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
                                color = if (inputActive) EuthopiarColors.TextWhite96 else EuthopiarColors.TextWhite54
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        val sendText = {
                            val trimmed = keyboardText
                            if (trimmed.isNotEmpty()) {
                                tvManager.sendCommandAsync(TvRemoteCommand("text_input", text = trimmed))
                                keyboardText = ""
                                try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = Dimens.minTouchTarget)
                                .clip(ShapeM)
                                .background(EuthopiarColors.SurfaceSubtle)
                                .border(
                                    width = if (inputActive) Dimens.StrokeWidth else EuthopiarGlassTokens.HairlineWidth,
                                    color = if (inputActive) EuthopiarColors.HairlineBorderActive else EuthopiarGlassTokens.HairlineBorder,
                                    shape = ShapeM
                                )
                                .padding(start = Dimens.spacing12, end = Dimens.spacing4),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimens.spacing4)
                        ) {
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (keyboardText.isEmpty()) {
                                    Text(
                                        text = nowPlaying?.currentInputHint?.ifBlank { null } ?: "Search titles or paste URL…",
                                        style = TextStyle(
                                            fontFamily = AppFontFamily,
                                            fontSize = 13.5.sp,
                                            color = EuthopiarColors.TextWhite42
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = keyboardText,
                                    onValueChange = { keyboardText = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontSize = 14.sp,
                                        color = EuthopiarColors.TextWhite96
                                    ),
                                    cursorBrush = SolidColor(Color.White),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { sendText() }),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (keyboardText.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(Dimens.minTouchTarget)
                                        .pressable(
                                            scaleDown = EuthopiarMotionTokens.PressScaleCompact,
                                            role = Role.Button,
                                            onClickLabel = "Clear",
                                            onClick = { keyboardText = "" }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear",
                                        tint = EuthopiarColors.TextWhite54,
                                        modifier = Modifier.size(Dimens.iconS)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(Dimens.minTouchTarget)
                                    .pressable(
                                        enabled = keyboardText.isNotEmpty(),
                                        scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                                        role = Role.Button,
                                        onClickLabel = "Send text to TV",
                                        onClick = sendText
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(ShapeS)
                                        .background(if (keyboardText.isNotEmpty()) Color.White else EuthopiarColors.SurfaceSelected),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Send,
                                        contentDescription = "Send text to TV",
                                        tint = if (keyboardText.isNotEmpty()) EuthopiarColors.TextDark else EuthopiarColors.TextWhite42,
                                        modifier = Modifier.size(Dimens.iconS)
                                    )
                                }
                            }
                        }
                    }

                    // One-tap Setup Sync Push with loading indicator
                    val isAnyPushActive = isPushingAddons || isPushingDebrid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spacing12)
                    ) {
                        RemoteActionPill(
                            icon = Icons.Outlined.Extension,
                            label = "Push addons",
                            enabled = !isAnyPushActive,
                            isLoading = isPushingAddons,
                            onClick = {
                                coroutineScope.launch {
                                    isPushingAddons = true
                                    val res = tvManager.pushConfigToTv(includeAddons = true, includeDebridKeys = false)
                                    isPushingAddons = false
                                    isActionError = res.isFailure
                                    actionFeedback = res.getOrElse { it.message ?: "Push failed" }
                                    onShowMessage?.invoke(actionFeedback!!)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        RemoteActionPill(
                            icon = Icons.Outlined.Key,
                            label = "Push Debrid keys",
                            enabled = !isAnyPushActive,
                            isLoading = isPushingDebrid,
                            onClick = {
                                coroutineScope.launch {
                                    isPushingDebrid = true
                                    val res = tvManager.pushConfigToTv(includeAddons = false, includeDebridKeys = true)
                                    isPushingDebrid = false
                                    isActionError = res.isFailure
                                    actionFeedback = res.getOrElse { it.message ?: "Push failed" }
                                    onShowMessage?.invoke(actionFeedback!!)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        val displayMessage = if (lastError != null && (actionFeedback == null || isActionError)) {
            lastError
        } else {
            actionFeedback
        }
        val isErrorBanner = lastError != null || isActionError

        AnimatedVisibility(
            visible = !displayMessage.isNullOrBlank(),
            enter = if (reduceMotion) fadeIn(snap()) else fadeIn(tween(Motion.DurationEnter, easing = Motion.EaseOutQuint)),
            exit = if (reduceMotion) fadeOut(snap()) else fadeOut(tween(Motion.DurationExit, easing = Motion.EaseOutQuint))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ShapeM)
                    .background(
                        if (isErrorBanner) EuthopiarColors.DestructiveSurface
                        else EuthopiarColors.SurfaceSubtle
                    )
                    .border(
                        width = EuthopiarGlassTokens.HairlineWidth,
                        color = if (isErrorBanner) EuthopiarColors.Error.copy(alpha = 0.35f) else EuthopiarGlassTokens.HairlineBorder,
                        shape = ShapeM
                    )
                    .padding(horizontal = Dimens.spacing12, vertical = Dimens.spacing12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacing8)
            ) {
                if (isErrorBanner) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = EuthopiarColors.DestructiveText,
                        modifier = Modifier.size(Dimens.iconS)
                    )
                }
                Text(
                    text = displayMessage.orEmpty(),
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        color = if (isErrorBanner) EuthopiarColors.DestructiveText else EuthopiarColors.TextWhite88
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TvCompanionInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    useMonospace: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Dimens.minTouchTarget)
            .clip(ShapeM)
            .background(EuthopiarColors.SurfaceSubtle)
            .border(EuthopiarGlassTokens.HairlineWidth, EuthopiarGlassTokens.HairlineBorder, ShapeM)
            .padding(horizontal = Dimens.spacing16, vertical = Dimens.spacing12),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 13.5.sp,
                    color = EuthopiarColors.TextWhite42
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = if (useMonospace) FontFamily.Monospace else AppFontFamily,
                fontSize = 14.sp,
                color = EuthopiarColors.TextWhite96
            ).tabularNumbers(),
            cursorBrush = SolidColor(Color.White),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RemoteIconPill(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val isAmoled = LocalAmoledMode.current
    val isLiquidGlass = LocalGlassStyle.current == GlassStyle.LIQUID
    val pillFill = if (isLiquidGlass) Color.White.copy(alpha = 0.09f) else EuthopiarColors.SurfaceSubtle
    val edgeMod = if (isLiquidGlass) {
        Modifier.liquidGlassButtonEdgeOverlay(shape = CircleShape, isAmoled = isAmoled)
    } else {
        Modifier.appleFrostedEdgeIllumination(
            shape = CircleShape,
            isAmoled = isAmoled,
            borderWidth = EuthopiarGlassTokens.HairlineWidth,
            borderColorOverride = EuthopiarGlassTokens.HairlineBorder,
            showBodySheen = true,
            showInnerTopGlow = true
        )
    }
    Box(
        modifier = Modifier
            .size(Dimens.minTouchTarget)
            .pressable(
                scaleDown = EuthopiarMotionTokens.PressScaleCompact,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            )
            .clip(CircleShape)
            .background(pillFill, CircleShape)
            .then(edgeMod),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(Dimens.iconL)
        )
    }
}

@Composable
private fun RemoteActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val isAmoled = LocalAmoledMode.current
    val isLiquidGlass = LocalGlassStyle.current == GlassStyle.LIQUID
    val pillFill = if (isLiquidGlass) Color.White.copy(alpha = 0.09f) else EuthopiarColors.SurfaceSubtle
    val edgeMod = if (isLiquidGlass) {
        Modifier.liquidGlassButtonEdgeOverlay(shape = CircleShape, isAmoled = isAmoled)
    } else {
        Modifier.appleFrostedEdgeIllumination(
            shape = CircleShape,
            isAmoled = isAmoled,
            borderWidth = EuthopiarGlassTokens.HairlineWidth,
            borderColorOverride = EuthopiarGlassTokens.HairlineBorder,
            showBodySheen = true,
            showInnerTopGlow = true
        )
    }
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = Dimens.minTouchTarget)
            .pressable(
                enabled = enabled && !isLoading,
                scaleDown = EuthopiarMotionTokens.PressScaleLarge,
                role = Role.Button,
                onClick = onClick
            )
            .clip(CircleShape)
            .background(pillFill, CircleShape)
            .then(edgeMod)
            .padding(horizontal = Dimens.spacing12, vertical = Dimens.spacing12),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dimens.iconS),
                color = Color.White,
                strokeWidth = 1.8.dp
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(Dimens.iconS)
            )
        }
        Spacer(modifier = Modifier.width(Dimens.spacing8))
        Text(
            text = label,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = EuthopiarColors.TextWhite88
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
