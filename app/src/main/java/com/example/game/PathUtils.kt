package com.example.game

import androidx.compose.runtime.Immutable

enum class LandmarkKind {
    OAK_TREE,
    PINE_TREE,
    POND,
    WOOD_BRIDGE,
    FLOWER_PATCH,
    FENCE_RUN,
    CRATE_STACK,
    STUMP_HERBS,
    STONE_WELL,
    LAVA_POOL,
    EMBER_ROCK,
    SIGNPOST
}

@Immutable
data class MapLandmark(
    val kind: LandmarkKind,
    val position: Vec2,
    val scale: Float = 1f
)

/**
 * Generates smooth, rounded, organic paths using Catmull-Rom spline interpolation so every map
 * winds naturally around ponds, stumps, gardens, and lava fissures instead of sharp 90° corners.
 */
object PathUtils {

    fun sampleSmoothPath(controlPoints: List<Vec2>, segmentsPerSpan: Int = 10): List<Vec2> {
        if (controlPoints.size < 3) return controlPoints
        val result = mutableListOf<Vec2>()
        val n = controlPoints.size
        for (i in 0 until n - 1) {
            val p0 = controlPoints[(i - 1).coerceAtLeast(0)]
            val p1 = controlPoints[i]
            val p2 = controlPoints[i + 1]
            val p3 = controlPoints[(i + 2).coerceAtMost(n - 1)]

            val steps = if (i == n - 2) segmentsPerSpan else segmentsPerSpan
            for (s in 0 until steps) {
                val t = s.toFloat() / steps.toFloat()
                result.add(catmullRom(p0, p1, p2, p3, t))
            }
        }
        result.add(controlPoints.last())
        return result
    }

    fun computePathLength(path: List<Vec2>): Float {
        if (path.size < 2) return 0f
        var total = 0f
        for (i in 0 until path.lastIndex) {
            total += path[i].distanceTo(path[i + 1])
        }
        return total
    }

    fun averagePathLength(paths: List<List<Vec2>>): Float =
        if (paths.isEmpty()) 1f else paths.map { computePathLength(it) }.average().toFloat()

    private fun catmullRom(p0: Vec2, p1: Vec2, p2: Vec2, p3: Vec2, t: Float): Vec2 {
        val t2 = t * t
        val t3 = t2 * t
        val x = 0.5f * (
            (2f * p1.x) +
                (-p0.x + p2.x) * t +
                (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * t2 +
                (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * t3
            )
        val y = 0.5f * (
            (2f * p1.y) +
                (-p0.y + p2.y) * t +
                (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
                (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3
            )
        return Vec2(x.coerceIn(0.05f, 0.95f), y.coerceIn(0.11f, 0.84f))
    }
}
