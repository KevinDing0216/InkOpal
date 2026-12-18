<div align="center">
<img src=".github/assets/inkleaf.svg" alt="InkLeaf" width="90" />

# InkLeaf（インクリーフ）

[简体中文](README.md) · [English](README.en.md) · **日本語**

電子ペーパー端末向けに調整した Android マンガリーダーです。
</div>

InkLeaf は [Mihon](https://github.com/mihonapp/mihon) と [Shihon](https://github.com/conezcc/Shihon) をベースにした非公式の改造版です。

## ダウンロード

- **Releases** から `InkLeaf-v1.0.14-arm64-v8a-release.apk`（Android 8.0 以上、arm64-v8a）を取得し、`SHA256SUMS.txt` で確認してください。
- アプリ ID は `app.inkleaf.reader`（デバッグ版は `app.inkleaf.reader.dev`）。旧パッケージからの移行前にバックアップを書き出してください。
- 詳細は [docs/RELEASE_NOTES.md](docs/RELEASE_NOTES.md) をご覧ください。

## 主な変更

- 電子ペーパー向けのモノクロ表示、瞬時ページ切替、元のページ番号、メニューアニメーションなし。タップ領域のヒントは設定に従います。
- 固定ページ送り：ホーム下部ナビ右側に 104×48dp のボタン、サブ画面右下に同じサイズのフローティングボタン。1 行あたりの表示数を変更しても新しいレイアウトに合わせてページ送りし、下部の半分見えている表紙も次ページで表示します。
- 音量キーでアプリ全体のページ送りが可能（設定で無効化・方向反転可）。
- プラグイン信頼後のスクロール位置保持、ローカルバックアップ／復元、画像調整、オフライン文字強調。WebDAV は一時的に非表示です。

## ビルド

JDK 21、Android SDK Platform 37、Build Tools 37.0.0、NDK 29.0.14206865。`./gradlew assembleRelease` でビルドします。署名と GitHub Actions は [docs/BUILDING.md](docs/BUILDING.md) を参照してください。変更のたびにバージョンを更新します。

## ライセンス

[Apache License 2.0](LICENSE)。Mihon、Shihon とその貢献者に感謝します。
