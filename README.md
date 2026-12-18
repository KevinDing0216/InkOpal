<div align="center">
<img src=".github/assets/inkopal.svg" alt="InkOpal" width="90" />

# 墨珀 · InkOpal

**简体中文** · [English](README.en.md) · [日本語](README.ja.md)

为墨水屏优化的 Android 漫画阅读器（基于 Mihon / Shihon），改了一下交互。
</div>

InkOpal（墨珀）基于 [Mihon](https://github.com/mihonapp/mihon) / [Shihon](https://github.com/conezcc/Shihon) 修改，针对掌阅等墨水屏设备重新设计了阅读、书架、目录与设置体验。和DeepSeek汗畅淋漓聊天了一晚上，得出的结果就是优化了一些交互，就是可以用实体翻页键实现翻页等一系列操作，滑动终于没有拖影了。如果有问题，都怪大肥鱼。下面都是大肥鱼说的废话。

## 下载

- 从本仓库 **Releases** 下载 `InkOpal-v1.0.15-arm64-v8a-release.apk`（Android 8.0+，arm64-v8a），并用 `SHA256SUMS.txt` 校验。
- 包名 `app.inkopal.reader`（调试版 `app.inkopal.reader.dev`）。与旧版不同包名，不覆盖升级；迁移前先导出本地备份。
- 详细发布说明见 [docs/RELEASE_NOTES.md](docs/RELEASE_NOTES.md)。

## 主要改动

- **墨水屏阅读**：纸面黑白界面、整页瞬切、原版页码、菜单无动画；点按区域提示按设置显示（关闭即不显示）。
- **固定分页**：主页用底栏右侧 104×48dp 胶囊，子页用右下角同尺寸胶囊；章节列表也可翻页；切换每行列数后自动按新布局重新计算，不再跳页或只挪一行；下一页保留底部半截封面。
- **音量键全局翻页**：首次按下即翻，支持阅读器各视图和带分页的列表；设置中可开关和反转方向。
- **其他**：信任插件后滚动位置不跳；本地备份还原可用；WebDAV 入口暂时隐藏；支持图像调节和离线文字增强。
- **图标与名称**：全新的“墨珀与新叶”图标；SmartOS 原生水波纹仅支持部分设备，瀑布翻页暂未接入。

## 构建

JDK 21 + Android SDK 37 + NDK 29。`./gradlew assembleRelease` 构建；签名、环境变量与 GitHub Actions 发布流程见 [docs/BUILDING.md](docs/BUILDING.md)。每次修改递增版本号。

## 许可

[Apache License 2.0](LICENSE)。感谢 Mihon、Shihon 及贡献者；本项目为独立定制分支，不代表官方 Mihon。
