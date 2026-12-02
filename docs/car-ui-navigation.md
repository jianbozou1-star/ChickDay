# 远程诊断 UI 与路由

## 页面与入口

- [x] 在 `feature/myTest/src/commonMain/kotlin/com/example/oneclient/feature/home/ui/carUi` 新增 `CarUiScreen`、`CarConnectionPane`、`CarChatPane` 和 `CarUiViewModel`。
- [x] 测试首页新增“进入远程诊断”按钮，保留加一、持久化计数、刷新及加载更多。
- [x] 根据整页可用宽高切换布局：横屏连接区与聊天区按 3:2 左右分栏；竖屏上下排列，两块区域独立滚动。
- [x] 复用全局安全区处理，公共字符串、图标、颜色、尺寸统一放在 `core/ui`。

## 路由与传参约定

- [x] `shared/navigation/AppRoute` 使用密封类型定义目的地，不拼字符串 URL，不新增导航依赖。
- [x] `AppRouter.navigate(AppRoute.RemoteDiagnostics(args))` 跳转；`goBack()` 返回，根页面不会被移除。连续相同目的地和参数只入栈一次。
- [x] `RemoteDiagnosticsArgs` 位于 `core/model`，包含 `deviceId: String`、`vehicleName: String` 和 `sourceCount: Int`。首页点击时传入当前 count，诊断页分别在聊天标题、车辆信息、连接区底部展示这些参数。
- [x] 每个路由栈项持有独立的 `ViewModelStore`，出栈时清理；首页状态在详情页打开期间保留。`SaveableStateHolder` 保留首页列表位置，出栈页面的 UI 状态同步移除。
- [x] Android 系统返回通过 `App.systemBackHandler` 注入，与页面返回、退出按钮共用返回逻辑。Desktop / Web 使用页面返回按钮。

路由只覆盖应用内内存导航及 Android 配置变化，不实现深链、浏览器 URL / 历史记录同步，也不保证进程被杀或浏览器刷新后恢复详情页。

在 App 层按如下方式传参；feature 层继续通过 `onOpenDiagnostics` 事件通知宿主，避免反向依赖 `shared`：

```kotlin
router.navigate(
    AppRoute.RemoteDiagnostics(
        args = RemoteDiagnosticsDemo.args(sourceCount = count),
    ),
)
```

## 演示边界

- [x] 设备编号、车型、电压、延迟和日志时间均为集中定义的示例数据，界面显式标注“本地演示”。
- [x] 聊天支持输入、快捷填入、发送和滚动到最新消息；内容仅留在当前页面的内存状态中，不发送网络请求或自动模拟真实回复。退出再进入重置会话。
- [x] 底部日志按钮显示 / 隐藏连接日志，关闭按钮返回首页；不模拟系统导航栏按钮。

验证范围：按项目规则仅检查相关 `git diff`，未执行编译、测试、资源生成或运行时 UI 验证。
