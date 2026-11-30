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

## Stages 3, 4, 5, 7 (branch `x017-features`, 30.11.2026, overnight by the owner's instruction)

### Stage 3. Disappearing messages (D3)

| File | Change |
|---|---|
| `src/Simplex/Chat/Messages.hs` | `rcvCITimedFrom`: a received timed item gets `deleteAt` = server receive time (`brokerTs`) + TTL, instead of no timer until it is read; `rcvCITimedExpired` |
| `src/Simplex/Chat/Library/Internal.hs` | `saveRcvChatItem'` stores received timed items with that `deleteAt` and starts their deletion timer |
| `src/Simplex/Chat/Library/Subscriber.hs` | a new direct or group message whose timer expired before it arrived is not saved or shown (`x.msg.new`) |
| `apps/multiplatform/.../model/SimpleXAPI.kt` | `X017_DISAPPEARING_TTLS` = 5, 15, 20, 30 min; chat and profile timer lists use only these values (and «off») |
| `apps/multiplatform/.../views/chat/SendMsgView.kt` | the long-press «send disappearing message» menu offers 5 / 15 / 20 / 30 min |

No change of the protocol: the TTL already travels in the message (`ttl` of `x.msg.new`); only the receiver's local timer changes.

### Stage 4. Screen and notifications (D10)

| File | Change |
|---|---|
| `android/.../MainActivity.kt` | `FLAG_SECURE` always set (no screenshots or recording, blank in recent apps) |
| `android/.../views/call/CallActivity.kt` | `FLAG_SECURE` on the call screen too |
| `common/src/androidMain/.../PrivacySettings.android.kt` | the «protect app screen» switch removed: protection can't be turned off |
| `android/.../model/NtfManager.android.kt`, `desktopMain/.../NtfManager.desktop.kt` | notification text is always «new message», never the message |
| `common/.../model/ChatModel.kt` | default notification preview: hidden (no sender name) |
| `common/.../usersettings/NotificationsSettingsView.kt` | the «show message text» mode removed from the choice |

### Stage 5. Contacts only by invitation (D5)

| File | Change |
|---|---|
| `common/.../newchat/ConnectPlan.kt` | a link to a public contact address is refused with «Только по приглашению»; one-time invitations and group links work |
| `common/.../newchat/NewChatSheet.kt` | «create channel» removed |
| `common/.../chatlist/UserPicker.kt` | «create SimpleX address» removed from the profile menu |
| `common/.../newchat/OnboardingCards.kt` | the «create your public address» card opens the invitation scanner instead |

### Stage 7. Look (D13)

| File | Change |
|---|---|
| `common/.../ui/theme/Theme.kt` | dark palette → «Графит»: background #1B1C1F, panels #26282C, accents grey-white (#C9CCD2), no blue |
| `common/.../model/SimpleXAPI.kt` | default theme: dark («Графит») instead of «system» |
| `common/.../views/x017/X017Splash.kt`, `App.kt` | splash «Из тени»: ТЕНЬ in Unbounded 500, grey #A3A6AC with a layered shadow, comes out of a blur in 2.4 s, once per app start |
| `scripts/x017/fetch-font.sh`, `.github/workflows/android-emu.yml`, `.gitignore` | the Unbounded font (SIL OFL 1.1) and its licence are downloaded from the Google Fonts repository at build time and packed into the APK (`assets/licenses/Unbounded-OFL.txt`) |

### Not done

- Stage 6 was not done in this round; see «Stage 6» below.

## Stage 6: «Чёрная комната», and disappearing times without a custom value (01.12.2026)

No core or protocol changes. Design: BLACK_ROOM.md in the project files; limitations: KNOWN_LIMITATIONS.md, L6.

| File | Change |
|---|---|
| `common/.../views/x017/X017BlackRoom.kt` | the room: a two-member group marked `x017room:v1;dur=<sec>[;end=<epoch>]` in its description; timed messages on with the room duration, voice, direct messages, SimpleX links and history off; the owner writes `end` when the member has joined; a ticker every 3 s closes expired rooms and unaccepted invitations after 1 h; on close the owner deletes the group (members are notified), the member leaves and deletes it; black theme; bar with remaining time and «Завершить»; unsafe file types refused |
| `common/.../model/SimpleXAPI.kt` | `processReceivedMsg` passes each event to `X017BlackRoom.onEvent` |
| `common/.../views/chat/ChatInfoView.kt` | contact info: «Чёрная комната» with a 5/15/20/30 min choice |
| `common/.../views/chat/ChatView.kt` | room chats use the black theme and show the room bar above the compose field |
| `common/.../views/chat/ComposeView.kt` | a picked file is refused in a room when its type is unsafe |
| `common/.../views/helpers/CustomTimePicker.kt` | no «custom» entry in the disappearing-time dropdown |
| `common/.../views/chat/ContactPreferences.kt`, `group/GroupPreferences.kt` | the default time when turning disappearing messages on is 5 min instead of 1 day |

## Fork settings (GitHub, not in the code)

Disabled in the fork's Actions settings on 30.11.2026, because they only work in the SimpleX repository and fail here:

| Workflow | Why |
|---|---|
| `cla.yml` (CLA Assistant) | writes signatures to `simplex-chat/cla`, needs a SimpleX token |
| `packages.yml` | builds the Node.js/Python packages, not part of ТЕНЬ |
| `web.yml` | deploys the SimpleX website |

Turn one back on: Actions → the workflow → Enable workflow. `android-emu.yml` (APK build) and `build.yml` (checks of the changed code) stay on.
