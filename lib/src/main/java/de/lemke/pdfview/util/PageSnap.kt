package de.lemke.pdfview.util

/**
 * A page along the scroll axis, measured from the document start.
 */
internal data class PageSpan(val start: Float, val length: Float)

/**
 * Snap positions along the scroll axis. A position is the distance from the document start to the view start.
 */
internal object PageSnap {

    private const val TOLERANCE = 1f

    fun edge(page: PageSpan, viewLength: Float, position: Float): SnapEdge = when {
        viewLength >= page.length -> SnapEdge.CENTER
        position <= page.start -> SnapEdge.START
        position + viewLength > page.start + page.length -> SnapEdge.END
        else -> SnapEdge.NONE
    }

    fun snapPosition(page: PageSpan, viewLength: Float, edge: SnapEdge?): Float = when (edge) {
        SnapEdge.CENTER -> page.start + page.length / 2f - viewLength / 2f
        SnapEdge.END -> page.start + page.length - viewLength
        else -> page.start
    }

    /**
     * The page whose snap position comes next after [position] in [direction] (1 forward, -1 backward).
     *
     * If no snap position lies beyond [position], the result is the last page (forward) or the first page
     * (backward), although its snap position lies behind [position]: a fling past the document end or start
     * moves back to the nearest page there.
     */
    fun flingTarget(pages: List<PageSpan>, viewLength: Float, position: Float, direction: Int, pageSnap: Boolean): Int {
        val snapPositions = pages.map { page ->
            snapPosition(page, viewLength, if (pageSnap) edge(page, viewLength, position) else SnapEdge.NONE)
        }
        return if (direction > 0) {
            snapPositions.indexOfFirst { it > position + TOLERANCE }.takeIf { it >= 0 } ?: pages.lastIndex
        } else {
            snapPositions.indexOfLast { it < position - TOLERANCE }.takeIf { it >= 0 } ?: 0
        }
    }
}
