# 公共 TitleBar

组件位于 `core/ui/src/commonMain/kotlin/com/example/oneclient/core/ui/components/TitleBar.kt`，使用 Material 3 居中标题栏，不依赖平台路由，不新增第三方依赖。

## 显示控制

| 参数 | 默认值 | 内容 |
| --- | --- | --- |
| `showBackButton` | `true` | 左侧返回按钮 |
| `showTitle` | `true` | 居中标题 |
| `showRightText` | `false` | 右侧文字操作 |
| `showRightIcon` | `false` | 最右侧图标操作 |

- `title` 和 `onBackClick` 由调用方提供，返回事件交给页面导航处理。
- 显示右侧文字时传入 `rightText`，点击通过 `onRightTextClick` 处理。
- 显示右侧图标时传入 `Painter` 类型的 `rightIcon`，点击通过 `onRightIconClick` 处理；建议提供准确的 `rightIconContentDescription`。
- 右侧文字和图标可同时显示；文字为空或图标未提供时不占位，未提供点击事件时按钮禁用。
- 默认不额外添加系统栏 Insets，适用于当前 App 已统一处理安全区的布局；其他页面可通过 `windowInsets` 覆盖。
- 标题和右侧文字单行显示，超长省略；前景颜色、字体和按钮尺寸沿用 Material 3 默认主题。

## 默认用法

在调用页面导入 `TitleBar`、公共资源及 `resString` 后使用：

```kotlin
TitleBar(
    title = resString(Res.string.app_name),
    onBackClick = {
        // 调用当前页面已有的返回逻辑。
    },
)
```

初始封装阶段仅新增公共组件，未接入没有返回路由的测试首页；验证按项目规则仅检查相关 diff，不执行编译或测试。

## 页面接入更新

`TestHomeScreen` 已在刷新列表上方接入标题栏，标题复用 `app_name`。当前页面没有返回路由，因此通过 `showBackButton = false` 隐藏返回按钮；公共组件默认显示返回按钮的行为不变。

## 背景与右侧操作更新

- 标题栏默认背景改为透明，滚动时也保持透明，可通过 `containerColor` 覆盖。
- 当前页显示右侧“+1”文字和现有刷新图标，返回图标仍隐藏。
- “+1”复用底部按钮的新增卡片操作；刷新图标从组件状态触发刷新，保留两秒动画和重置为一张的规则，加载期间不重复触发。
- 返回和右侧图标统一使用 `Dimens.titleBarIconSize`，避免资源原始尺寸影响标题栏布局。

## 首页返回与宿主退出接口更新

- [x] 本约定取代前述“首页统一隐藏返回图标”的说明：首页通过可空的 `onExitApp` 接收退出事件，仅在宿主提供退出能力时显示返回键。
- [x] `shared` 新增 `AppExitHandler.exitApp()` 接口，由 `App.appExitHandler` 经 `AppNavHost` 注入首页；feature 和公共 `TitleBar` 不依赖平台 API。
- [x] Android 宿主使用 `finishAndRemoveTask()` 关闭当前应用任务并移出最近任务列表，不强制杀进程。
- [x] Web 不注入退出接口，隐藏首页返回键；详情页仍保留应用内导航返回。其他未注入退出接口的宿主同样隐藏首页返回键。
- [ ] iOS 尚未配置 target 或宿主，未实现退出适配；iOS 不提供正常退出应用的公共 API，不能将预留接口视为已支持 iOS 退出。

验证范围：仅检查相关 diff，未执行编译或运行验证。
