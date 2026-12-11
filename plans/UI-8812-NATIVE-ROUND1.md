# 8812 原生 UI 首轮实施契约

## 19. 8812 原生 UI 视觉验收版

### 契约元数据
- 契约格式：ideas-contract/v2
- 条目编号：19
- 契约修订：R1
- 决策状态：confirmed
- 实施状态：pending-validation
- 条目档位：standard
- 验证档位：native-visual
- 额外检查：android-runtime
- 依赖条目：无

### 用户目标
将已定版的 8812 HTML 原型制作为可安装 Android App，第一轮重点验收 UI，功能性后置。

### 已确认决策
2026-12-11，用户「可以，按照你的想法来进行吧。这轮第一轮还是重点放在UI的验收上面，功能性可以稍后。」并指定参考 material-3-expressive skill。以 shape-app-20261210 为设计基线，Kotlin/Compose 原生实现，沿用通用调试包包名与签名。此次 UI 确认不变更旧功能验收结论。

### 实施范围
原生主题、37 个视图、页面导航及演示状态、可输入的笔记外观、示例图、三套配色、明暗、大字、减少动画、系统栏与窗口布局；首轮不调用真实资料库。提供页面验收目录与明确的演示说明。构建并覆盖安装到当前已连接设备。

### 非目标
生产草稿保存、数据库迁移、媒体导入、真实封存/曝光/算法、AI、通知及同步；本轮交付不声称这些功能通过。

### 当前事实与证据
37 个 HTML 视图与用户 UI 确认见 design/shape-app-20261210/docs/updates/2026-12-11-ui-baseline.md。旧 app 0.4.0 使用既有 Compose BOM；魅族21连接，魅族18s未连接。

### 历史问题防复发
首轮不追旧冷启动性能尖峰，不重复升级整个工具链；原生只保留一组系统栏；受限窗口保持底部操作和滚动；不把演示封存写成真实保存。

### 复用映射
8812 页面/文案/颜色/图标 → 原生主题和组件；现有 Android 根工程/工具链/签名 → 新 ui-preview 模块。原 app 模块、数据库与服务端保留不动，后续功能轮次再接入。

### 实施清单
1. S1 固定设计、工程和安装基线。
2. S2 制作主题、图标、首页与公共骨架。
3. S3 实现全部原生演示视图和导航。
4. S4 构建并检查布局、返回、明暗/大字和设备日志。
5. S5 交付 APK、截图和人工验收入口。

### 文件范围
android/settings.gradle、android/ui-preview/、debug/UI-20261211-8812-01/、本契约、IMPROVEMENTS.md 末尾新增引用及本 Run 报告。

### 禁止事项
不得清数据/卸载应用，不修改旧 app 业务、资料库、原型、后端，不隐式上传/推送，不将演示设置当系统权限。

### 验收契约
| 验收项 | 方法／命令 | 通过条件 | 证据要求 |
|---|---|---|---|
| 原生及产物身份 | assembleDebug、包名/签名检查 | Kotlin/Compose 可构建、com.unfinished.app、同签名可覆盖 | APK/hash/build log |
| 视图覆盖 | 验收目录及 route 自动遍历 | 37 个有效视图均可显示，无崩溃 | 目录/截图/日志 |
| 视觉基线 | 同状态截图核对 | 形状、层级、文案、颜色与8812对应，真实系统栏单份 | 首页/笔记/封存/遇见/设置截图 |
| 受限窗口 | 大字、横屏/窗口变化、IME | 关键操作可触达，无页面级内容丢失 | 截图/几何记录 |
| 用户视觉验收 | 用户查看真机 | 等待用户明确意见，自动验证不代签 | 用户反馈 |

### 停止条件
构建或安装身份不符、覆盖需卸载/清数据、界面崩溃则修复或保存可恢复产物，不扩大功能范围。

### 回滚路径
移除 ui-preview 模块和 settings 单行接入即可恢复原工程；设备可通过已有 ordinary-debug.apk 同签名降级覆盖，不清数据。

### 阻塞决策
- 暂无

### 非阻塞备注
Material3 旧版本没有新 Expressive API，采用 skill 允许的原生形状/弹簧回退，保留工具链；手帐首轮为可操作视觉样例，不能作为长期存储。

### 交付约定
- Dify 检索：none
- Dify 上传：none
- Git 同步：none
- 授权来源：本轮用户授权本地制作/测试；未请求本次报告外传或 Git 同步。

### 实施运行
- Run ID：UI-20261211-8812-01
- 执行模式：new
- 前次 Run ID：无
- 执行契约修订：R1
- 基线提交/工作区：5cdce4585df6ce3c866c56d3935883833ba207c0；既有 IMPROVEMENTS 修改及未跟踪设计/工作台均保留。
- 候选版本：0.5.0-ui1
- Run 状态：local-validation
- 当前阶段：终包37标准视图、8深色、8大字与13导航/键盘/横屏检查通过；等待用户主观视觉验收。
- 文件白名单：文件范围所列
- 启动时间：2026-12-11 Asia/Shanghai

### 执行台账
| 计划步骤 | 状态 | 实际改动 | 证据 | 偏差 |
|---|---|---|---|---|
| S1 固定设计、工程和安装基线 | done | 核对8812确认记录、旧包身份和当前脏工作区，备份设备APK | debug/UI-20261211-8812-01/installed-before.apk | 无 |
| S2 制作主题、图标、首页与公共骨架 | done | 从8812导出三套明暗角色和cookie7轮廓，原生字体、主题与首页 | android/ui-preview/src/main/ | D-01 |
| S3 实现全部原生演示视图和导航 | done | 37视图、目录、返回栈、示例和演示边界 | PreviewActivity.kt、ReviewScreens.kt | 无 |
| S4 构建并检查布局、返回、明暗/大字和设备日志 | done | 终包37标准、8深色、8大字、13导航/IME/横屏检查通过；本App无崩溃日志 | final-manifest.json、build-and-lint.log、interactions/ | D-02、D-03 |
| S5 交付 APK、截图和人工验收入口 | done | 终包同签名覆盖魅族21，提供37视图目录、APK、截图索引及报告；用户视觉确认单独待办 | unfinished-0.5.0-ui1.apk、index.html、实施报告 | 无 |

### 技术细化
- D-01：独立ui-preview模块复用原工具链和签名。实际Material3解析为1.3.1，依指定skill使用现有Surface/Canvas/原生spring回退；未升级原app依赖。
- D-02：旧依赖缓存不足时正常下载；Kotlin后台进程引用过期临时路径时使用本次命令参数in-process与关闭增量；不修改全局工具链。PowerShell带点的-P参数须整体加引号。
- D-03：原型SVG紧凑弧线标志展开为Compose可解析格式；200%工具栏分行、首页标题降一级并切换滚动、极短窗口保留滚动出口。改动按窗口和字号生效，不针对魅族特判。

### 验证证据
| 验收项 | 方法 | 结果 | 证据 |
|---|---|---|---|
| 原生及产物身份 | assembleDebug、apksigner、aapt、install-r | passed，终包同签名覆盖成功 | APK SHA-256 7DF5AADA；同签名0f14fd7e；包名com.unfinished.app |
| 视图覆盖 | ADB路由逐页打开和uiautomator截图 | passed，终包37/37 | light/results.json、final-manifest.json |
| 视觉基线 | 源令牌与截图核对 | 助手已检查终包37视图联系表和核心截图；用户主观确认仍pending | contact-1/2/3.png、design-tokens.json |
| 受限窗口 | 大字、横屏/窗口变化、IME | passed，8深色、8大字及13导航/IME/横屏检查；系统旋转设置已恢复 | dark/、large/、interactions/results.json |
| 用户视觉验收 | 用户查看真机 | pending，尚未向用户代签 | 本轮交付后由用户反馈 |

### 交付记录
- 本地报告：docs/implementation-reports/UI-20261211-8812-01.md。
- APK：debug/UI-20261211-8812-01/unfinished-0.5.0-ui1.apk，37,027,366 bytes。
- 最终SHA-256：7DF5AADAE7A28E2E01ECA97B67FC34E703C337623452591A84DD0B0A47A2EE6C。
- 设备：魅族21/API36已安装；魅族18s本轮未连接。
- 用户验收：pending；本轮技术检查不替代视觉签收。
- Dify：not-requested，要求none。
- Git：not-requested，要求none；既有改动保留，未暂存/提交/推送。
