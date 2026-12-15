<div align="center" id="top">

<img src="docs/images/unfinished/hero.svg" width="100%" alt="未完成 · Unfinished — 把当下留下来，和过去再见一面。">

### 未完成 · 本地优先的 Android 记忆应用

写下今天的片段，留几条只有自己懂的线索。<br>
下次遇见它时，先看看自己还记得什么。

**[留下](#keep) · [遇见](#meet) · [随你](#yours) · [进度](#status) · [运行](#build) · [问答](#faq)**

<img src="docs/images/unfinished/divider.svg" width="100%" alt="潮汐分隔线">

</div>

<a name="keep"></a>

<img src="docs/images/unfinished/keep.svg" width="100%" alt="留下。一句话，或一整页手帐。">

「下午没有安排，沿着海边一直走。」

- **先记下来。** 从「留下一段」开始，标题可以空着。写到一半存成草稿，下次接着写。
- **给那天留个提示。** 挑一个词，比如「海风」。照片可以留在原文里，是否用作回忆线索由你逐张决定。
- **封存前看一眼。** 选择偶然遇见、留给某一天，或静静保存。无论哪种方式，都能在「过去」找到它。

<p align="center">
  <a href="docs/images/unfinished/home.png"><img src="docs/images/unfinished/home.png" width="32%" alt="安静首页，点蓝色纸页开始记录"></a>
  <a href="docs/images/unfinished/write.png"><img src="docs/images/unfinished/write.png" width="32%" alt="笔记里写下散步的经过，配上海边的帆船"></a>
  <a href="docs/images/unfinished/journal.png"><img src="docs/images/unfinished/journal.png" width="32%" alt="把同一幅海景、胶带和便签排成一页手帐"></a>
</p>

<sub>三组海报取自 Material 3 Expressive 交互原型，使用虚构记录和原创插图。点击可放大。[原生端进度](#status)</sub>

<br>

<a name="meet"></a>

<img src="docs/images/unfinished/meet.svg" width="100%" alt="遇见。先想一想，再翻开那一天。">

五十天后，首页出现一朵花。它告诉你那段记录的日期，**把原文留到你想看时再打开**。

- **先回忆。** 你记得风很大，远处有一艘船。想不起更多，可以要一条线索，也可以直接打开。
- **再读原文。** 翻到照片下方，才想起那句「走累了，就在台阶上坐了一会儿」。
- **给过去写一句回应。** 后来的回忆和回应单独保存，原文依然是那天的样子。

<p align="center">
  <a href="docs/images/unfinished/encounter.png"><img src="docs/images/unfinished/encounter.png" width="32%" alt="遇见首页发出一份来自五十天前的邀请"></a>
  <a href="docs/images/unfinished/recall.png"><img src="docs/images/unfinished/recall.png" width="32%" alt="深色回忆页，写下记得的事并查看海风线索"></a>
  <a href="docs/images/unfinished/original.png"><img src="docs/images/unfinished/original.png" width="32%" alt="翻开沿着海边走了很久的原始记录，下面可以写回应"></a>
</p>

<br>

<a name="yours"></a>

<img src="docs/images/unfinished/yours.svg" width="100%" alt="随你。颜色、字号、提醒，都由你选。">

- **想读就去找。** 在「过去」按标题、日期、地点或人物查找。无需等到下一次相遇。
- **按习惯阅读。** 纸间紫、晴海蓝、浅岸绿都能搭配浅色或深色界面。字号可放大到 200%，也能减少动态效果。
- **不急着打开。** 在回忆页暂缓七天，或在设置里关掉偶然遇见。已封存的记录会保留。

<p align="center">
  <a href="docs/images/unfinished/past.png"><img src="docs/images/unfinished/past.png" width="32%" alt="深色模式下的过去页，按时间浏览并筛选记录"></a>
  <a href="docs/images/unfinished/appearance.png"><img src="docs/images/unfinished/appearance.png" width="32%" alt="选择晴海蓝、明暗主题和阅读字号"></a>
  <a href="docs/images/unfinished/notifications.png"><img src="docs/images/unfinished/notifications.png" width="32%" alt="仅作演示的锁屏提醒，不显示原文或照片"></a>
</p>

<img src="docs/images/unfinished/divider.svg" width="100%" alt="潮汐分隔线">

<a name="status"></a>

## 开发进度

项目正在开发中。想体验新版原生界面，优先从 **[`:ui-preview`](android/ui-preview)** 开始。两个 Android 模块的用途不同。

| 模块 | 可以查看的内容 |
| --- | --- |
| [`:ui-preview`](android/ui-preview) · `0.5.0-ui2` | 新版 Compose 界面，已接入本地笔记、草稿、照片导入、封存、查阅和回忆流程。自由手帐保存、AI 排版、系统通知、原生导出与重置仍为演示或待接入。 |
| [`:app`](android/app) · `0.4.0` | 原客户端及共用的本地数据、媒体、AI 配置和同步代码。首页保留早期潮岸设计。 |
| [服务端](server) | Spring Boot、PostgreSQL 与 Flyway。已提供匿名资料库、设备令牌和密文记录同步接口。完整多设备恢复和媒体对象存储仍在开发。 |

「五十天后」是示例里的时间间隔。偶然遇见的发生概率与候选权重还在标定，不保证在某一天出现。正式签名和生产部署也尚未完成。

<a name="build"></a>

## 本地运行

准备 JDK 21、Android SDK 36，设置 `JAVA_HOME` 和 `ANDROID_HOME`。设备或模拟器需要 Android 13（API 33）及以上。以下 PowerShell 命令从仓库根目录开始。

### 看新版界面

```powershell
cd android
.\gradlew.bat :ui-preview:assembleDebug -PintegrationIsolated
```

将 `android/ui-preview/build/outputs/apk/debug/ui-preview-debug.apk` 安装到测试设备。点「留下一段」写一句话，再点「去封存」，选择「静静保存」并确认，再去「过去」找到它。

默认构建的两个模块都使用 `com.unfinished.app`。上面的参数给调试包名加上 `.uiintegration` 后缀，便于与原客户端并存。调试包仅供本地体验。

<details>
<summary><b>构建原客户端与真机调试</b></summary>

```powershell
cd android
.\gradlew.bat :app:assembleDebug
```

依赖已缓存时可追加 `--offline`。也可以从仓库根目录使用[构建脚本](tools/build-apk.ps1)。

```powershell
.\tools\build-apk.ps1 -Mode debug
& "$env:ANDROID_HOME\platform-tools\adb.exe" devices -l
.\tools\build-apk.ps1 -Mode debug -Install -TargetSerial "替换为目标设备序列号"
```

安装前核对包名、签名和设备序列号。脚本使用 `adb install -r` 覆盖安装。Flyme 等系统可能要求在手机上允许 USB 安装。性能测试使用独立的 [Macrobenchmark 模块](android/macrobenchmark)。

</details>

<details>
<summary><b>查看浏览器原型</b></summary>

如果本地工作区包含 `design/shape-app-20261210/serve.mjs`，可以用 Node.js 启动本页海报对应的原型。

```powershell
node design/shape-app-20261210/serve.mjs
```

浏览器打开 `http://127.0.0.1:8812/index.html`。演示数据独立保存在浏览器中，请使用虚构内容。仓库里的 [prototype](prototype) 是早期交互版本，可运行 `powershell -File .\prototype\start.ps1` 查看。

</details>

<details>
<summary><b>启动可选的同步服务</b></summary>

本地记录不依赖服务端。单独运行 [Spring Boot 项目](server/pom.xml) 需要 Java 21、Maven 和 PostgreSQL。按照 [application.yml](server/src/main/resources/application.yml) 设置数据库连接和密码。

```powershell
cd server
mvn spring-boot:run
```

也可以从仓库根目录使用 Docker Compose。首次使用时复制环境模板，编辑 `deploy/.env` 并设置随机数据库密码，再启动服务。

```powershell
if (!(Test-Path deploy/.env)) { Copy-Item deploy/.env.example deploy/.env }
# 填好 deploy/.env 后再执行下一行
docker compose --env-file deploy/.env -f deploy/docker-compose.yml up -d --build
```

请勿提交真实密码、API Key、证书或本机配置。

</details>

<a name="faq"></a>

## 常见问题

<details>
<summary><b>需要注册或接入 AI 才能记录吗？</b></summary>

不需要。核心记录和查阅走本地资料库。候选词可以在设备上提取，只有你采纳的词才会保存为线索。网页里的 AI 排版使用本地规则演示，不会请求外部模型。

</details>

<details>
<summary><b>封存后还能补充当时的想法吗？</b></summary>

可以在再次遇见时写回应。原始记录、打开前的回忆和打开后的回应分开保存，后来写的话不会覆盖原文。

</details>

<details>
<summary><b>换手机后，记忆会自动跟过来吗？</b></summary>

目前不能依赖自动恢复。Android 端通过 Keystore 管理密钥，部分本地字段及应用私有的照片副本和缩略图采用加密存储。清除数据、卸载或丢失设备都可能导致内容丢失。请另行保留重要原件。

</details>

## 项目资料

[产品背景](docs/CONTEXT.md) · [动效规范](docs/MOTION-TOKENS.md) · [设计复用](docs/REUSE-RULES.md) · [离线揭晓](docs/adr/0002-offline-reveal.md) · [API 草案](docs/api/openapi.yaml) · [数据库](docs/database/ER.md) · [实施记录](IMPROVEMENTS.md)

仓库尚未声明开源许可证。如需在其他项目中使用代码或素材，请先联系作者确认授权范围。

<p align="center"><a href="#top">回到顶部 ↑</a></p>
