package com.example.oneclient.feature.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.cd_logo
import com.example.oneclient.core.ui.res.home_action_increment
import com.example.oneclient.core.ui.res.home_count
import com.example.oneclient.core.ui.res.home_persist_hint
import com.example.oneclient.core.ui.res.home_platform
import com.example.oneclient.core.ui.res.preview_platform
import com.example.oneclient.core.ui.res.app_name
import com.example.oneclient.core.ui.res.logo
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.OneClientTheme
import com.example.oneclient.feature.home.HomeViewModel
import org.jetbrains.compose.resources.painterResource

/**
 * 首页：展示 Logo、应用名、平台名与一个持久化计数器（重启后保留）。
 * 两段式结构：Content（无状态，可预览）+ 有状态入口。
 *
 * 资源约定：文案走 [resString]，图片走 Res.drawable.*，间距/尺寸走 Dimens，
 * 颜色与排版走 MaterialTheme.colorScheme/typography，全部禁止硬编码。
 */
@Composable
fun HomeScreen(
    platformName: String,
    viewModel: HomeViewModel,
) {
    val count by viewModel.count.collectAsState()
    HomeScreenContent(
        platformName = platformName,
        count = count,
        onIncrement = viewModel::increment,
    )
}

@Composable
fun HomeScreenContent(
    platformName: String,
    count: Int,
    onIncrement: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(Res.drawable.logo),
                contentDescription = resString(Res.string.cd_logo),
                modifier = Modifier.size(Dimens.logoSize),
            )
            Spacer(Modifier.height(Dimens.spaceSm))
            Text(
                text = resString(Res.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(Dimens.spaceSm))
            Text(
                text = resString(Res.string.home_platform, platformName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.spaceLg))
            Text(
                text = resString(Res.string.home_count, count),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(Dimens.spaceMd))
            Button(onClick = onIncrement) {
                Text(resString(Res.string.home_action_increment))
            }
            Spacer(Modifier.height(Dimens.spaceMd))
            Text(
                text = resString(Res.string.home_persist_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    OneClientTheme {
        HomeScreenContent(
            platformName = resString(Res.string.preview_platform),
            count = 3,
            onIncrement = {},
        )
    }
}
