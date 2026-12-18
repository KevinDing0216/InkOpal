<div align="center">
<img src=".github/assets/inkleaf.svg" alt="InkLeaf" width="90" />

# InkLeaf

[简体中文](README.md) · **English** · [日本語](README.ja.md)

An Android manga reader tuned for E-Ink devices.
</div>

InkLeaf is an unofficial fork based on [Mihon](https://github.com/mihonapp/mihon) and [Shihon](https://github.com/conezcc/Shihon).

## Download

- Get `InkLeaf-v1.0.14-arm64-v8a-release.apk` from **Releases** (Android 8.0+, arm64-v8a) and verify it with `SHA256SUMS.txt`.
- Application IDs: `app.inkleaf.reader` (debug: `app.inkleaf.reader.dev`). Export a backup before moving from older packages.
- Details: [docs/RELEASE_NOTES.md](docs/RELEASE_NOTES.md).

## Short feature list

- E-Ink reader: monochrome paper look, instant page turns, original page indicator, no menu transition, tap-zone hint follows its setting.
- Fixed paging: 104×48dp capsule in the bottom bar on home, same-size floating capsule on subpages; paging adapts after changing items per row; partial bottom covers are kept on the next page.
- Volume keys turn pages globally; toggle and invert in Settings.
- Stable extension-list scroll after trusting plugins, local backup/restore, image adjustments and offline text enhancement. WebDAV is temporarily hidden.

## Build

JDK 21, Android SDK Platform 37, Build Tools 37.0.0, NDK 29.0.14206865. Run `./gradlew assembleRelease`; see [docs/BUILDING.md](docs/BUILDING.md) for signing and GitHub Actions. Bump the version on every change.

## License

[Apache License 2.0](LICENSE). Thanks to Mihon, Shihon and contributors.
