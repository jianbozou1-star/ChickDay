# TopRemote UI 首版

参考 `remoteservice` 的 TopRemote 渠道：Launcher 为 `MainVirtualCActivity`，页面来源为 `MainContentPgVirtualC`、`PublishRequireVirtualActivity`、`PublishOrderVirtualCActivity` 和 `OrderListVirtualCActivity`。

- [x] 首页：按 `activity_main_virtual_c.xml` 加载的 `main_content_pg_virtual_c.xml` 实现。横屏分栏且发布按钮固定在左栏底部，竖屏按原布局顺序滚动。复用原版背景、接线图、空态图和图标。
- [x] 发布订单：手动录入车辆、联系人和服务描述。服务项目和专家使用右侧面板；期望时间使用底部弹层，滚动选择日期、小时和分钟，分钟按 15 分钟一档，也可选择尽快服务。发布后添加到本地订单列表。
- [x] 订单列表：按状态筛选、搜索和确认取消待接单订单。
- [x] 返回路由：Android 系统返回与页面返回共用公共路由。先关闭选择侧栏、底部时间选择器或取消订单弹窗，再返回上一页；确认页返回会保留表单，提交后从订单列表返回首页，首页交由系统处理。

页面与状态位于 `feature/home/src/commonMain`，模型和 Repository 位于 `core/model`、`core/data`，中英文资源和尺寸集中在 `core/ui`。表单沿用参考渠道的 VIN 最小/最大长度及描述上限。

表单服务选项为演示数据，本地订单只保留到应用进程结束；连接号、自动 VIN 识别、服务分类、专家目录和 iOS 工程尚未接入。

## Android 登录与订单查询

- [x] 公共层提供 `LoginSessionProvider` 和只读 `TopRemoteOrdersApi`。
- [x] Android 提供 `MmkvLoginSessionProvider` 和 `AndroidTopRemoteOrdersApi`，按参考工程的 `POST doi/order/demand/order/page` 处理订单列表查询。
- [ ] 宿主确认 MMKV 会话格式和 LMS 鉴权契约，再将真实订单查询接入首页和订单列表。

参考工程通过 LMS SDK 获取当前会话，并通过 LMS 的 `HttpProxy` 发送请求。Android 适配器要求宿主传入已初始化、经授权访问的 MMKV 实例以及两个字符串字段的键名；若会话存为单个对象，应按宿主约定另写适配器。请求端还需可信 HTTPS 服务地址和宿主的鉴权头生成方式。当前 UI 继续使用内存订单，不会自动读取其他应用的存储或发送真实请求。

## KMP 基础能力示例

- 网络请求：`DemoViewModel` 通过 `ExampleRepository` 请求 JSONPlaceholder 数据；Android 实现使用 `HttpURLConnection`，请求在协程 IO 调度器执行。
- 网络图片：`NetworkImage` 使用平台实际加载器；Android 示例使用 `BitmapFactory`，图片地址集中在 `core:data`。
- 数据库：Android 的 `ExampleRepository` 使用 `SQLiteOpenHelper` 保存示例记录，公共业务层只依赖 `ExampleRepository` 接口。
- 键值对：用户名通过现有 `AppPrefs` 保存，Android 底层为 `SharedPreferences`，Desktop 为 Properties 文件。

JS/Wasm 和 Desktop 当前提供内存或占位实现，接入正式项目时应在对应平台替换网络、图片和数据库适配器。
