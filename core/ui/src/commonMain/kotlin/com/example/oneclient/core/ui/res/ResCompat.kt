package com.example.oneclient.core.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.oneclient.core.ui.res.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * IDE 预览（@Preview 渲染器）无法解析 Compose Multiplatform 跨模块资源，
 * 会导致预览渲染失败。此包装在预览环境（LocalInspectionMode=true）回退到 [PREVIEW_TEXT]
 * 中的占位文案，运行环境则正常走资源解析（支持多语言与格式化参数）。
 *
 * 所有 UI 层的字符串资源一律通过 [resString] 访问，不要直接调 stringResource。
 */
@Composable
fun resString(resource: StringResource, vararg args: Any): String =
    if (LocalInspectionMode.current) {
        PREVIEW_TEXT[resource] ?: ""
    } else {
        stringResource(resource, *args)
    }

/** 预览占位文案：key 与 composeResources/values/strings.xml 保持一致。 */
private val PREVIEW_TEXT: Map<StringResource, String> = mapOf(
    // 应用通用
    Res.string.app_name to "OneClient",
    Res.string.cd_logo to "应用图标",
    // 首页
    Res.string.home_platform to "运行平台：Desktop",
    Res.string.home_count to "计数：3",
    Res.string.home_action_increment to "点我 +1",
    Res.string.home_persist_hint to "计数已持久化，重启应用不会丢失",
    // 预览夹具
    Res.string.preview_platform to "Desktop (Java 21)",
)
