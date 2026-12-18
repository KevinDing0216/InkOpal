<div align="center">
<img src=".github/assets/inkleaf.svg" alt="InkLeaf" width="96" />

# InkLeaf（インクリーフ）

[简体中文](README.md) · [English](README.en.md) · **日本語**

電子ペーパー端末向けに調整した Android マンガリーダーです。
</div>

InkLeaf は [Mihon](https://github.com/mihonapp/mihon) と [Shihon](https://github.com/conezcc/Shihon) をベースにした非公式の改造版です。独自の名称・アイコン・パッケージ・署名鍵を使用しており、公式 Mihon とは関係ありません。

## ダウンロード

このリポジトリの **Releases** からインストールしてください。

- バージョン `v1.0.13`（versionCode 15）、Android 8.0 以上、arm64-v8a。
- リリース版 APK: `InkLeaf-v1.0.13-arm64-v8a-release.apk`、アプリ ID `app.inkleaf.reader`。
- デバッグ版: `app.inkleaf.reader.dev`（Android デバッグ証明書）。
- 添付の `SHA256SUMS.txt` で APK を検証できます。
- 本リポジトリ独自の鍵で署名しており、今後の InkLeaf 版で上書き更新できます。公式 Mihon や旧 Shihon / Zhiben とはパッケージが異なるため、データ移行前にバックアップを書き出してください。

## 主な機能

- 電子ペーパー向けの白地・高コントラスト表示、瞬時ページ切替、元のページ番号、メニューアニメーションなし、設定画面の残像軽減。
- タップ領域のヒントは設定に従います。音量キーは読書ビューとページ送り対応リスト全体でページ送りでき、設定で有効化・方向反転が可能です。
- 本棚・更新・履歴・ブラウズ・その他・設定・章リストの固定ページ送りを搭載。ホームのボタンは下部ナビゲーションバー右側に統合し、サブ画面では同じ 104×48dp のフローティングボタン（右余白 16dp）を使用します。
- プラグインを信頼した後のスクロール位置を保持。ローカルバックアップ／復元は維持し、WebDAV の標準 UI はこのリリースで一時的に非表示にしています。
- 画像の明るさ・コントラスト・ガンマ調整、オフライン文字強調。

## ビルド

JDK 21、Android SDK Platform 37、Build Tools 37.0.0、NDK 29.0.14206865 が必要です。

```bash
python3 scripts/check_translations.py
./gradlew spotlessCheck testDebugUnitTest verifySqlDelightMigration
./gradlew assembleRelease
```

署名と GitHub Actions のリリース手順は [docs/BUILDING.md](docs/BUILDING.md) を参照してください。署名未設定の Release APK は未署名で、デバッグ鍵にはフォールバックしません。

## ライセンス

[Apache License 2.0](LICENSE)。Mihon、Shihon とその貢献者に感謝します。
