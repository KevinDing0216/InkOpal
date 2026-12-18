package tachiyomi.presentation.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ExpandLess
import mihon.icons.materialsymbols.rounded.ExpandMore
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalEinkMode
import tachiyomi.presentation.core.util.clickableNoIndication

private val ControlWidth = 104.dp
private val ControlHeight = 48.dp
val EinkPageControlsClearance = 64.dp
internal val EinkPageControlsMargin = 16.dp

/**
 * Compact two-button pager for e-ink screens: an upper half for previous/up and a lower half for
 * next/down, separated by a single hairline. It uses no ripple, scale or transition animation.
 */
@Composable
fun EinkPageControls(
    canGoUp: Boolean,
    canGoDown: Boolean,
    onGoUp: () -> Unit,
    onGoDown: () -> Unit,
    upContentDescription: String,
    downContentDescription: String,
    modifier: Modifier = Modifier,
    controlWidth: Dp = ControlWidth,
    controlHeight: Dp = ControlHeight,
    alwaysVisible: Boolean = false,
) {
    if (!LocalEinkMode.current || (!alwaysVisible && !canGoUp && !canGoDown)) return

    Surface(
        modifier = modifier
            .width(controlWidth)
            .height(controlHeight),
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            EinkChevronButton(
                icon = MaterialSymbols.Rounded.ExpandLess,
                contentDescription = upContentDescription,
                enabled = canGoUp,
                onClick = onGoUp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            Spacer(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.onSurface),
            )
            EinkChevronButton(
                icon = MaterialSymbols.Rounded.ExpandMore,
                contentDescription = downContentDescription,
                enabled = canGoDown,
                onClick = onGoDown,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun EinkChevronButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = if (enabled) Modifier.clickableNoIndication(onClick = onClick) else Modifier
    Box(
        modifier = modifier.then(interaction),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.32f),
        )
    }
}

interface EinkPageNavigator {
    val canGoUp: Boolean
    val canGoDown: Boolean

    suspend fun goUp()

    suspend fun goDown()
}

private class LazyListPageNavigator(private val state: LazyListState) : EinkPageNavigator {
    private val backStack = mutableStateListOf<PageAnchor>()
    private val forwardStack = mutableStateListOf<PageAnchor>()
    private val paging = mutableStateOf(false)
    private var layoutSignature: ListLayoutSignature? = null

    private fun historyMatchesLayout(): Boolean = layoutSignature == state.listLayoutSignature()

    private fun syncLayout() {
        val signature = state.listLayoutSignature()
        if (signature != layoutSignature) {
            backStack.clear()
            forwardStack.clear()
            layoutSignature = signature
        }
    }

    override val canGoUp: Boolean
        get() = (historyMatchesLayout() && backStack.isNotEmpty()) || state.canScrollBackward

    override val canGoDown: Boolean
        get() = (historyMatchesLayout() && forwardStack.isNotEmpty()) || state.hasNextPage()

    override suspend fun goUp() {
        if (paging.value) return
        paging.value = true
        try {
            syncLayout()
            state.scrollToPreviousPage(backStack, forwardStack)
        } finally {
            paging.value = false
        }
    }

    override suspend fun goDown() {
        if (paging.value) return
        paging.value = true
        try {
            syncLayout()
            state.scrollToNextPage(backStack, forwardStack)
        } finally {
            paging.value = false
        }
    }
}

private class LazyGridPageNavigator(private val state: LazyGridState) : EinkPageNavigator {
    private val backStack = mutableStateListOf<PageAnchor>()
    private val forwardStack = mutableStateListOf<PageAnchor>()
    private val paging = mutableStateOf(false)
    private var layoutSignature: GridLayoutSignature? = null

    private fun historyMatchesLayout(): Boolean = layoutSignature == state.gridLayoutSignature()

    private fun syncLayout() {
        val signature = state.gridLayoutSignature()
        if (signature != layoutSignature) {
            backStack.clear()
            forwardStack.clear()
            layoutSignature = signature
        }
    }

    override val canGoUp: Boolean
        get() = (historyMatchesLayout() && backStack.isNotEmpty()) || state.canScrollBackward

    override val canGoDown: Boolean
        get() = (historyMatchesLayout() && forwardStack.isNotEmpty()) || state.hasNextPage()

    override suspend fun goUp() {
        if (paging.value) return
        paging.value = true
        try {
            syncLayout()
            state.scrollToPreviousPage(backStack, forwardStack)
        } finally {
            paging.value = false
        }
    }

    override suspend fun goDown() {
        if (paging.value) return
        paging.value = true
        try {
            syncLayout()
            state.scrollToNextPage(backStack, forwardStack)
        } finally {
            paging.value = false
        }
    }
}

@Composable
fun rememberEinkPageNavigator(state: LazyListState): EinkPageNavigator {
    return remember(state) { LazyListPageNavigator(state) }
}

@Composable
fun rememberEinkPageNavigator(state: LazyGridState): EinkPageNavigator {
    return remember(state) { LazyGridPageNavigator(state) }
}

/**
 * Turns a vertical swipe into the same discrete page transition as the on-screen controls.
 * The finger never drags content freely: direction is decided on gesture end, then the page
 * navigator advances or rewinds through its saved page anchors.
 */
@Composable
fun Modifier.einkPageSwipe(pager: EinkPageNavigator): Modifier {
    val scope = rememberCoroutineScope()
    return pointerInput(pager, scope) {
        val threshold = 48.dp.toPx()
        var totalDrag = 0f
        detectVerticalDragGestures(
            onDragStart = { totalDrag = 0f },
            onDragEnd = {
                val drag = totalDrag
                totalDrag = 0f
                when {
                    drag <= -threshold && pager.canGoDown -> scope.launch { pager.goDown() }
                    drag >= threshold && pager.canGoUp -> scope.launch { pager.goUp() }
                }
            },
            onDragCancel = { totalDrag = 0f },
            onVerticalDrag = { change, dragAmount ->
                change.consume()
                totalDrag += dragAmount
            },
        )
    }
}

@Composable
fun EinkScrollControls(
    pager: EinkPageNavigator?,
    modifier: Modifier = Modifier,
    controlWidth: Dp = ControlWidth,
    controlHeight: Dp = ControlHeight,
    alwaysVisible: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val keySlot = remember { EinkPagerKeySlot() }
    SideEffect { keySlot.pager = pager }
    DisposableEffect(keySlot) {
        EinkGlobalPaging.register(keySlot)
        onDispose { EinkGlobalPaging.unregister(keySlot) }
    }
    EinkScrollControls(
        canScrollUp = pager?.canGoUp == true,
        canScrollDown = pager?.canGoDown == true,
        onScrollUp = { if (pager != null) scope.launch { pager.goUp() } },
        onScrollDown = { if (pager != null) scope.launch { pager.goDown() } },
        modifier = modifier,
        controlWidth = controlWidth,
        controlHeight = controlHeight,
        alwaysVisible = alwaysVisible,
    )
}

@Composable
private fun EinkScrollControls(
    canScrollUp: Boolean,
    canScrollDown: Boolean,
    onScrollUp: () -> Unit,
    onScrollDown: () -> Unit,
    modifier: Modifier = Modifier,
    controlWidth: Dp = ControlWidth,
    controlHeight: Dp = ControlHeight,
    alwaysVisible: Boolean = false,
) {
    EinkPageControls(
        canGoUp = canScrollUp,
        canGoDown = canScrollDown,
        onGoUp = onScrollUp,
        onGoDown = onScrollDown,
        upContentDescription = stringResource(MR.strings.eink_control_scroll_up),
        downContentDescription = stringResource(MR.strings.eink_control_scroll_down),
        modifier = modifier,
        controlWidth = controlWidth,
        controlHeight = controlHeight,
        alwaysVisible = alwaysVisible,
    )
}

private data class PageAnchor(val index: Int, val offset: Int)

private data class ListLayoutSignature(
    val viewportWidth: Int,
    val viewportHeight: Int,
    val totalItemsCount: Int,
)

private data class GridLayoutSignature(
    val viewportWidth: Int,
    val viewportHeight: Int,
    val modalItemWidth: Int,
    val modalItemHeight: Int,
    val totalItemsCount: Int,
)

private fun LazyListState.listLayoutSignature(): ListLayoutSignature {
    val info = layoutInfo
    return ListLayoutSignature(
        viewportWidth = info.viewportSize.width,
        viewportHeight = info.viewportSize.height,
        totalItemsCount = info.totalItemsCount,
    )
}

private fun LazyGridState.gridLayoutSignature(): GridLayoutSignature {
    val info = layoutInfo
    val modalItemSize = info.visibleItemsInfo
        .groupingBy { it.size }
        .eachCount()
        .entries
        .sortedWith(compareByDescending<Map.Entry<androidx.compose.ui.unit.IntSize, Int>> { it.value })
        .firstOrNull()
        ?.key
        ?: androidx.compose.ui.unit.IntSize.Zero
    return GridLayoutSignature(
        viewportWidth = info.viewportSize.width,
        viewportHeight = info.viewportSize.height,
        modalItemWidth = modalItemSize.width,
        modalItemHeight = modalItemSize.height,
        totalItemsCount = info.totalItemsCount,
    )
}

private fun LazyListState.currentPageAnchor() = PageAnchor(firstVisibleItemIndex, firstVisibleItemScrollOffset)

private fun LazyGridState.currentPageAnchor() = PageAnchor(firstVisibleItemIndex, firstVisibleItemScrollOffset)

private fun LazyListState.pageScrollDistance(): Float {
    val info = layoutInfo
    val visibleHeight = info.viewportEndOffset - info.viewportStartOffset
    return (if (visibleHeight > 0) visibleHeight else info.viewportSize.height).toFloat()
}

private fun LazyListState.nextPageStartIndex(): Int? {
    val info = layoutInfo
    val visible = info.visibleItemsInfo
    if (visible.isEmpty()) return null
    visible.firstOrNull { it.offset + it.size > info.viewportEndOffset }?.let { return it.index }
    val last = visible.last()
    return if (last.index < info.totalItemsCount - 1) last.index + 1 else null
}

private fun LazyListState.hasNextPage(): Boolean {
    return canScrollForward && nextPageStartIndex() != null
}

private suspend fun LazyListState.scrollToPreviousPage(
    backStack: SnapshotStateList<PageAnchor>,
    forwardStack: SnapshotStateList<PageAnchor>,
) {
    val current = currentPageAnchor()
    while (backStack.isNotEmpty()) {
        val target = backStack.removeAt(backStack.lastIndex)
        if (target == current || target.index !in 0 until layoutInfo.totalItemsCount) continue
        forwardStack.add(current)
        scrollToItem(target.index, target.offset)
        return
    }
    if (!canScrollBackward) return
    forwardStack.add(current)
    scrollBy(-pageScrollDistance())
    if (firstVisibleItemScrollOffset > 0) {
        scrollToItem(firstVisibleItemIndex, 0)
    }
}

private suspend fun LazyListState.scrollToNextPage(
    backStack: SnapshotStateList<PageAnchor>,
    forwardStack: SnapshotStateList<PageAnchor>,
) {
    val current = currentPageAnchor()
    while (forwardStack.isNotEmpty()) {
        val target = forwardStack.removeAt(forwardStack.lastIndex)
        if (target == current || target.index !in 0 until layoutInfo.totalItemsCount) continue
        backStack.add(current)
        scrollToItem(target.index, target.offset)
        return
    }
    val targetIndex = nextPageStartIndex() ?: return
    if (targetIndex <= current.index) return
    scrollToItem(targetIndex, 0)
    val next = currentPageAnchor()
    if (next != current) {
        backStack.add(current)
    }
}

private fun LazyGridState.pageScrollDistance(): Float {
    val info = layoutInfo
    val visibleHeight = info.viewportEndOffset - info.viewportStartOffset
    return (if (visibleHeight > 0) visibleHeight else info.viewportSize.height).toFloat()
}

private fun LazyGridState.nextPageStartIndex(): Int? {
    val info = layoutInfo
    val visible = info.visibleItemsInfo
    if (visible.isEmpty()) return null
    val partial = visible.firstOrNull { it.offset.y + it.size.height > info.viewportEndOffset }
    if (partial != null) {
        val rowTop = partial.offset.y
        return visible.filter { it.offset.y == rowTop }.minOf { it.index }
    }
    val last = visible.last()
    return if (last.index < info.totalItemsCount - 1) last.index + 1 else null
}

private fun LazyGridState.hasNextPage(): Boolean {
    return canScrollForward && nextPageStartIndex() != null
}

private suspend fun LazyGridState.scrollToPreviousPage(
    backStack: SnapshotStateList<PageAnchor>,
    forwardStack: SnapshotStateList<PageAnchor>,
) {
    val current = currentPageAnchor()
    while (backStack.isNotEmpty()) {
        val target = backStack.removeAt(backStack.lastIndex)
        if (target == current || target.index !in 0 until layoutInfo.totalItemsCount) continue
        forwardStack.add(current)
        scrollToItem(target.index, target.offset)
        return
    }
    if (!canScrollBackward) return
    forwardStack.add(current)
    scrollBy(-pageScrollDistance())
    if (firstVisibleItemScrollOffset > 0) {
        scrollToItem(firstVisibleItemIndex, 0)
    }
}

private suspend fun LazyGridState.scrollToNextPage(
    backStack: SnapshotStateList<PageAnchor>,
    forwardStack: SnapshotStateList<PageAnchor>,
) {
    val current = currentPageAnchor()
    while (forwardStack.isNotEmpty()) {
        val target = forwardStack.removeAt(forwardStack.lastIndex)
        if (target == current || target.index !in 0 until layoutInfo.totalItemsCount) continue
        backStack.add(current)
        scrollToItem(target.index, target.offset)
        return
    }
    val targetIndex = nextPageStartIndex() ?: return
    if (targetIndex <= current.index) return
    scrollToItem(targetIndex, 0)
    val next = currentPageAnchor()
    if (next != current) {
        backStack.add(current)
    }
}
