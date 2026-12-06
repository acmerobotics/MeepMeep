package com.noahbres.meepmeep.core.util

import com.acmerobotics.roadrunner.Pose2d
import com.acmerobotics.roadrunner.Vector2d
import kotlin.math.abs
import kotlin.math.max

/**
 * Footprint collision checks. A robot is a rectangle with `width` across (lateral) and
 * `height` along its heading, matching how [com.noahbres.meepmeep.core.entity.BotEntity] draws it.
 */
object CollisionUtil {
    @JvmStatic
    fun corners(pose: Pose2d, width: Double, height: Double): List<Vector2d> {
        val c = pose.heading.real
        val s = pose.heading.imag
        val hf = height / 2
        val hl = width / 2

        return listOf(
            Pair(hf, hl), Pair(hf, -hl), Pair(-hf, -hl), Pair(-hf, hl)
        ).map { (f, l) ->
            Vector2d(
                pose.position.x + f * c - l * s,
                pose.position.y + f * s + l * c
            )
        }
    }

    @JvmStatic
    fun hitsPerimeter(pose: Pose2d, width: Double, height: Double): Boolean {
        val limitX = FieldUtil.FIELD_WIDTH / 2.0
        val limitY = FieldUtil.FIELD_HEIGHT / 2.0
        return corners(pose, width, height).any { abs(it.x) > limitX || abs(it.y) > limitY }
    }

    @JvmStatic
    fun hitsCircle(pose: Pose2d, width: Double, height: Double, center: Vector2d, radius: Double): Boolean {
        val dx = center.x - pose.position.x
        val dy = center.y - pose.position.y
        val forward = dx * pose.heading.real + dy * pose.heading.imag
        val lateral = -dx * pose.heading.imag + dy * pose.heading.real

        val outsideF = max(abs(forward) - height / 2, 0.0)
        val outsideL = max(abs(lateral) - width / 2, 0.0)

        return outsideF * outsideF + outsideL * outsideL <= radius * radius
    }

    // Separating axis test between two oriented rectangles.
    @JvmStatic
    fun hitsRobot(
        a: Pose2d, aWidth: Double, aHeight: Double,
        b: Pose2d, bWidth: Double, bHeight: Double
    ): Boolean {
        val ca = corners(a, aWidth, aHeight)
        val cb = corners(b, bWidth, bHeight)

        val axes = listOf(
            Vector2d(a.heading.real, a.heading.imag), Vector2d(-a.heading.imag, a.heading.real),
            Vector2d(b.heading.real, b.heading.imag), Vector2d(-b.heading.imag, b.heading.real)
        )

        return axes.none { axis ->
            val pa = ca.map { it.x * axis.x + it.y * axis.y }
            val pb = cb.map { it.x * axis.x + it.y * axis.y }
            pa.maxOrNull()!! < pb.minOrNull()!! || pb.maxOrNull()!! < pa.minOrNull()!!
        }
    }
}
