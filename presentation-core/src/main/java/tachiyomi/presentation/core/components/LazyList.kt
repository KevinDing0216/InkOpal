package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.LocalEinkMode
import tachiyomi.presentation.core.util.drawVerticalScrollbar
import tachiyomi.presentation.core.util.plus

/**
 * LazyColumn with scrollbar.
 */
@Composable
fun ScrollbarLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    userScrollEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    val direction = LocalLayoutDirection.current
    val density = LocalDensity.current
    val einkMode = LocalEinkMode.current
    val lockedPaging = einkMode && !reverseLayout
    val pager = rememberEinkPageNavigator(state)
    val externalHost = LocalEinkPagerHost.current
    val externalActive = LocalEinkPagerSlotActive.current
    DisposableEffect(externalHost, externalActive, pager) {
        if (externalHost != null && externalActive) {
            externalHost.register(pager)
        }
        onDispose {
            if (externalHost != null) {
                externalHost.unregister(pager)
            }
        }
    }
    val effectiveContentPadding = if (lockedPaging) {
        contentPadding + PaddingValues(bottom = EinkPageControlsClearance)
    } else {
        contentPadding
    }
    val positionOffset = remember(effectiveContentPadding) {
        with(density) { effectiveContentPadding.calculateEndPadding(direction).toPx() }
    }
    Box(modifier = modifier) {
        val columnModifier = if (lockedPaging) {
            Modifier
                .fillMaxSize()
                .einkPageSwipe(pager)
        } else {
            Modifier
                .fillMaxSize()
                .drawVerticalScrollbar(
                    state = state,
                    reverseScrolling = reverseLayout,
                    positionOffsetPx = positionOffset,
                )
        }
        LazyColumn(
            modifier = columnModifier,
            state = state,
            contentPadding = effectiveContentPadding,
            reverseLayout = reverseLayout,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            userScrollEnabled = userScrollEnabled && !lockedPaging,
            content = content,
        )
        if (!reverseLayout && externalHost == null) {
            EinkScrollControls(
                pager = pager,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(EinkPageControlsMargin),
            )
        }
    }
}

/**
 * LazyColumn with fast scroller.
 */
@Composable
fun FastScrollLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    userScrollEnabled: Boolean = true,
    content: LazyListScope.() -> Unit,
) {
    val einkMode = LocalEinkMode.current
    val lockedPaging = einkMode && !reverseLayout
    val pager = rememberEinkPageNavigator(state)
    val externalHost = LocalEinkPagerHost.current
    val externalActive = LocalEinkPagerSlotActive.current
    DisposableEffect(externalHost, externalActive, pager) {
        if (externalHost != null && externalActive) {
            externalHost.register(pager)
        }
        onDispose {
            if (externalHost != null) {
                externalHost.unregister(pager)
            }
        }
    }
    val effectiveContentPadding = if (lockedPaging) {
        contentPadding + PaddingValues(bottom = EinkPageControlsClearance)
    } else {
        contentPadding
    }
    Box(modifier = modifier) {
        if (lockedPaging) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .einkPageSwipe(pager),
                state = state,
                contentPadding = effectiveContentPadding,
                reverseLayout = reverseLayout,
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlignment,
                userScrollEnabled = false,
                content = content,
            )
        } else {
            VerticalFastScroller(
                listState = state,
                modifier = Modifier.fillMaxSize(),
                topContentPadding = effectiveContentPadding.calculateTopPadding(),
                endContentPadding = effectiveContentPadding.calculateEndPadding(LocalLayoutDirection.current),
            ) {
                LazyColumn(
                    state = state,
                    contentPadding = effectiveContentPadding,
                    reverseLayout = reverseLayout,
                    verticalArrangement = verticalArrangement,
                    horizontalAlignment = horizontalAlignment,
                    userScrollEnabled = userScrollEnabled,
                    content = content,
                )
            }
        }
        if (!reverseLayout && externalHost == null) {
            EinkScrollControls(
                pager = pager,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(EinkPageControlsMargin),
            )
        }
    }
}
