package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.oneclient.core.ui.theme.Dimens
import com.lt.compose_views.refresh_layout.RefreshLayoutState

/** 横屏只负责左右分栏，与竖屏共用外层传入的状态和事件。 */
@Composable
internal fun LandscapeContent(
    count: Int,
    isRefreshing: Boolean,
    isLoadingMore: Boolean,
    gridState: LazyGridState,
    topRefreshState: RefreshLayoutState,
    bottomRefreshState: RefreshLayoutState,
    snackbarHostState: SnackbarHostState,
    onIncrementClick: () -> Unit,
    onShowPlatform: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
    ) {
        TestHomeCardGrid(
            count = count,
            columnCount = Dimens.demoLandscapeColumnCount,
            isRefreshing = isRefreshing,
            isLoadingMore = isLoadingMore,
            gridState = gridState,
            topRefreshState = topRefreshState,
            bottomRefreshState = bottomRefreshState,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        TestHomeActions(
            snackbarHostState = snackbarHostState,
            onIncrementClick = onIncrementClick,
            onShowPlatform = onShowPlatform,
            onOpenDiagnostics = onOpenDiagnostics,
            modifier = Modifier
                .width(Dimens.demoLandscapeActionsWidth)
                .align(Alignment.Bottom),
        )
    }
}
