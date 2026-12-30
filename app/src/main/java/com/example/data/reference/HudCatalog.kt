package com.example.data.reference

import com.example.data.model.ClawType
import com.example.data.model.HudControlNode
import com.example.data.model.HudControlRole
import com.example.data.model.HudLayoutBlueprint

object HudCatalog {
  val layouts =
    listOf(
      HudLayoutBlueprint(
        clawType = ClawType.TWO_FINGER,
        title = "Classic 2-Thumb Layout",
        bestFor = "Beginners, compact phones, relaxed ranked sessions",
        fireButtonRange = "48% – 55%",
        controls =
          listOf(
            HudControlNode("MOVE", 0.16f, 0.72f, 24f, "55%", HudControlRole.MOVE),
            HudControlNode("GLOO", 0.25f, 0.84f, 15f, "60%", HudControlRole.GLOO),
            HudControlNode("FIRE", 0.82f, 0.69f, 23f, "52%", HudControlRole.FIRE),
            HudControlNode("SCOPE", 0.91f, 0.44f, 15f, "58%", HudControlRole.SCOPE),
            HudControlNode("JUMP", 0.92f, 0.62f, 14f, "54%", HudControlRole.JUMP),
            HudControlNode("CROUCH", 0.86f, 0.86f, 14f, "54%", HudControlRole.CROUCH),
            HudControlNode("SWAP", 0.78f, 0.16f, 14f, "55%", HudControlRole.WEAPON),
            HudControlNode("RLD", 0.90f, 0.24f, 13f, "50%", HudControlRole.RELOAD),
          ),
        tips =
          listOf(
            "Keep the right fire button low enough that your thumb can drag upward cleanly without hitting the top edge.",
            "Lower button opacity to 35%–45% once muscle memory settles so you have a clearer view of flanks.",
            "Place Gloo Wall near the bottom-left thumb arc for fast emergency cover.",
          ),
      ),
      HudLayoutBlueprint(
        clawType = ClawType.THREE_FINGER,
        title = "Agile 3-Finger Hybrid",
        bestFor = "Players transitioning to fast crouch-shot & jump-shot combos",
        fireButtonRange = "45% – 52%",
        controls =
          listOf(
            HudControlNode("MOVE", 0.16f, 0.74f, 23f, "52%", HudControlRole.MOVE),
            HudControlNode("L-FIRE", 0.14f, 0.20f, 18f, "62%", HudControlRole.FIRE),
            HudControlNode("GLOO", 0.28f, 0.84f, 16f, "65%", HudControlRole.GLOO),
            HudControlNode("FIRE", 0.83f, 0.71f, 21f, "48%", HudControlRole.FIRE),
            HudControlNode("SCOPE", 0.91f, 0.43f, 15f, "56%", HudControlRole.SCOPE),
            HudControlNode("JUMP", 0.92f, 0.62f, 15f, "58%", HudControlRole.JUMP),
            HudControlNode("CROUCH", 0.73f, 0.85f, 14f, "56%", HudControlRole.CROUCH),
            HudControlNode("SWAP", 0.78f, 0.16f, 15f, "58%", HudControlRole.WEAPON),
            HudControlNode("RLD", 0.90f, 0.24f, 13f, "50%", HudControlRole.RELOAD),
          ),
        tips =
          listOf(
            "Use your left index finger exclusively for the secondary fire button or quick weapon switch.",
            "Let your right thumb stay free for continuous aiming, dragging, and gloo placement.",
            "Practice jump + fire drills in Training Ground for 10 minutes a day to lock in index-finger timing.",
          ),
      ),
      HudLayoutBlueprint(
        clawType = ClawType.FOUR_FINGER,
        title = "Pro 4-Finger Claw",
        bestFor = "Clash Squad rushers, sniper quick-switchers, large screens",
        fireButtonRange = "42% – 50%",
        controls =
          listOf(
            HudControlNode("MOVE", 0.16f, 0.76f, 22f, "50%", HudControlRole.MOVE),
            HudControlNode("L-FIRE", 0.13f, 0.20f, 18f, "64%", HudControlRole.FIRE),
            HudControlNode("GLOO", 0.25f, 0.25f, 16f, "65%", HudControlRole.GLOO),
            HudControlNode("SWAP", 0.78f, 0.18f, 16f, "64%", HudControlRole.WEAPON),
            HudControlNode("SCOPE", 0.89f, 0.19f, 16f, "64%", HudControlRole.SCOPE),
            HudControlNode("JUMP", 0.92f, 0.48f, 14f, "56%", HudControlRole.JUMP),
            HudControlNode("CROUCH", 0.88f, 0.68f, 14f, "56%", HudControlRole.CROUCH),
            HudControlNode("FIRE", 0.77f, 0.74f, 20f, "46%", HudControlRole.FIRE),
            HudControlNode("RLD", 0.73f, 0.44f, 12f, "48%", HudControlRole.RELOAD),
          ),
        tips =
          listOf(
            "Left index handles Fire & Gloo Wall; right index handles Quick Weapon Switch & Scope.",
            "Keep your right thumb purely on camera tracking and vertical drag aim for laser control.",
            "Take short wrist breaks during long sessions to keep finger tension relaxed.",
          ),
      ),
    )

  fun forType(type: ClawType): HudLayoutBlueprint =
    layouts.firstOrNull { it.clawType == type } ?: layouts.first()
}
