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

- 网络请求：`DemoViewModel` 使用 Ktor Client 请求 JSONPlaceholder 数据；Android、Desktop、JS/Wasm 通过各自 Ktor engine 适配。
- 网络图片：`TestHomeScreen` 使用 Coil 3 `AsyncImage` 加载图片，网络引擎使用 Ktor 3，图片地址集中在 `core:data`。
- 数据库：Android 的 `ExampleRepository` 使用 `SQLiteOpenHelper` 保存示例记录，公共业务层只依赖 `ExampleRepository` 接口。
- 键值对：用户名通过现有 `AppPrefs` 保存，Android 底层为 `SharedPreferences`，Desktop 为 Properties 文件。

JS/Wasm 和 Desktop 当前提供内存或占位实现，接入正式项目时应在对应平台替换网络、图片和数据库适配器。

### 2026-11-27：公共数据库替换方案

本节取代上文的 Android `SQLiteOpenHelper` 与 Desktop、JS/Wasm 内存数据库方案。

- [x] 使用 SQLDelight 2.1.0；表结构和命名查询位于 `core/data/src/commonMain/sqldelight`，公共 `SqlDelightExampleRepository` 负责查询及写入。
- [x] `ExampleRepository.readRecords()` / `addRecord()` 改为 `suspend`。Android、Desktop 在 IO dispatcher 执行；ViewModel 提供加载、失败、重试状态，写入成功才清空输入。
- [x] Android 使用 `AndroidSqliteDriver`，沿用 `one_client_examples.db`、版本 1 和 `records(id, value)`，保留旧示例记录。当前无需迁移；以后修改表结构须补充 SQLDelight `.sqm` 迁移文件。
- [x] Desktop 使用 `JdbcSqliteDriver`，文件保存在用户目录的 `.oneclient/one_client_examples.db`。
- [x] JS/Wasm 使用 `WebWorkerDriver`，共享 `webApp/src/webMain/resources/database-worker.js`。Worker 使用 SQL.js 执行 SQLite，通过 IndexedDB 保存文件；写入确认在 IndexedDB 事务提交后返回。浏览器禁止 IndexedDB 或存储不可用时显示数据库错误，不退回内存存储。
- [x] Webpack 配置复制 NPM `sql.js` 包中的 JS/Wasm 文件到 `sqlite/`，运行时无需加载第三方 CDN。发布时同时部署 `database-worker.js` 和 `sqlite/` 资源。

SQLDelight 生成代码由 Gradle 正常同步/构建生成，不手动提交生成文件。本次遵循项目规则，仅检查 diff，未运行代码生成、编译或测试。iOS 尚未配置 target，未来可在现有公共 Schema/Repository 上接入 Native driver。
