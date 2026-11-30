# X 0.17 (ТЕНЬ): changes to SimpleX Chat

Base: SimpleX Chat v7.1.5 (`d334409de59d1f84e0a28254b1d269fea376bd58`), licensed under AGPL-3.0 (see LICENSE).
ТЕНЬ is an unofficial modified version of SimpleX Chat and is not affiliated with or endorsed by SimpleX Chat Ltd.

Each change made for X 0.17 is listed here, so the fork can be compared with the original.

## Stage 2: separate app next to SimpleX

| File | Change |
|---|---|
| `apps/multiplatform/android/build.gradle.kts` | `applicationId` `chat.simplex.app` → `ru.ten.x017`; FileProvider authority `ru.ten.x017.provider` (debug: with the suffix). `namespace` (Kotlin/R package) is unchanged |
| `apps/multiplatform/common/src/commonMain/moko-resources/*/strings.xml` | `app_name` `SimpleX` → `ТЕНЬ` in every locale (launcher label) |
| `apps/multiplatform/android/src/main/res/mipmap-anydpi-v26/icon.xml`, `icon_round.xml` | default launcher icon replaced with a temporary neutral one |
| `apps/multiplatform/android/src/main/res/drawable/ic_ten_foreground.xml`, `values/ten_icon.xml` | new: temporary icon (letter «Т» on graphite), not the final logo |
| `scripts/ci/android/smoke-test.sh`, `scripts/ci/android/ui` | package from `APP_PACKAGE`, default `ru.ten.x017`; prefs file name kept (it is a constant in the app, not the package) |
| `.github/workflows/android-emu.yml` | the released-SimpleX job runs its smoke test with `APP_PACKAGE=chat.simplex.app` |
| `.github/workflows/android-emu.yml` | `-Pandroid.injected.testOnly=false` for the app build, so the APK installs on a phone, not only with `adb install -t`; step "Inspect APK" prints the manifest flags, signature and native library alignment |
| `.github/workflows/android-emu.yml` | `compression.level=9` in `local.properties` for the app build: native libraries compressed (`extractNativeLibs=true`), the APK much smaller; the core library itself is unchanged |

Not changed in this stage: Haskell core, protocols, servers, the in-app texts that mention SimpleX, the splash and in-app logo.

## Fork settings (GitHub, not in the code)

Disabled in the fork's Actions settings on 30.11.2026, because they only work in the SimpleX repository and fail here:

| Workflow | Why |
|---|---|
| `cla.yml` (CLA Assistant) | writes signatures to `simplex-chat/cla`, needs a SimpleX token |
| `packages.yml` | builds the Node.js/Python packages, not part of ТЕНЬ |
| `web.yml` | deploys the SimpleX website |

Turn one back on: Actions → the workflow → Enable workflow. `android-emu.yml` (APK build) and `build.yml` (checks of the changed code) stay on.
