<div align="right">
  <a href="README.md"><img src="https://img.shields.io/badge/%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87-%E5%88%87%E6%8D%A2%E5%88%B0%E4%B8%AD%E6%96%87-EA580C?style=for-the-badge" alt="Switch to Chinese"></a>
</div>

<div align="center">
  <img src="assets/banner-en.svg" alt="BrainGuard — keep short videos and micro-dramas out of your attention" width="100%">
  <h1>BrainGuard</h1>
  <p><strong>A minimalist, uninstall-resistant short-video / micro-drama feed blocker for Android</strong></p>
  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue.svg" alt="License: GPL-3.0"></a>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84.svg" alt="Platform: Android 8.0+">
    <img src="https://img.shields.io/badge/Version-1.0.3%20(v5)-informational.svg" alt="Version 1.0.3 (v5)">
  </p>
  <p>
    <a href="https://github.com/tianyuez/BrainGuard/releases/latest"><strong>⬇️ Download APK</strong></a>
    ·
    <a href="docs/使用文档.md">Usage guide (Chinese)</a>
    ·
    <a href="#adjusting-the-blocked-scope-config-file">Adjust rules</a>
    ·
    <a href="docs/设计文档.md">Design doc (Chinese)</a>
  </p>
</div>

> **Origin and license notice**
> BrainGuard is a minimalist custom branch modified from [GKD](https://github.com/gkd-kit/gkd) 1.13.2 (GPL-3.0). Modification date: **2026-12-18**.
> This project is not affiliated with, or endorsed by, the GKD project. See [NOTICE](NOTICE) for modification details and [LICENSE](LICENSE) for the full license text.
>
> Note: the README is available in English and Chinese. The detailed documents under `docs/` are currently in Chinese only.

---

## Why BrainGuard exists

Short-video and micro-drama apps know exactly how to keep you hooked: full-screen autoplay the moment you open them, one swipe for the next clip, an algorithm that keeps feeding you "something you might like", and a feed that never ends. Most of the time the problem is not that you do not know it wastes your time. It is that **you know, and still cannot stop** — and by the time you look up, an hour is gone.

I tried a lot of "self-discipline" methods, and they all had the same flaw: **when you are making the decision, you really want to quit, but when the urge hits, the exit button is just too easy to press.**

- **The built-in "Digital Wellbeing" / screen-time limits**: you set a limit, it pops up when time is up, and right underneath is "Extend usage" / "Ignore for today". That button still lets the impulsive you make the decision again. The result is almost always: five more minutes, then five more minutes.
- **Ordinary blocker apps / rule tools**: they work, but settings can be switched off, subscriptions cancelled, rules disabled, notifications ignored — and the app itself can be **force-stopped, have its data cleared, or be uninstalled**. Setting everything up takes ages; tearing it down takes thirty seconds.
- **Willpower, Pomodoro timers, putting the phone out of reach**: they work for a few days, then a busy day or lying in bed at night resets everything. Putting the phone in another room is possible, but most of life happens with your phone in hand.
- **Simply uninstalling the short-video apps**: they come back as mini-programs, mobile websites, "lite" editions, or get replaced by another app. Short dramas, video channels, shopping-app feeds and livestreams are everywhere.

So I built BrainGuard. The idea is simple:

> **While you are still clear-headed and still determined, hand the "exit button" over to the system to be locked up. When the urge hits, you cannot tear it down.**

It does not rely on renewing your determination every day, nor on a smarter algorithm. It raises the cost of giving up from zero to something close to a factory reset. The result is this minimalist app with only two buttons:

- **Simple blocking**: start here first. It only uses the accessibility service; you can turn it off whenever you want.
- **DO blocking**: when you are truly determined, weld yourself into the system.

> This is a self-introduction for an open-source project: if it helps you lose one less late-night hour to short videos, a ⭐ Star is appreciated so more people trapped by short-video feeds can find it.

---

## What is BrainGuard

BrainGuard currently **targets Android phones** (minimum Android 8.0 / API 26; wireless debugging pairing requires Android 11+; see the [Android 14 emulator test record](docs/模拟器测试记录.md) — Android 15 / 16 also have verification records, and real-device behavior varies by OEM system).

The main screen has only a status card and two buttons. There is no settings page, no subscription editor, no app list, and no "turn it off for today" switch:

| | Simple blocking | DO blocking |
|---|---|---|
| Permissions required | Accessibility; optionally authorize once via wireless debugging (`WRITE_SECURE_SETTINGS`) | Accessibility + wireless debugging (or PC ADB) to start a temporary privilege service and obtain **Device Owner** |
| Blocks uninstall / force-stop | No — can be turned off or uninstalled in system settings at any time | Yes — uninstall / force-stop / clear-data are rejected by the system |
| Accessibility turned off | Written back automatically if `WRITE_SECURE_SETTINGS` is held; otherwise it can be turned off in system settings | Written back automatically, and opening the Accessibility settings page is automatically dismissed |
| In-app revoke entry | None | None |
| Reversibility | Can be turned off / uninstalled in system settings any time | **Irreversible for ordinary users: cannot be removed without a factory reset** |
| Who it is for | People testing the waters, not yet fully committed | People who have made up their mind and understand the consequences |

Other features:

- A minimalist custom branch of GKD: app name, icon, splash screen, notification, accessibility labels, package name (`com.brainguard.app`) and signature are all BrainGuard.
- The default rules are a hard-coded subscription. They **cannot be edited, disabled or deleted** inside the app, and user overrides are ignored. Rules are checked for updates daily (via jsDelivr).
- Background keep-alive: foreground status service, 1px invisible overlay, battery whitelist, active standby bucket, background appops, a 30-second health check, boot broadcast.
- The APK is about 6 MB. No root required, no Shizuku required (though it can use Shizuku).

---

## How it works (transparent by design)

![How BrainGuard works](assets/how-it-works-en.svg)

BrainGuard only does two things: **use shell privileges to obtain Device Owner and lock itself in**, and **use the accessibility service to press Back automatically when it sees a short-video feed**.

### 1. Accessibility service: auto-back on "micro-drama / For You / Following"

Android's accessibility service can read the UI nodes of the current window (text, content descriptions, Activity names, etc.). BrainGuard uses GKD's selector engine to match them against a rules file (JSON5). On a match it performs a **`back` (system Back)**, kicking you out of the feed.

Typical rules:

- **Back on entry**: Douyin / Douyin Lite / Douyin Huoshan, Kuaishou / Kuaishou Lite, Xiaohongshu, Zhihu, Bilibili, Weibo, Hongguo Free Micro-Drama, Toutiao Lite, Xigua Video, Tencent Weishi, Haokan Video, Quanmin Xiaoshipin, etc. — opening the corresponding page returns automatically.
- **Keyword back**: returns when it detects **"短剧" (micro-drama)**, **"全屏观看" (watch fullscreen)**, **"点击观看完整漫剧" (tap to watch the full comic-drama)**, **"放映厅" (screening room)**, **"逛逛" (browse/stroll)**, **"淘宝视频" (Taobao Video)**, **"多多视频" (Pinduoduo Video)**, **"点我领券" (tap to claim coupon)**, etc.
- **Top-tab combinations**: returns when the top of the page shows **"关注" + "推荐" (Following + For You)**, **"推荐" + "直播" (For You + Live)**, **"关注" + "朋友" + "热门" (Following + Friends + Hot)**, or when the vivo browser top bar shows **"推荐" + "小视频 / 视频 / 关注"** and similar combinations.
- **Global fallback**: in any app, seeing "全屏观看" / "点击观看完整漫剧", or the top showing "关注 + 推荐" / "推荐 + 直播" also triggers Back. **This may affect other apps**, see [Viewer Discretion](#viewer-discretion--disclaimer) below.

> Rules depend on third-party apps' UI text, controls and Activity names — whenever those apps update, rules may miss or misfire, which means the blocklist needs ongoing maintenance (rules update daily). Rules cannot be changed in the app; adjusting them requires editing the config file.

### 2. Shell + Device Owner: no root, no flashing

Device Owner (DO) is the highest management privilege Android normally gives to enterprise MDM and corporate device management. BrainGuard borrows it for personal "self-binding":

1. If no privilege service is running when you tap "DO blocking", an "Activate via wireless debugging" page opens.
2. Go to Settings → Developer options → Wireless debugging → **Pair device with pairing code**, get the 6-digit pairing code, enter it in the app and tap "Pair and start" (no need to type IP / port). Alternatively, start the built-in privilege service once from a computer via ADB (`libprivkitstarter.so`).
3. Through the wireless ADB shell privilege, the built-in `priv-kit` privilege service is started, which reflectively calls Android hidden APIs (`DevicePolicyManager`) to make BrainGuard **Device Owner**. If Shizuku is running, it can go through the Shizuku binder; if Dhizuku is already DO, ownership can be transferred automatically; finally `cmd device_policy` / `dpm set-device-owner` serve as fallbacks.
4. Once DO is obtained, hardening is applied immediately:
   - `setUninstallBlocked`: **blocks uninstall**
   - `setUserControlDisabledPackages`: **blocks force-stop / clear-data**
   - grants notification permission and writes the settings needed for the accessibility lock
5. The app then disconnects wireless ADB and stops the privilege service automatically. After that, reboots no longer depend on a computer; the DO identity is kept by the system. Installing an update with the same signature and a higher versionCode keeps DO and re-applies hardening automatically.

The whole process **requires no root, no bootloader unlock, and no flashing**. It only uses Android's built-in debugging and device-management mechanisms (on Android 13+, if accessibility cannot be enabled for a sideloaded app, allow "Restricted settings" once under App info).

### 3. Why it "cannot be turned off"

- **Accessibility lock**: once the accessibility service connects for the first time, an "enabled" flag is persisted. As long as the app still holds `WRITE_SECURE_SETTINGS`, turning accessibility off in system settings is written back automatically, and opening the Accessibility settings page is automatically dismissed. This applies in both simple and DO modes.
- **DO hardening**: in DO mode, force-stop / clear-data / uninstall in system settings are rejected by the system; a boot broadcast (`BOOT_COMPLETED`) restores services.
- **No in-app exit**: there is no "pause blocking", "disable protection" or "deactivate DO" button.

---

## 🔒 About DO blocking: irreversible? This is a feature, not a bug.

Please read this section carefully before deciding whether to tap "DO blocking".

- **Once Device Owner is enabled, it cannot be removed unless you factory reset the phone.**
  Uninstalling in system settings is rejected; force-stop and clear-data are also blocked; there is no deactivation button in the app; disabling accessibility makes it turn itself back on, and the accessibility settings page is dismissed automatically. For ordinary users, the **only way out is a factory reset (which wipes all data on the phone)**.
- **This is not a bug, it is a feature.**
  BrainGuard exists precisely to solve the problem of "uninstalling the blocker in a moment of impulse". If it could itself be uninstalled easily, it would be no different from the built-in Digital Wellbeing.
- **After enabling, the phone showing "This device is managed by your organization" is normal.**
  You may see messages such as **"This device is managed by your organization"** in system settings, the notification shade or at boot. This is Android's standard notice for Device Owner. The "organization" here is **BrainGuard itself** — you are not being remotely managed by some company, and the phone is not infected.
- **The current source keeps an ADB deactivation backdoor**, but the developer has not fully tested this path on real phones / OEM systems (only verified on an emulator). It is implemented by the `BrainGuardAdbDeactivateReceiver` broadcast receiver, protected by `android.permission.DUMP`, so only a shell/system on a computer can send it — ordinary apps cannot:

  ```bash
  adb shell am broadcast \
    -a com.brainguard.app.action.DEACTIVATE_DO \
    -n com.brainguard.app/com.brainguard.app.receiver.BrainGuardAdbDeactivateReceiver
  ```

  > Note: deactivating DO alone is not enough — you also need to revoke `WRITE_SECURE_SETTINGS` and turn off the accessibility service, otherwise the accessibility lock will keep restoring it (see sections 4 and 9 of [docs/使用文档.md](docs/使用文档.md) for the full cleanup order). **If you do not need this backdoor, you can delete `BrainGuardAdbDeactivateReceiver` and its registration from the source — after that, not even ADB can remove it; only a factory reset remains.** On an Android 14 emulator, this broadcast returned `result=1` and cleared DO, and the app uninstalled normally after revoking the permission (see [docs/模拟器测试记录.md](docs/模拟器测试记录.md)); real phones / OEM systems are still unverified.
- **Start with simple mode; do not rush into DO.**
  For your first use, tap **"Simple blocking"** and confirm the rules suit you without obvious false positives. Only when you are truly determined and clearly understand that "factory reset is the only way out" should you use **"DO blocking"**. Back up your data first, and make sure no other Device Owner app occupies DO on your phone.

---

## 📵 Which apps are blocked now

The default rules file is [`rules/gkd-rules.json5`](rules/gkd-rules.json5) (v23), currently covering **27 apps/components + 1 global fallback rule group**:

| Category | Coverage | Trigger |
|---|---|---|
| Short video / micro-drama / content communities | **Douyin**, Douyin Lite, Douyin Huoshan, **Kuaishou**, Kuaishou Lite, **Xiaohongshu**, **Zhihu**, Bilibili, Weibo, **Hongguo Free Micro-Drama**, Toutiao Lite, Xigua Video, Tencent Weishi, Haokan Video, Quanmin Xiaoshipin | Auto-back when the corresponding page opens (by package / Activity) |
| WeChat | WeChat | Back when entering Channels (视频号); back when "关注 / 朋友 / 热门" appear together at the top |
| Toutiao | Toutiao | Back on "全屏观看" / "放映厅" / "短剧" / "关注 + 推荐" pages |
| Video entries inside e-commerce / lifestyle apps | **Taobao Video** (逛逛 / 淘宝视频 / FM / 短剧), **Alipay Video** (top "短剧"), **Pinduoduo Video** (多多视频 / 立即观看 / 热门直播 / "点我领券"), JD (京东视频 / 逛 / 短剧 / 小说 / 视频), **Meituan** (全屏观看 / 短剧 / 完整漫剧) | Back only on video / micro-drama / livestream pages — **does not affect normal shopping, food ordering or QR-code payment** |
| Browser | vivo Browser | Back when the top bar shows "推荐 + 小视频 / 视频 / 关注" and similar combinations |
| Uninstall entry (partially effective, see below) | System installer / Google installer / System Settings / vivo Launcher | Rules for cancelling uninstall confirmation are kept, but System Settings and Launcher are in GKD's default non-matching list, so those rules do not fire |
| Global fallback | Any app | Back when "全屏观看" / "点击观看完整漫剧" appears, or "关注 + 推荐" / "推荐 + 直播" appear together at the top (**may misfire**) |

> Note: by default GKD adds System Settings, Launcher, SystemUI and BrainGuard itself to the non-matching list (`app_blocked`). On an Android 14 emulator: **in simple mode you can still open BrainGuard's App info page in System Settings and uninstall it manually** (the uninstall-entry rules for System Settings / vivo Launcher do not fire by default). Blocking uninstall / force-stop requires DO blocking. In DO mode, uninstall is rejected directly by the system.
>
> You may notice that after installing BrainGuard, opening video / micro-drama pages in Zhihu, Xiaohongshu, Douyin, Kuaishou, Hongguo, Taobao, Alipay, Meituan, Pinduoduo, etc. bounces you straight back. That is expected.

---

## Adjusting the blocked scope (config file)

BrainGuard is built so you **cannot change settings on impulse**. Inside the app there is no editing entry at all: no settings page, no subscription editor, no app list; the hard-coded subscription cannot be deleted or disabled, and user rule overrides are ignored. To adjust anything, you have to edit the config files.

### Where do the rules live?

| Location | Address | Notes |
|---|---|---|
| Online rule source (what the app actually fetches) | The `main` branch of GitHub repo [tianyuez/gkd-rules](https://github.com/tianyuez/gkd-rules) | Rule repository holding `rules2.json5` (plus identical `rules.json5` and `gkd-rules.json5`) |
| **jsDelivr CDN subscription URL usable in mainland China** | `https://cdn.jsdelivr.net/gh/tianyuez/gkd-rules@main/rules2.json5` | **The app's built-in subscription points here**; served via jsDelivr CDN, no GitHub access needed in mainland China |
| Rule backup in this repo | [`rules/gkd-rules.json5`](rules/gkd-rules.json5) | Currently v23, kept in sync with online `rules2.json5`; editing this file alone does not affect the app until pushed to the rules repo |
| Hard-coded URL in source | `source/gkd-app/src/commonMain/kotlin/li/gkd/app/subscription/HardcodedSubscription.kt` | Fixed to the jsDelivr `@main` URL above |

> **Network note for mainland China**: GitHub web pages and Releases are often unreachable there, but **the app updates rules without visiting github.com** — it requests jsDelivr CDN directly. All four jsDelivr nodes `cdn.jsdelivr.net`, `fastly.jsdelivr.net`, `gcore.jsdelivr.net`, `testingcf.jsdelivr.net` were tested and returned the rule file normally (HTTP 200, about 0.4–1.8 s). The app uses `cdn.jsdelivr.net` by default; if a region is occasionally slow, test other nodes. **The APK is currently downloaded from GitHub Releases**; if it is unreachable, you need your own network acceleration or compile from source (see [Build from source](#build-from-source)).

### Steps to modify

1. Edit `rules2.json5` (or edit `rules/gkd-rules.json5` locally and sync it over):
   - **Remove an app**: delete the whole `{ id: '...', name: '...', groups: [...] }` object from the `apps` array.
   - **Remove a rule**: delete that `group`, or the corresponding `rule` inside `group.rules`.
   - **Remove the global fallback** (the most likely to affect other apps): delete the whole `globalGroups` array at the end of the file, or delete only the item with `key: 1`.
   - **Add an app / keyword**: follow the existing items. `activityIds` matches a page's Activity; `matches` uses selector text matching, e.g. `'[text="短剧"][top<300]'` means the text "短剧" appears within the top 300px; `action: 'back'` means auto-back, `action: 'click'` means click, `actionMaximum: 1` means trigger at most once per page.
2. **Increment `version` at the top by 1** (e.g. `23` → `24`), keeping `id: 2026121101` unchanged.
3. Commit and push to the `main` branch of the rules repository.
4. The app fetches it on the next automatic check: on launch, on returning to home, and an hourly in-process tick (effective interval is locked to once a day); jsDelivr branch cache lasts up to about 12 hours, and the app makes a best-effort purge request before checking. For immediate effect, rebuild the APK yourself with the subscription URL in `source/gkd-app/src/commonMain/kotlin/li/gkd/app/subscription/HardcodedSubscription.kt` pointed at your own rules file.

See [`rules/README.md`](rules/README.md) for more details (Chinese).

---

## 📥 Installation and quick start

**Download:** [GitHub Releases](https://github.com/tianyuez/BrainGuard/releases/latest) (`BrainGuard.apk`), or use [`apk/BrainGuard.apk`](apk/BrainGuard.apk) directly from the repo.

> **Mainland China network note**: GitHub may be unreachable, so this page or the APK may not load. Once installed, however, **rule updates go through jsDelivr CDN and do not depend on GitHub** (see [Where do the rules live?](#where-do-the-rules-live)). If you cannot download the APK, try a GitHub accelerator or clone the source and build it yourself.

| Item | Value |
|---|---|
| App name | BrainGuard |
| Package name | `com.brainguard.app` |
| Version | 1.0.3 (versionCode 5) |
| APK SHA-256 | `ACC80C3306C6930A341465582CAE7904ABBCE974D0E527289791A3987A3DD593` |
| Signing certificate | `CN=BrainGuard, O=BrainGuard, C=CN` (V2 + V3) |
| Certificate SHA-256 | `3FC01113C0B042F80A080D09EECB100DB9670B5BF5A926E3A666A892F76295A3` |

- BrainGuard uses its own package name and **can be installed alongside official GKD (`li.songe.gkd`)**. However, if the old GKD accessibility service is still on, both engines may block redundantly — disable or uninstall the old GKD first. If old GKD or another app occupies Device Owner, deactivate its DO first.
- Sideload install: download the APK to your phone, allow "Install unknown apps" and install. On first launch, two one-time confirmations appear ("Terms of use" and "Accessibility notice"); after tapping Agree they never show again.

### Recommended order of use

1. **Tap "Simple blocking" first**:
   - If accessibility is off, you will be taken to system accessibility settings; find BrainGuard and enable it. On Android 13+, if "Restricted settings" blocks it, allow it once under App info.
   - Return to the app; once the status shows running, opening Douyin / Xiaohongshu / Zhihu / micro-drama pages will bounce you back automatically.
   - To make it harder to turn off: tapping "DO blocking" opens the wireless debugging pairing page; entering the 6-digit pairing code authorizes `WRITE_SECURE_SETTINGS` (**this step only starts a privilege service and does NOT automatically obtain DO**), then return and tap "Simple blocking". Now turning accessibility off is written back automatically and the accessibility settings page is dismissed, but the app can still be uninstalled normally.
   - If you only use accessibility and never authorized via wireless debugging, a normal app on Android has no permission to re-enable accessibility by itself, so you can still turn it off in system settings.
2. **Once you are sure it suits you and have made up your mind, tap "DO blocking"**:
   - Without a privilege service, the "Activate via wireless debugging" page opens. Go to Settings → Developer options → Wireless debugging → **Pair device with pairing code**, enter the 6-digit code in the app and tap "Pair and start".
   - After success, tap "DO blocking" again and wait 2–5 seconds; when "防卸载" (uninstall protection) turns to "已开启" (enabled), it is done. The phone will show "This device is managed by your organization"; this is normal.
   - If the phone has no "Wireless debugging" entry, start the privilege service once from a computer via ADB:

     ```bash
     adb shell "abi=$(getprop ro.product.cpu.abi); p=$(pm path com.brainguard.app | cut -d: -f2); d=${p%/base.apk}; $d/lib/$abi/libprivkitstarter.so"
     ```

   - **Common failure reasons:**
     - `Not allowed to set the device owner because there are already some accounts`: the phone already has accounts / setup complete, so Android refuses to set DO. Remove all accounts, or **set DO right after a factory reset before signing in** (then sign in).
     - DO is already occupied by another app (only one DO per device at a time): deactivate that app's DO first.
     - Some OEM systems such as vivo block shell `dpm` / `cmd` commands: the app prefers the reflection path to bypass command blocks, but the account check may still reject it.
     - vivo iManager's "auto-start / high background power consumption" are proprietary policies that cannot be changed programmatically; if the process is killed, allow it once manually in iManager.
3. **Removal and uninstall**: see [docs/使用文档.md](docs/使用文档.md).
   - Simple mode: turn off accessibility / uninstall in system settings. If you previously authorized `WRITE_SECURE_SETTINGS` via wireless debugging, run `adb shell pm revoke com.brainguard.app android.permission.WRITE_SECURE_SETTINGS` first before turning accessibility off, otherwise it will be written back automatically.
   - DO mode: deactivate DO via ADB (and revoke `WRITE_SECURE_SETTINGS`, clear accessibility settings) before uninstalling; otherwise the only option is a factory reset. See sections 4 and 9 of the usage guide for full commands.

---

## Viewer Discretion / Disclaimer

**Please read the following before use. By using this software you acknowledge and accept these risks.**

1. **Viewer Discretion (use at your own judgment)**
   - This project is a **self-binding / digital minimalism tool**. It is not security software, nor a medical or psychological treatment; it does not promise to "cure" short-video / micro-drama addiction. Results depend on your own determination and whether the rules suit you.
   - **DO blocking is strongly irreversible**: once enabled, ordinary users cannot uninstall, force-stop, clear data or disable accessibility **unless they factory reset the phone (losing all data)**. Back up your data and be truly determined before using it.
   - **Use it only on your own device**, or on a device whose owner is fully informed and consents. Do not install it on family members', children's, employees' or other people's phones for control without consent; any disputes arising from that are the user's responsibility.
   - Rules may **misfire**: especially the `globalGroups` fallback rules, which only judge by text / UI structure. Any app showing "全屏观看", "短剧", "关注 + 推荐", etc. may be sent back. Test with simple mode first; edit the rules file when something is affected.
   - Rules may also **miss / stop working**: when a third-party app updates and its Activity names, text or UI structure change, rules may fail or behave unexpectedly.
   - It depends on Android capabilities such as hidden APIs, wireless debugging, Device Owner and accessibility: behavior may differ across vendors (vivo, Xiaomi, OPPO, Huawei, Honor, etc.) and Android versions, and may break after system updates. Core flows have been verified on Android 14 / 15 / 16 emulators only; **there is no guarantee that every device can enable DO or run stably**.
   - The ADB deactivation backdoor has not been fully tested on real phones / OEM systems; if you are not a developer, treat "factory reset" as the only way out of DO mode.

2. **Open source, use at your own risk**
   - The complete source of BrainGuard is public in this repository (GPL-3.0). The app's principles (accessibility rule matching + starting a privilege service via wireless debugging / ADB + reflectively obtaining Device Owner) are explained in this README and the [design doc](docs/设计文档.md). **Users should read the source and documentation themselves and understand the principles and risks before deciding to install and use it.**
   - This software is provided "AS IS", without warranty of any kind, express or implied, including but not limited to merchantability, fitness for a particular purpose and non-infringement. **Any direct or indirect loss caused by installing, using or being unable to use this software (including but not limited to data loss, device unusability, needing a factory reset, false blocks / missed blocks, account or third-party service restrictions, warranty issues, etc.) is borne by the user; the author and contributors accept no liability.**
   - This project is not an official GKD project and is unrelated to GKD official; please do not report problems caused by this branch to GKD official channels.
   - License GPL-3.0: you may freely use, modify and redistribute it (including commercially), but you must retain the license and copyright notices, state modifications, and provide the complete corresponding source to recipients. See sections 15 and 16 of [LICENSE](LICENSE) and [NOTICE](NOTICE) for liability terms.

---

## Project structure

```text
BrainGuard/
├─ README.md                Chinese README
├─ README_EN.md             English README (this file)
├─ LICENSE                  Full GPL-3.0 license text
├─ NOTICE                   Upstream GKD attribution and modification notice
├─ assets/
│  ├─ banner.svg            Chinese README banner
│  ├─ banner-en.svg         English README banner
│  ├─ how-it-works.svg      Chinese how-it-works diagram
│  └─ how-it-works-en.svg   English how-it-works diagram
├─ apk/
│  ├─ BrainGuard.apk        Built APK (v1.0.3 / versionCode 5)
│  └─ SHA256.txt            Version and hashes
├─ rules/
│  ├─ gkd-rules.json5       Rule backup (v23 / id 2026121101)
│  └─ README.md             Rules repo and editing guide (Chinese)
├─ docs/                    Detailed docs (Chinese)
│  ├─ 使用文档.md           Install, DO, ADB removal, keep-alive, FAQ
│  ├─ 升级文档.md           Build, signing, version upgrades
│  ├─ 设计文档.md           Modules, startup flow, DO acquisition, security boundary
│  └─ 模拟器测试记录.md     Android 14 emulator test record
├─ tools/
│  ├─ sign-apk.bat          Re-sign script (reads passwords from env vars)
│  └─ apksigner/            apksigner + zipalign
└─ source/                  Buildable Android source (GPL-3.0)
   ├─ README.md             Build and signing notes (Chinese)
   ├─ LICENSE               GPL-3.0
   └─ ...                   gkd-app / gkd-android / gkd-db / gkd-selector modules
```

> Release keys (`*.keystore`), `local.properties` and `signing/` are not distributed with the repo. The source keeps GKD upstream's Kotlin package names (`li.gkd.*`) as technical identifiers; user-visible name, icon, package name and certificate are all BrainGuard.

### Build from source

Required: JDK 21 and Android SDK (compileSdk 37 / build-tools 37.0.0). Create `local.properties` under `source/` pointing to your SDK, then:

```bat
gradlew.bat :gkd-android:assembleGkdRelease --console=plain
```

The output is under `source/gkd-android/build/outputs/apk/gkd/release/`. Without signing config, the debug signing is used; to use your own release key, provide `GKD_STORE_FILE` / `GKD_STORE_PASSWORD` / `GKD_KEY_ALIAS` / `GKD_KEY_PASSWORD` via environment variables or Gradle properties (see [source/README.md](source/README.md) and [docs/升级文档.md](docs/升级文档.md); both are in Chinese).

---

## License and credits

- **BrainGuard** is released under the **GNU General Public License v3.0 (GPL-3.0)**; see [LICENSE](LICENSE) for the full text.
- Modified from **[GKD](https://github.com/gkd-kit/gkd) 1.13.2** (GPL-3.0). Thanks to GKD and its contributors for the selector engine, rule format and Android implementation foundation. Modification date: **2026-12-18**; see [NOTICE](NOTICE) for details.
- Rule subscription repository: [tianyuez/gkd-rules](https://github.com/tianyuez/gkd-rules).
- This project is an unofficial minimalist custom branch and is not affiliated with GKD official.

<div align="center">
  <sub>Take your attention back. If you find it useful, give it a ⭐ Star or report issues / broken rules in <a href="https://github.com/tianyuez/BrainGuard/issues">Issues</a>.</sub>
</div>
