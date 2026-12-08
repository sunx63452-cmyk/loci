package app.loci.model

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Where one station sits in stage space.
 *
 * Stage space: meters, right-handed, origin at the user's feet, +Y up, forward is -Z.
 *
 * @param yawDeg Rotation around +Y, in degrees, that turns a panel facing +Z so it faces the
 *   user standing at the origin.
 */
data class StationPose(val x: Float, val y: Float, val z: Float, val yawDeg: Float) {
    /** Horizontal distance from the user. */
    val radius: Float
        get() = sqrt(x * x + z * z)
}

/** Shapes of the palace path. */
enum class LayoutKind {
    /** A half circle in front of the user, at eye-friendly heights. */
    ARC,

    /** A full circle around the user: you turn around to visit every station. */
    RING,

    /** A climbing spiral: later stations are higher, like walking up a staircase. */
    SPIRAL,
}

/** User adjustable placement of the whole palace. */
data class PalaceSettings(
    val kind: LayoutKind = LayoutKind.ARC,
    /** Distance from the user to the stations, meters. */
    val radius: Float = DEFAULT_RADIUS,
    /** Extra rotation of the whole palace around the user, degrees, positive to the right. */
    val rotationDeg: Float = 0f,
) {
    fun nearer(): PalaceSettings = copy(radius = (radius - RADIUS_STEP).coerceAtLeast(MIN_RADIUS))

    fun farther(): PalaceSettings = copy(radius = (radius + RADIUS_STEP).coerceAtMost(MAX_RADIUS))

    fun rotated(byDeg: Float): PalaceSettings = copy(rotationDeg = normalizeDeg(rotationDeg + byDeg))

    companion object {
        const val DEFAULT_RADIUS = 1.8f
        const val MIN_RADIUS = 0.9f
        const val MAX_RADIUS = 3.0f
        const val RADIUS_STEP = 0.2f
        const val ROTATION_STEP = 30f
    }
}

/** Computes station poses. Pure math, no SDK types, so it is unit-tested on the JVM. */
object PalaceLayout {
    /** Height of the lowest stations, meters above the floor. */
    const val BASE_HEIGHT = 1.05f

    /** Height swing for the arc and ring paths, meters. */
    const val WAVE = 0.3f

    /** Half the width of the arc, degrees: stations stay inside a comfortable head turn. */
    const val ARC_HALF_SPAN = 65f

    /** Total climb of the spiral path, meters. */
    const val SPIRAL_CLIMB = 0.9f

    fun poses(count: Int, settings: PalaceSettings): List<StationPose> {
        require(count >= 0) { "count must not be negative" }
        if (count == 0) return emptyList()
        return List(count) { i ->
            val angleDeg = angleOf(i, count, settings.kind) + settings.rotationDeg
            val y = heightOf(i, count, settings.kind)
            pose(angleDeg, settings.radius, y)
        }
    }

    /** Pose of a point at [angleDeg] (0 = straight ahead, positive to the right). */
    fun pose(angleDeg: Float, radius: Float, y: Float): StationPose {
        val a = angleDeg.toRadians()
        return StationPose(
            x = radius * sin(a),
            y = y,
            z = -radius * cos(a),
            yawDeg = normalizeDeg(-angleDeg),
        )
    }

    /** Angle of station [i], degrees, before the user's rotation is applied. */
    fun angleOf(i: Int, count: Int, kind: LayoutKind): Float {
        if (count == 1) return 0f
        return when (kind) {
            // Spread left to right, like reading.
            LayoutKind.ARC -> -ARC_HALF_SPAN + 2 * ARC_HALF_SPAN * i / (count - 1)
            // Spread over the whole circle, starting straight ahead and turning right.
            LayoutKind.RING -> 360f * i / count
            // One and a half turns would put stations behind each other; use 300 degrees.
            LayoutKind.SPIRAL -> -150f + 300f * i / (count - 1)
        }
    }

    /** Height of station [i], meters. */
    fun heightOf(i: Int, count: Int, kind: LayoutKind): Float =
        when (kind) {
            LayoutKind.ARC,
            LayoutKind.RING -> BASE_HEIGHT + if (i % 2 == 0) WAVE else 0f
            LayoutKind.SPIRAL ->
                if (count == 1) BASE_HEIGHT else 0.75f + SPIRAL_CLIMB * i / (count - 1)
        }

    /**
     * Breadcrumb dots between consecutive stations, [perGap] dots in each gap, slightly below
     * the markers so they read as a path on the way to the next station.
     */
    fun breadcrumbs(poses: List<StationPose>, perGap: Int = 3, drop: Float = 0.12f): List<StationPose> {
        if (poses.size < 2 || perGap <= 0) return emptyList()
        return poses.zipWithNext().flatMap { (a, b) ->
            (1..perGap).map { k ->
                val t = k.toFloat() / (perGap + 1)
                // Interpolate along the circle (angle and radius), not the straight chord,
                // so the path follows the palace around the user.
                val angleA = angleFromPose(a)
                val angleB = angleFromPose(b)
                val angle = angleA + shortestDelta(angleA, angleB) * t
                val radius = a.radius + (b.radius - a.radius) * t
                val y = a.y + (b.y - a.y) * t - drop
                pose(angle, radius, y)
            }
        }
    }

    /** Angle of a pose, degrees, 0 = straight ahead, positive to the right. */
    fun angleFromPose(p: StationPose): Float = atan2(p.x, -p.z).toDegrees()

    /** Signed smallest rotation from [from] to [to], degrees in (-180, 180]. */
    fun shortestDelta(from: Float, to: Float): Float {
        var d = normalizeDeg(to - from)
        if (d <= -180f) d += 360f
        return d
    }

    /** True when two angles are equal within [epsilon] degrees, treating 360 as 0. */
    fun sameAngle(a: Float, b: Float, epsilon: Float = 0.01f): Boolean =
        abs(shortestDelta(a, b)) < epsilon
}

/** Wraps an angle into (-180, 180]. */
fun normalizeDeg(deg: Float): Float {
    var d = deg % 360f
    if (d > 180f) d -= 360f
    if (d <= -180f) d += 360f
    return d
}

private fun Float.toRadians(): Float = (this * PI / 180.0).toFloat()

private fun Float.toDegrees(): Float = (this * 180.0 / PI).toFloat()
