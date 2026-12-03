package com.example.oneclient.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.home_refresh_hint
import com.example.oneclient.core.ui.res.home_refresh_loading
import com.example.oneclient.core.ui.res.home_refresh_release
import com.example.oneclient.core.ui.res.ic_refresh_arrow
import com.example.oneclient.core.ui.res.ic_refresh_spinner
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.RefreshHeaderMotion
import com.example.oneclient.core.ui.theme.VirtualCHomeColors
import org.jetbrains.compose.resources.painterResource

/** 箭头随拖动阈值切换方向，刷新时显示小型放射状旋转图标。 */
@Composable
fun PullRefreshHeader(
    isRefreshing: Boolean,
    canRefresh: Boolean,
    modifier: Modifier = Modifier,
) {
    val message = when {
        isRefreshing -> Res.string.home_refresh_loading
        canRefresh -> Res.string.home_refresh_release
        else -> Res.string.home_refresh_hint
    }
    Row(
        modifier = modifier.fillMaxWidth()
            .height(Dimens.demoRefreshIndicatorHeight),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isRefreshing) {
            RefreshSpinner()
        } else {
            Icon(
                painter = painterResource(Res.drawable.ic_refresh_arrow),
                contentDescription = null,
                modifier = Modifier.size(Dimens.refreshHeaderIconSize).rotate(
                    if (canRefresh) RefreshHeaderMotion.upRotation else RefreshHeaderMotion.downRotation,
                ),
                tint = VirtualCHomeColors.link,
            )
        }
        Text(
            text = resString(message),
            color = VirtualCHomeColors.link,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun RefreshSpinner() {
    val transition = rememberInfiniteTransition()
    val rotation by transition.animateFloat(
        initialValue = RefreshHeaderMotion.upRotation,
        targetValue = RefreshHeaderMotion.fullRotation,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = RefreshHeaderMotion.spinnerDurationMillis,
                easing = LinearEasing,
            ),
        ),
    )
    Icon(
        painter = painterResource(Res.drawable.ic_refresh_spinner),
        contentDescription = null,
        modifier = Modifier.size(Dimens.refreshHeaderIconSize).rotate(rotation),
        tint = VirtualCHomeColors.link,
    )
}
