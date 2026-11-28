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
    fun `vertical - pages taller than the view snap to their start or end`() {
        val tall = pages(count = 4, length = 1400f)
        val pastEndOfPage1 = 2300f

        assertEquals(1800f, PageSnap.snapPosition(tall[1], 1000f, PageSnap.edge(tall[1], 1000f, pastEndOfPage1)))
        assertEquals(2, target(tall, pastEndOfPage1, direction = 1))
        assertEquals(1, target(tall, pastEndOfPage1, direction = -1))
    }

    @Test
    fun `without page snap the targets are page starts`() {
        val tablet = pages(count = 10, length = 400f)

        assertEquals(6, target(tablet, position = 2300f, direction = 1, pageSnap = false))
        assertEquals(5, target(tablet, position = 2300f, direction = -1, pageSnap = false))
    }
}
