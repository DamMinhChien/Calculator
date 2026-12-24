# Scientific Calculator

[Tiếng Việt](README.md) | **English**

A scientific calculator for Android and iOS aimed at high-school and university students. Offline, no ads. The interface is in Vietnamese.

## Features

Scientific keypad with SHIFT/ALPHA, fractions, trigonometry, logs, variables, history, SOLVE, numeric integrals and derivatives; equation and inequality solver; 4×4 matrices; statistics and regression; value tables; unit conversion; function graphs.

Not included: complex numbers, vectors, base-n, computer algebra.

## Install

Download `calculator-<version>.apk` from [Releases](https://github.com/DamMinhChien/Calculator/releases/latest). Requires Android 9 or later.

### Verify the download

```powershell
Get-FileHash calculator-1.0.0.apk -Algorithm SHA256
apksigner verify --print-certs calculator-1.0.0.apk
```

Compare the hash with the `.sha256` file attached to the release.

On iOS, download `Calculator.ipa` from the artifacts of the latest [iOS CI run](https://github.com/DamMinhChien/Calculator/actions/workflows/ios-ci.yml) and sideload it (iOS 16+). The iOS build has not been tried on a real iPhone.

## Privacy

No network permission, no data collection. See the [privacy policy](https://damminhchien.github.io/Calculator/privacy.html).

## Build

JDK 21 and the Android SDK: `./gradlew :androidApp:assembleDebug`. See [CONTRIBUTING](CONTRIBUTING.md).

## License

[MIT](LICENSE)
