package com.noahbres.meepmeep.core.entity

import com.acmerobotics.roadrunner.Vector2d
import com.noahbres.meepmeep.MeepMeep
import com.noahbres.meepmeep.core.scaleInToPixel
import com.noahbres.meepmeep.core.toScreenCoord
import com.noahbres.meepmeep.core.util.CollisionUtil
import com.noahbres.meepmeep.core.util.FieldUtil
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.Line2D
import java.awt.geom.Path2D

/** Outlines colliding bots and the perimeter walls they are hitting in red. */
class CollisionHighlightEntity(override val meepMeep: MeepMeep) : Entity {
    companion object {
        val HIGHLIGHT_COLOR = Color(255, 30, 30, 230)
    }

    override val tag = "COLLISION_HIGHLIGHT_ENTITY"

    override var zIndex: Int = 0

    private class BotHit(val outline: Path2D.Double?, val walls: Set<Wall>)

    private enum class Wall { LEFT, RIGHT, TOP, BOTTOM }

    private var hits = emptyList<BotHit>()

    override fun update(deltaTime: Long) {
        val bots = meepMeep.roadRunnerBots
        val obstacles = meepMeep.obstacles
        val limitX = FieldUtil.FIELD_WIDTH / 2.0
        val limitY = FieldUtil.FIELD_HEIGHT / 2.0

        hits = bots.mapNotNull { bot ->
            val w = bot.width
            val h = bot.height
            val corners = CollisionUtil.corners(bot.pose, w, h)

            val walls = mutableSetOf<Wall>()
            corners.forEach {
                if (it.x > limitX) walls.add(Wall.RIGHT)
                if (it.x < -limitX) walls.add(Wall.LEFT)
                if (it.y > limitY) walls.add(Wall.TOP)
                if (it.y < -limitY) walls.add(Wall.BOTTOM)
            }

            val colliding = walls.isNotEmpty() ||
                    obstacles.any { it.collides(bot.pose, w, h) } ||
                    bots.any {
                        it !== bot && CollisionUtil.hitsRobot(bot.pose, w, h, it.pose, it.width, it.height)
                    }

            if (!colliding) return@mapNotNull null

            val outline = Path2D.Double()
            corners.forEachIndexed { i, c ->
                val s = c.toScreenCoord()
                if (i == 0) outline.moveTo(s.x, s.y) else outline.lineTo(s.x, s.y)
            }
            outline.closePath()

            BotHit(outline, walls)
        }
    }

    override fun render(gfx: Graphics2D, canvasWidth: Int, canvasHeight: Int) {
        if (hits.isEmpty()) return

        gfx.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        gfx.color = HIGHLIGHT_COLOR

        gfx.stroke = BasicStroke(0.8.scaleInToPixel().toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        hits.forEach { it.outline?.let(gfx::draw) }

        val x = FieldUtil.FIELD_WIDTH / 2.0
        val y = FieldUtil.FIELD_HEIGHT / 2.0
        gfx.stroke = BasicStroke(1.5.scaleInToPixel().toFloat(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND)
        hits.flatMap { it.walls }.distinct().forEach { wall ->
            val (a, b) = when (wall) {
                Wall.LEFT -> Vector2d(-x, -y) to Vector2d(-x, y)
                Wall.RIGHT -> Vector2d(x, -y) to Vector2d(x, y)
                Wall.TOP -> Vector2d(-x, y) to Vector2d(x, y)
                Wall.BOTTOM -> Vector2d(-x, -y) to Vector2d(x, -y)
            }
            val sa = a.toScreenCoord()
            val sb = b.toScreenCoord()
            gfx.draw(Line2D.Double(sa.x, sa.y, sb.x, sb.y))
        }
    }

    override fun setCanvasDimensions(canvasWidth: Double, canvasHeight: Double) {}
}
