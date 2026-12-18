<div align="center">
<img src=".github/assets/inkleaf.svg" alt="InkLeaf" width="96" />

# InkLeaf

[简体中文](README.md) · **English** · [日本語](README.ja.md)

An Android manga reader tuned for E-Ink devices.
</div>

InkLeaf is a fork based on [Mihon](https://github.com/mihonapp/mihon) and [Shihon](https://github.com/conezcc/Shihon). It has its own name, icon, package and signing key and is not an official Mihon release.

## Downloads

Install packages from this repository's **Releases** page.

- Version `v1.0.12` (versionCode 14), Android 8.0+, arm64-v8a.
- Release package: `InkLeaf-v1.0.12-arm64-v8a-release.apk`, application ID `app.inkleaf.reader`.
- Debug package: `app.inkleaf.reader.dev` (Android debug certificate).
- Verify APKs with the attached `SHA256SUMS.txt`.
- The release uses this repository's own signing key and upgrades over later InkLeaf releases. It is independent from official Mihon, Shihon and Zhiben packages; export a backup before moving libraries.

## Features

- Monochrome, high-contrast E-Ink UI with instant reader page turns, original page indicator, no menu transitions and no ghosting-prone settings animations.
- Tap-zone hint respects its setting; volume keys turn pages globally on supported readers and paged lists (configurable and invertible in Reader settings).
- Fixed paging on library, updates, history, browse, more, settings and chapter lists; next page starts at the first partially visible row. Home use one bottom-bar capsule; subpages use the same 104×48dp floating capsule with a 16dp end inset.
- Stable extension-list scroll anchor after trusting plugins; local backup/restore retained. The standard WebDAV UI is temporarily hidden in this release and its scheduled jobs are cancelled.
- Image brightness/contrast/gamma and offline text enhancement.

## Build

JDK 21, Android SDK Platform 37, Build Tools 37.0.0 and NDK 29.0.14206865 are required.

```bash
python3 scripts/check_translations.py
./gradlew spotlessCheck testDebugUnitTest verifySqlDelightMigration
./gradlew assembleRelease
```

See [docs/BUILDING.md](docs/BUILDING.md) for signing and GitHub Actions release setup. Unsigned release builds never fall back to the debug key.

## License

[Apache License 2.0](LICENSE). Built with thanks to Mihon, Shihon and their contributors.
