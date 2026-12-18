package tachiyomi.presentation.core.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Bridges the active pager of a library page to a host outside the lazy list (for example a
 * custom bottom navigation bar).
 */
@Stable
class EinkPagerHost {
    var pager: EinkPageNavigator? by mutableStateOf(null)
        private set

    internal fun register(pager: EinkPageNavigator) {
        this.pager = pager
    }

    internal fun unregister(pager: EinkPageNavigator) {
        if (this.pager === pager) {
            this.pager = null
        }
    }
}

val LocalEinkPagerHost = staticCompositionLocalOf<EinkPagerHost?> { null }

/**
 * Whether the current lazy list is the active page whose pager should be registered with the
 * [LocalEinkPagerHost]. Offscreen pager pages are composed with this set to false.
 */
val LocalEinkPagerSlotActive = staticCompositionLocalOf { false }
