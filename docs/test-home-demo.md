# 测试首页交互约定

- [x] 卡片封装为公共 `ShadowCard`，最小高度为 150dp，保留圆角、阴影和内容居中。
- [x] 页面列表项封装为 `TestHomeCardItem`，列表下标从 0 开始，文字序号从 1 开始。
- [x] 卡片数量使用 `TestHomeViewModel.count`，复用 `AppPrefs.launchCount` 保存，不新增存储键。
- [x] 点击底部按钮增加一张卡片并保存数量；重新进入页面恢复已保存数量，无保存值时为 0。
- [x] 下拉刷新保持转圈约 2 秒，再读取本地数量；刷新不清零、不加一，也不触发加一提示。
- [x] 使用 `LazyColumn` 展示列表，底部操作区独立占位，避免滚动嵌套和遮挡。
- [x] 到达列表底部后继续上拉，底部显示加载状态约 2 秒，每次新增一张卡片并保存数量，不弹加一提示。
- [x] 刷新与加载更多互斥；一次滚动最多触发一次加载，初始布局、惯性滚动和数据追加不会自动加载。

## 刷新组件方案更新

- [x] 使用 ComposeViews `1.11.1.2` 的 `VerticalRefreshableLayout`，取代此前的 `PullToRefreshBox` 和手写上拉监听。
- [x] 上下拉分别持有 `RefreshLayoutState`；达到阈值松手后触发，ViewModel 任务结束时设置 `Stop`，由组件完成回弹。
- [x] 使用 Material 3 自定义指示器，文案放在公共资源、尺寸放在 `Dimens`，保留两秒模拟加载和每次追加一张的规则。
- [x] 已核对该发布版本的 Maven 元数据包含 Android、Desktop、JS、Wasm JS、iOS ARM64 和 iOS Simulator ARM64 目标；项目内兼容性未编译验证。

## 下拉刷新规则更新

- [x] 本规则取代前述“下拉刷新读取本地数量且不清零”的行为：转圈约 2 秒后重置列表，仅保留“内容 1”。
- [x] 重置数量写入 `AppPrefs.launchCount`，重新进入仍保留一张；上拉加载和按钮加一继续从当前数量追加。
- [x] 只重置测试首页卡片数量，不清除用户名、数据库记录或其他应用数据。

## 横竖屏布局更新

- [x] 使用 `LazyVerticalGrid` 取代前述 `LazyColumn`：横屏每行两张卡片，竖屏每行一张，始终纵向滚动。
- [x] 通过整页 `BoxWithConstraints` 的宽高比判断横竖屏，不叠加宽度断点；列数统一定义在 `Dimens`。
- [x] 横竖屏共用同一份 ViewModel 和网格滚动状态；计数文案跨整行显示，标题栏、上下拉刷新和底部操作保持原行为。

## 横竖屏 Content 拆分更新

- [x] `TestHomeScreen` 统一持有 ViewModel、网格与刷新状态、Snackbar 状态和事件，标题栏共用。
- [x] `PortraitContent` 负责上下布局：上方单列卡片，下方操作区。
- [x] `LandscapeContent` 负责左右分栏：左侧双列卡片，右侧操作区；侧栏宽度统一定义在 `Dimens`。
- [x] 两套布局只接收状态和回调，共用 `TestHomeCardGrid` 与 `TestHomeActions`，不创建 ViewModel 或启动业务任务；本方案取代此前两种方向都使用底部操作区的排布。

## 当前平台提示按钮

- [x] `TestHomeActions` 增加“显示当前平台”按钮，横竖屏共用，通过页面现有 Snackbar 显示平台短提示。
- [x] `shared` 复用 `getPlatformName()`，通过 `TestHomeScreen.platformName` 传入平台名称；feature 不反向依赖 shared。
- [x] 当前已配置 Android、Desktop、Web（JS / Wasm）；iOS 尚未配置 target 和平台 actual，接入时需补齐对应实现。

验证范围：按项目规则仅检查相关 diff，不执行编译或测试。
