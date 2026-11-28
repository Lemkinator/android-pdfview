package de.lemke.pdfview

import android.view.MotionEvent

/**
 * What a touch down stopped.
 */
internal sealed interface StoppedScroll {
    data object None : StoppedScroll

    data object Fling : StoppedScroll

    /** A page fling, snap or jump animation on the given axis, which was moving to [targetOffset]. */
    data class Animation(val horizontal: Boolean, val targetOffset: Float) : StoppedScroll
}

/**
 * What happens when a touch ends with ACTION_UP or ACTION_CANCEL.
 */
internal sealed interface TouchEnd {
    data object None : TouchEnd

    /** Load the pages, hide the scroll handle and snap, unless the view still moves. */
    data object Settle : TouchEnd

    /** Restart the stopped [animation] to its target. */
    data class Resume(val animation: StoppedScroll.Animation) : TouchEnd

    companion object {
        fun endsTouch(action: Int): Boolean = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL

        /** [pinched] is true if the touch changed the zoom, which makes a stopped animation's target stale. */
        fun of(dragged: Boolean, pinched: Boolean, stopped: StoppedScroll): TouchEnd = when {
            dragged -> Settle
            else -> when (stopped) {
                StoppedScroll.None -> None
                StoppedScroll.Fling -> Settle
                is StoppedScroll.Animation -> if (pinched) Settle else Resume(stopped)
            }
        }
    }
}
