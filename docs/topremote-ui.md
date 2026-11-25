# TopRemote UI 首版

参考 `remoteservice` 的 TopRemote 渠道：Launcher 为 `MainVirtualCActivity`，页面来源为 `MainContentPgVirtualC`、`PublishRequireVirtualActivity`、`PublishOrderVirtualCActivity` 和 `OrderListVirtualCActivity`。

- [x] 首页：按 `activity_main_virtual_c.xml` 加载的 `main_content_pg_virtual_c.xml` 实现。横屏分栏且发布按钮固定在左栏底部，竖屏按原布局顺序滚动。复用原版背景、接线图、空态图和图标。
- [x] 发布订单：手动录入车辆、联系人和服务需求，确认后添加到本地订单列表。
- [x] 订单列表：按状态筛选、搜索和确认取消待接单订单。

页面与状态位于 `feature/home/src/commonMain`，模型和 Repository 位于 `core/model`、`core/data`，中英文资源和尺寸集中在 `core/ui`。表单沿用参考渠道的 VIN 最小/最大长度及描述上限。

本阶段不接入真实订单 API、连接号、自动 VIN 识别、服务分类和专家目录。表单服务选项为演示数据，本地订单只保留到应用进程结束；iOS 工程接入是独立工作。
