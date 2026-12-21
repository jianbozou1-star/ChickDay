# ChickDay 登录与首页

## 需求与规则

- [x] 仅允许手机号 `15813889307`、`13247627769` 登录，密码任意非空，不保存密码。
- [x] 本地保存登录手机号，下次启动直接进入首页；读取时重新检查手机号白名单。
- [x] 首页提供“打卡 / 日历 / 打卡记录 / 菜单列表”四个 Tab。
- [x] 菜单显示当前账号，可退出登录并清除本地状态。
- [x] 四个 Tab 各自使用独立页面，共用 TitleBar，标题显示当前 Tab 文案。

## 实现约定

- 登录规则集中在 `core:model` 的 `LocalLoginPolicy`。
- `shared/commonMain` 中的 `LoginViewModel` 通过 `StateFlow` 提供状态，UI 上报用户事件。
- `LoginStateStore` 隔离平台存储：Android 使用 SharedPreferences，Desktop 使用 Preferences，JS/Wasm 使用 localStorage。
- 存储失败时显示错误，保存成功才进入首页，清除成功才退出登录。
- 文案和图标位于 `core:ui` 公共资源目录，页面复用现有主题和尺寸。
- 本轮完成登录与 Tab 框架；打卡、日历、打卡记录先展示占位内容，具体业务交互待后续需求明确。

## 验证

- 按项目规则仅检查相关 `git diff`，未执行编译、打包或测试。
- 保留开始任务前已有的删除和修改，不恢复旧业务文件。
