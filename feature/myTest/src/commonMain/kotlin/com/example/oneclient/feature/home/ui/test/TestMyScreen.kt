package com.example.oneclient.feature.home.ui.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.unit.dp
import com.example.oneclient.core.ui.components.ShadowCard
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.app_name
import com.example.oneclient.core.ui.res.home_action_increment
import com.example.oneclient.core.ui.res.home_browser_title
import com.example.oneclient.core.ui.res.home_count
import com.example.oneclient.core.ui.res.home_content_one
import com.example.oneclient.core.ui.res.home_content_two
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.res.virtual_c_home_title
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.LocalVirtualCHomeUiSpec
import com.example.oneclient.feature.home.TestHomeViewModel
import com.example.oneclient.core.ui.theme.VirtualCHomeColors as Colors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestHomeScreen(
    viewModel: TestHomeViewModel,
    onBrowserTitleChanged: (String) -> Unit = {},
) {
    val count by viewModel.count.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    var hasIncremented by remember(viewModel) { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val countMessage = resString(Res.string.home_count, count)
    val browserTitle = resString(
        Res.string.home_browser_title,
        resString(Res.string.app_name),
        count,
    )

    // 只有标题变化时才更新浏览器，不在重组过程中直接操作 DOM。
    LaunchedEffect(browserTitle, onBrowserTitleChanged) {
        onBrowserTitleChanged(browserTitle)
    }

    // 首次进入不提示；连续点击时取消旧提示，只展示最新计数。
    LaunchedEffect(count) {
        if (hasIncremented) snackbarHostState.showSnackbar(countMessage)
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // 1. 标题栏
//        TopAppBar(title = { Text("页面标题") })

        // 2. 内容区 + 悬浮按钮
        Box(
            modifier = Modifier
                .weight(1f)      // 占满剩余高度 ← 相当于 LinearLayout 的 weight
                .fillMaxWidth()
        ) {
            // 下拉只重新读取本地数据，不触发加一提示。
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    hasIncremented = false
                    viewModel.refresh()
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Dimens.spaceMd)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                ) {
                    ShadowCard {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = resString(Res.string.home_content_one),
                            textAlign = TextAlign.Center,
                        )
                    }
                    ShadowCard {
                        Text(
                            modifier = Modifier.fillMaxWidth(),
                            text = resString(Res.string.home_content_two),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Text(countMessage)
                }
            }

            // 3. 提示在底部水平居中，位于按钮上方。
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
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
                    onClick = {
                        viewModel.increment()
                        hasIncremented = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                ) {
                    Text(resString(Res.string.home_action_increment))
                }
            }
        }
    }
}
