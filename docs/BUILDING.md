# 构建与发布 · Build & Release

## 环境要求

- JDK 21（Metro 要求；字节码目标 17）。
- Android SDK Platform 37、Build Tools 37.0.0、NDK 29.0.14206865。
- Gradle 9.7.1 由项目自带 wrapper 选择；Python 3 用于翻译完整性检查。
- 配置 `ANDROID_HOME`，或在被忽略的 `local.properties` 中设置 `sdk.dir`。

## 本地验证与构建

```bash
python3 scripts/check_translations.py
./gradlew spotlessCheck testDebugUnitTest verifySqlDelightMigration
./gradlew assembleDebug
./gradlew assembleRelease
```

Windows 下使用 `python` 和 `gradlew.bat`。

- Debug 包名：`app.inkleaf.reader.dev`，使用 Android 调试证书。
- Release 包名：`app.inkleaf.reader`，版本名称来自 `app/build.gradle.kts`（当前 `1.0.13`，versionCode `15`），仅构建 `arm64-v8a`。
- Release 输出：`app/build/outputs/apk/release/InkLeaf-v<versionName>-arm64-v8a-release.apk`。
- 未配置发布签名时，Release APK 为未签名包，不会回退调试签名。
- 默认不启用遥测或应用内更新检查。下载更新请使用本仓库 Releases。
- **版本规则**：每次修改递增 `versionName` 和 `versionCode`，并同步 CHANGELOG、README、发布说明。

## 本地签名

发布密钥必须保存在仓库之外并单独备份，不要提交到 Git。推荐通过环境变量配置：

- `INKLEAF_KEYSTORE_PATH`
- `INKLEAF_STORE_PASSWORD`
- `INKLEAF_KEY_ALIAS`
- `INKLEAF_KEY_PASSWORD`

旧的 `SHIHON_*` 环境变量名仍作为兼容回退支持。也可以在被 `.gitignore` 忽略的 `keystore.properties` 中配置：

```properties
storeFile=C:/private/path/inkleaf-release.jks
storePassword=YOUR_PRIVATE_PASSWORD
keyAlias=inkleaf
keyPassword=YOUR_PRIVATE_PASSWORD
```

构建后使用 Android Build Tools 校验：

```bash
apksigner verify --print-certs app/build/outputs/apk/release/InkLeaf-*-release.apk
```

保留同一密钥，后续 InkLeaf 版本才能覆盖升级。更换包名或密钥后需要卸载旧包，请先导出备份。

## GitHub Actions 发布

### 1. 准备仓库

1. 在 GitHub 新建空仓库，然后把本地 `main` 分支和 `v1.0.13` 标签推送到你的仓库。
2. 确认仓库中不包含 `keystore.properties`、`.jks`、`.tian` 凭据或本地 `deliverables/` 签名材料。
3. 发布 APK 的说明见 `docs/RELEASE_NOTES.md`。

### 2. 配置 Actions Secrets

在 GitHub 仓库的 **Settings → Secrets and variables → Actions** 添加：

| Secret | 值 |
| --- | --- |
| `INKLEAF_SIGNING_KEY` | 发布 keystore 的 Base64 文本（单行，例如 `base64 -w0 keystore.jks`） |
| `INKLEAF_STORE_PASSWORD` | keystore 密码 |
| `INKLEAF_KEY_ALIAS` | 签名别名 |
| `INKLEAF_KEY_PASSWORD` | 密钥密码 |

Windows 可用 PowerShell 生成 Base64：`[Convert]::ToBase64String([IO.File]::ReadAllBytes('C:\private\release.jks'))`。

### 3. 推送标签生成草稿 Release

本地已创建带注释的 `v1.0.13` 标签；推送标签即可触发 Release 工作流：

```bash
git push -u origin main
git push origin v1.0.13
```

工作流会：校验标签与 `versionName` 一致 → 翻译检查 → 格式/单测/数据库迁移检查 → 解码临时签名密钥 → 构建签名 Release APK → 校验签名 → 生成 `SHA256SUMS.txt` → 创建 **draft** GitHub Release 并上传 APK 与校验文件。检查草稿内容后手动点击 **Publish release**。

若重新运行：选择同一标签手动触发 Release；已有草稿资产可覆盖更新，已发布 Release 不会被自动覆盖。签名密钥在任务结束后删除（`if: always()`）。

### 4. 不经过 Actions 的本地发布

本地已生成签名 APK 和校验值。也可以在 GitHub 新建 Release，手工上传 `InkLeaf-v1.0.13-arm64-v8a-release.apk`、`SHA256SUMS.txt` 和发布说明。请不要上传 keystore、`keystore.properties` 或包含密码的说明文件。
