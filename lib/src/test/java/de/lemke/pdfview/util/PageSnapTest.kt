package de.lemke.pdfview.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PageSnapTest {

    private fun pages(count: Int, length: Float, spacing: Float = 0f) =
        List(count) { PageSpan(start = it * (length + spacing), length = length) }

    private fun target(pages: List<PageSpan>, position: Float, direction: Int, viewLength: Float = 1000f, pageSnap: Boolean = true) =
        PageSnap.flingTarget(pages, viewLength, position, direction, pageSnap)

    @Test
    fun `phone - a swipe moves one page in either direction`() {
        val phone = pages(count = 5, length = 1000f, spacing = 20f)
        val restingOnPage2 = 2040f

        assertEquals(3, target(phone, restingOnPage2 + 200f, direction = 1))
        assertEquals(1, target(phone, restingOnPage2 - 200f, direction = -1))
        assertEquals(3, target(phone, restingOnPage2 + 600f, direction = 1))
        assertEquals(1, target(phone, restingOnPage2 - 600f, direction = -1))
    }

    @Test
    fun `tablet - forward swipes never land behind the current position`() {
        val tablet = pages(count = 10, length = 400f)
        val restingOnPage5 = 1700f

        assertEquals(6, target(tablet, restingOnPage5 + 0.2f * 400f, direction = 1))
        assertEquals(6, target(tablet, restingOnPage5 + 0.6f * 400f, direction = 1))
        assertEquals(7, target(tablet, restingOnPage5 + 1.3f * 400f, direction = 1))
    }

    @Test
    fun `tablet - backward swipes never land behind the current position`() {
        val tablet = pages(count = 10, length = 400f)
        val restingOnPage5 = 1700f

        assertEquals(4, target(tablet, restingOnPage5 - 0.2f * 400f, direction = -1))
        assertEquals(4, target(tablet, restingOnPage5 - 0.6f * 400f, direction = -1))
        assertEquals(3, target(tablet, restingOnPage5 - 1.3f * 400f, direction = -1))
    }

    @Test
    fun `first page - backward stays on it and forward moves to the second page`() {
        val tablet = pages(count = 10, length = 400f)

        assertEquals(0, target(tablet, position = 0f, direction = -1))
        assertEquals(1, target(tablet, position = 0f, direction = 1))
    }

    @Test
    fun `last page - forward stays on it and backward moves to the page before`() {
        val tablet = pages(count = 10, length = 400f)
        val documentEnd = 4000f - 1000f

        assertEquals(9, target(tablet, documentEnd, direction = 1))
        assertEquals(9, target(tablet, position = 3500f, direction = 1))
        assertEquals(8, target(tablet, documentEnd, direction = -1))
    }

    @Test
    fun `document start - page 0 snaps before the clamped start`() {
        val tablet = pages(count = 10, length = 400f)

        assertEquals(-300f, PageSnap.snapPosition(tablet[0], 1000f, PageSnap.edge(tablet[0], 1000f, 0f)))
        assertEquals(1, target(tablet, position = 0f, direction = 1))
        assertEquals(0, target(tablet, position = 50f, direction = -1))
    }

    @Test
    fun `a fling against the drag returns to the start page`() {
        val tablet = pages(count = 10, length = 400f)
        val restingOnPage5 = 1700f

        assertEquals(5, target(tablet, restingOnPage5 + 300f, direction = -1))
        assertEquals(5, target(tablet, restingOnPage5 - 300f, direction = 1))
    }

    @Test
    fun `a drag within the 1 px tolerance counts as resting on the page`() {
        val tablet = pages(count = 10, length = 400f)
        val restingOnPage5 = 1700f

        assertEquals(6, target(tablet, restingOnPage5 + 2f, direction = 1))
        assertEquals(5, target(tablet, restingOnPage5 + 2f, direction = -1))
        assertEquals(4, target(tablet, restingOnPage5 + 0.5f, direction = -1))
        assertEquals(6, target(tablet, restingOnPage5 - 0.5f, direction = 1))
    }

    @Test
    fun `mixed page lengths centre each page`() {
        val mixed = listOf(
            PageSpan(start = 0f, length = 400f),
            PageSpan(start = 400f, length = 600f),
            PageSpan(start = 1000f, length = 300f),
            PageSpan(start = 1300f, length = 500f),
        )

        assertEquals(2, target(mixed, position = 300f, direction = 1))
        assertEquals(1, target(mixed, position = 300f, direction = -1))
        assertEquals(3, target(mixed, position = 700f, direction = 1))
    }

    @Test
    fun `auto spacing offsets shift the snap positions`() {
        val autoSpaced = listOf(
            PageSpan(start = 0f, length = 400f),
            PageSpan(start = 450f, length = 400f),
            PageSpan(start = 860f, length = 400f),
            PageSpan(start = 1290f, length = 400f),
        )

        assertEquals(3, target(autoSpaced, position = 600f, direction = 1))
        assertEquals(2, target(autoSpaced, position = 600f, direction = -1))
    }

    @Test
    fun `tall pages snap to their start or end`() {
        val tall = pages(count = 4, length = 1400f)
        val pastEndOfPage1 = 2300f

        assertEquals(2, target(tall, pastEndOfPage1, direction = 1))
        assertEquals(1, target(tall, pastEndOfPage1, direction = -1))
    }

    @Test
    fun `edge and snap position for a short and a tall page`() {
        val short = PageSpan(start = 400f, length = 400f)
        val tall = PageSpan(start = 1400f, length = 1400f)

        assertEquals(SnapEdge.CENTER, PageSnap.edge(short, 1000f, position = 0f))
        assertEquals(100f, PageSnap.snapPosition(short, 1000f, SnapEdge.CENTER))
        assertEquals(SnapEdge.START, PageSnap.edge(tall, 1000f, position = 1000f))
        assertEquals(1400f, PageSnap.snapPosition(tall, 1000f, SnapEdge.START))
        assertEquals(SnapEdge.END, PageSnap.edge(tall, 1000f, position = 2300f))
        assertEquals(1800f, PageSnap.snapPosition(tall, 1000f, SnapEdge.END))
        assertEquals(SnapEdge.NONE, PageSnap.edge(tall, 1000f, position = 1600f))
        assertEquals(1400f, PageSnap.snapPosition(tall, 1000f, SnapEdge.NONE))
    }

    @Test
    fun `without page snap the targets are page starts`() {
        val tablet = pages(count = 10, length = 400f)

        assertEquals(6, target(tablet, position = 2300f, direction = 1, pageSnap = false))
        assertEquals(5, target(tablet, position = 2300f, direction = -1, pageSnap = false))
    }

    @Test
    fun `without page snap a page wider than the view targets page starts`() {
        val wide = pages(count = 3, length = 1400f)

        assertEquals(2, target(wide, position = 1600f, direction = 1, pageSnap = false))
        assertEquals(1, target(wide, position = 1600f, direction = -1, pageSnap = false))
        assertEquals(1, target(wide, position = 1000f, direction = 1, pageSnap = false))
    }
}
