package eu.kanade.presentation.reader.appbars

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.reader.ReaderPalette
import eu.kanade.presentation.reader.components.ChapterNavigator
import eu.kanade.presentation.reader.components.ChapterNavigatorType
import eu.kanade.tachiyomi.ui.reader.setting.ReaderOrientation
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import tachiyomi.presentation.core.components.material.padding

private val readerBarsSlideAnimationSpec = tween<IntOffset>(200)
private val readerBarsFadeAnimationSpec = tween<Float>(150)

@Composable
fun ReaderAppBars(
    visible: Boolean,

    mangaTitle: String?,
    chapterTitle: String?,
    navigateUp: () -> Unit,
    onClickTopAppBar: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmarked: () -> Unit,
    onOpenInWebView: (() -> Unit)?,
    onOpenInBrowser: (() -> Unit)?,
    onShare: (() -> Unit)?,

    chapterNavigatorType: ChapterNavigatorType,
    verticalNavigatorHeight: Float,
    onNextChapter: () -> Unit,
    enabledNext: Boolean,
    onPreviousChapter: () -> Unit,
    enabledPrevious: Boolean,
    currentPage: Int,
    totalPages: Int,
    onPageIndexChange: (Int) -> Unit,
    onPageIndexChangeFinished: () -> Unit,

    readingMode: ReadingMode,
    onClickReadingMode: () -> Unit,
    orientation: ReaderOrientation,
    onClickOrientation: () -> Unit,
    cropEnabled: Boolean,
    onClickCropBorder: () -> Unit,
    onClickSettings: () -> Unit,
    einkPalette: ReaderPalette? = null,
) {
    val einkMode = einkPalette != null
    val backgroundColor = einkPalette?.background ?: MaterialTheme.colorScheme
        .surfaceColorAtElevation(3.dp)
        .copy(alpha = if (isSystemInDarkTheme()) 0.9f else 0.95f)

    val topEnter = if (einkMode) {
        EnterTransition.None
    } else {
        slideInVertically(readerBarsSlideAnimationSpec) { -it } + fadeIn(readerBarsFadeAnimationSpec)
    }
    val topExit = if (einkMode) {
        ExitTransition.None
    } else {
        slideOutVertically(readerBarsSlideAnimationSpec) { -it } + fadeOut(readerBarsFadeAnimationSpec)
    }
    val bottomEnter = if (einkMode) {
        EnterTransition.None
    } else {
        slideInVertically(readerBarsSlideAnimationSpec) { it } + fadeIn(readerBarsFadeAnimationSpec)
    }
    val bottomExit = if (einkMode) {
        ExitTransition.None
    } else {
        slideOutVertically(readerBarsSlideAnimationSpec) { it } + fadeOut(readerBarsFadeAnimationSpec)
    }

    val content: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxHeight()) {
            ReaderBarVisibility(
                visible = visible,
                einkMode = einkMode,
                enter = topEnter,
                exit = topExit,
            ) {
                Column {
                    ReaderTopBar(
                        modifier = Modifier
                            .background(backgroundColor)
                            .clickable(onClick = onClickTopAppBar),
                        mangaTitle = mangaTitle,
                        chapterTitle = chapterTitle,
                        navigateUp = navigateUp,
                        bookmarked = bookmarked,
                        onToggleBookmarked = onToggleBookmarked,
                        onOpenInWebView = onOpenInWebView,
                        onOpenInBrowser = onOpenInBrowser,
                        onShare = onShare,
                        einkMode = einkMode,
                    )
                    if (einkPalette != null) {
                        HorizontalDivider(
                            thickness = Dp.Hairline,
                            color = einkPalette.divider,
                        )
                    }
                }
            }

            if (!chapterNavigatorType.isHorizontal()) {
                val sliderOnLeft = chapterNavigatorType == ChapterNavigatorType.VERTICAL_LEFT
                val leftEnter = if (einkMode) {
                    EnterTransition.None
                } else {
                    slideInHorizontally(readerBarsSlideAnimationSpec) { if (sliderOnLeft) -it else it } +
                        fadeIn(readerBarsFadeAnimationSpec)
                }
                val leftExit = if (einkMode) {
                    ExitTransition.None
                } else {
                    slideOutHorizontally(readerBarsSlideAnimationSpec) { if (sliderOnLeft) -it else it } +
                        fadeOut(readerBarsFadeAnimationSpec)
                }
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (sliderOnLeft) LayoutDirection.Ltr else LayoutDirection.Rtl,
                ) {
                    Row(modifier = Modifier.weight(1f)) {
                        ReaderBarVisibility(
                            visible = visible,
                            einkMode = einkMode,
                            enter = leftEnter,
                            exit = leftExit,
                        ) {
                            Row {
                                Spacer(modifier = Modifier.width(MaterialTheme.padding.small))
                                Box(
                                    modifier = Modifier.fillMaxHeight(),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    ChapterNavigator(
                                        modifier = Modifier.fillMaxHeight(verticalNavigatorHeight),
                                        type = chapterNavigatorType,
                                        onNextChapter = onNextChapter,
                                        enabledNext = enabledNext,
                                        onPreviousChapter = onPreviousChapter,
                                        enabledPrevious = enabledPrevious,
                                        currentPage = currentPage,
                                        totalPages = totalPages,
                                        onPageIndexChange = onPageIndexChange,
                                        onPageIndexChangeFinished = onPageIndexChangeFinished,
                                        einkPalette = einkPalette,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                Spacer(Modifier.weight(1f))
            }

            ReaderBarVisibility(
                visible = visible,
                einkMode = einkMode,
                enter = bottomEnter,
                exit = bottomExit,
            ) {
                val bottomModifier = if (einkMode) {
                    Modifier
                        .fillMaxWidth()
                        .background(backgroundColor)
                } else {
                    Modifier
                }
                Column(
                    modifier = bottomModifier,
                    verticalArrangement = if (einkMode) {
                        Arrangement.Top
                    } else {
                        Arrangement.spacedBy(MaterialTheme.padding.small)
                    },
                ) {
                    if (einkPalette != null) {
                        HorizontalDivider(
                            thickness = Dp.Hairline,
                            color = einkPalette.divider,
                        )
                    }
                    if (chapterNavigatorType.isHorizontal()) {
                        ChapterNavigator(
                            type = chapterNavigatorType,
                            onNextChapter = onNextChapter,
                            enabledNext = enabledNext,
                            onPreviousChapter = onPreviousChapter,
                            enabledPrevious = enabledPrevious,
                            currentPage = currentPage,
                            totalPages = totalPages,
                            onPageIndexChange = onPageIndexChange,
                            onPageIndexChangeFinished = onPageIndexChangeFinished,
                            einkPalette = einkPalette,
                        )
                    }
                    ReaderBottomBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(backgroundColor)
                            .padding(horizontal = MaterialTheme.padding.small)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        readingMode = readingMode,
                        onClickReadingMode = onClickReadingMode,
                        orientation = orientation,
                        onClickOrientation = onClickOrientation,
                        cropEnabled = cropEnabled,
                        onClickCropBorder = onClickCropBorder,
                        onClickSettings = onClickSettings,
                        einkMode = einkMode,
                    )
                }
            }
        }
    }

    if (einkPalette != null) {
        CompositionLocalProvider(
            LocalContentColor provides einkPalette.content,
            LocalRippleConfiguration provides null,
        ) {
            content()
        }
    } else {
        content()
    }
}

@Composable
private fun ReaderBarVisibility(
    visible: Boolean,
    einkMode: Boolean,
    enter: EnterTransition,
    exit: ExitTransition,
    content: @Composable () -> Unit,
) {
    if (einkMode) {
        if (visible) content()
    } else {
        AnimatedVisibility(
            visible = visible,
            enter = enter,
            exit = exit,
            content = { content() },
        )
    }
}
