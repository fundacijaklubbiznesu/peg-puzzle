package com.Tavmano2.Xaknoz.presentation.game

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Tavmano2.Xaknoz.R
import com.Tavmano2.Xaknoz.core.config.GameConfig
import com.Tavmano2.Xaknoz.core.di.ServiceLocator
import com.Tavmano2.Xaknoz.core.theme.AccentChip
import com.Tavmano2.Xaknoz.core.theme.AccentClear
import com.Tavmano2.Xaknoz.core.theme.AccentPrimary
import com.Tavmano2.Xaknoz.core.theme.AccentSecondary
import com.Tavmano2.Xaknoz.core.theme.BgDeep
import com.Tavmano2.Xaknoz.core.theme.BgRaise
import com.Tavmano2.Xaknoz.core.theme.SurfaceAlt
import com.Tavmano2.Xaknoz.core.theme.SurfaceGlass
import com.Tavmano2.Xaknoz.core.theme.TextMuted
import com.Tavmano2.Xaknoz.core.theme.TextSecondary
import com.Tavmano2.Xaknoz.core.ui.AppBackdrop
import com.Tavmano2.Xaknoz.core.ui.BoardCanvas
import com.Tavmano2.Xaknoz.core.ui.PegNode
import com.Tavmano2.Xaknoz.core.ui.PrimaryButton
import com.Tavmano2.Xaknoz.core.ui.ScreenHeader
import com.Tavmano2.Xaknoz.core.ui.SecondaryButton
import com.Tavmano2.Xaknoz.core.ui.pegStagger
import com.Tavmano2.Xaknoz.domain.model.DropStep
import com.Tavmano2.Xaknoz.domain.model.PegType
import com.Tavmano2.Xaknoz.domain.model.Stage
import com.Tavmano2.Xaknoz.domain.model.StageSummary
import com.Tavmano2.Xaknoz.presentation.dialog.PauseDialog
import kotlin.math.floor
import kotlin.math.max

@Composable
fun GameScreen(
    levelIndex: Int,
    attempt: Int,
    onRoundEnd: (StageSummary) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(levelIndex, attempt) {
        viewModel.openStage(levelIndex, attempt)
    }
    LaunchedEffect(Unit) {
        viewModel.rounds.collect { summary -> onRoundEnd(summary) }
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.pauseDrop() }
    }

    val stage = state.stage
    val budgetColor = if (state.switchesLeft > 0) AccentSecondary else AccentPrimary
    val budgetLabel = stringResource(R.string.sd_switches_left, state.switchesLeft)

    AppBackdrop(
        modifier = modifier,
        overlay = listOf(
            BgDeep.copy(alpha = 0.84f),
            BgRaise.copy(alpha = 0.70f),
            SurfaceAlt.copy(alpha = 0.80f)
        ),
        grainCount = 2400,
        grainSeed = 2908,
        grainBright = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            ScreenHeader(
                title = stringResource(R.string.stage_label, levelIndex + 1),
                subtitle = stringResource(R.string.goal_bin, (stage?.goalBin ?: 0) + 1),
                backDescription = stringResource(R.string.cd_home),
                onBack = onMenu,
                trailing = {
                    Row(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .semantics {
                                stateDescription = budgetLabel
                                liveRegion = LiveRegionMode.Polite
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = stringResource(R.string.cd_bolt),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                R.string.fraction,
                                state.switchesLeft,
                                stage?.switchBudget ?: 0
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = budgetColor,
                            modifier = Modifier.graphicsLayer {
                                scaleX = if (state.budgetAlert) 1.18f else 1f
                                scaleY = if (state.budgetAlert) 1.18f else 1f
                            }
                        )
                    }
                }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (stage == null) {
                    CircularProgressIndicator(color = AccentSecondary)
                } else {
                    BoardArea(stage = stage, state = state, onNodeTap = viewModel::onNodeTap)
                }
            }

            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            Surface(
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 18.dp)
                    .fillMaxWidth()
                    .height(74.dp),
                shape = RoundedCornerShape(26.dp),
                color = BgDeep.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, AccentSecondary.copy(alpha = 0.24f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = viewModel::onPause,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.icon_pause),
                            contentDescription = stringResource(R.string.cd_pause),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    SecondaryButton(
                        text = stringResource(R.string.cta_reset),
                        onClick = viewModel::onReset,
                        modifier = Modifier.weight(1f),
                        enabled = state.phase != GamePhase.FALLING,
                        accent = AccentChip,
                        stateLabel = stringResource(R.string.cta_reset),
                        height = 50.dp
                    )
                    PrimaryButton(
                        text = stringResource(R.string.cta_drop),
                        onClick = viewModel::onDrop,
                        modifier = Modifier.weight(1.5f),
                        enabled = state.phase == GamePhase.BUILDING,
                        height = 54.dp
                    )
                }
            }
        }

        if (state.paused) {
            PauseDialog(
                onResume = viewModel::onResume,
                onReset = {
                    viewModel.onReset()
                    viewModel.onResume()
                },
                onMenu = onMenu
            )
        }
    }
}

@Composable
private fun BoardArea(
    stage: Stage,
    state: GameUiState,
    onNodeTap: (Int, Int) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val frame = (GameConfig.BOARD_PAD_DP + GameConfig.BOARD_BORDER_DP).dp
        val binHeight = GameConfig.BIN_STRIP_DP.dp
        val laneHeight = 26.dp
        val widthLimit = minOf(maxWidth - 32.dp, GameConfig.BOARD_MAX_DP.dp)
        val heightLimit = maxHeight - binHeight - laneHeight - 14.dp
        val cellByWidth = floor(((widthLimit - frame * 2) / stage.cols).value)
        val cellByHeight = floor(((heightLimit - frame * 2) / stage.rows).value)
        val cell: Dp = minOf(cellByWidth, cellByHeight).coerceAtLeast(18f).dp
        val boardWidth = cell * stage.cols + frame * 2
        val boardHeight = cell * stage.rows + frame * 2
        val stepMs = if (state.fastDrop) GameConfig.ROW_STEP_FAST_MS else GameConfig.ROW_STEP_NORMAL_MS

        val bob = rememberInfiniteTransition(label = "boardLoops")
        val chipScale by bob.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
            label = "chipScale"
        )
        val launcherAlpha by bob.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
            label = "launcherAlpha"
        )
        val goalGlow by bob.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
            label = "goalGlow"
        )

        val tokenSize = cell * 0.52f
        val currentStep = state.path.getOrNull(state.tokenStep) ?: DropStep(-1, stage.dropColumn)
        val tokenRow = max(currentStep.row, 0)
        val tokenFactor = if (currentStep.row < 0) 0.08f else 0.5f
        val targetX = cell * (currentStep.lane + 0.5f + pegStagger(tokenRow)) - tokenSize / 2
        val targetY = cell * (tokenRow + tokenFactor) - tokenSize / 2
        val tokenX by animateDpAsState(
            targetValue = targetX,
            animationSpec = tween(stepMs.toInt(), easing = LinearEasing),
            label = "tokenX"
        )
        val tokenY by animateDpAsState(
            targetValue = targetY,
            animationSpec = tween(stepMs.toInt(), easing = LinearEasing),
            label = "tokenY"
        )

        val trail = if (state.phase == GamePhase.FALLING) {
            state.path.take(state.tokenStep + 1).takeLast(5)
        } else {
            emptyList()
        }
        val previewSteps = if (state.showPreview && state.phase == GamePhase.BUILDING) {
            state.path
        } else {
            emptyList()
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(boardWidth)
                    .height(laneHeight)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = frame.toPx() + (stage.dropColumn + 0.5f + pegStagger(0)) * cell.toPx()
                    val span = size.height * 0.4f
                    drawLine(
                        color = AccentPrimary,
                        start = Offset(x - span, size.height * 0.2f),
                        end = Offset(x, size.height * 0.78f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                        alpha = launcherAlpha
                    )
                    drawLine(
                        color = AccentPrimary,
                        start = Offset(x, size.height * 0.78f),
                        end = Offset(x + span, size.height * 0.2f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                        alpha = launcherAlpha
                    )
                }
                Text(
                    text = stringResource(R.string.drop_lane),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.align(
                        if (stage.dropColumn >= stage.cols / 2) Alignment.CenterStart else Alignment.CenterEnd
                    )
                )
            }

            Surface(
                modifier = Modifier
                    .width(boardWidth)
                    .height(boardHeight),
                shape = RoundedCornerShape(18.dp),
                color = BgRaise.copy(alpha = 0.74f),
                border = BorderStroke(2.dp, AccentSecondary.copy(alpha = 0.28f))
            ) {
                Box(modifier = Modifier.padding(frame)) {
                    Column {
                        for (row in 0 until stage.rows) {
                            Row {
                                for (col in 0 until stage.cols) {
                                    val type = state.pegs
                                        .getOrNull(row)
                                        ?.getOrNull(col) ?: PegType.EMPTY
                                    val key = stage.cellKey(row, col)
                                    val editable = stage.isEditable(row, col)
                                    PegNode(
                                        type = type,
                                        locked = !editable,
                                        hasChip = stage.chipCells.contains(key) &&
                                            !state.collected.contains(key),
                                        highContrast = state.highContrast,
                                        flashing = state.flashCell == key,
                                        shaking = state.shakeCell == key,
                                        cell = cell,
                                        stagger = pegStagger(row),
                                        chipScale = chipScale,
                                        description = stringResource(R.string.cd_peg),
                                        stateLabel = pegStateLabel(type, editable),
                                        onTap = if (state.phase == GamePhase.BUILDING) {
                                            { onNodeTap(row, col) }
                                        } else {
                                            null
                                        }
                                    )
                                }
                            }
                        }
                    }
                    BoardCanvas(
                        steps = previewSteps,
                        cell = cell,
                        accent = AccentSecondary,
                        endAccent = AccentPrimary,
                        trailSteps = trail,
                        trailColor = Color(state.trailTint),
                        modifier = Modifier
                            .width(cell * stage.cols)
                            .height(cell * stage.rows)
                    )
                    Image(
                        painter = painterResource(R.drawable.sprite_1),
                        contentDescription = stringResource(R.string.cd_token),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color(state.skinTint)),
                        modifier = Modifier
                            .offset(x = tokenX, y = tokenY)
                            .size(tokenSize)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .width(boardWidth)
                    .height(binHeight)
                    .padding(horizontal = frame)
            ) {
                for (index in 0 until stage.cols) {
                    val isGoal = index == stage.goalBin
                    Box(
                        modifier = Modifier
                            .width(cell)
                            .fillMaxHeight()
                            .padding(horizontal = 1.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(
                                topStart = 4.dp,
                                topEnd = 4.dp,
                                bottomStart = 10.dp,
                                bottomEnd = 10.dp
                            ),
                            color = if (isGoal) {
                                AccentClear.copy(alpha = 0.12f + goalGlow * 0.1f)
                            } else {
                                SurfaceGlass.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                if (isGoal) 2.dp else 1.dp,
                                if (isGoal) AccentClear.copy(alpha = goalGlow) else TextMuted.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (isGoal) {
                                    Image(
                                        painter = painterResource(R.drawable.sprite_3),
                                        contentDescription = stringResource(R.string.cd_goal_bin),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(cell * 0.6f)
                                    )
                                    Text(
                                        text = stringResource(R.string.goal_tag),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AccentClear
                                    )
                                } else {
                                    Text(
                                        text = (index + 1).toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun pegStateLabel(type: PegType, editable: Boolean): String {
    val typeLabel = when (type) {
        PegType.EMPTY -> stringResource(R.string.peg_empty)
        PegType.SLIDE_LEFT -> stringResource(R.string.peg_left)
        PegType.SLIDE_RIGHT -> stringResource(R.string.peg_right)
        PegType.FLIP -> stringResource(R.string.peg_flip)
        PegType.BOOST -> stringResource(R.string.peg_boost)
        PegType.BLOCK -> stringResource(R.string.peg_block)
    }
    return if (editable) typeLabel else stringResource(R.string.peg_locked, typeLabel)
}
