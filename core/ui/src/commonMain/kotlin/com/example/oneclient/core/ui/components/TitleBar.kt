package com.example.oneclient.core.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextOverflow
import com.example.oneclient.core.ui.res.Res
import com.example.oneclient.core.ui.res.ic_back
import com.example.oneclient.core.ui.res.remote_back
import com.example.oneclient.core.ui.res.resString
import com.example.oneclient.core.ui.res.title_bar_action
import com.example.oneclient.core.ui.theme.Dimens
import org.jetbrains.compose.resources.painterResource

/**
 * 公共标题栏：默认透明，只显示返回按钮和居中标题，右侧文字在图标左边。
 * 四个 show 参数独立控制显示；右侧内容为空时不占位，未传点击事件时禁用。
 * 默认由外层页面处理系统栏安全区，避免与全局安全区重复留白。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TitleBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
    showTitle: Boolean = true,
    showRightText: Boolean = false,
    rightText: String? = null,
    onRightTextClick: (() -> Unit)? = null,
    showRightIcon: Boolean = false,
    rightIcon: Painter? = null,
    rightIconContentDescription: String? = null,
    onRightIconClick: (() -> Unit)? = null,
    containerColor: Color = Color.Transparent,
    windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
) {
    CenterAlignedTopAppBar(
        modifier = modifier.fillMaxWidth(),
        title = {
            if (showTitle) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_back),
                        contentDescription = resString(Res.string.remote_back),
                        modifier = Modifier.size(Dimens.titleBarIconSize),
                    )
                }
            }
        },
        actions = {
            if (showRightText && !rightText.isNullOrBlank()) {
                TextButton(
                    onClick = { onRightTextClick?.invoke() },
                    enabled = onRightTextClick != null,
                ) {
                    Text(
                        text = rightText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (showRightIcon && rightIcon != null) {
                IconButton(
                    onClick = { onRightIconClick?.invoke() },
                    enabled = onRightIconClick != null,
                ) {
                    Icon(
                        painter = rightIcon,
                        contentDescription = rightIconContentDescription
                            ?: resString(Res.string.title_bar_action),
                        modifier = Modifier.size(Dimens.titleBarIconSize),
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = containerColor,
        ),
        windowInsets = windowInsets,
    )
}
