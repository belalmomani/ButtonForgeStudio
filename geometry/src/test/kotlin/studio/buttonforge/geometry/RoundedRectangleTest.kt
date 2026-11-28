package studio.buttonforge.geometry

import studio.buttonforge.geometry.hittest.HitTester
import studio.buttonforge.geometry.math.Vec2
import studio.buttonforge.geometry.ops.Resampling
import studio.buttonforge.geometry.path.CornerType
import studio.buttonforge.geometry.primitives.Primitives
import studio.buttonforge.geometry.primitives.roundedRectangle
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoundedRectangleTest {
    private val c = Vec2(100.0, 50.0)

    private fun shape(w: Double, h: Double, r: Double) = Primitives.roundedRectangle(c, w, h, r, IdSource()::nextId)

    @Test
    fun aNormalRoundedRectangleHasEightAnchorsAndStaysInsideItsBox() {
        val path = shape(200.0, 80.0, 20.0)
        val contour = path.contours.single()
        assertEquals(8, contour.anchors.size)
        assertTrue(contour.closed)
        assertTrue(contour.anchors.all { it.corner == CornerType.Smooth })
        val pts = Resampling.flatten(contour, 0.05)
        assertTrue(pts.all { it.x in 0.0 - 1e-6..200.0 + 1e-6 && it.y in 10.0 - 1e-6..90.0 + 1e-6 }, "inside 0..200 x 10..90")
        assertEquals(0.0, pts.minOf { it.x }, 1e-6)
        assertEquals(200.0, pts.maxOf { it.x }, 1e-6)
        assertEquals(10.0, pts.minOf { it.y }, 1e-6)
        assertEquals(90.0, pts.maxOf { it.y }, 1e-6)
    }

    @Test
    fun theCornerIsAQuarterCircleOfTheRequestedRadius() {
        val contour = shape(200.0, 80.0, 20.0).contours.single()
        // anchors: 0 (20,10)+ 1 (180,10) ... the top-right corner arc runs from anchor 1 to anchor 2 with centre (180, 30)
        val arc = contour.segment(1)
        val mid = arc.at(0.5)
        val expected = Vec2(180.0 + 20.0 * Math.sqrt(0.5), 30.0 - 20.0 * Math.sqrt(0.5))
        assertTrue(mid.distanceTo(expected) < 0.05, "mid=$mid expected=$expected")
        for (i in 0..10) assertTrue(abs(arc.at(i / 10.0).distanceTo(Vec2(180.0, 30.0)) - 20.0) < 0.05)
    }

    @Test
    fun cornersAreCutAndTheMiddleIsFilled() {
        val path = shape(200.0, 80.0, 20.0)
        assertTrue(HitTester.contains(path, Vec2(100.0, 50.0)))
        assertTrue(HitTester.contains(path, Vec2(10.0, 50.0)))
        assertFalse(HitTester.contains(path, Vec2(1.0, 11.0)), "the very corner is cut off")
        assertTrue(HitTester.contains(path, Vec2(25.0, 12.0)))
        assertFalse(HitTester.contains(path, Vec2(-5.0, 50.0)))
    }

    @Test
    fun aPillHasSixAnchorsAndACircleFour() {
        assertEquals(6, shape(200.0, 80.0, 40.0).contours.single().anchors.size)
        assertEquals(6, shape(200.0, 80.0, 500.0).contours.single().anchors.size, "a huge radius is limited to a pill")
        assertEquals(6, shape(80.0, 200.0, 40.0).contours.single().anchors.size)
        val circle = shape(80.0, 80.0, 40.0).contours.single()
        assertEquals(4, circle.anchors.size)
        for (p in Resampling.flatten(circle, 0.05)) assertTrue(abs(p.distanceTo(c) - 40.0) < 0.05)
    }

    @Test
    fun zeroRadiusIsAPlainSharpRectangle() {
        val contour = shape(200.0, 80.0, 0.0).contours.single()
        assertEquals(4, contour.anchors.size)
        assertTrue(contour.anchors.all { it.corner == CornerType.Sharp })
    }

    @Test
    fun idsAreUniqueAndBadSizesAreRejected() {
        val ids = IdSource(1)
        val a = Primitives.roundedRectangle(c, 200.0, 80.0, 20.0, ids::nextId).contours.single().anchors.map { it.id }
        assertEquals(a.size, a.toSet().size)
        assertFailsWith<IllegalArgumentException> { shape(0.0, 10.0, 1.0) }
        assertFailsWith<IllegalArgumentException> { shape(10.0, 10.0, -1.0) }
    }
}
