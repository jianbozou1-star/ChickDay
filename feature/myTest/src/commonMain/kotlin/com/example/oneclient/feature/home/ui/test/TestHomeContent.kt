package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.oneclient.core.ui.components.PullRefreshHeader
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.home_action_diagnostics
import com.example.oneclient.core.ui.res.home_action_increment
import com.example.oneclient.core.ui.res.home_count
import com.example.oneclient.core.ui.res.home_load_more_hint
import com.example.oneclient.core.ui.res.home_load_more_loading
import com.example.oneclient.core.ui.res.home_load_more_release
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.theme.Dimens
import com.lt.compose_views.refresh_layout.RefreshContentStateEnum
import com.lt.compose_views.refresh_layout.RefreshLayoutState
import com.lt.compose_views.refresh_layout.VerticalRefreshableLayout
import kotlin.math.abs

/** 两种布局共用网格与刷新 UI，所有状态均由页面传入。 */
@Composable
internal fun TestHomeCardGrid(
    count: Int,
    columnCount: Int,
    isRefreshing: Boolean,
    isLoadingMore: Boolean,
    gridState: LazyGridState,
    topRefreshState: RefreshLayoutState,
    bottomRefreshState: RefreshLayoutState,
    modifier: Modifier = Modifier,
) {
    VerticalRefreshableLayout(
        topRefreshLayoutState = topRefreshState,
        bottomRefreshLayoutState = bottomRefreshState,
        modifier = modifier,
        topUserEnable = !isLoadingMore,
        bottomUserEnable = !isRefreshing,
        topRefreshContent = { TestRefreshHeader() },
        bottomRefreshContent = { TestLoadMoreIndicator() },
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
                    text = resString(Res.string.home_count, count),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
internal fun TestHomeActions(
    snackbarHostState: SnackbarHostState,
    onIncrementClick: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.padding(horizontal = Dimens.spaceMd),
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
            modifier = Modifier.fillMaxWidth().padding(Dimens.demoActionPadding),
        ) {
            Text(resString(Res.string.home_action_increment))
        }
        Button(
            onClick = onOpenDiagnostics,
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = Dimens.demoActionPadding)
                .padding(bottom = Dimens.spaceMd),
        ) {
            Text(resString(Res.string.home_action_diagnostics))
        }
    }
}

@Composable
private fun RefreshLayoutState.TestRefreshHeader() {
    val refreshState by getRefreshContentState()
    PullRefreshHeader(
        isRefreshing = refreshState == RefreshContentStateEnum.Refreshing,
        canRefresh = refreshState == RefreshContentStateEnum.Dragging &&
            abs(getRefreshContentOffset()) >= getRefreshContentThreshold(),
    )
}

@Composable
private fun RefreshLayoutState.TestLoadMoreIndicator() {
    val refreshState by getRefreshContentState()
    val hint = Res.string.home_load_more_hint
    val message = when (refreshState) {
        RefreshContentStateEnum.Stop -> hint
        RefreshContentStateEnum.Refreshing -> {
            Res.string.home_load_more_loading
        }
        RefreshContentStateEnum.Dragging -> {
            if (abs(getRefreshContentOffset()) >= getRefreshContentThreshold()) {
                Res.string.home_load_more_release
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
