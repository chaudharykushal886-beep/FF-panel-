package com.example.game.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.game.engine.DropPhase
import com.example.game.engine.GameWorldState
import com.example.game.engine.LootKind
import com.example.game.engine.PlayerActor
import com.example.game.engine.VehicleEntity
import com.example.game.model.GameMode
import com.example.game.model.GraphicsQuality
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun BattleWorldCanvas(
  world: GameWorldState,
  graphicsQuality: GraphicsQuality,
  modifier: Modifier = Modifier,
) {
  val popupPaint = remember {
    android.graphics.Paint().apply {
      isAntiAlias = true
      textAlign = android.graphics.Paint.Align.CENTER
      typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
  }
  val labelPaint = remember {
    android.graphics.Paint().apply {
      isAntiAlias = true
      textAlign = android.graphics.Paint.Align.CENTER
      color = android.graphics.Color.parseColor("#F3F6FA")
      textSize = 20f
      typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
  }
  val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(22f, 18f), 0f) }

  Canvas(modifier = modifier.fillMaxSize()) {
    val map = world.map
    val shakeX = if (world.screenShake > 0.1f) (Random.nextFloat() * 2f - 1f) * world.screenShake else 0f
    val shakeY = if (world.screenShake > 0.1f) (Random.nextFloat() * 2f - 1f) * world.screenShake else 0f

    drawRect(color = map.waterColor)

    val viewOffsetX = size.width / 2f - world.cameraX + shakeX
    val viewOffsetY = size.height / 2f - world.cameraY + shakeY

    translate(left = viewOffsetX, top = viewOffsetY) {
      // Island / Arena terrain
      drawRoundRect(
        color = map.groundBase,
        topLeft = Offset.Zero,
        size = Size(world.worldSize, world.worldSize),
        cornerRadius = CornerRadius(48f, 48f),
      )

      if (graphicsQuality.detailGrid) {
        val tile = 220f
        var tx = 0f
        var row = 0
        while (tx < world.worldSize) {
          var ty = 0f
          var col = 0
          while (ty < world.worldSize) {
            if ((row + col) % 2 == 0) {
              drawRect(
                color = map.groundAlt,
                topLeft = Offset(tx, ty),
                size = Size(tile.coerceAtMost(world.worldSize - tx), tile.coerceAtMost(world.worldSize - ty)),
              )
            }
            ty += tile
            col++
          }
          tx += tile
          row++
        }
      }

      // Roads
      val mid = world.worldSize / 2f
      drawRect(color = map.roadColor, topLeft = Offset(0f, mid - 58f), size = Size(world.worldSize, 116f))
      drawRect(color = map.roadColor, topLeft = Offset(mid - 58f, 0f), size = Size(116f, world.worldSize))
      drawLine(Color(0x66FFB703), Offset(0f, mid), Offset(world.worldSize, mid), 4f, pathEffect = dashEffect)
      drawLine(Color(0x66FFB703), Offset(mid, 0f), Offset(mid, world.worldSize), 4f, pathEffect = dashEffect)

      // Loot Crates
      for (crate in world.lootCrates) {
        if (crate.picked) continue
        val accent =
          when (crate.kind) {
            LootKind.MEDKIT -> Color(0xFF2BD98E)
            LootKind.GLOO -> Color(0xFF2CE6D2)
            LootKind.VEST -> Color(0xFFFFB703)
            LootKind.GRENADE -> Color(0xFFFF4D5E)
            LootKind.WEAPON -> Color(0xFFFF6B2B)
          }
        drawCircle(color = accent.copy(alpha = 0.22f), radius = 24f, center = Offset(crate.x, crate.y))
        drawRoundRect(color = Color(0xFF141923), topLeft = Offset(crate.x - 14f, crate.y - 14f), size = Size(28f, 28f), cornerRadius = CornerRadius(7f, 7f))
        drawRoundRect(color = accent, topLeft = Offset(crate.x - 14f, crate.y - 14f), size = Size(28f, 28f), cornerRadius = CornerRadius(7f, 7f), style = Stroke(width = 2.6f))
        labelPaint.textSize = 15f
        labelPaint.color = android.graphics.Color.WHITE
        drawContext.canvas.nativeCanvas.drawText(crate.label, crate.x, crate.y - 22f, labelPaint)
      }

      // Buildings
      for (b in world.buildings) {
        if (graphicsQuality.showShadows) {
          drawRoundRect(color = Color(0x55000000), topLeft = Offset(b.x + 12f, b.y + 14f), size = Size(b.w, b.h), cornerRadius = CornerRadius(10f, 10f))
        }
        drawRoundRect(color = map.buildingRoof, topLeft = Offset(b.x, b.y), size = Size(b.w, b.h), cornerRadius = CornerRadius(10f, 10f))
        drawRoundRect(color = Color(0xFF1B202A), topLeft = Offset(b.x + 10f, b.y + 10f), size = Size(b.w - 20f, b.h - 20f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(width = 3f))
        val trim = when (b.roofAccent) { 0 -> Color(0xFFFF6B2B); 1 -> Color(0xFF2CE6D2); else -> Color(0xFFFFB703) }
        drawRect(color = trim.copy(alpha = 0.65f), topLeft = Offset(b.x + 16f, b.y + 16f), size = Size(28f, 18f))
        drawRoundRect(color = Color(0xFF0E1117), topLeft = Offset(b.x, b.y), size = Size(b.w, b.h), cornerRadius = CornerRadius(10f, 10f), style = Stroke(width = 3f))
      }

      // Trees
      for (t in world.trees) {
        if (graphicsQuality.showShadows) {
          drawCircle(color = Color(0x44000000), radius = t.radius, center = Offset(t.x + 7f, t.y + 8f))
        }
        drawCircle(color = map.foliageColor.copy(alpha = 0.92f), radius = t.radius, center = Offset(t.x, t.y))
        drawCircle(color = map.foliageColor.copy(alpha = 0.65f), radius = t.radius * 0.62f, center = Offset(t.x - 4f, t.y - 4f))
      }

      // Vehicles
      for (v in world.vehicles) {
        if (!v.alive) {
          drawCircle(color = Color(0x99232328), radius = 28f, center = Offset(v.x, v.y))
          continue
        }
        drawVehicle(v, isNearby = v.id == world.nearbyVehicleId, showShadow = graphicsQuality.showShadows)
      }

      // Supply Airdrops with smoke flare
      for (drop in world.airdrops) {
        if (drop.looted) continue
        val pulse = 0.8f + 0.2f * kotlin.math.sin((world.tickCounter * 0.12f).toDouble()).toFloat()
        if (drop.altitude > 0f) {
          val scale = 1f + drop.altitude * 1.4f
          drawCircle(color = Color(0x44000000), radius = 20f * (1.2f - drop.altitude * 0.4f), center = Offset(drop.x, drop.y))
          val dy = -drop.altitude * 160f
          drawCircle(color = Color(0xAAFF6B2B), radius = 28f * scale * 0.55f, center = Offset(drop.x, drop.y + dy - 18f))
          drawRoundRect(color = Color(0xFFFFB703), topLeft = Offset(drop.x - 18f, drop.y + dy - 18f), size = Size(36f, 36f), cornerRadius = CornerRadius(6f, 6f))
        } else {
          drawCircle(color = Color(0x44FFB703).copy(alpha = 0.35f * pulse), radius = 56f * pulse, center = Offset(drop.x, drop.y))
          drawRoundRect(color = Color(0xFF1A2230), topLeft = Offset(drop.x - 22f, drop.y - 22f), size = Size(44f, 44f), cornerRadius = CornerRadius(8f, 8f))
          drawRoundRect(color = Color(0xFFFFB703), topLeft = Offset(drop.x - 22f, drop.y - 22f), size = Size(44f, 44f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(width = 3.5f))
          labelPaint.textSize = 18f
          labelPaint.color = android.graphics.Color.parseColor("#FFB703")
          drawContext.canvas.nativeCanvas.drawText("AIRDROP", drop.x, drop.y - 30f, labelPaint)
        }
      }

      // Gloo Walls
      for (gw in world.glooWalls) {
        val dmgRatio = (gw.hp.toFloat() / gw.maxHp.toFloat()).coerceIn(0f, 1f)
        rotate(degrees = (gw.angleRad * 180f / PI.toFloat()), pivot = Offset(gw.x, gw.y)) {
          drawRoundRect(color = gw.skin.glowColor, topLeft = Offset(gw.x - gw.thickness - 5f, gw.y - gw.width / 2f - 5f), size = Size(gw.thickness * 2f + 10f, gw.width + 10f), cornerRadius = CornerRadius(14f, 14f))
          drawRoundRect(color = gw.skin.fillColor.copy(alpha = 0.55f + 0.4f * dmgRatio), topLeft = Offset(gw.x - gw.thickness / 2f, gw.y - gw.width / 2f), size = Size(gw.thickness, gw.width), cornerRadius = CornerRadius(8f, 8f))
          drawRoundRect(color = gw.skin.borderColor, topLeft = Offset(gw.x - gw.thickness / 2f, gw.y - gw.width / 2f), size = Size(gw.thickness, gw.width), cornerRadius = CornerRadius(8f, 8f), style = Stroke(width = 3f))
          if (dmgRatio < 0.6f) {
            drawLine(Color.White.copy(alpha = 0.8f), Offset(gw.x - 4f, gw.y - 16f), Offset(gw.x + 5f, gw.y + 8f), 2f)
          }
        }
      }

      // Frag Grenades + blast warning circle
      for (g in world.grenades) {
        val urgent = (1f - (g.fuseRemaining / g.maxFuse)).coerceIn(0f, 1f)
        drawCircle(color = Color(0xFFFF4D5E).copy(alpha = 0.14f + 0.22f * urgent), radius = g.blastRadius, center = Offset(g.x, g.y))
        drawCircle(color = Color(0xFFFF4D5E), radius = g.blastRadius, center = Offset(g.x, g.y), style = Stroke(width = 2.5f))
        drawCircle(color = Color(0xFF1F2735), radius = 10f, center = Offset(g.x, g.y))
        drawCircle(color = if (urgent > 0.65f) Color(0xFFFF4D5E) else Color(0xFFFFB703), radius = 5.5f, center = Offset(g.x, g.y))
      }

      // Explosion Shockwave Rings
      for (ex in world.explosions) {
        val pct = 1f - (ex.life / ex.maxLife).coerceIn(0f, 1f)
        drawCircle(color = Color(0xFFFF6B2B).copy(alpha = (1f - pct) * 0.65f), radius = ex.radius * (0.3f + 0.85f * pct), center = Offset(ex.x, ex.y))
        drawCircle(color = Color(0xFFFFE066).copy(alpha = (1f - pct)), radius = ex.radius * (0.4f + 0.7f * pct), center = Offset(ex.x, ex.y), style = Stroke(width = 8f * (1f - pct) + 2f))
      }

      // Actors
      for (actor in world.actors) {
        if (!actor.alive || actor.inVehicleId != null) continue
        if (actor.isHuman && world.dropPhase == DropPhase.IN_PLANE) continue
        drawActor(
          actor = actor,
          isLockedTarget = actor.id == world.lockedTargetId,
          showShadow = graphicsQuality.showShadows,
          labelPaint = labelPaint,
          parachuteAlt = if (actor.isHuman && world.dropPhase == DropPhase.PARACHUTING) world.parachuteAltitude else 0f,
        )
      }

      // Bullet Tracers
      for (b in world.bullets) {
        drawLine(b.color.copy(alpha = 0.35f), Offset(b.prevX, b.prevY), Offset(b.x, b.y), 9f, StrokeCap.Round)
        drawLine(Color.White, Offset(b.prevX, b.prevY), Offset(b.x, b.y), 3.2f, StrokeCap.Round)
      }

      // Particles
      for (p in world.particles) {
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawCircle(p.color.copy(alpha = alpha), p.radius * (0.5f + 0.5f * alpha), Offset(p.x, p.y))
      }

      // Transport Plane (Battleground drop phase)
      if (world.dropPlane.active) {
        val pl = world.dropPlane
        rotate(degrees = (pl.angleRad * 180f / PI.toFloat()), pivot = Offset(pl.x, pl.y)) {
          // Ground shadow
          drawRoundRect(color = Color(0x44000000), topLeft = Offset(pl.x - 52f + 16f, pl.y - 12f + 22f), size = Size(104f, 24f), cornerRadius = CornerRadius(12f, 12f))
          // Wings
          drawRect(color = Color(0xFF4A5568), topLeft = Offset(pl.x - 16f, pl.y - 84f), size = Size(32f, 168f))
          drawRect(color = Color(0xFFFF6B2B), topLeft = Offset(pl.x - 12f, pl.y - 84f), size = Size(8f, 168f))
          // Tail
          drawRect(color = Color(0xFF3E4C5E), topLeft = Offset(pl.x - 54f, pl.y - 34f), size = Size(16f, 68f))
          // Fuselage
          drawRoundRect(color = Color(0xFFDDE3EC), topLeft = Offset(pl.x - 58f, pl.y - 14f), size = Size(116f, 28f), cornerRadius = CornerRadius(14f, 14f))
          drawRoundRect(color = Color(0xFF1E293B), topLeft = Offset(pl.x + 28f, pl.y - 8f), size = Size(18f, 16f), cornerRadius = CornerRadius(6f, 6f))
        }
      }

      // Safe Zone & storm
      drawCircle(Color(0x882CE6D2), world.zoneRadius, Offset(world.zoneCenterX, world.zoneCenterY), style = Stroke(width = 8f))
      drawCircle(Color(0x44FFFFFF), world.nextZoneRadius, Offset(world.zoneCenterX, world.zoneCenterY), style = Stroke(width = 3f, pathEffect = dashEffect))
      val stormPath =
        Path().apply {
          addRect(Rect(-1000f, -1000f, world.worldSize + 1000f, world.worldSize + 1000f))
          addOval(Rect(world.zoneCenterX - world.zoneRadius, world.zoneCenterY - world.zoneRadius, world.zoneCenterX + world.zoneRadius, world.zoneCenterY + world.zoneRadius))
          fillType = PathFillType.EvenOdd
        }
      drawPath(stormPath, Color(0x48104B8C))

      // Damage popups
      for (p in world.popups) {
        val alpha = ((p.life / p.maxLife) * 255).toInt().coerceIn(0, 255)
        popupPaint.textSize = if (p.isHeadshot) 28f else 21f
        popupPaint.color = android.graphics.Color.argb(alpha, (p.color.red * 255).toInt(), (p.color.green * 255).toInt(), (p.color.blue * 255).toInt())
        drawContext.canvas.nativeCanvas.drawText(p.text, p.x, p.y, popupPaint)
      }
    }

    // Center Hit Marker X flash
    if (world.hitMarkerTimer > 0f) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val c = if (world.hitMarkerHeadshot) Color(0xFFFFB703) else Color.White
      val inner = 10f
      val outer = if (world.hitMarkerHeadshot) 26f else 20f
      drawLine(c, Offset(cx - outer, cy - outer), Offset(cx - inner, cy - inner), 4f, StrokeCap.Round)
      drawLine(c, Offset(cx + outer, cy - outer), Offset(cx + inner, cy - inner), 4f, StrokeCap.Round)
      drawLine(c, Offset(cx - outer, cy + outer), Offset(cx - inner, cy + inner), 4f, StrokeCap.Round)
      drawLine(c, Offset(cx + outer, cy + outer), Offset(cx + inner, cy + inner), 4f, StrokeCap.Round)
    }

    drawMinimap(world)
  }
}

private fun DrawScope.drawVehicle(v: VehicleEntity, isNearby: Boolean, showShadow: Boolean) {
  val l = v.type.length
  val w = v.type.width
  rotate(degrees = (v.angleRad * 180f / PI.toFloat()), pivot = Offset(v.x, v.y)) {
    if (isNearby) {
      drawRoundRect(Color(0xAA2CE6D2), Offset(v.x - l / 2f - 8f, v.y - w / 2f - 8f), Size(l + 16f, w + 16f), CornerRadius(14f, 14f), style = Stroke(3.5f))
    }
    if (showShadow) {
      drawRoundRect(Color(0x55000000), Offset(v.x - l / 2f + 4f, v.y - w / 2f + 6f), Size(l, w), CornerRadius(9f, 9f))
    }
    drawRect(Color(0xFF12151C), Offset(v.x - l * 0.36f, v.y - w / 2f - 4f), Size(16f, 6f))
    drawRect(Color(0xFF12151C), Offset(v.x + l * 0.14f, v.y - w / 2f - 4f), Size(16f, 6f))
    drawRect(Color(0xFF12151C), Offset(v.x - l * 0.36f, v.y + w / 2f - 2f), Size(16f, 6f))
    drawRect(Color(0xFF12151C), Offset(v.x + l * 0.14f, v.y + w / 2f - 2f), Size(16f, 6f))
    drawRoundRect(v.type.bodyColor, Offset(v.x - l / 2f, v.y - w / 2f), Size(l, w), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xCC1E2D3D), Offset(v.x - l * 0.08f, v.y - w * 0.36f), Size(l * 0.30f, w * 0.72f), CornerRadius(4f, 4f))
    drawRect(v.type.accentColor, Offset(v.x - l * 0.4f, v.y - 3f), Size(l * 0.76f, 6f))
    drawCircle(Color(0xFFFFF3B0), 4f, Offset(v.x + l / 2f - 2f, v.y - w * 0.28f))
    drawCircle(Color(0xFFFFF3B0), 4f, Offset(v.x + l / 2f - 2f, v.y + w * 0.28f))
  }
  if (v.hp < v.maxHp) {
    val pct = (v.hp.toFloat() / v.maxHp.toFloat()).coerceIn(0f, 1f)
    drawRect(Color(0xAA0E1117), Offset(v.x - 24f, v.y - w / 2f - 14f), Size(48f, 6f))
    drawRect(Color(0xFFFFB703), Offset(v.x - 24f, v.y - w / 2f - 14f), Size(48f * pct, 6f))
  }
}

private fun DrawScope.drawActor(
  actor: PlayerActor,
  isLockedTarget: Boolean,
  showShadow: Boolean,
  labelPaint: android.graphics.Paint,
  parachuteAlt: Float,
) {
  val teamColor =
    when {
      actor.knocked -> Color(0xFFFF9F1C)
      actor.isHuman -> Color(0xFFFF6B2B)
      actor.teamId == 0 -> Color(0xFF2CE6D2)
      else -> Color(0xFFFF4D5E)
    }

  if (parachuteAlt > 0f) {
    drawCircle(Color(0x44000000), actor.radius * (1.8f - parachuteAlt * 0.6f), Offset(actor.x, actor.y + 18f))
    drawCircle(Color(0xDDFF6B2B), actor.radius * (1.6f + parachuteAlt * 1.1f), Offset(actor.x, actor.y - parachuteAlt * 46f))
    drawCircle(Color.White, actor.radius * (1.6f + parachuteAlt * 1.1f), Offset(actor.x, actor.y - parachuteAlt * 46f), style = Stroke(3f))
    return
  }

  // Heal aura
  if (actor.healTimer > 0f) {
    drawCircle(Color(0x552BD98E), actor.radius + 14f, Offset(actor.x, actor.y), style = Stroke(4f))
  }

  // Knocked pulsing bleed ring & Revive arc
  if (actor.knocked) {
    drawCircle(Color(0xAAFF4D5E), actor.radius + 10f, Offset(actor.x, actor.y), style = Stroke(3.5f))
    if (actor.reviveProgress > 0f) {
      drawArc(
        color = Color(0xFF2BD98E),
        startAngle = -90f,
        sweepAngle = actor.reviveProgress * 360f,
        useCenter = false,
        topLeft = Offset(actor.x - actor.radius - 16f, actor.y - actor.radius - 16f),
        size = Size((actor.radius + 16f) * 2f, (actor.radius + 16f) * 2f),
        style = Stroke(width = 6f, cap = StrokeCap.Round),
      )
    }
  }

  // Aim Lock reticle
  if (isLockedTarget) {
    drawCircle(Color(0xFFFFB703), actor.radius + 14f, Offset(actor.x, actor.y), style = Stroke(3.2f))
    val d = actor.radius + 20f
    drawLine(Color(0xFFFF6B2B), Offset(actor.x - d, actor.y), Offset(actor.x - actor.radius - 4f, actor.y), 3f)
    drawLine(Color(0xFFFF6B2B), Offset(actor.x + actor.radius + 4f, actor.y), Offset(actor.x + d, actor.y), 3f)
    drawLine(Color(0xFFFF6B2B), Offset(actor.x, actor.y - d), Offset(actor.x, actor.y - actor.radius - 4f), 3f)
    drawLine(Color(0xFFFF6B2B), Offset(actor.x, actor.y + actor.radius + 4f), Offset(actor.x, actor.y + d), 3f)
  }

  if (showShadow) {
    drawCircle(Color(0x55000000), actor.radius + 1f, Offset(actor.x + 4f, actor.y + 6f))
  }

  if (!actor.knocked) {
    rotate(degrees = (actor.angleRad * 180f / PI.toFloat()), pivot = Offset(actor.x, actor.y)) {
      drawRoundRect(actor.gunSkin.glowColor, Offset(actor.x + 2f, actor.y - 7f), Size(34f, 14f), CornerRadius(6f, 6f))
      drawRoundRect(actor.gunSkin.primaryColor, Offset(actor.x + 6f, actor.y - 4f), Size(28f, 8f), CornerRadius(3f, 3f))
      if (actor.muzzleFlashTimer > 0f) {
        drawCircle(actor.gunSkin.tracerColor, 14f, Offset(actor.x + 38f, actor.y))
        drawCircle(Color.White, 7f, Offset(actor.x + 38f, actor.y))
      }
    }
  }

  val bodyFill = if (actor.hurtFlashTimer > 0f) Color.White else if (actor.knocked) Color(0xFF3A1F24) else Color(0xFF1F2735)
  drawCircle(bodyFill, actor.radius, Offset(actor.x, actor.y))
  drawCircle(teamColor, actor.radius, Offset(actor.x, actor.y), style = Stroke(3.5f))
  drawCircle(actor.gunSkin.primaryColor.copy(alpha = 0.85f), actor.radius * 0.45f, Offset(actor.x, actor.y))

  if (!actor.isHuman) {
    val barW = 40f
    if (actor.knocked) {
      labelPaint.textSize = 16f
      labelPaint.color = android.graphics.Color.parseColor("#FFB703")
      drawContext.canvas.nativeCanvas.drawText("REVIVE (${actor.bleedTimer.toInt()}s)", actor.x, actor.y - 28f, labelPaint)
    } else {
      val hpRatio = (actor.hp.toFloat() / actor.maxHp.toFloat()).coerceIn(0f, 1f)
      drawRect(Color(0xCC0E1117), Offset(actor.x - barW / 2f, actor.y - 31f), Size(barW, 6f))
      drawRect(if (actor.teamId == 0) Color(0xFF2CE6D2) else Color(0xFFFF4D5E), Offset(actor.x - barW / 2f, actor.y - 31f), Size(barW * hpRatio, 6f))
      labelPaint.textSize = 15f
      labelPaint.color = android.graphics.Color.WHITE
      drawContext.canvas.nativeCanvas.drawText(actor.name, actor.x, actor.y - 36f, labelPaint)
    }
  }
}

private fun DrawScope.drawMinimap(world: GameWorldState) {
  val mapSize = 98.dp.toPx()
  val left = 12.dp.toPx()
  val top = 56.dp.toPx()
  val scale = mapSize / world.worldSize

  drawRoundRect(Color(0xCC0E1117), Offset(left, top), Size(mapSize, mapSize), CornerRadius(12f, 12f))
  drawRoundRect(Color(0xFF2C3648), Offset(left, top), Size(mapSize, mapSize), CornerRadius(12f, 12f), style = Stroke(2f))

  for (b in world.buildings) {
    drawRect(Color(0x669AA7BD), Offset(left + b.x * scale, top + b.y * scale), Size((b.w * scale).coerceAtLeast(3f), (b.h * scale).coerceAtLeast(3f)))
  }

  drawCircle(Color(0xFF2CE6D2), (world.zoneRadius * scale).coerceAtMost(mapSize / 2f), Offset(left + world.zoneCenterX * scale, top + world.zoneCenterY * scale), style = Stroke(2f))

  for (drop in world.airdrops) {
    if (!drop.looted) drawCircle(Color(0xFFFFB703), 4.5f, Offset(left + drop.x * scale, top + drop.y * scale))
  }
  for (v in world.vehicles) {
    if (v.alive) drawCircle(Color(0xFFFF9F1C), 2.8f, Offset(left + v.x * scale, top + v.y * scale))
  }
  for (a in world.actors) {
    if (!a.alive) continue
    val c = when {
      a.knocked -> Color(0xFFFFB703)
      a.isHuman -> Color.White
      a.teamId == 0 -> Color(0xFF2CE6D2)
      else -> Color(0xFFFF4D5E)
    }
    val show = a.isHuman || a.teamId == 0 || world.mode == GameMode.CLASSIC_SQUAD || a.muzzleFlashTimer > 0f || hypot(a.x - world.cameraX, a.y - world.cameraY) < 520f
    if (show) drawCircle(c, if (a.isHuman) 4.8f else 3.4f, Offset(left + a.x * scale, top + a.y * scale))
  }
}
