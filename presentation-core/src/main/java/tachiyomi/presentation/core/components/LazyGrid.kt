package tachiyomi.presentation.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.theme.LocalEinkMode
import tachiyomi.presentation.core.util.plus

@Composable
fun FastScrollLazyVerticalGrid(
    columns: GridCells,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    thumbAllowed: () -> Boolean = { true },
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    topContentPadding: Dp = Dp.Hairline,
    bottomContentPadding: Dp = Dp.Hairline,
    endContentPadding: Dp = Dp.Hairline,
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    userScrollEnabled: Boolean = true,
    content: LazyGridScope.() -> Unit,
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
            LazyVerticalGrid(
                modifier = Modifier
                    .fillMaxSize()
                    .einkPageSwipe(pager),
                columns = columns,
                state = state,
                contentPadding = effectiveContentPadding,
                reverseLayout = reverseLayout,
                verticalArrangement = verticalArrangement,
                horizontalArrangement = horizontalArrangement,
                userScrollEnabled = false,
                content = content,
            )
        } else {
            VerticalGridFastScroller(
                state = state,
                columns = columns,
                arrangement = horizontalArrangement,
                contentPadding = effectiveContentPadding,
                modifier = Modifier.fillMaxSize(),
                thumbAllowed = thumbAllowed,
                thumbColor = thumbColor,
                topContentPadding = topContentPadding,
                bottomContentPadding = bottomContentPadding,
                endContentPadding = endContentPadding,
            ) {
                LazyVerticalGrid(
                    columns = columns,
                    state = state,
                    contentPadding = effectiveContentPadding,
                    reverseLayout = reverseLayout,
                    verticalArrangement = verticalArrangement,
                    horizontalArrangement = horizontalArrangement,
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
