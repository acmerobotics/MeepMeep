package com.noahbres.meepmeep.core.entity

import com.acmerobotics.roadrunner.Pose2d
import com.acmerobotics.roadrunner.Vector2d
import com.noahbres.meepmeep.MeepMeep
import com.noahbres.meepmeep.core.scaleInToPixel
import com.noahbres.meepmeep.core.toScreenCoord
import com.noahbres.meepmeep.core.util.CollisionUtil
import java.awt.Color
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.Rectangle2D

/**
 * A solid field element: a circle or an axis-aligned rectangle.
 * Trajectories whose robot footprint overlaps an obstacle are tinted as colliding, and the
 * obstacle turns red while a bot is touching it. Transparent by default when the field
 * background already shows the element.
 */
class ObstacleEntity private constructor(
    override val meepMeep: MeepMeep,
    val center: Vector2d,
    private val radius: Double,
    // Full size along field X / Y for rectangles; null for circles.
    private val sizeX: Double?,
    private val sizeY: Double?,
    private val color: Color
) : Entity {
    companion object {
        val HIT_COLOR = Color(255, 30, 30, 200)

        @JvmStatic
        @JvmOverloads
        fun circle(meepMeep: MeepMeep, center: Vector2d, radius: Double, color: Color = Color(0, 0, 0, 0)) =
            ObstacleEntity(meepMeep, center, radius, null, null, color)

        @JvmStatic
        @JvmOverloads
        fun rectangle(
            meepMeep: MeepMeep, center: Vector2d, sizeX: Double, sizeY: Double, color: Color = Color(0, 0, 0, 0)
        ) = ObstacleEntity(meepMeep, center, 0.0, sizeX, sizeY, color)
    }

    override val tag = "OBSTACLE_ENTITY"

    override var zIndex: Int = 0

    var hit = false
        private set

    fun collides(pose: Pose2d, width: Double, height: Double): Boolean =
        if (sizeX == null || sizeY == null) {
            CollisionUtil.hitsCircle(pose, width, height, center, radius)
        } else {
            // A heading-0 pose has its forward extent along X.
            CollisionUtil.hitsRobot(pose, width, height, Pose2d(center, 0.0), sizeY, sizeX)
        }

    override fun update(deltaTime: Long) {
        hit = meepMeep.roadRunnerBots.any { collides(it.pose, it.width, it.height) }
    }

    override fun render(gfx: Graphics2D, canvasWidth: Int, canvasHeight: Int) {
        val fill = if (hit) HIT_COLOR else color
        if (fill.alpha == 0) return

        gfx.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        gfx.color = fill

        val c = center.toScreenCoord()
        if (sizeX == null || sizeY == null) {
            val r = radius.scaleInToPixel()
            gfx.fill(Ellipse2D.Double(c.x - r, c.y - r, 2 * r, 2 * r))
        } else {
            val w = sizeX.scaleInToPixel()
            val h = sizeY.scaleInToPixel()
            gfx.fill(Rectangle2D.Double(c.x - w / 2, c.y - h / 2, w, h))
        }
    }

    override fun setCanvasDimensions(canvasWidth: Double, canvasHeight: Double) {}
}
