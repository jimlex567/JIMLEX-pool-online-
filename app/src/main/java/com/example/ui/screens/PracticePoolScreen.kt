package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DeepBaize
import com.example.ui.theme.ElevatedBaize
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianFelt
import com.example.ui.theme.SageSecondary
import com.example.ui.theme.TableFeltCenter
import com.example.ui.theme.TableFeltRich
import com.example.ui.theme.TableRailHighlight
import com.example.ui.theme.TableRailMahogany
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private const val TABLE_W = 1.0f
private const val TABLE_H = 1.82f
private const val BALL_R = 0.041f
private const val POCKET_R = 0.068f
private const val FRICTION = 0.985f

private data class PoolBall(
  val number: Int,
  val color: Color,
  val x: Float,
  val y: Float,
  val vx: Float = 0f,
  val vy: Float = 0f,
  val potted: Boolean = false,
)

private fun initialRack(): List<PoolBall> {
  val list = mutableListOf<PoolBall>()
  // Cue ball
  list += PoolBall(0, IvoryText, 0.5f, 1.38f)

  val colors = listOf(
    1 to Color(0xFFFACC15),
    2 to Color(0xFF2563EB),
    3 to Color(0xFFDC2626),
    4 to Color(0xFF7C3AED),
    8 to Color(0xFF111827),
    5 to Color(0xFFEA580C),
    6 to Color(0xFF16A34A),
    7 to Color(0xFF991B1B),
    9 to Color(0xFFEAB308),
    10 to Color(0xFF1D4ED8),
  )
  val apexX = 0.5f
  val apexY = 0.62f
  val spacing = BALL_R * 2.08f
  val rowDy = spacing * 0.866f
  var idx = 0
  for (row in 0 until 4) {
    val count = row + 1
    val startX = apexX - (row * spacing) / 2f
    for (col in 0 until count) {
      val (num, colColor) = colors[idx++]
      list += PoolBall(
        number = num,
        color = colColor,
        x = startX + col * spacing,
        y = apexY - row * rowDy,
      )
    }
  }
  return list
}

private val POCKETS = listOf(
  Offset(0.02f, 0.02f),
  Offset(0.98f, 0.02f),
  Offset(0.01f, TABLE_H / 2f),
  Offset(0.99f, TABLE_H / 2f),
  Offset(0.02f, TABLE_H - 0.02f),
  Offset(0.98f, TABLE_H - 0.02f),
)

@Composable
fun PracticePoolScreen(
  isAiMatch: Boolean,
  playerName: String,
  onMatchFinished: (modeLabel: String, opponentName: String, won: Boolean, ballsPotted: Int, xpEarned: Int) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val balls = remember { mutableStateListOf<PoolBall>().apply { addAll(initialRack()) } }
  var isMoving by remember { mutableStateOf(false) }
  var isAiming by remember { mutableStateOf(false) }
  var aimDx by remember { mutableFloatStateOf(0f) }
  var aimDy by remember { mutableFloatStateOf(-1f) }
  var power by remember { mutableFloatStateOf(0f) }
  var playerScore by remember { mutableIntStateOf(0) }
  var aiScore by remember { mutableIntStateOf(0) }
  var isPlayerTurn by remember { mutableStateOf(true) }
  var shotsTaken by remember { mutableIntStateOf(0) }
  var pottedThisShot by remember { mutableIntStateOf(0) }
  var statusText by remember { mutableStateOf("Drag back from cue ball to aim & shoot") }
  var showResultDialog by remember { mutableStateOf(false) }
  var matchWon by remember { mutableStateOf(true) }
  var matchRecorded by remember { mutableStateOf(false) }

  val modeLabel = if (isAiMatch) "8-Ball Match" else "8-Ball Practice"
  val opponentName = if (isAiMatch) "CueBot Pro" else "Solo Table"

  fun resetRack() {
    balls.clear()
    balls.addAll(initialRack())
    isMoving = false
    isAiming = false
    power = 0f
    playerScore = 0
    aiScore = 0
    isPlayerTurn = true
    shotsTaken = 0
    pottedThisShot = 0
    matchRecorded = false
    showResultDialog = false
    statusText = "Drag back from cue ball to aim & shoot"
  }

  fun shootCueBall(dirX: Float, dirY: Float, shotPower: Float) {
    val len = hypot(dirX, dirY).coerceAtLeast(0.001f)
    val nx = dirX / len
    val ny = dirY / len
    val speed = 0.015f + shotPower * 0.044f
    val cueIdx = balls.indexOfFirst { it.number == 0 }
    if (cueIdx >= 0) {
      val cue = balls[cueIdx]
      balls[cueIdx] = cue.copy(vx = nx * speed, vy = ny * speed, potted = false)
      pottedThisShot = 0
      shotsTaken++
      isMoving = true
      statusText = if (isPlayerTurn) "Shot in play..." else "$opponentName is shooting..."
    }
  }

  // Physics simulation loop
  LaunchedEffect(isMoving) {
    if (!isMoving) return@LaunchedEffect
    while (isMoving) {
      // Sub-step twice for crisp collisions
      repeat(2) {
        for (i in balls.indices) {
          val b = balls[i]
          if (b.potted) continue
          var nx = b.x + b.vx * 0.5f
          var ny = b.y + b.vy * 0.5f
          var nvx = b.vx
          var nvy = b.vy

          if (nx - BALL_R < 0.025f) {
            nx = 0.025f + BALL_R
            nvx = -nvx * 0.84f
          } else if (nx + BALL_R > TABLE_W - 0.025f) {
            nx = TABLE_W - 0.025f - BALL_R
            nvx = -nvx * 0.84f
          }
          if (ny - BALL_R < 0.025f) {
            ny = 0.025f + BALL_R
            nvy = -nvy * 0.84f
          } else if (ny + BALL_R > TABLE_H - 0.025f) {
            ny = TABLE_H - 0.025f - BALL_R
            nvy = -nvy * 0.84f
          }

          balls[i] = b.copy(x = nx, y = ny, vx = nvx, vy = nvy)
        }

        // Elastic collisions between pairs
        for (i in 0 until balls.size) {
          val a = balls[i]
          if (a.potted) continue
          for (j in i + 1 until balls.size) {
            val b = balls[j]
            if (b.potted) continue
            val dx = b.x - a.x
            val dy = b.y - a.y
            val dist = hypot(dx, dy)
            val minDist = BALL_R * 2f
            if (dist < minDist && dist > 0.0001f) {
              val nx = dx / dist
              val ny = dy / dist
              val overlap = (minDist - dist) * 0.5f
              val rvx = b.vx - a.vx
              val rvy = b.vy - a.vy
              val relNormal = rvx * nx + rvy * ny
              var avx = a.vx
              var avy = a.vy
              var bvx = b.vx
              var bvy = b.vy
              if (relNormal < 0f) {
                val impulse = -relNormal * 0.96f
                avx -= impulse * nx
                avy -= impulse * ny
                bvx += impulse * nx
                bvy += impulse * ny
              }
              balls[i] = a.copy(x = a.x - nx * overlap, y = a.y - ny * overlap, vx = avx, vy = avy)
              balls[j] = b.copy(x = b.x + nx * overlap, y = b.y + ny * overlap, vx = bvx, vy = bvy)
            }
          }
        }

        // Pocket checks
        for (i in balls.indices) {
          val b = balls[i]
          if (b.potted) continue
          val inPocket = POCKETS.any { hypot(b.x - it.x, b.y - it.y) < POCKET_R }
          if (inPocket) {
            if (b.number == 0) {
              // Scratch: respawn cue ball safely at head spot
              balls[i] = b.copy(x = 0.5f, y = 1.42f, vx = 0f, vy = 0f, potted = false)
            } else {
              balls[i] = b.copy(potted = true, vx = 0f, vy = 0f)
              pottedThisShot++
              if (!isAiMatch || isPlayerTurn) playerScore++ else aiScore++
            }
          }
        }
      }

      // Apply friction & check if all stopped
      var anyMoving = false
      for (i in balls.indices) {
        val b = balls[i]
        if (b.potted) continue
        val nvx = b.vx * FRICTION
        val nvy = b.vy * FRICTION
        val speed = hypot(nvx, nvy)
        if (speed < 0.00055f) {
          balls[i] = b.copy(vx = 0f, vy = 0f)
        } else {
          balls[i] = b.copy(vx = nvx, vy = nvy)
          anyMoving = true
        }
      }
      isMoving = anyMoving
      delay(16L)
    }

    // Turn finished
    val remainingTargets = balls.count { it.number != 0 && !it.potted }
    if (remainingTargets == 0 || (isAiMatch && (playerScore >= 5 || aiScore >= 5))) {
      matchWon = !isAiMatch || playerScore >= aiScore
      if (!matchRecorded) {
        matchRecorded = true
        val xpEarned = (playerScore * 20) + if (matchWon) 60 else 15
        onMatchFinished(modeLabel, opponentName, matchWon, playerScore, xpEarned)
      }
      showResultDialog = true
      statusText = if (matchWon) "Victory! Rack cleared." else "$opponentName wins this rack."
    } else if (isAiMatch) {
      if (pottedThisShot == 0) {
        isPlayerTurn = !isPlayerTurn
      }
      statusText = if (isPlayerTurn) {
        if (pottedThisShot > 0) "Nice pot! Your turn continues." else "Your turn — aim & shoot!"
      } else {
        "$opponentName is lining up a shot..."
      }
    } else {
      statusText = if (pottedThisShot > 0) {
        "Pot! $playerScore / 10 balls cleared."
      } else {
        "Drag back from cue ball to aim & shoot"
      }
    }
  }

  // AI shot when it is CueBot Pro's turn
  LaunchedEffect(isAiMatch, isPlayerTurn, isMoving, showResultDialog) {
    if (isAiMatch && !isPlayerTurn && !isMoving && !showResultDialog) {
      delay(850)
      val cue = balls.firstOrNull { it.number == 0 && !it.potted } ?: return@LaunchedEffect
      val target = balls.filter { it.number != 0 && !it.potted }.minByOrNull {
        hypot(it.x - cue.x, it.y - cue.y)
      } ?: return@LaunchedEffect
      val jitterX = (Random.nextFloat() - 0.5f) * 0.08f
      val jitterY = (Random.nextFloat() - 0.5f) * 0.08f
      val dx = (target.x - cue.x) + jitterX
      val dy = (target.y - cue.y) + jitterY
      shootCueBall(dx, dy, 0.55f + Random.nextFloat() * 0.25f)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(DeepBaize, ObsidianFelt, ObsidianFelt))),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Top Match Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("table_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = GoldLight,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = modeLabel.uppercase(),
            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.4.sp, fontSize = 14.sp),
            color = GoldLight,
          )
          Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall,
            color = SageSecondary,
          )
        }
        IconButton(onClick = { resetRack() }, modifier = Modifier.testTag("table_reset_button")) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = "Reset rack",
            tint = EmeraldBright,
          )
        }
      }

      // Scoreboard Bar
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = DeepBaize,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = playerName.take(14),
              style = MaterialTheme.typography.labelSmall,
              color = if (isPlayerTurn) GoldLight else SageSecondary,
            )
            Text(
              text = "$playerScore POTTED",
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
              color = EmeraldBright,
            )
          }
          if (isAiMatch) {
            Text(
              text = "FIRST TO 5",
              style = MaterialTheme.typography.labelSmall,
              color = SageSecondary,
            )
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = opponentName,
                style = MaterialTheme.typography.labelSmall,
                color = if (!isPlayerTurn) GoldLight else SageSecondary,
              )
              Text(
                text = "$aiScore POTTED",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = GoldPrimary,
              )
            }
          } else {
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "SHOTS",
                style = MaterialTheme.typography.labelSmall,
                color = SageSecondary,
              )
              Text(
                text = "$shotsTaken",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = IvoryText,
              )
            }
          }
        }
      }

      // Interactive Billiards Table Canvas
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .widthIn(max = 460.dp)
          .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(isMoving, isPlayerTurn, showResultDialog) {
              if (isMoving || !isPlayerTurn || showResultDialog) return@pointerInput
              var startDrag = Offset.Zero
              detectDragGestures(
                onDragStart = { offset ->
                  startDrag = offset
                  isAiming = true
                  power = 0f
                },
                onDrag = { change, _ ->
                  change.consume()
                  val pull = startDrag - change.position
                  val dist = hypot(pull.x, pull.y)
                  if (dist > 8f) {
                    aimDx = pull.x / dist
                    aimDy = pull.y / dist
                    power = (dist / 260f).coerceIn(0.08f, 1f)
                  }
                },
                onDragEnd = {
                  if (isAiming && power > 0.1f) {
                    shootCueBall(aimDx, aimDy, power)
                  }
                  isAiming = false
                  power = 0f
                },
                onDragCancel = {
                  isAiming = false
                  power = 0f
                },
              )
            },
        ) {
          val railPad = 24.dp.toPx()
          val availW = size.width - railPad * 2
          val availH = size.height - railPad * 2
          val scale = minOf(availW / TABLE_W, availH / TABLE_H)
          val tablePxW = TABLE_W * scale
          val tablePxH = TABLE_H * scale
          val left = (size.width - tablePxW) / 2f
          val top = (size.height - tablePxH) / 2f

          // Outer mahogany frame
          drawRoundRect(
            brush = Brush.linearGradient(
              listOf(TableRailHighlight, TableRailMahogany, Color(0xFF28120B))
            ),
            topLeft = Offset(left - railPad * 0.72f, top - railPad * 0.72f),
            size = Size(tablePxW + railPad * 1.44f, tablePxH + railPad * 1.44f),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
          )
          // Brass trim outline
          drawRoundRect(
            color = GoldDeep.copy(alpha = 0.75f),
            topLeft = Offset(left - railPad * 0.72f, top - railPad * 0.72f),
            size = Size(tablePxW + railPad * 1.44f, tablePxH + railPad * 1.44f),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            style = Stroke(width = 2.dp.toPx()),
          )

          // Emerald felt playing surface
          drawRoundRect(
            brush = Brush.radialGradient(
              colors = listOf(TableFeltCenter, TableFeltRich, Color(0xFF0A3E2B)),
              center = Offset(left + tablePxW / 2f, top + tablePxH * 0.45f),
              radius = tablePxH * 0.68f,
            ),
            topLeft = Offset(left, top),
            size = Size(tablePxW, tablePxH),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
          )

          // Baulk head line
          drawLine(
            color = IvoryText.copy(alpha = 0.14f),
            start = Offset(left + 0.04f * scale, top + 1.38f * scale),
            end = Offset(left + (TABLE_W - 0.04f) * scale, top + 1.38f * scale),
            strokeWidth = 1.5.dp.toPx(),
          )

          // Brass pocket castings & dark pocket holes
          POCKETS.forEach { pocket ->
            val p = Offset(left + pocket.x * scale, top + pocket.y * scale)
            drawCircle(color = GoldPrimary.copy(alpha = 0.7f), radius = POCKET_R * scale * 1.06f, center = p)
            drawCircle(color = Color(0xFF040A07), radius = POCKET_R * scale * 0.86f, center = p)
          }

          // Aiming line and cue stick when aiming
          val cue = balls.firstOrNull { it.number == 0 && !it.potted }
          if (cue != null && isAiming && power > 0.08f && !isMoving) {
            val cuePos = Offset(left + cue.x * scale, top + cue.y * scale)
            val aimEnd = Offset(
              cuePos.x + aimDx * (0.45f + power * 0.55f) * scale,
              cuePos.y + aimDy * (0.45f + power * 0.55f) * scale,
            )
            drawLine(
              color = GoldLight.copy(alpha = 0.82f),
              start = cuePos,
              end = aimEnd,
              strokeWidth = 2.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
            )
            val pullback = (BALL_R + 0.04f + power * 0.22f) * scale
            val cueStart = Offset(cuePos.x - aimDx * pullback, cuePos.y - aimDy * pullback)
            val cueButt = Offset(cueStart.x - aimDx * 0.62f * scale, cueStart.y - aimDy * 0.62f * scale)
            drawLine(
              color = Color(0xFFDEB887),
              start = cueStart,
              end = cueButt,
              strokeWidth = 6.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              color = EmeraldBright,
              start = cueStart,
              end = Offset(cueStart.x - aimDx * 8f, cueStart.y - aimDy * 8f),
              strokeWidth = 6.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }

          // Draw balls with shadows & specular highlights
          balls.filter { !it.potted }.forEach { ball ->
            val center = Offset(left + ball.x * scale, top + ball.y * scale)
            val r = BALL_R * scale
            drawCircle(
              color = Color.Black.copy(alpha = 0.36f),
              radius = r,
              center = Offset(center.x + 2.5f, center.y + 4f),
            )
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(ball.color, ball.color.copy(alpha = 0.92f), Color.Black.copy(alpha = 0.65f)),
                center = Offset(center.x - r * 0.3f, center.y - r * 0.35f),
                radius = r * 1.6f,
              ),
              radius = r,
              center = center,
            )
            if (ball.number != 0) {
              drawCircle(color = IvoryText.copy(alpha = 0.92f), radius = r * 0.42f, center = center)
            }
            drawCircle(
              color = Color.White.copy(alpha = 0.48f),
              radius = r * 0.2f,
              center = Offset(center.x - r * 0.34f, center.y - r * 0.36f),
            )
          }
        }
      }

      // Shot Power Gauge
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = DeepBaize,
        border = BorderStroke(1.dp, EmeraldBorder),
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "POWER",
            style = MaterialTheme.typography.labelSmall,
            color = GoldLight,
          )
          LinearProgressIndicator(
            progress = { power },
            modifier = Modifier
              .weight(1f)
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = if (power > 0.75f) GoldLight else EmeraldBright,
            trackColor = ElevatedBaize,
          )
          Text(
            text = "${(power * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = IvoryText,
          )
        }
      }
    }
  }

  if (showResultDialog) {
    val xpEarned = (playerScore * 20) + if (matchWon) 60 else 15
    AlertDialog(
      onDismissRequest = { showResultDialog = false },
      containerColor = DeepBaize,
      titleContentColor = GoldLight,
      textContentColor = IvoryText,
      title = {
        Text(
          text = if (matchWon) "Match Victory!" else "Match Complete",
          style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp),
        )
      },
      text = {
        Text(
          text = "$playerScore balls potted • +$xpEarned XP earned and saved to your profile.",
          style = MaterialTheme.typography.bodyLarge,
          color = SageSecondary,
        )
      },
      confirmButton = {
        TextButton(onClick = { resetRack() }) {
          Text("PLAY AGAIN", color = GoldLight, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = onBack) {
          Text("BACK TO LOBBY", color = EmeraldBright)
        }
      },
    )
  }
}
