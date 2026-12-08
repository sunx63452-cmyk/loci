package app.loci.model

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PalaceLayoutTest {
    private val eps = 1e-4f

    @Test
    fun stationStraightAheadIsOnNegativeZ() {
        val p = PalaceLayout.pose(angleDeg = 0f, radius = 2f, y = 1.2f)
        assertEquals(0f, p.x, eps)
        assertEquals(1.2f, p.y, eps)
        assertEquals(-2f, p.z, eps)
        assertEquals(0f, p.yawDeg, eps)
    }

    @Test
    fun positiveAngleIsToTheRight() {
        val p = PalaceLayout.pose(angleDeg = 90f, radius = 1.5f, y = 1f)
        assertEquals(1.5f, p.x, eps)
        assertEquals(0f, p.z, eps)
    }

    @Test
    fun yawTurnsTheCardFaceTowardTheUser() {
        // A card faces +Z before rotation. Rotating +Z by yaw around +Y gives
        // (sin yaw, 0, cos yaw); that must point from the station back to the origin.
        for (angle in listOf(-150f, -80f, -20f, 0f, 45f, 90f, 135f, 180f)) {
            val p = PalaceLayout.pose(angle, radius = 1.6f, y = 1.2f)
            val yaw = Math.toRadians(p.yawDeg.toDouble())
            val normalX = sin(yaw).toFloat()
            val normalZ = cos(yaw).toFloat()
            val len = sqrt(p.x * p.x + p.z * p.z)
            assertEquals("angle $angle x", -p.x / len, normalX, eps)
            assertEquals("angle $angle z", -p.z / len, normalZ, eps)
        }
    }

    @Test
    fun arcSpansLeftToRightInFront() {
        val poses = PalaceLayout.poses(9, PalaceSettings(kind = LayoutKind.ARC))
        assertEquals(9, poses.size)
        assertTrue(poses.first().x < 0f)
        assertTrue(poses.last().x > 0f)
        assertEquals(0f, poses[4].x, eps)
        // Every station is in front of the user and at the chosen radius.
        for (p in poses) {
            assertTrue(p.z < 0f)
            assertEquals(PalaceSettings.DEFAULT_RADIUS, p.radius, eps)
        }
    }

    @Test
    fun ringSpreadsStationsEvenlyAroundTheUser() {
        val poses = PalaceLayout.poses(9, PalaceSettings(kind = LayoutKind.RING))
        val angles = poses.map(PalaceLayout::angleFromPose)
        for (i in 0 until 9) {
            val gap = PalaceLayout.shortestDelta(angles[i], angles[(i + 1) % 9])
            assertEquals(40f, gap, 1e-3f)
        }
    }

    @Test
    fun spiralClimbs() {
        val poses = PalaceLayout.poses(9, PalaceSettings(kind = LayoutKind.SPIRAL))
        assertTrue(poses.zipWithNext().all { (a, b) -> b.y > a.y })
        assertEquals(PalaceLayout.SPIRAL_CLIMB, poses.last().y - poses.first().y, eps)
    }

    @Test
    fun rotationTurnsTheWholePalace() {
        val base = PalaceLayout.poses(9, PalaceSettings())
        val turned = PalaceLayout.poses(9, PalaceSettings().rotated(30f))
        for ((a, b) in base.zip(turned)) {
            val delta = PalaceLayout.shortestDelta(
                PalaceLayout.angleFromPose(a), PalaceLayout.angleFromPose(b))
            assertEquals(30f, delta, 1e-3f)
            assertEquals(a.y, b.y, eps)
        }
    }

    @Test
    fun radiusIsClamped() {
        var s = PalaceSettings()
        repeat(20) { s = s.nearer() }
        assertEquals(PalaceSettings.MIN_RADIUS, s.radius, eps)
        repeat(30) { s = s.farther() }
        assertEquals(PalaceSettings.MAX_RADIUS, s.radius, eps)
    }

    @Test
    fun rotationWrapsAround() {
        var s = PalaceSettings()
        repeat(12) { s = s.rotated(PalaceSettings.ROTATION_STEP) }
        assertTrue(PalaceLayout.sameAngle(0f, s.rotationDeg))
        assertEquals(-90f, normalizeDeg(270f), eps)
        assertEquals(180f, normalizeDeg(-180f), eps)
    }

    @Test
    fun breadcrumbsFollowTheCircleBetweenStations() {
        val poses = PalaceLayout.poses(9, PalaceSettings())
        val crumbs = PalaceLayout.breadcrumbs(poses, perGap = 3)
        assertEquals(8 * 3, crumbs.size)
        for (c in crumbs) assertEquals(PalaceSettings.DEFAULT_RADIUS, c.radius, eps)
        // The first crumb lies between station 0 and station 1.
        val a0 = PalaceLayout.angleFromPose(poses[0])
        val a1 = PalaceLayout.angleFromPose(poses[1])
        val c0 = PalaceLayout.angleFromPose(crumbs[0])
        assertTrue(c0 > a0 && c0 < a1)
    }

    @Test
    fun breadcrumbsTakeTheShortWayAcrossBehindTheUser() {
        // Two stations at 170 and -170 degrees: the path should go through 180, not through 0.
        val a = PalaceLayout.pose(170f, 1.6f, 1.2f)
        val b = PalaceLayout.pose(-170f, 1.6f, 1.2f)
        val mid = PalaceLayout.breadcrumbs(listOf(a, b), perGap = 1).single()
        assertTrue(PalaceLayout.sameAngle(180f, PalaceLayout.angleFromPose(mid), 0.1f))
    }

    @Test
    fun emptyAndSingleLayouts() {
        assertTrue(PalaceLayout.poses(0, PalaceSettings()).isEmpty())
        val one = PalaceLayout.poses(1, PalaceSettings(kind = LayoutKind.SPIRAL)).single()
        assertEquals(0f, one.x, eps)
        assertTrue(PalaceLayout.breadcrumbs(listOf(one)).isEmpty())
    }
}
