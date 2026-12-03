package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.oneclient.core.ui.components.TitleBar
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.app_name
import com.example.oneclient.core.ui.res.home_browser_title
import com.example.oneclient.core.ui.res.home_count
import com.example.oneclient.core.ui.res.home_platform
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.res.title_bar_add
import com.example.oneclient.core.ui.res.title_bar_refresh
import com.example.oneclient.core.ui.theme.LocalVirtualCHomeUiSpec
import com.example.oneclient.feature.home.TestHomeViewModel
import com.lt.compose_views.refresh_layout.RefreshContentStateEnum
import com.lt.compose_views.refresh_layout.RefreshLayoutState
import kotlinx.coroutines.launch

@Composable
fun TestHomeScreen(
    viewModel: TestHomeViewModel,
    onOpenDiagnostics: (Int) -> Unit,
    platformName: String,
    onBrowserTitleChanged: (String) -> Unit = {},
    onExitApp: (() -> Unit)? = null,
) {
    val count by viewModel.count.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()
    var incrementedCount by remember(viewModel) { mutableStateOf<Int?>(null) }
    val gridState = rememberLazyGridState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val platformMessage = resString(Res.string.home_platform, platformName)
    val incrementMessage = incrementedCount?.let { resString(Res.string.home_count, it) }
    val browserTitle = resString(
        Res.string.home_browser_title,
        resString(Res.string.app_name),
        count,
    )


    // 只有标题变化时才更新浏览器，不在重组过程中直接操作 DOM。
    LaunchedEffect(browserTitle, onBrowserTitleChanged) {
        onBrowserTitleChanged(browserTitle)
    }

    // 只提示按钮加一，刷新和加载更多导致的数量变化不弹提示。
    LaunchedEffect(incrementMessage) {
        incrementMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    val topRefreshState = remember(viewModel) {
        RefreshLayoutState {
            if (viewModel.isRefreshing.value || viewModel.isLoadingMore.value) {
                setRefreshState(RefreshContentStateEnum.Stop)
            } else {
                incrementedCount = null
                viewModel.refresh()
            }
        }
    }
    val bottomRefreshState = remember(viewModel) {
        RefreshLayoutState {
            if (viewModel.isRefreshing.value || viewModel.isLoadingMore.value) {
                setRefreshState(RefreshContentStateEnum.Stop)
            } else {
                incrementedCount = null
                viewModel.loadMore()
            }
        }
    }

    // 只在任务结束时复位组件，避免通过 Refreshing 状态重复触发请求。
    LaunchedEffect(topRefreshState, isRefreshing) {
        if (!isRefreshing) topRefreshState.setRefreshState(RefreshContentStateEnum.Stop)
    }
    LaunchedEffect(bottomRefreshState, isLoadingMore) {
        if (!isLoadingMore) bottomRefreshState.setRefreshState(RefreshContentStateEnum.Stop)
    }
    val onIncrementClick: () -> Unit = {
        viewModel.increment()
        incrementedCount = viewModel.count.value
    }
    val onShowPlatform: () -> Unit = {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(platformMessage)
        }
    }

    // 按整页可用区域判断横竖屏，避免标题栏和底部按钮影响宽高比。
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = resString(Res.string.app_name),
                onBackClick = { onExitApp?.invoke() },
                showBackButton = onExitApp != null,
                showRightText = true,
                rightText = resString(Res.string.title_bar_add),
                onRightTextClick = onIncrementClick,
                showRightIcon = true,
                rightIcon = LocalVirtualCHomeUiSpec.current.assets.connectionReload,
                rightIconContentDescription = resString(Res.string.title_bar_refresh),
                onRightIconClick = {
                    if (!viewModel.isRefreshing.value && !viewModel.isLoadingMore.value) {
                        topRefreshState.setRefreshState(RefreshContentStateEnum.Refreshing)
                    }
                },
            )
            if (isLandscape) {
                LandscapeContent(
                    count = count,
                    isRefreshing = isRefreshing,
                    isLoadingMore = isLoadingMore,
                    gridState = gridState,
                    topRefreshState = topRefreshState,
                    bottomRefreshState = bottomRefreshState,
                    snackbarHostState = snackbarHostState,
                    onIncrementClick = onIncrementClick,
                    onShowPlatform = onShowPlatform,
                    onOpenDiagnostics = { onOpenDiagnostics(count) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            } else {
                PortraitContent(
                    count = count,
                    isRefreshing = isRefreshing,
                    isLoadingMore = isLoadingMore,
                    gridState = gridState,
                    topRefreshState = topRefreshState,
                    bottomRefreshState = bottomRefreshState,
                    snackbarHostState = snackbarHostState,
                    onIncrementClick = onIncrementClick,
                    onShowPlatform = onShowPlatform,
                    onOpenDiagnostics = { onOpenDiagnostics(count) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }
}
