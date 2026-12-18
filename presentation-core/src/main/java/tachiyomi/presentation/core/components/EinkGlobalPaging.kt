package tachiyomi.presentation.core.components

/**
 * Registration slot created by each visible [EinkScrollControls]. The most recently registered
 * live slot is used for hardware volume-key page turns, so pushed screens take priority and
 * popping back falls back to the still-composed screen underneath.
 */
class EinkPagerKeySlot internal constructor() {
    var pager: EinkPageNavigator? = null
        internal set
}

object EinkGlobalPaging {
    private val slots = mutableListOf<EinkPagerKeySlot>()

    val activePager: EinkPageNavigator?
        get() = slots.lastOrNull()?.pager

    fun register(slot: EinkPagerKeySlot) {
        slots.remove(slot)
        slots.add(slot)
    }

    fun unregister(slot: EinkPagerKeySlot) {
        slots.remove(slot)
    }
}
