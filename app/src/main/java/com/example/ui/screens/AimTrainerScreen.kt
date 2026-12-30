package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AimScoreEntity
import com.example.data.model.AimMode
import com.example.data.model.TargetDifficulty
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.GoldCrest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianSurfaceHighest
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessMint
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay

private enum class TrainerPhase {
  SETUP,
  PLAYING,
  RESULT,
}

private enum class ReactionStage {
  WAIT,
  READY,
  TOO_EARLY,
  ROUND_DONE,
}

private data class SessionResult(
  val mode: AimMode,
  val difficulty: TargetDifficulty,
  val score: Int,
  val hits: Int,
  val misses: Int,
  val accuracyPercent: Int,
  val avgReactionMs: Int,
  val bestCombo: Int,
  val isNewBest: Boolean,
)

@Composable
fun AimTrainerScreen(
  selectedMode: AimMode,
  selectedDifficulty: TargetDifficulty,
  recentScores: List<AimScoreEntity>,
  bestScore: Int?,
  onSelectMode: (AimMode) -> Unit,
  onSelectDifficulty: (TargetDifficulty) -> Unit,
  onSessionCompleted: (AimMode, TargetDifficulty, Int, Int, Int, Int, Int, Int) -> Unit,
  onClearScores: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var phase by remember { mutableStateOf(TrainerPhase.SETUP) }
  var lastResult by remember { mutableStateOf<SessionResult?>(null) }
  val haptic = LocalHapticFeedback.current

  when (phase) {
    TrainerPhase.SETUP -> {
      TrainerSetupView(
        selectedMode = selectedMode,
        selectedDifficulty = selectedDifficulty,
        recentScores = recentScores,
        onSelectMode = onSelectMode,
        onSelectDifficulty = onSelectDifficulty,
        onStart = { phase = TrainerPhase.PLAYING },
        onClearScores = {
          onClearScores()
          onShowMessage("Training history cleared")
        },
        modifier = modifier,
      )
    }
    TrainerPhase.PLAYING -> {
      if (selectedMode == AimMode.REACTION) {
        ReactionDrillArena(
          difficulty = selectedDifficulty,
          onCancel = { phase = TrainerPhase.SETUP },
          onFinish = { hits, misses, avgMs, score ->
            val accuracy = if (hits + misses == 0) 0 else ((hits * 100f) / (hits + misses)).roundToInt()
            val isNewBest = score > (bestScore ?: 0)
            lastResult =
              SessionResult(
                mode = selectedMode,
                difficulty = selectedDifficulty,
                score = score,
                hits = hits,
                misses = misses,
                accuracyPercent = accuracy,
                avgReactionMs = avgMs,
                bestCombo = hits,
                isNewBest = isNewBest,
              )
            onSessionCompleted(selectedMode, selectedDifficulty, score, hits, misses, accuracy, avgMs, hits)
            phase = TrainerPhase.RESULT
          },
          hapticHit = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
          modifier = modifier,
        )
      } else {
        TargetDrillArena(
          mode = selectedMode,
          difficulty = selectedDifficulty,
          onCancel = { phase = TrainerPhase.SETUP },
          onFinish = { score, hits, misses, avgMs, combo ->
            val total = hits + misses
            val accuracy = if (total == 0) 0 else ((hits * 100f) / total).roundToInt()
            val isNewBest = score > (bestScore ?: 0)
            lastResult =
              SessionResult(
                mode = selectedMode,
                difficulty = selectedDifficulty,
                score = score,
                hits = hits,
                misses = misses,
                accuracyPercent = accuracy,
                avgReactionMs = avgMs,
                bestCombo = combo,
                isNewBest = isNewBest,
              )
            onSessionCompleted(selectedMode, selectedDifficulty, score, hits, misses, accuracy, avgMs, combo)
            phase = TrainerPhase.RESULT
          },
          hapticHit = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) },
          modifier = modifier,
        )
      }
    }
    TrainerPhase.RESULT -> {
      val res = lastResult
      if (res == null) {
        phase = TrainerPhase.SETUP
      } else {
        ResultSummaryView(
          result = res,
          onPlayAgain = { phase = TrainerPhase.PLAYING },
          onBackToModes = { phase = TrainerPhase.SETUP },
          modifier = modifier,
        )
      }
    }
  }
}

@Composable
private fun TrainerSetupView(
  selectedMode: AimMode,
  selectedDifficulty: TargetDifficulty,
  recentScores: List<AimScoreEntity>,
  onSelectMode: (AimMode) -> Unit,
  onSelectDifficulty: (TargetDifficulty) -> Unit,
  onStart: () -> Unit,
  onClearScores: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SectionHeader(
          title = "Aim Trainer",
          subtitle = "Standalone reaction & accuracy practice arena",
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          AimMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            val accent =
              when (mode) {
                AimMode.FLICK_TAP -> SolarAmber
                AimMode.REACTION -> CyberCyan
                AimMode.PRECISION_DRAG -> GoldCrest
              }
            val icon =
              when (mode) {
                AimMode.FLICK_TAP -> Icons.Filled.TrackChanges
                AimMode.REACTION -> Icons.Filled.Bolt
                AimMode.PRECISION_DRAG -> Icons.Filled.Speed
              }
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
              border =
                BorderStroke(
                  1.dp,
                  if (selected) accent else MaterialTheme.colorScheme.outline,
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .clickable { onSelectMode(mode) }
                  .testTag("aim_mode_${mode.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(44.dp)
                      .clip(CircleShape)
                      .background(accent.copy(alpha = 0.18f)),
                ) {
                  Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = mode.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = mode.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (mode.durationSeconds > 0) {
                  StatusPill(
                    text = "${mode.durationSeconds}s",
                    accentColor = accent,
                    containerColor = ObsidianBg.copy(alpha = 0.6f),
                  )
                }
              }
            }
          }
        }
      }

      if (selectedMode != AimMode.REACTION) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Target Size & Speed",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                TargetDifficulty.entries.forEach { diff ->
                  val selected = diff == selectedDifficulty
                  Surface(
                    color =
                      if (selected) CyberCyan.copy(alpha = 0.16f)
                      else ObsidianSurfaceHighest.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border =
                      BorderStroke(
                        1.dp,
                        if (selected) CyberCyan else MaterialTheme.colorScheme.outline,
                      ),
                    modifier =
                      Modifier.weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectDifficulty(diff) }
                        .testTag("difficulty_${diff.name.lowercase()}"),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = diff.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) CyberCyan else MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      item {
        Button(
          onClick = onStart,
          colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("start_drill_button"),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Start ${selectedMode.label}",
            style = MaterialTheme.typography.titleLarge,
          )
        }
      }

      item {
        SectionHeader(
          title = "Recent Sessions",
          subtitle = "Saved locally on device",
          trailing =
            if (recentScores.isNotEmpty()) {
              {
                IconButton(
                  onClick = onClearScores,
                  modifier = Modifier.testTag("clear_scores_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.DeleteSweep,
                    contentDescription = "Clear training history",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            } else null,
        )
      }

      if (recentScores.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(34.dp),
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = stringResource(R.string.empty_scores_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.empty_scores_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(recentScores.take(10), key = { it.id }) { item ->
          ScoreHistoryRow(item)
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ScoreHistoryRow(item: AimScoreEntity) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${item.mode} • ${item.difficulty}",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "Acc ${item.accuracyPercent}% • ${item.avgReactionMs}ms avg • Max x${item.bestCombo}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(8.dp))
      Text(
        text = "${item.score} pts",
        style = MaterialTheme.typography.titleMedium,
        color = GoldCrest,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
private fun TargetDrillArena(
  mode: AimMode,
  difficulty: TargetDifficulty,
  onCancel: () -> Unit,
  onFinish: (score: Int, hits: Int, misses: Int, avgMs: Int, bestCombo: Int) -> Unit,
  hapticHit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  var timeLeft by remember { mutableIntStateOf(mode.durationSeconds) }
  var score by remember { mutableIntStateOf(0) }
  var hits by remember { mutableIntStateOf(0) }
  var misses by remember { mutableIntStateOf(0) }
  var combo by remember { mutableIntStateOf(0) }
  var bestCombo by remember { mutableIntStateOf(0) }
  var reactionSumMs by remember { mutableLongStateOf(0L) }
  var lastReactionMs by remember { mutableIntStateOf(0) }

  // Target normalized coordinates [0.14..0.86]
  var targetX by remember { mutableFloatStateOf(0.5f) }
  var targetY by remember { mutableFloatStateOf(0.5f) }
  var spawnNanos by remember { mutableLongStateOf(System.nanoTime()) }
  var ripplePos by remember { mutableStateOf<Offset?>(null) }
  var rippleColor by remember { mutableStateOf(CyberCyan) }
  var rippleAlpha by remember { mutableFloatStateOf(0f) }
  var hitTriggeredForDrag by remember { mutableStateOf(false) }

  val baseRadiusDp = (if (mode == AimMode.PRECISION_DRAG) 32f else 36f) * difficulty.radiusFactor

  fun respawnTarget() {
    targetX = Random.nextFloat() * 0.72f + 0.14f
    targetY =
      if (mode == AimMode.PRECISION_DRAG) {
        Random.nextFloat() * 0.42f + 0.36f
      } else {
        Random.nextFloat() * 0.72f + 0.14f
      }
    spawnNanos = System.nanoTime()
    hitTriggeredForDrag = false
  }

  // Countdown timer
  LaunchedEffect(Unit) {
    while (timeLeft > 0) {
      delay(1000L)
      timeLeft -= 1
    }
    val avgMs = if (hits == 0) 0 else (reactionSumMs / hits).toInt()
    onFinish(score, hits, misses, avgMs, bestCombo)
  }

  // Smooth drift for Precision Drag mode
  LaunchedEffect(mode) {
    if (mode == AimMode.PRECISION_DRAG) {
      var vx = 0.0048f * difficulty.speedFactor
      while (timeLeft > 0) {
        delay(16L)
        targetX += vx
        if (targetX < 0.15f || targetX > 0.85f) {
          vx = -vx
          targetX = targetX.coerceIn(0.15f, 0.85f)
        }
      }
    }
  }

  // Fade hit ripple
  LaunchedEffect(ripplePos, rippleAlpha) {
    if (rippleAlpha > 0f) {
      delay(16L)
      rippleAlpha = (rippleAlpha - 0.08f).coerceAtLeast(0f)
    }
  }

  Column(
    modifier = modifier.fillMaxSize().padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Top live telemetry strip
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        HudStat("TIME", "${timeLeft}s", if (timeLeft <= 5) DangerCoral else SolarAmber)
        HudStat("SCORE", score.toString(), GoldCrest)
        HudStat("COMBO", "x$combo", CyberCyan)
        HudStat("AVG", if (lastReactionMs > 0) "${lastReactionMs}ms" else "—", SuccessMint)
        IconButton(onClick = onCancel, modifier = Modifier.testTag("cancel_drill_button")) {
          Icon(Icons.Filled.Close, contentDescription = "Exit drill", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }

    Text(
      text =
        if (mode == AimMode.PRECISION_DRAG)
          "Swipe upward through or tap the moving head-zone target"
        else "Tap target rings quickly — inner gold core awards bonus points",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    // Interactive Play Arena
    BoxWithConstraints(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(ObsidianBg)
          .testTag("aim_arena_canvas")
    ) {
      val radiusPx = with(density) { baseRadiusDp.dp.toPx() }
      val widthPx = with(density) { maxWidth.toPx() }
      val heightPx = with(density) { maxHeight.toPx() }

      Canvas(
        modifier =
          Modifier.fillMaxSize()
            .pointerInput(mode, difficulty) {
              if (mode == AimMode.PRECISION_DRAG) {
                detectDragGestures(
                  onDragStart = { hitTriggeredForDrag = false },
                  onDrag = { change, _ ->
                    if (!hitTriggeredForDrag) {
                      val cx = targetX * widthPx
                      val cy = targetY * heightPx
                      val dist = hypot(change.position.x - cx, change.position.y - cy)
                      if (dist <= radiusPx * 1.25f) {
                        hitTriggeredForDrag = true
                        val elapsedMs = ((System.nanoTime() - spawnNanos) / 1_000_000L).coerceIn(80L, 4000L)
                        lastReactionMs = elapsedMs.toInt()
                        reactionSumMs += elapsedMs
                        hits += 1
                        combo += 1
                        if (combo > bestCombo) bestCombo = combo
                        val bullseye = dist <= radiusPx * 0.5f
                        score += (if (bullseye) 160 else 110) + (combo * 10)
                        ripplePos = Offset(cx, cy)
                        rippleColor = if (bullseye) GoldCrest else CyberCyan
                        rippleAlpha = 0.9f
                        hapticHit()
                        respawnTarget()
                      }
                    }
                  },
                )
              }
            }
            .pointerInput(mode, difficulty) {
              detectTapGestures { tap ->
                val cx = targetX * widthPx
                val cy = targetY * heightPx
                val dist = hypot(tap.x - cx, tap.y - cy)
                if (dist <= radiusPx * 1.15f) {
                  val elapsedMs = ((System.nanoTime() - spawnNanos) / 1_000_000L).coerceIn(80L, 4000L)
                  lastReactionMs = elapsedMs.toInt()
                  reactionSumMs += elapsedMs
                  hits += 1
                  combo += 1
                  if (combo > bestCombo) bestCombo = combo
                  val bullseye = dist <= radiusPx * 0.45f
                  score += (if (bullseye) 150 else 100) + (combo * 8)
                  ripplePos = Offset(cx, cy)
                  rippleColor = if (bullseye) GoldCrest else CyberCyan
                  rippleAlpha = 0.95f
                  hapticHit()
                  respawnTarget()
                } else {
                  misses += 1
                  combo = 0
                  ripplePos = tap
                  rippleColor = DangerCoral
                  rippleAlpha = 0.7f
                }
              }
            }
      ) {
        // Subtle arena grid lines
        val step = 48.dp.toPx()
        var gx = step
        while (gx < size.width) {
          drawLine(
            color = ObsidianSurfaceHigh.copy(alpha = 0.45f),
            start = Offset(gx, 0f),
            end = Offset(gx, size.height),
            strokeWidth = 1.dp.toPx(),
          )
          gx += step
        }
        var gy = step
        while (gy < size.height) {
          drawLine(
            color = ObsidianSurfaceHigh.copy(alpha = 0.45f),
            start = Offset(0f, gy),
            end = Offset(size.width, gy),
            strokeWidth = 1.dp.toPx(),
          )
          gy += step
        }

        // Hit / miss feedback ripple
        val rPos = ripplePos
        if (rPos != null && rippleAlpha > 0f) {
          val expand = (1f - rippleAlpha) * radiusPx * 1.8f
          drawCircle(
            color = rippleColor.copy(alpha = rippleAlpha),
            radius = radiusPx * 0.55f + expand,
            center = rPos,
            style = Stroke(width = 3.dp.toPx()),
          )
        }

        // Target rings
        val center = Offset(targetX * size.width, targetY * size.height)
        drawCircle(
          color = SolarAmber.copy(alpha = 0.16f),
          radius = radiusPx * 1.25f,
          center = center,
        )
        drawCircle(
          color = CyberCyan,
          radius = radiusPx,
          center = center,
          style = Stroke(width = 3.dp.toPx()),
        )
        drawCircle(
          color = SolarAmber.copy(alpha = 0.9f),
          radius = radiusPx * 0.62f,
          center = center,
          style = Stroke(width = 2.5.dp.toPx()),
        )
        drawCircle(
          color = GoldCrest,
          radius = radiusPx * 0.28f,
          center = center,
        )
      }
    }
  }
}

@Composable
private fun ReactionDrillArena(
  difficulty: TargetDifficulty,
  onCancel: () -> Unit,
  onFinish: (hits: Int, misses: Int, avgMs: Int, score: Int) -> Unit,
  hapticHit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalRounds = 5
  var round by remember { mutableIntStateOf(1) }
  var stage by remember { mutableStateOf(ReactionStage.WAIT) }
  var readyNanos by remember { mutableLongStateOf(0L) }
  var results by remember { mutableStateOf(listOf<Int>()) }
  var earlyCount by remember { mutableIntStateOf(0) }
  var lastMs by remember { mutableIntStateOf(0) }

  LaunchedEffect(round, stage) {
    if (stage == ReactionStage.WAIT) {
      delay(Random.nextLong(1400L, 3800L))
      readyNanos = System.nanoTime()
      stage = ReactionStage.READY
      hapticHit()
    } else if (stage == ReactionStage.TOO_EARLY || stage == ReactionStage.ROUND_DONE) {
      delay(950L)
      if (stage == ReactionStage.ROUND_DONE && round >= totalRounds) {
        val avg = if (results.isEmpty()) 0 else results.average().roundToInt()
        val score = (1000 - avg).coerceAtLeast(100) * results.size / totalRounds * 3
        onFinish(results.size, earlyCount, avg, score.coerceAtLeast(120))
      } else {
        if (stage == ReactionStage.ROUND_DONE) round += 1
        stage = ReactionStage.WAIT
      }
    }
  }

  val bgColor =
    when (stage) {
      ReactionStage.WAIT -> SolarAmber.copy(alpha = 0.24f)
      ReactionStage.READY -> CyberCyan.copy(alpha = 0.32f)
      ReactionStage.TOO_EARLY -> DangerCoral.copy(alpha = 0.28f)
      ReactionStage.ROUND_DONE -> SuccessMint.copy(alpha = 0.22f)
    }

  val borderColor =
    when (stage) {
      ReactionStage.WAIT -> SolarAmber
      ReactionStage.READY -> CyberCyan
      ReactionStage.TOO_EARLY -> DangerCoral
      ReactionStage.ROUND_DONE -> SuccessMint
    }

  Column(
    modifier = modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      StatusPill(
        text = "ROUND $round / $totalRounds",
        accentColor = CyberCyan,
        containerColor = MaterialTheme.colorScheme.surface,
      )
      IconButton(onClick = onCancel, modifier = Modifier.testTag("cancel_reaction_button")) {
        Icon(Icons.Filled.Close, contentDescription = "Exit reaction drill")
      }
    }

    Surface(
      shape = RoundedCornerShape(24.dp),
      color = bgColor,
      border = BorderStroke(2.dp, borderColor),
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .clickable {
            when (stage) {
              ReactionStage.WAIT -> {
                earlyCount += 1
                stage = ReactionStage.TOO_EARLY
              }
              ReactionStage.READY -> {
                val ms = ((System.nanoTime() - readyNanos) / 1_000_000L).toInt().coerceIn(50, 2500)
                lastMs = ms
                results = results + ms
                hapticHit()
                stage = ReactionStage.ROUND_DONE
              }
              else -> Unit
            }
          }
          .testTag("reaction_tap_zone"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Bolt,
          contentDescription = null,
          tint = borderColor,
          modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
          text =
            when (stage) {
              ReactionStage.WAIT -> "WAIT FOR CYAN..."
              ReactionStage.READY -> "TAP NOW!"
              ReactionStage.TOO_EARLY -> "TOO EARLY!"
              ReactionStage.ROUND_DONE -> "${lastMs} ms"
            },
          style = MaterialTheme.typography.displayMedium,
          color = MaterialTheme.colorScheme.onBackground,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
          text =
            when (stage) {
              ReactionStage.WAIT -> "Hold steady and tap anywhere the instant the panel turns cyan."
              ReactionStage.READY -> "Tap immediately!"
              ReactionStage.TOO_EARLY -> "Wait for the color change before tapping."
              ReactionStage.ROUND_DONE ->
                if (round >= totalRounds) "Calculating average..." else "Next round starting..."
            },
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }

    if (results.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        results.forEachIndexed { idx, ms ->
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text("R${idx + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("${ms}ms", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ResultSummaryView(
  result: SessionResult,
  onPlayAgain: () -> Unit,
  onBackToModes: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize().padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, if (result.isNewBest) GoldCrest else MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(64.dp)
              .clip(CircleShape)
              .background((if (result.isNewBest) GoldCrest else CyberCyan).copy(alpha = 0.16f)),
        ) {
          Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = if (result.isNewBest) GoldCrest else CyberCyan,
            modifier = Modifier.size(34.dp),
          )
        }

        if (result.isNewBest) {
          StatusPill(
            text = "NEW PERSONAL BEST",
            accentColor = GoldCrest,
            containerColor = GoldCrest.copy(alpha = 0.14f),
          )
        }

        Text(
          text = "${result.score} pts",
          style = MaterialTheme.typography.displayMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "${result.mode.label} • ${result.difficulty.label}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          ResultTile("Accuracy", "${result.accuracyPercent}%", CyberCyan, Modifier.weight(1f))
          ResultTile("Avg Speed", if (result.avgReactionMs > 0) "${result.avgReactionMs}ms" else "—", SolarAmber, Modifier.weight(1f))
          ResultTile("Best Combo", "x${result.bestCombo}", SuccessMint, Modifier.weight(1f))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = onBackToModes,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("result_back_button"),
          ) {
            Text("Modes", style = MaterialTheme.typography.labelLarge)
          }
          Button(
            onClick = onPlayAgain,
            colors = ButtonDefaults.buttonColors(containerColor = SolarAmber),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("result_retry_button"),
          ) {
            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Play Again", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun ResultTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
  Surface(
    color = ObsidianBg,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun HudStat(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
  }
}
