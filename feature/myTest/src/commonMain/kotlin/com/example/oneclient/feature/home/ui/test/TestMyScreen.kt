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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.res.virtual_c_home_title
import com.example.oneclient.core.ui.theme.LocalVirtualCHomeUiSpec
import com.example.oneclient.core.ui.theme.VirtualCHomeColors as Colors

@Composable
fun TestHomeScreen() {
    Column(modifier = Modifier.fillMaxSize()) {

        // 1. 标题栏
//        TopAppBar(title = { Text("页面标题") })

        // 2. 内容区 + 悬浮按钮
        Box(
            modifier = Modifier
                .weight(1f)      // 占满剩余高度 ← 相当于 LinearLayout 的 weight
                .fillMaxWidth()
        ) {
            // 内容（LinearLayout 等价物）
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("内容 1")
                Text("内容 2")
                // ...
            }

            // 3. 底部悬浮按钮，浮在内容之上
            Button(
                onClick = { /* 提交 */ },
                modifier = Modifier
                    .align(Alignment.BottomCenter)   // ← 关键：底部居中
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Text("确认提交")
            }
        }
    }
}
