# Contributing to Calculator

A scientific calculator for Android written in Kotlin and Jetpack Compose. By participating, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Workflow

1. Small bugs: open a pull request directly. Larger changes: open an [issue](https://github.com/DamMinhChien/Calculator/issues/new/choose) first.
2. Fork and create a branch from `dev`.
3. Run the checks below and open a pull request against **`dev`**. `main` only receives merges from `dev`; release tags are only created from `main`.

## Setup

You need JDK 21 and the Android SDK. Library versions live in `gradle/libs.versions.toml`.

```powershell
git config core.hooksPath .githooks
./gradlew :androidApp:assembleDebug
./gradlew :core:test :shared:test
./gradlew detekt
```

## Commit messages

[Conventional Commits](https://www.conventionalcommits.org) prefixes (`feat:`, `fix:`, `docs:`, `test:`, `ci:`, `chore:` ...), enforced by `.githooks/commit-msg`.

## Project structure

| Module | Role |
|---|---|
| `core/` | Pure Kotlin math: expression engine, solvers, matrices, statistics, units, graph sampling. Unit tested. |
| `shared/` | Compose UI and app logic shared by Android and iOS. |
| `androidApp/`, `iosApp/` | Platform shells. |
| `site/` | Landing page, deployed to GitHub Pages from `main`. |

## Never commit

Secrets, keystores, `.env`, `local.properties`.
