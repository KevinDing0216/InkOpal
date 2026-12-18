<div align="center">
<img src=".github/assets/shihon.svg" alt="Shihon" width="88" />

# Mihon · 墨水屏定制版

**简体中文** · [English](README.en.md) · [日本語](README.ja.md)

[![Build](https://github.com/conezcc/Shihon/actions/workflows/build.yml/badge.svg)](https://github.com/conezcc/Shihon/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/conezcc/Shihon)](https://github.com/conezcc/Shihon/releases)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

</div>

本分支恢复使用 [Mihon](https://github.com/mihonapp/mihon) 原版应用名、图标与包名 `app.mihon`，增加了全局墨水屏模式、WebDAV 备份同步、水波纹翻页、离线文字增强和大图分区阅读等功能。界面支持中文、英文和日文。

## 下载与安装

本分支的定制版 APK 由本地构建产生，包名为 `app.mihon`（调试版 `app.mihon.dev`），使用当前独立发布签名。由于与官方 Mihon 同包名和不同签名，安装前需卸载官方 Mihon 及旧 `app.shihon.eink` 版本；数据不会自动迁移，请先导出备份文件。

- **系统要求**：Android 8.0（API 26）及以上，64 位 ARM（arm64-v8a）。
- **安装与更新**：后续定制版更新使用同一签名密钥，可覆盖升级。
- **完整性校验**：交付目录提供 `SHA256SUMS.txt`。

视频中使用的 **SmartOS 检测器 v1.2**：[下载 APK](https://github.com/conezcc/Shihon/raw/refs/heads/main/tools/SmartOSProbe/SmartOSProbe-v1.2-release.apk)。

## 新增与定制功能

### 墨水屏模式（默认开启）

阅读器、书架、作品详情和设置页面统一采用高对比度纸面风格：

- 阅读页默认整页瞬切；点击左侧 30% 上一页、右侧 30% 下一页、中间 40% 打开菜单，滑动翻页在墨水屏模式下关闭（双指缩放保留）。
- 除翻页外的界面不做过程动画：顶栏、底栏、点按区域提示、页面切换、封面淡入和按钮点击波纹均即时呈现。
- 掌阅 SmartOS 4 及以上设备保留原生水波纹翻页，并作为墨水屏模式下的翻页效果，默认开启，可调速或关闭。
- 应用界面使用纯白纸面、黑色文字、单色细线和克制的直角卡片；阅读器底部恢复原版页码显示，菜单只保留“阅读模式”和“设置”入口，屏幕方向与裁剪在阅读设置中调整。阅读界面不显示上下悬浮胶囊，菜单显隐即时完成。
- 书架、历史、更新、图源作品页（网格/列表）、更多和设置等列表页在墨水屏模式下提供右下角上下悬浮胶囊，并进入固定分页模式，取消自由滚动和快速滚动条。手指上滑等于点“下”键去下一页，手指下滑等于点“上”键回上一页，短拖动不翻页；胶囊和手势共用同一份页序与历史。下翻记录当前页，上翻原路返回来时的上一页，列表滚动不使用平滑动画；下一页从第一个未完整显示的封面行开始，不再跳过底部半截封面。
- 可在「更多 → 设置 → 外观 → 墨水屏」或阅读器设置中关闭。关闭后恢复原有主题、动画和页面样式。

### 水波纹翻页

在支持相应系统接口的 iReader SmartOS 4 及以上设备上，使用原生水波纹翻页。可选择慢、标准、快三档速度，方向随阅读方向和屏幕旋转调整。设置项仅在支持的设备上显示。

### WebDAV 备份同步

在「更多 → 设置 → WebDAV 备份同步」中配置（也可从「数据与存储」进入）：

- 服务器地址（支持 http/https）、用户名、密码和远程备份路径（默认 `Mihon/backup.tachibk`）。
- 可测试连接、立即上传完整备份，或从 WebDAV 下载备份后选择还原内容。
- 开启“自动同步到 WebDAV”后，按已有的“自动备份间隔”在后台定时上传；自动备份间隔关闭时不会自动同步。
- 用户名和密码以本机私有偏好保存，不包含在备份文件中；自动备份使用 Basic Auth，HTTP 地址需确保网络可信。

### 图像调整与文字增强

- 分别调整图像亮度、对比度和 Gamma。
- 使用本机 PP-OCRv5 模型检测文字区域并加深笔画，增强强度可调。
- 检测模型随应用提供，处理时无需上传页面。不识别或翻译文字。

### 章节构建

章节构建用于提前生成文字增强数据，阅读时复用。构建队列与下载队列独立，支持：

- 构建全部、未读、书签或选中的章节。
- 查看进度、暂停、继续、取消和重试失败任务。
- 下载完成或开始阅读时自动构建。
- 设置 1–8 个处理线程，默认 2 个。
- 删除已构建数据。

在「更多 → 设置 → 阅读器 → 图像处理」开启「使用构建数据」，按需开启「自动构建章节」，再调整文本增强强度。构建数据占用额外存储空间；未完成构建时仍可阅读原图。

### 分页阅读设置

| 功能 | 说明 |
| --- | --- |
| 横图放大前预览 | 先显示完整横图，再自动放大。停留时间为 0–3 秒，以 0.1 秒调整，默认 1.2 秒；返回上一页时跳过预览。 |
| 分区阅读 | 点击或按键时，在图片内按区域移动，看完整图后再翻页。可独立开启反向分区阅读，并选择平滑移动或瞬间切换。 |
| 按当前缩放范围裁切 | 将当前缩放位置保存为裁切范围。 |
| 页面留白 | 分别调整水平和垂直留白。 |
| 禁用滑动翻页 | 关闭滑动翻页，保留双指缩放。 |

这些设置用于默认分页阅读器。

## 构建与贡献

项目使用 **JDK 21**、Android SDK 和仓库内的 Gradle Wrapper，详细步骤见 [构建与发布指南](docs/BUILDING.md)。

GitHub Actions 会在推送 `main` 或提交 PR 时检查三语资源、代码格式、单元测试和数据库迁移，并生成 Release APK。版本标签（如 `v1.0.0`）触发签名构建、签名验证、SHA-256 校验文件和发布草稿。

欢迎提交 [问题与建议](https://github.com/conezcc/Shihon/issues) 或代码、翻译 PR。参见 [贡献指南](CONTRIBUTING.md)、[行为准则](CODE_OF_CONDUCT.md) 和 [隐私说明](docs/PRIVACY.md)。

## 许可

采用 [Apache License 2.0](LICENSE)。版权与第三方声明见 [NOTICE](NOTICE)；文字检测模型声明见 [模型许可](app/src/main/assets/text_enhancement/NOTICE.txt)。
