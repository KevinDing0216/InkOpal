<div align="center">
<img src=".github/assets/inkleaf.svg" alt="InkLeaf" width="96" />

# 墨页 · InkLeaf

**简体中文** · [English](README.en.md) · [日本語](README.ja.md)

为墨水屏优化的 Android 漫画阅读器（基于 Mihon / Shihon），改了一下交互。
</div>

InkLeaf（墨页）基于 [Mihon](https://github.com/mihonapp/mihon) / [Shihon](https://github.com/conezcc/Shihon) 修改，针对掌阅等墨水屏设备重新设计了阅读、书架、目录与设置体验。和DeepSeek汗畅淋漓聊天了一晚上，得出的结果就是优化了一些交互，就是可以用实体翻页键实现翻页等一系列操作，滑动终于没有拖影了。如果有问题，都怪大肥鱼。

## 下载与安装

安装包发布在 GitHub 仓库的 **Releases** 页面：

- **版本**：`v1.0.12`（versionCode 14）
- **正式版**：`InkLeaf-v1.0.12-arm64-v8a-release.apk`，包名 `app.inkleaf.reader`
- **调试版**：包名 `app.inkleaf.reader.dev`，使用 Android 调试证书
- **系统要求**：Android 8.0 及以上，arm64-v8a
- **安装**：使用本仓库独立发布密钥签名，后续版本可覆盖升级；与官方 Mihon、旧 Shihon / 纸本墨水屏包名不同，可并存但数据不互通，请先导出备份再迁移。
- **校验**：每个 Release 附带 `SHA256SUMS.txt`，下载后请校验 APK 的 SHA-256。

应用图标为 InkLeaf 自有的“墨页与新叶”图标，与官方 Mihon 无关联。

## 主要功能

### 墨水屏阅读体验
- 全局墨水屏模式默认开启：纯白纸面、高对比度黑字、单色细线、直角卡片，去除波纹、淡入淡出和滚动动画。
- 阅读页整页瞬切；两侧 30% 点按上一页/下一页，中间 40% 打开菜单；禁用单指滑动翻页，保留双指缩放。
- 阅读页底部显示原版白色描边页码；阅读菜单只保留“阅读模式”和“设置”。
- 阅读菜单显隐不播放动画；“点按区域提示”严格遵循设置，关闭时不再显示，开启时仅在进入阅读时显示一次。
- 墨水屏设置页禁用横滑分页、尺寸动画和窗口调暗，降低残影。
- 支持掌阅 SmartOS 4 及以上设备的原生水波纹翻页（可在阅读设置中关闭或调速）。

### 固定分页与硬件按键
- 列表页使用固定分页控制器：下翻从第一个未完整显示的封面行开始，底部半截封面会在下一页完整显示；上翻按历史原路返回，按钮与上下滑手势共用同一份页序。
- 手机墨水屏模式下，主页（书架、更新、历史、浏览、更多）统一由底部导航栏右侧的 104×48dp 胶囊控制当前列表分页；胶囊右侧留白 16dp，无页可翻时保持灰色禁用，不隐藏、不挤动导航项。
- 浏览页的图源/插件/迁移与书架分类页只绑定当前内页分页；子页面（详情、设置、目录等）使用右下角同尺寸悬浮胶囊。
- 音量键全局翻页：首次按下立即翻页，阅读器分页、WebToon、WebGPU 与所有带分页控制器的列表均可使用；开关和反转方向可在「更多 → 设置 → 阅读 → 导航」或阅读内「设置 → 通用」调整。

### 图源、目录与备份
- 章节目录加入固定分页胶囊、上下滑翻页和可逆历史。
- “插件”页信任未信任插件后保持滚动位置，不再跳到下一个未信任/未安装条目。
- 支持完整本地备份与还原；还原备份后会刷新插件商店元数据并重新拉取可用插件。
- 标准 WebDAV 备份入口在此版本**暂时隐藏**，启动时会取消历史排程任务；后续服务稳定后再开放。

### 图像调整
- 图像亮度、对比度、Gamma 调整；离线 PP-OCRv5 风格文字增强、大图分区阅读与章节构建。

## 从源码构建

需要 JDK 21、Android SDK Platform 37、Build Tools 37.0.0、NDK 29.0.14206865。

```bash
python3 scripts/check_translations.py
./gradlew spotlessCheck testDebugUnitTest verifySqlDelightMigration
./gradlew assembleDebug
./gradlew assembleRelease
```

Windows 使用 `python` 与 `gradlew.bat`。签名方式、环境变量、GitHub Actions 发布流程见 [docs/BUILDING.md](docs/BUILDING.md)。未配置签名时生成的 Release APK 为未签名包，不会回退到调试签名。

## 发布与贡献

- 每次代码修改递增 `versionName` 与 `versionCode`，并同步 README、CHANGELOG 和构建说明。
- 发布标签需与 `versionName` 一致（例如 `v1.0.12`）；推送标签后 Release 工作流会校验、构建签名 APK、生成 SHA-256 并创建 **草稿 Release**，确认后再发布。
- 问题反馈请使用 GitHub Issues，并附设备型号、系统版本、应用版本和复现步骤；请勿上传私人书库或账号信息。

## 许可与致谢

本项目遵循 [Apache License 2.0](LICENSE)。基于 [Mihon](https://github.com/mihonapp/mihon) 与 [Shihon](https://github.com/conezcc/Shihon) 的源码修改；感谢原项目及社区贡献者。InkLeaf / 墨页为本地定制分支的新名称，不代表官方 Mihon 或 Shihon。
