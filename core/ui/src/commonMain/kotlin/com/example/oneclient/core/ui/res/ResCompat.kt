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
    Res.string.remote_back to "返回",
    Res.string.title_bar_action to "操作",
    Res.string.title_bar_add to "+1",
    Res.string.title_bar_refresh to "刷新",
    // 首页
    Res.string.home_platform to "运行平台：Desktop",
    Res.string.home_count to "计数：3",
    Res.string.home_browser_title to "OneClient - 3",
    Res.string.home_action_increment to "点我 +1",
    Res.string.home_content_one to "内容 1",
    Res.string.home_content_two to "内容 2",
    Res.string.home_content_item to "内容 1",
    Res.string.home_load_more_hint to "上拉加载更多",
    Res.string.home_load_more_loading to "加载中…",
    Res.string.home_load_more_release to "松开加载更多",
    Res.string.home_refresh_hint to "下拉刷新",
    Res.string.home_refresh_release to "松开刷新",
    Res.string.home_refresh_loading to "刷新中…",
    Res.string.home_persist_hint to "计数已持久化，重启应用不会丢失",
    Res.string.demo_network_title to "1. 网络请求",
    Res.string.demo_network_refresh to "重新请求",
    Res.string.demo_network_loading to "请求中…",
    Res.string.demo_network_empty to "暂无网络数据",
    Res.string.demo_network_error to "请求失败",
    Res.string.demo_image_title to "2. 网络图片",
    Res.string.demo_database_title to "3. KMP 数据库（SQLDelight）",
    Res.string.demo_database_hint to "输入一条记录",
    Res.string.demo_database_add to "写入数据库",
    Res.string.demo_database_empty to "暂无数据库记录",
    Res.string.demo_database_record to "1：示例记录",
    Res.string.demo_database_loading to "正在读写数据库…",
    Res.string.demo_database_error to "数据库读写失败，请重试",
    Res.string.demo_database_retry to "重新读取",
    Res.string.demo_preferences_title to "4. SharedPreferences 键值对",
    Res.string.demo_preferences_hint to "输入用户名",
    Res.string.demo_preferences_save to "保存键值",
    Res.string.demo_preferences_saved to "当前保存的用户名",
    // 预览夹具
    Res.string.preview_platform to "Desktop (Java 21)",
)
