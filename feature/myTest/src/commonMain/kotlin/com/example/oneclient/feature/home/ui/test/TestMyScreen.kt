package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.oneclient.core.ui.components.TitleBar
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.app_name
import com.example.oneclient.core.ui.res.home_action_increment
import com.example.oneclient.core.ui.res.home_browser_title
import com.example.oneclient.core.ui.res.home_count
import com.example.oneclient.core.ui.res.home_load_more_hint
import com.example.oneclient.core.ui.res.home_load_more_loading
import com.example.oneclient.core.ui.res.home_load_more_release
import com.example.oneclient.core.ui.res.home_refresh_hint
import com.example.oneclient.core.ui.res.home_refresh_loading
import com.example.oneclient.core.ui.res.home_refresh_release
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.res.title_bar_add
import com.example.oneclient.core.ui.res.title_bar_refresh
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.LocalVirtualCHomeUiSpec
import com.example.oneclient.feature.home.TestHomeViewModel
import com.lt.compose_views.refresh_layout.RefreshContentStateEnum
import com.lt.compose_views.refresh_layout.RefreshLayoutState
import com.lt.compose_views.refresh_layout.VerticalRefreshableLayout
import kotlin.math.abs

@Composable
fun TestHomeScreen(
    viewModel: TestHomeViewModel,
    onBrowserTitleChanged: (String) -> Unit = {},
) {
    val count by viewModel.count.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()
    var incrementedCount by remember(viewModel) { mutableStateOf<Int?>(null) }
    val gridState = rememberLazyGridState()
    val snackbarHostState = remember { SnackbarHostState() }
    val countMessage = resString(Res.string.home_count, count)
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

    // 按整页可用区域判断横竖屏，避免标题栏和底部按钮影响宽高比。
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columnCount = if (maxWidth > maxHeight) {
            Dimens.demoLandscapeColumnCount
        } else {
            Dimens.demoPortraitColumnCount
        }
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar(
                title = resString(Res.string.app_name),
                onBackClick = {},
                showBackButton = true,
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
            VerticalRefreshableLayout(
                topRefreshLayoutState = topRefreshState,
                bottomRefreshLayoutState = bottomRefreshState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                topUserEnable = !isLoadingMore,
                bottomUserEnable = !isRefreshing,
                topRefreshContent = { TestRefreshIndicator(isLoadMore = false) },
                bottomRefreshContent = { TestRefreshIndicator(isLoadMore = true) },
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Dimens.spaceMd),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                ) {
                    items(count = count, key = { index -> index }) { index ->
                        TestHomeCardItem(index = index)
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = countMessage,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            // 底部操作区独立占位，避免遮挡最后一张卡片。
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .padding(horizontal = Dimens.spaceMd),
                ) { data ->
                    Snackbar {
                        Text(
                            text = data.visuals.message,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Button(
                    onClick = onIncrementClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens.demoActionPadding),
                ) {
                    Text(resString(Res.string.home_action_increment))
                }
            }
        }
    }
}

@Composable
private fun RefreshLayoutState.TestRefreshIndicator(isLoadMore: Boolean) {
    val refreshState by getRefreshContentState()
    val hint = if (isLoadMore) Res.string.home_load_more_hint else Res.string.home_refresh_hint
    val message = when (refreshState) {
        RefreshContentStateEnum.Stop -> hint
        RefreshContentStateEnum.Refreshing -> {
            if (isLoadMore) Res.string.home_load_more_loading else Res.string.home_refresh_loading
        }
        RefreshContentStateEnum.Dragging -> {
            if (abs(getRefreshContentOffset()) >= getRefreshContentThreshold()) {
                if (isLoadMore) Res.string.home_load_more_release else Res.string.home_refresh_release
            } else {
                hint
            }
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().height(Dimens.demoRefreshIndicatorHeight),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (refreshState == RefreshContentStateEnum.Refreshing) {
            CircularProgressIndicator(modifier = Modifier.size(Dimens.spaceLg))
        }
        Text(text = resString(message), textAlign = TextAlign.Center)
    }
}
