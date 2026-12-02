# CarWithin (Android · CFMOTO fork · Gitee secondary development)

This repository is a **secondary development** of [Judy566/CarWithin](https://github.com/Judy566/CarWithin), based on its 1.0.57 (commit `b874fa6`). Judy's fork is itself an Android fork of [xmz28/CarWithin](https://github.com/xmz28/CarWithin).

The upstream project targets iOS + Android (it runs CarPlay locally on an iPhone). Judy's fork and this repository keep the Android side only: the iOS project, SwiftPM package and iOS build docs from upstream have been removed — see the upstream repository for iOS.

- Upstream: https://github.com/xmz28/CarWithin (AGPL-3.0)
- Base fork (Judy566): https://github.com/Judy566/CarWithin
- This Gitee repository: https://gitee.com/hualala02/CarWithin-Judy
- Package `com.xmz28.carwithin`, minSdk 26 / targetSdk 36

> Modifications here start from Judy's 1.0.57; the copyright, AGPL-3.0 license and third-party notices of xmz28 and Judy566 are preserved.
>
> See [HANDOVER.md](HANDOVER.md) for development handover and next steps.

[简体中文](README.md)

## What this fork adds

- **CFMOTO PXC session**: joins the dashboard hotspot, listens on 10920 (video) / 10921 (media) / 10922 (control), probes 10930 and lets the dashboard connect back; the control channel negotiates channel selection, identity and SN, the media channel configures capture, the video channel pulls H.264 frame by frame with 114 requests.
- **Frame pacing aligned with the official client**: 114 requests go into a size-1 blocking queue and are consumed right before a frame is written, one request per frame. No request means the dashboard left the projection page, so the session ends.
- **Panel profiles from the dashboard's own capture request**: 5-inch (800 wide), 1024×480 narrow panel (25fps / 2.5Mbps), 6.2-inch (1024×516).
- **Local CarLife sender**: CarLife plaintext 3.0 and OPPO Car+ 4.0 (attestation + AES), with detection and launch of CarWith / CarLife+ / Car+ / vivo / Honor.
- **Handlebar control**: MediaSession plus a system volume observer; single click to step, triple click for OK / back, 140 ms multi-click window by default.
- **Diagnostics**: timestamped rolling log (1 MB rotation) with one-tap export from the About page.

## Install

The latest build is [Release v1.0.60](https://gitee.com/hualala02/CarWithin-Judy/releases/tag/v1.0.60):

- APK: https://gitee.com/hualala02/CarWithin-Judy/releases/download/v1.0.60/CarWithin-1.0.60-release.apk (14,240,139 bytes)
- SHA-256: `53f087aa50804e112d9fb8199d4a8744cadedbebcdf8eafad3b9865880fa04d6`

This repository signs with its own keystore, which differs from Judy's Releases, so installing over Judy's build fails; uninstall first. You can also build from source below.

Allow "install unknown apps" the first time.

## In-app update

`update.json` in the repository root is the update manifest; the APK is attached to a Gitee Release. The client reads the manifest from `https://gitee.com/hualala02/CarWithin-Judy/raw/main/update.json`, downloads the `apk` URL and verifies `sha256` before handing over to the system installer.

The update source now points at this repository's own Gitee releases instead of Judy's GitHub releases. The first self-published version is 1.0.58; fill in `sha256` when uploading the APK, otherwise clients skip verification.

## Build

```bash
cd android
./gradlew :app:assembleRelease
```

Requires JDK 17+ and the Android SDK (compileSdk 37). Signing config lives in `android/keystore.properties`; no keystore is committed here.

## License

AGPL-3.0, see [LICENSE](LICENSE). Upstream attribution to xmz28 and Judy566 is preserved; third-party notices (CarNine, KCP, MotoScreen) ship under `android/app/src/main/assets/licenses`.

## Disclaimer

Private vehicle protocols are used for personal interoperability research only. They may break with firmware updates, and behaviour differs across models and years. Use at your own risk; never operate the app while riding.
