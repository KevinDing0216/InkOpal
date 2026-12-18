package eu.kanade.tachiyomi.ui.reader.viewer.navigation

import android.graphics.RectF
import eu.kanade.tachiyomi.ui.reader.viewer.ViewerNavigation

/**
 * Reading-first tap layout for e-ink screens.
 *
 * +------+--------+------+   The generous center column is the menu, while the sides turn
 * | prev |  menu  | next |   pages in the direction selected by the viewer (left/right is
 * +------+--------+------+   mirrored automatically by right-to-left and inverted layouts).
 */
class InkNavigation : ViewerNavigation() {

    override var regionList: List<Region> = listOf(
        Region(
            rectF = RectF(0f, 0f, SIDE_FRACTION, 1f),
            type = NavigationRegion.LEFT,
        ),
        Region(
            rectF = RectF(1f - SIDE_FRACTION, 0f, 1f, 1f),
            type = NavigationRegion.RIGHT,
        ),
    )

    private companion object {
        const val SIDE_FRACTION = 0.30f
    }
}
