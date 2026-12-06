package com.noahbres.meepmeep.core.entity

import com.acmerobotics.roadrunner.Vector2d
import com.noahbres.meepmeep.MeepMeep
import com.noahbres.meepmeep.core.util.FieldUtil
import java.awt.Color

/**
 * Solid elements of the 2026 BIOBUZZ field, in field coordinates (inches, origin at the field
 * center) for the orientation of `FIELD_BIOBUZZ_OFFICIAL`. The HIVE frame is two A-frames
 * 49.46 in. apart (along Y, the pivot axis), each with a 38.95 in. long base bar (along X)
 * on the floor (manual Figure 9-8).
 */
object BiobuzzField {
    private const val FRAME_WIDTH = 49.46
    private const val FRAME_DEPTH = 38.95

    private const val RAIL_THICKNESS = 2.0
    private const val FLOWER_RADIUS = 3.0
    private const val FLOWER_OFFSET_ALONG_WALL = 23.5

    private val RAIL_COLOR = Color(60, 60, 60, 230)

    // The HIVEs hang from the frame, so only its two floor base bars (top and bottom of the HIVEs) can be run into.
    private fun hiveRails(meepMeep: MeepMeep): List<ObstacleEntity> {
        val y = FRAME_WIDTH / 2 - RAIL_THICKNESS / 2
        return listOf(y, -y).map {
            ObstacleEntity.rectangle(
                meepMeep,
                Vector2d(0.0, it),
                FRAME_DEPTH,
                RAIL_THICKNESS,
                RAIL_COLOR
            )
        }
    }

    private fun flowers(meepMeep: MeepMeep): List<ObstacleEntity> {
        val wall = FieldUtil.FIELD_WIDTH / 2.0 - FLOWER_RADIUS
        val along = FLOWER_OFFSET_ALONG_WALL
        return listOf(
            Vector2d(wall, along),
            Vector2d(along, -wall),
            Vector2d(-along, wall),
            Vector2d(-wall, -along)
        ).map { ObstacleEntity.circle(meepMeep, it, FLOWER_RADIUS) }
    }

    fun addEntities(meepMeep: MeepMeep): MeepMeep {
        hiveRails(meepMeep).forEach { meepMeep.addEntity(it) }
        flowers(meepMeep).forEach { meepMeep.addEntity(it) }
        return meepMeep
    }
}
