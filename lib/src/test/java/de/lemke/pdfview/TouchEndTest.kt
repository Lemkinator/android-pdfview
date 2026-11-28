package de.lemke.pdfview

import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchEndTest {

    private val pageFling = StoppedScroll.Animation(horizontal = true, targetOffset = -2100f)

    @Test
    fun `up and cancel end a touch, move and pointer up do not`() {
        assertTrue(TouchEnd.endsTouch(MotionEvent.ACTION_UP))
        assertTrue(TouchEnd.endsTouch(MotionEvent.ACTION_CANCEL))
        assertFalse(TouchEnd.endsTouch(MotionEvent.ACTION_MOVE))
        assertFalse(TouchEnd.endsTouch(MotionEvent.ACTION_POINTER_UP))
    }

    @Test
    fun `a tap on a still view does nothing`() {
        assertEquals(TouchEnd.None, TouchEnd.of(dragged = false, pinched = false, stopped = StoppedScroll.None))
    }

    @Test
    fun `a drag settles whatever it stopped`() {
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = true, pinched = false, stopped = StoppedScroll.None))
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = true, pinched = false, stopped = StoppedScroll.Fling))
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = true, pinched = false, stopped = pageFling))
    }

    @Test
    fun `a tap that stopped a fling settles`() {
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = false, pinched = false, stopped = StoppedScroll.Fling))
    }

    @Test
    fun `a tap that stopped an animation resumes it to its target`() {
        val jump = StoppedScroll.Animation(horizontal = false, targetOffset = -3000f)

        assertEquals(TouchEnd.Resume(pageFling), TouchEnd.of(dragged = false, pinched = false, stopped = pageFling))
        assertEquals(TouchEnd.Resume(jump), TouchEnd.of(dragged = false, pinched = false, stopped = jump))
    }

    @Test
    fun `a pinch settles at the new zoom instead of resuming a target from the old zoom`() {
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = false, pinched = true, stopped = pageFling))
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = false, pinched = true, stopped = StoppedScroll.Fling))
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = false, pinched = true, stopped = StoppedScroll.None))
    }

    @Test
    fun `a pinch with a drag settles`() {
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = true, pinched = true, stopped = StoppedScroll.None))
        assertEquals(TouchEnd.Settle, TouchEnd.of(dragged = true, pinched = true, stopped = pageFling))
    }
}
