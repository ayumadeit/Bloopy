package com.ayush.bloopy.game.physics

import com.ayush.bloopy.game.models.BubbleParticle
import com.ayush.bloopy.game.models.LevelConfig
import com.ayush.bloopy.game.models.PegEntity
import com.ayush.bloopy.game.models.RingEntity
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class PhysicsInput(
    val leftJetActive: Boolean = false,
    val rightJetActive: Boolean = false,
    val centerPulseActive: Boolean = false
)

data class PhysicsStepResult(
    val rings: List<RingEntity>,
    val bubbles: List<BubbleParticle>,
    val newlyScoredRings: Int
)

/**
 * Contract for Bloopy's water chamber physics simulation.
 *
 * Designed so the Phase-1 simplified water simulation can be swapped cleanly
 * for a full rigid-body + fluid-dynamics physics solver supporting:
 * - Buoyancy & depth-dependent pressure
 * - Gravity & rotational inertia
 * - Water resistance & vortex turbulence
 * - Directional nozzle impulses
 * - Ring rotation & tilt projection
 * - Chamber wall & peg-shaft collision
 * - Ring-to-ring elastic collision
 * - Accurate peg catching & stacking
 */
interface WaterPhysicsEngine {
    fun step(
        rings: List<RingEntity>,
        bubbles: List<BubbleParticle>,
        pegs: List<PegEntity>,
        level: LevelConfig,
        input: PhysicsInput,
        dtSeconds: Float,
        elapsedSeconds: Float
    ): PhysicsStepResult
}

/**
 * Phase-1 simplified water-ring movement simulation.
 * Runs in normalized chamber coordinates [0f..1f] to remain resolution-independent.
 */
class SimpleWaterSimulation : WaterPhysicsEngine {

    private var nextBubbleId = 1000

    override fun step(
        rings: List<RingEntity>,
        bubbles: List<BubbleParticle>,
        pegs: List<PegEntity>,
        level: LevelConfig,
        input: PhysicsInput,
        dtSeconds: Float,
        elapsedSeconds: Float
    ): PhysicsStepResult {
        val dt = dtSeconds.coerceIn(0.001f, 0.033f)
        val gravity = 0.34f * level.gravityScale
        val buoyancy = 0.09f
        val netSink = gravity - buoyancy
        val drag = (1f - 2.3f * dt).coerceIn(0.85f, 0.99f)
        val jetPower = 1.65f * level.jetStrengthScale

        var newlyScored = 0
        val updatedRings = ArrayList<RingEntity>(rings.size)

        for (ring in rings) {
            if (ring.isOnPeg && ring.pegIndex != null) {
                val peg = pegs.getOrNull(ring.pegIndex)
                if (peg != null) {
                    // Gently settle stacked rings near the peg shaft; strong center/adjacent jet can dislodge lightly if desired
                    val targetX = peg.x
                    val stackIndex = updatedRings.count { it.isOnPeg && it.pegIndex == peg.index }
                    val targetY = (peg.baseY - 0.038f - stackIndex * 0.026f).coerceAtLeast(peg.topY + 0.03f)
                    val nx = ring.x + (targetX - ring.x) * min(1f, 8f * dt)
                    val ny = ring.y + (targetY - ring.y) * min(1f, 8f * dt)
                    val nAngle = ring.angle * (1f - 6f * dt)
                    updatedRings.add(
                        ring.copy(
                            x = nx,
                            y = ny,
                            vx = 0f,
                            vy = 0f,
                            angle = nAngle,
                            angularVelocity = 0f
                        )
                    )
                    continue
                }
            }

            var vx = ring.vx
            var vy = ring.vy + netSink * dt
            var omega = ring.angularVelocity

            // Subtle ambient aquatic sway
            val sway = sin(elapsedSeconds * 2.1f + ring.id * 1.3f) * 0.03f
            vx += sway * dt

            // Left nozzle impulse (located around x = 0.16, y = 0.92)
            if (input.leftJetActive) {
                val dx = ring.x - 0.16f
                val dy = 0.95f - ring.y
                val dist = hypot(dx, dy).coerceAtLeast(0.08f)
                val falloff = (1f - (dist / 0.85f)).coerceIn(0.18f, 1f)
                val upward = jetPower * falloff * dt
                val inward = (0.34f - ring.x) * 1.25f * falloff * dt
                vy -= upward
                vx += inward + 0.22f * falloff * dt
                omega += (if (ring.x < 0.35f) 140f else -95f) * falloff * dt
            }

            // Right nozzle impulse (located around x = 0.84, y = 0.92)
            if (input.rightJetActive) {
                val dx = ring.x - 0.84f
                val dy = 0.95f - ring.y
                val dist = hypot(dx, dy).coerceAtLeast(0.08f)
                val falloff = (1f - (dist / 0.85f)).coerceIn(0.18f, 1f)
                val upward = jetPower * falloff * dt
                val inward = (0.66f - ring.x) * 1.25f * falloff * dt
                vy -= upward
                vx += inward - 0.22f * falloff * dt
                omega += (if (ring.x > 0.65f) -140f else 95f) * falloff * dt
            }

            // Center gentle swirl pulse
            if (input.centerPulseActive) {
                val dx = ring.x - 0.5f
                vy -= 0.72f * jetPower * dt
                vx += -dx * 0.45f * dt
                omega += (if (dx >= 0f) 75f else -75f) * dt
            }

            // Apply fluid drag
            vx *= drag
            vy *= drag
            omega *= (1f - 2.8f * dt).coerceIn(0.8f, 0.98f)

            // Clamp terminal speeds
            vx = vx.coerceIn(-0.95f, 0.95f)
            vy = vy.coerceIn(-1.15f, 0.75f)

            var nx = ring.x + vx * dt
            var ny = ring.y + vy * dt
            var nAngle = (ring.angle + omega * dt) % 360f

            // Chamber wall containment with soft plastic bounce
            val marginX = ring.radius + 0.02f
            val minY = ring.radius + 0.03f
            val maxY = 0.91f - ring.radius

            if (nx < marginX) {
                nx = marginX
                vx = abs(vx) * 0.48f
            } else if (nx > 1f - marginX) {
                nx = 1f - marginX
                vx = -abs(vx) * 0.48f
            }

            if (ny < minY) {
                ny = minY
                vy = abs(vy) * 0.35f
            } else if (ny > maxY) {
                ny = maxY
                vy = -abs(vy) * 0.22f
                vx *= 0.88f
            }

            // Peg tip capture detection (simplified phase-1 catch when descending over a peg tip)
            var landedOnPeg = false
            var landedPegIndex: Int? = null
            if (vy > -0.05f) {
                for (peg in pegs) {
                    val horizontalDist = abs(nx - peg.x)
                    val verticalDist = abs(ny - peg.topY)
                    if (horizontalDist < 0.044f && verticalDist < 0.055f) {
                        landedOnPeg = true
                        landedPegIndex = peg.index
                        newlyScored++
                        break
                    } else if (ny > peg.topY && ny < peg.baseY && horizontalDist < (peg.width * 0.5f + ring.radius * 0.45f)) {
                        // Gently deflect off side of peg shaft
                        val pushDir = if (nx >= peg.x) 1f else -1f
                        nx = peg.x + pushDir * (peg.width * 0.5f + ring.radius * 0.48f)
                        vx = pushDir * max(0.08f, abs(vx) * 0.4f)
                    }
                }
            }

            updatedRings.add(
                ring.copy(
                    x = nx,
                    y = ny,
                    vx = vx,
                    vy = vy,
                    angle = nAngle,
                    angularVelocity = omega,
                    isOnPeg = landedOnPeg,
                    pegIndex = landedPegIndex
                )
            )
        }

        // Light ring-to-ring separation for free-floating rings
        for (i in 0 until updatedRings.size) {
            val a = updatedRings[i]
            if (a.isOnPeg) continue
            for (j in i + 1 until updatedRings.size) {
                val b = updatedRings[j]
                if (b.isOnPeg) continue
                val dx = b.x - a.x
                val dy = b.y - a.y
                val dist = hypot(dx, dy)
                val minDist = (a.radius + b.radius) * 0.88f
                if (dist > 0.0001f && dist < minDist) {
                    val overlap = (minDist - dist) * 0.35f
                    val ux = dx / dist
                    val uy = dy / dist
                    updatedRings[i] = updatedRings[i].copy(
                        x = (updatedRings[i].x - ux * overlap).coerceIn(0.08f, 0.92f),
                        y = (updatedRings[i].y - uy * overlap).coerceIn(0.08f, 0.88f)
                    )
                    updatedRings[j] = updatedRings[j].copy(
                        x = (updatedRings[j].x + ux * overlap).coerceIn(0.08f, 0.92f),
                        y = (updatedRings[j].y + uy * overlap).coerceIn(0.08f, 0.88f)
                    )
                }
            }
        }

        // Update & spawn ambient + jet bubbles
        val updatedBubbles = updateBubbles(bubbles, input, dt)

        return PhysicsStepResult(
            rings = updatedRings,
            bubbles = updatedBubbles,
            newlyScoredRings = newlyScored
        )
    }

    private fun updateBubbles(
        bubbles: List<BubbleParticle>,
        input: PhysicsInput,
        dt: Float
    ): List<BubbleParticle> {
        val next = ArrayList<BubbleParticle>(bubbles.size + 6)
        for (b in bubbles) {
            val ny = b.y - b.speedY * dt
            if (ny > 0.03f) {
                val nx = (b.x + cos(b.wobblePhase + ny * 14f) * 0.035f * dt).coerceIn(0.04f, 0.96f)
                next.add(b.copy(x = nx, y = ny))
            }
        }

        // Ambient gentle bubbles
        if (next.size < 22 && Random.nextFloat() < 5.5f * dt) {
            next.add(
                BubbleParticle(
                    id = nextBubbleId++,
                    x = Random.nextFloat() * 0.84f + 0.08f,
                    y = 0.92f,
                    radius = Random.nextFloat() * 0.011f + 0.006f,
                    speedY = Random.nextFloat() * 0.18f + 0.14f,
                    wobblePhase = Random.nextFloat() * (2f * PI.toFloat()),
                    alpha = Random.nextFloat() * 0.35f + 0.35f
                )
            )
        }

        // Jet burst bubbles
        if (input.leftJetActive && next.size < 45 && Random.nextFloat() < 28f * dt) {
            next.add(
                BubbleParticle(
                    id = nextBubbleId++,
                    x = 0.14f + Random.nextFloat() * 0.12f,
                    y = 0.91f,
                    radius = Random.nextFloat() * 0.015f + 0.007f,
                    speedY = Random.nextFloat() * 0.38f + 0.32f,
                    wobblePhase = Random.nextFloat() * 6.28f,
                    alpha = 0.65f
                )
            )
        }

        if (input.rightJetActive && next.size < 45 && Random.nextFloat() < 28f * dt) {
            next.add(
                BubbleParticle(
                    id = nextBubbleId++,
                    x = 0.74f + Random.nextFloat() * 0.12f,
                    y = 0.91f,
                    radius = Random.nextFloat() * 0.015f + 0.007f,
                    speedY = Random.nextFloat() * 0.38f + 0.32f,
                    wobblePhase = Random.nextFloat() * 6.28f,
                    alpha = 0.65f
                )
            )
        }

        return next
    }
}
