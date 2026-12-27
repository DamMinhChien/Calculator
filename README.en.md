# Scientific Calculator

[Tiếng Việt](README.md) | **English**

A scientific calculator for Android and iOS aimed at high-school and university students. Offline, no ads. The interface is in Vietnamese.

## Features

Scientific keypad with SHIFT/ALPHA, fractions, trigonometry, logs, variables, history, SOLVE, numeric integrals and derivatives; equation and inequality solver; 4×4 matrices; statistics and regression; value tables; unit conversion; function graphs; in-app update check (see [Updates](#updates)).

Not included: complex numbers, vectors, base-n, computer algebra.

## Install

Download `calculator-<version>.apk` from [Releases](https://github.com/DamMinhChien/Calculator/releases/latest). Requires Android 9 or later.

### Verify the download

```powershell
Get-FileHash calculator-1.0.0.apk -Algorithm SHA256
apksigner verify --print-certs calculator-1.0.0.apk
```

Compare the hash with the `.sha256` file attached to the release.

### Updates

When you open the Android app it asks GitHub Releases whether a newer version exists, or you can tap **Cài đặt, Cập nhật, Kiểm tra cập nhật** (Settings, Updates, Check for updates). If there is a new version, a dialog shows the notes and a **Tải về** (Download) button.
Turn off the automatic check in the same section. If you also turn on **Thông báo khi có bản mới** (notify me about new versions, off by default), the app additionally checks in the background about every 12 hours and shows a notification. It only calls `api.github.com` and sends no personal data.

### iOS

On iOS, download `Calculator.ipa` from the artifacts of the latest [iOS CI run](https://github.com/DamMinhChien/Calculator/actions/workflows/ios-ci.yml) and sideload it (iOS 16+). The iOS build has not been tried on a real iPhone.

## Privacy

No data collection; calculations run offline. On Android, the network permission is used only to check for new releases (see [Updates](#updates)), and the notification permission only to announce a new version if you turn that on. See the [privacy policy](https://calculator.devtoools.tech/privacy.html).

## Build

JDK 21 and the Android SDK: `./gradlew :androidApp:assembleDebug`. See [CONTRIBUTING](CONTRIBUTING.md).

## License

[MIT](LICENSE)
