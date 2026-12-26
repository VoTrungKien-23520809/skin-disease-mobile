package vn.edu.uit.skindisease.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import vn.edu.uit.skindisease.ui.hitTest

class CropRectTest {
    private val rect = CropRect(.25f, .25f, .75f, .75f)

    @Test
    fun cornerMovesOnlyItsTwoSides() =
        assertEquals(CropRect(.375f, .5f, .75f, .75f), rect.drag(CropHandle.TopLeft, .125f, .25f, .1f, .1f))

    @Test
    fun resizeStopsAtMinimumAndImageBorder() {
        assertEquals(.5f, rect.drag(CropHandle.Left, 2f, 0f, .25f, .25f).left)
        assertEquals(1f, rect.drag(CropHandle.Right, 2f, 0f, .25f, .25f).right)
        assertEquals(CropRect.Full, CropRect.Full.drag(CropHandle.TopLeft, .5f, .5f, 1f, 1f))
    }

    @Test
    fun moveKeepsSizeInsideImage() =
        assertEquals(CropRect(.5f, 0f, 1f, .5f), rect.drag(CropHandle.Move, 3f, -3f, .1f, .1f))

    @Test
    fun pixelsStayInsideImage() {
        assertContentEquals(intArrayOf(100, 50, 200, 100), rect.toPixels(400, 200))
        assertContentEquals(intArrayOf(0, 0, 401, 203), CropRect.Full.toPixels(401, 203))
        assertContentEquals(intArrayOf(0, 0, 1, 1), rect.toPixels(1, 1))
    }

    @Test
    fun centerSquareMatchesShortSide() {
        val (x, y, w, h) = CropRect.centerSquare(1600, 1200).toPixels(1600, 1200)
        assertTrue(x in 199..200 && y == 0 && w in 1200..1202 && h == 1200)
    }

    @Test
    fun touchPicksCornerSideInsideOrNothing() {
        val size = Size(1000f, 1000f)
        assertEquals(CropHandle.TopLeft, hitTest(rect, Offset(240f, 260f), size, 60f))
        assertEquals(CropHandle.Right, hitTest(rect, Offset(760f, 500f), size, 60f))
        assertEquals(CropHandle.Move, hitTest(rect, Offset(500f, 500f), size, 60f))
        assertNull(hitTest(rect, Offset(50f, 500f), size, 60f))
    }
}
