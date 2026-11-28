package studio.buttonforge.geometry.primitives

import studio.buttonforge.geometry.math.Vec2
import studio.buttonforge.geometry.path.Anchor
import studio.buttonforge.geometry.path.AnchorId
import studio.buttonforge.geometry.path.CompoundPath
import studio.buttonforge.geometry.path.Contour
import studio.buttonforge.geometry.path.CornerType
import kotlin.math.min

private const val KAPPA = 0.5522847498307936
private const val EPS = 1e-9

/**
 * A rectangle with rounded corners, as ordinary editable anchors: two per corner (or one where a straight side has
 * shrunk to nothing, so a pill has 6 anchors and a circle has 4). [radius] is limited to half the shorter side;
 * 0 gives the plain sharp rectangle. Clockwise from the top-left, y grows downward.
 */
fun Primitives.roundedRectangle(center: Vec2, width: Double, height: Double, radius: Double, nextId: () -> AnchorId): CompoundPath {
    require(width > 0.0 && height > 0.0 && width.isFinite() && height.isFinite()) { "size must be positive" }
    require(radius >= 0.0 && radius.isFinite()) { "radius must not be negative" }
    val r = min(radius, min(width, height) / 2.0)
    if (r <= EPS) return rectangle(center, width, height, nextId)

    val k = r * KAPPA
    val left = center.x - width / 2.0
    val right = center.x + width / 2.0
    val top = center.y - height / 2.0
    val bottom = center.y + height / 2.0
    val straightX = width - 2.0 * r > EPS
    val straightY = height - 2.0 * r > EPS

    val anchors = ArrayList<Anchor>()
    fun add(x: Double, y: Double, inX: Double, inY: Double, outX: Double, outY: Double) {
        anchors += Anchor(nextId(), Vec2(x, y), Vec2(inX, inY), Vec2(outX, outY), CornerType.Smooth)
    }

    // top side, left to right
    if (straightX) {
        add(left + r, top, -k, 0.0, 0.0, 0.0)
        add(right - r, top, 0.0, 0.0, k, 0.0)
    } else {
        add(center.x, top, -k, 0.0, k, 0.0)
    }
    // right side, top to bottom
    if (straightY) {
        add(right, top + r, 0.0, -k, 0.0, 0.0)
        add(right, bottom - r, 0.0, 0.0, 0.0, k)
    } else {
        add(right, center.y, 0.0, -k, 0.0, k)
    }
    // bottom side, right to left
    if (straightX) {
        add(right - r, bottom, k, 0.0, 0.0, 0.0)
        add(left + r, bottom, 0.0, 0.0, -k, 0.0)
    } else {
        add(center.x, bottom, k, 0.0, -k, 0.0)
    }
    // left side, bottom to top
    if (straightY) {
        add(left, bottom - r, 0.0, k, 0.0, 0.0)
        add(left, top + r, 0.0, 0.0, 0.0, -k)
    } else {
        add(left, center.y, 0.0, k, 0.0, -k)
    }
    return CompoundPath(listOf(Contour(anchors, closed = true)))
}
