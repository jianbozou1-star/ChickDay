package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.oneclient.core.ui.theme.Dimens
import com.lt.compose_views.refresh_layout.RefreshLayoutState

/** 竖屏只负责上下布局，不创建 ViewModel 或启动业务任务。 */
@Composable
internal fun PortraitContent(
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
    Column(modifier = modifier) {
        TestHomeCardGrid(
            count = count,
            columnCount = Dimens.demoPortraitColumnCount,
            isRefreshing = isRefreshing,
            isLoadingMore = isLoadingMore,
            gridState = gridState,
            topRefreshState = topRefreshState,
            bottomRefreshState = bottomRefreshState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
        TestHomeActions(
            snackbarHostState = snackbarHostState,
            onIncrementClick = onIncrementClick,
            onShowPlatform = onShowPlatform,
            onOpenDiagnostics = onOpenDiagnostics,
        )
    }
}
