<a name="zh"></a>

<div align="center">
  <img src="assets/banner.svg" alt="BrainGuard — 把短视频和短剧，挡在注意力之外" width="100%">
  <h1>BrainGuard</h1>
  <p><strong>极简、卸不掉的短视频 / 短剧信息流拦截器（Android）</strong></p>
  <p>
    <a href="#en"><img src="https://img.shields.io/badge/English-2563EB?style=for-the-badge" alt="English"></a>
  </p>
  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-blue.svg" alt="License: GPL-3.0"></a>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84.svg" alt="Platform: Android 8.0+">
    <img src="https://img.shields.io/badge/Version-1.0.3%20(v5)-informational.svg" alt="Version 1.0.3 (v5)">
  </p>
  <p>
    <a href="https://github.com/tianyuez/BrainGuard/releases/latest"><strong>⬇️ 下载 APK</strong></a>
    ·
    <a href="docs/使用文档.md">使用文档</a>
    ·
    <a href="#如何调整屏蔽范围配置文件">调整规则</a>
    ·
    <a href="docs/设计文档.md">设计文档</a>
  </p>
</div>

> **来源与许可证声明**
> BrainGuard 是基于 [GKD](https://github.com/gkd-kit/gkd) 1.13.2（GPL-3.0）修改的极简定制分支，修改日期：**2026-12-18**。
> 本项目与 GKD 官方无关，也不是官方分支。详细修改说明见 [NOTICE](NOTICE)，许可证全文见 [LICENSE](LICENSE)。

---

## 为什么会有 BrainGuard

短视频和短剧太懂怎么留住人了：打开就是全屏自动播放，手指一划下一条，算法不断推你“可能喜欢”的内容，进度条永远没有尽头。很多时候不是不知道它浪费时间，而是**知道也停不下来**——等回过神来，一个小时已经没了。

我试过很多“自律”方法，最后发现它们都有一个共同的问题：**做决定的时候你很想戒，但冲动上来的时候，退出按钮太容易按了。**

- **系统自带的“健康使用设备”/ 屏幕时间管理**：设了限额，到点弹窗，但下面就是一个“延长使用”/“今日忽略”。那个按钮，本质上还是让你自己在冲动的时候重新做一次决定。结果几乎每次都是：再刷五分钟，然后五分钟又五分钟。
- **普通的拦截 App / 规则工具**：有用，但设置页随手就能关，订阅可以取消，规则可以停用，通知可以忽略；更别说 App 本身可以直接**强行停止、清除数据、卸载**。设置整套东西要折腾半天，拆掉它只要三十秒。
- **靠意志力、番茄钟、把手机放远一点**：前几天有效，忙起来或者睡前往床上一躺，全部归零。把手机放另一个房间也行，但生活里大部分时间你总得带着手机。
- **直接卸载短视频 App**：它们会变成小程序、网页版、极速版，或者换成另一个 App 接着刷；短剧、视频号、逛逛、直播照样到处都是。

所以我做了 BrainGuard，思路很朴素：

> **在你还清醒、还下定决心的时候，把“退出按钮”交给系统锁起来。冲动上来的时候，你拆不掉它。**

它不是靠每天重新下决心，也不是靠更聪明的算法，而是把“放弃”的阻力从 0 提高到你需要恢复出厂设置的程度。于是有了这个极简到只有两个按钮的 App：

- **简单拦截**：先试试水，只开无障碍，不想用了随时可以关。
- **DO 拦截**：当你真的下定决心了，再把自己“焊死”在系统里。

> 这是一则开源项目的自我介绍：如果它帮你在某个深夜少刷了一个小时，欢迎点个 ⭐ Star，让更多被短视频困住的人看到。

---

## BrainGuard 是什么

BrainGuard 现在**适配 Android 手机**（最低 Android 8.0 / API 26；无线调试配对需要 Android 11+；Android 14 模拟器实测记录见 [docs/模拟器测试记录.md](docs/模拟器测试记录.md)，Android 15 / 16 有过验证记录；真机表现因厂商系统而异）。

主界面只有状态卡片和两个按钮，没有设置页、没有订阅编辑、没有 App 列表，也没有“今天先关掉”的开关：

| | 简单拦截 | DO 拦截 |
|---|---|---|
| 需要的权限 | 无障碍；建议再用无线调试授权一次（`WRITE_SECURE_SETTINGS`） | 无障碍 + 无线调试（或电脑 ADB）启动临时权限服务，取得 **Device Owner** |
| 能否防卸载 / 禁止强停 | 否，系统设置里可以随时关闭或卸载 | 是，卸载 / 强行停止 / 清除数据会被系统拒绝 |
| 无障碍被关闭 | 有 `WRITE_SECURE_SETTINGS` 时会自动写回；没有则可以被系统设置关闭 | 自动写回，并且打开“无障碍设置”页会被自动返回 |
| App 内有无撤销入口 | 没有 | 没有 |
| 可逆性 | 随时可以在系统设置关闭、卸载 | **对普通用户不可逆：除非恢复出厂设置，否则删不掉** |
| 适合谁 | 先试水、还没下定决心的人 | 已经下定决心、清楚后果的人 |

其他特点：

- 基于 GKD 的极简定制分支：应用名、图标、启动图、通知、无障碍标签、包名（`com.brainguard.app`）、签名全部为 BrainGuard。
- 默认规则硬编码订阅，App 内**不能编辑、不能关闭、不能删除**，覆盖配置会被忽略；规则每天自动检查更新（jsDelivr）。
- 后台保活：前台状态服务、1px 隐形悬浮窗、电池白名单、活跃待机桶、后台 appops、30 秒健康检查、开机广播。
- APK 约 6 MB，不依赖 root，不依赖 Shizuku（也可以用）。

---

## 它是怎么工作的（原理透明）

![BrainGuard 工作原理](assets/how-it-works.svg)

BrainGuard 只做两件事：**用 shell 权限拿到 Device Owner 把自己锁住**，然后**用无障碍服务在遇到信息流时自动按返回**。

### 1. 无障碍服务：看到“短剧 / 推荐 / 关注”就自动跳转

Android 的无障碍服务可以读取当前窗口的界面节点（文字 `text`、描述 `desc`、Activity 名称等）。BrainGuard 用 GKD 的选择器引擎把它们和规则文件（JSON5）做匹配，命中就执行一个 **`back`（系统返回）**，把你从信息流里弹出去。

典型规则：

- **进入即返回**：抖音 / 抖音极速版 / 火山版、快手 / 快手极速版、小红书、知乎、哔哩哔哩、微博、红果免费短剧、今日头条极速版、西瓜视频、微视、好看视频、全民小视频等，打开对应页面就自动返回。
- **关键词返回**：检测到 **“短剧”**、**“全屏观看”**、**“点击观看完整漫剧”**、**“放映厅”**、**“逛逛”**、**“淘宝视频”**、**“多多视频”**、**“点我领券”** 等字样就返回。
- **顶部标签组合**：页面顶部同时出现 **“关注” + “推荐”**、**“推荐” + “直播”**、**“关注” + “朋友” + “热门”**，或 vivo 浏览器顶栏出现 **“推荐” + “小视频 / 视频 / 关注”** 等组合时返回。
- **全局兜底**：任意 App 里出现“全屏观看”“点击观看完整漫剧”，或顶部同时出现“关注 + 推荐”“推荐 + 直播”，也会触发返回。**它可能误伤其他 App**，见下方 [Viewer Discretion](#viewer-discretion--免责声明)。

> 规则依赖第三方 App 的界面文案、控件和 Activity 名称——App 一改版就可能漏拦或误拦，这也意味着“屏蔽清单”需要长期维护（规则每天自动更新）。App 内不能改规则，想调整只能改配置文件。

### 2. Shell + Device Owner：不用 root、不用刷机

Device Owner（设备所有者，简称 DO）本来是 Android 给企业 MDM、公司管控设备用的最高管理权限。BrainGuard 把它借来给个人做“自我约束”：

1. 点“DO 拦截”时，如果没有权限服务，会打开一个“无线调试激活”页。
2. 在系统设置 → 开发者选项 → 无线调试 → **使用配对码配对设备** 里拿到 6 位配对码，填进 App，点“配对并启动”（不用自己填 IP / 端口）。或者用电脑 ADB 启动一次内置的权限服务（`libprivkitstarter.so`）。
3. 通过无线 ADB 的 shell 权限启动内置 `priv-kit` 权限服务，反射调用 Android 隐藏 API（`DevicePolicyManager`），把自己设为 **Device Owner**。如果是 Shizuku 在运行可以走 Shizuku binder；Dhizuku 已经是 DO 时可以自动转移；最后还有 `cmd device_policy` / `dpm set-device-owner` 兜底。
4. 拿到 DO 后立刻应用加固：
   - `setUninstallBlocked`：**防卸载**
   - `setUserControlDisabledPackages`：**禁止强行停止 / 清除数据**
   - 授予通知权限、写入无障碍锁所需设置
5. 然后 App 自动断开无线 ADB、停掉权限服务。之后重启手机也不依赖电脑，DO 身份由系统保留；覆盖安装同签名、更高 versionCode 的新版本时，DO 自动保留并重新加固。

全过程**不需要 root，不需要解锁 Bootloader，不需要刷机**，只用了 Android 系统自带的调试与设备管理机制（Android 13+ 侧载应用如果无障碍打不开，需要到“应用信息 → 允许受限设置”里允许一次）。

### 3. 为什么它“关不掉”

- **无障碍锁**：第一次无障碍连接成功后记住“已启用”。只要 App 还持有 `WRITE_SECURE_SETTINGS`，系统设置里关闭无障碍后会被自动写回；打开“无障碍设置”页面会被自动返回。普通模式和 DO 模式都生效。
- **DO 加固**：DO 模式下，系统设置里的强行停止 / 清除数据 / 卸载会被系统拒绝；开机自启（`BOOT_COMPLETED`）恢复服务。
- **不提供 App 内退出入口**：没有“暂停拦截”“关闭保护”“解除 DO”按钮。

---

## 🔒 关于 DO 拦截：不可逆？This is a feature, not a bug.

请认真读这一段，再决定要不要点“DO 拦截”。

- **Device Owner 一旦启用，除非恢复出厂设置，否则删不掉。**
  系统设置里卸载会被拒绝，强行停止和清除数据也被禁止；App 内没有解除按钮；关掉无障碍会被自动打开，无障碍设置页会被自动关掉。普通用户想摆脱它，**唯一的方法就是恢复出厂设置（会清空手机全部数据）**。
- **这不是 Bug，是 Feature。**
  BrainGuard 解决的就是“冲动的时候会把拦截 App 卸载掉”的问题。如果它自己也随手就能卸载，那它和系统自带的“健康使用设备”就没有区别了。
- **开启后手机提示“此设备受组织管理”是正常的。**
  你可能会在系统设置、通知栏或开机时看到 **“此设备受组织管理” / “此设备由您的组织管理”** 之类的提示，这是 Android 对 Device Owner 的标准提示。这里的“组织”就是 **BrainGuard 自己**——不是被什么公司远程管控，也不是中毒。
- **目前源码里保留了一个 ADB 解除后门**，但开发者本人并没有在真机/各厂商系统上完整测试过这条路径（只在模拟器验证过）。它由 `BrainGuardAdbDeactivateReceiver` 广播接收器实现，受 `android.permission.DUMP` 保护，只有电脑上的 shell/系统能发，普通 App 发不了：

  ```bash
  adb shell am broadcast \
    -a com.brainguard.app.action.DEACTIVATE_DO \
    -n com.brainguard.app/com.brainguard.app.receiver.BrainGuardAdbDeactivateReceiver
  ```

  > 注意：只解除 DO 还不够，还要撤销 `WRITE_SECURE_SETTINGS` 并关闭无障碍服务，否则无障碍锁会让它继续自动恢复（完整清理顺序见 [docs/使用文档.md](docs/使用文档.md) 第 4、9 节）。**如果你不需要这个后门，可以自行从源码里删掉 `BrainGuardAdbDeactivateReceiver` 及其注册——删掉之后连 ADB 也解不掉，只剩恢复出厂。** 在 Android 14 模拟器上实测：该广播返回 `result=1` 并清除了 DO，撤销权限后可正常卸载（见 [docs/模拟器测试记录.md](docs/模拟器测试记录.md)）；真机/各厂商系统仍未验证。
- **先简单模式，别急着上 DO。**
  第一次用请先点 **“简单拦截”**，确认规则适合你、没有明显误伤。只有当你真的下定决心、并且清楚“恢复出厂是唯一退路”时，再使用 **“DO 拦截”**。开启前请备份好数据，并确认你的手机没有其他 Device Owner 应用占用 DO。

---

## 📵 现在屏蔽哪些 App

默认规则文件在 [`rules/gkd-rules.json5`](rules/gkd-rules.json5)（v23），目前覆盖 **27 个应用/组件 + 1 组全应用兜底规则**：

| 类别 | 覆盖范围 | 触发方式 |
|---|---|---|
| 短视频 / 短剧 / 内容社区 | **抖音**、抖音极速版、抖音火山版、**快手**、快手极速版、**小红书**、**知乎**、哔哩哔哩、微博、**红果免费短剧**、今日头条极速版、西瓜视频、腾讯微视、好看视频、全民小视频 | 打开对应页面即自动返回（按包名 / Activity） |
| 微信 | 微信 | 进入视频号页面即返回；顶部同时出现“关注”“朋友”“热门”时返回 |
| 今日头条 | 今日头条 | “全屏观看” / “放映厅” / “短剧” / “关注 + 推荐” 页面返回 |
| 电商 / 生活类里的视频入口 | **淘宝视频**（逛逛 / 淘宝视频 / FM / 短剧）、**支付宝视频**（顶部“短剧”）、**拼多多视频**（多多视频 / 立即观看 / 热门直播 / “点我领券”）、京东（京东视频 / 逛 / 短剧 / 小说 / 视频）、**美团**（全屏观看 / 短剧 / 完整漫剧） | 只在视频 / 短剧 / 直播页面返回，**不影响正常购物、点外卖、扫码付款** |
| 浏览器 | vivo 浏览器 | 顶栏出现“推荐 + 小视频 / 视频 / 关注”等组合时返回 |
| 卸载入口（仅部分生效，见下） | 系统安装器 / Google 安装器 / 系统设置 / vivo 桌面 | 规则里保留了解除/取消卸载确认的项；但系统设置与桌面默认在 GKD 不匹配名单里，对应规则不会触发 |
| 全应用兜底 | 任意 App | 出现“全屏观看”“点击观看完整漫剧”，或顶部同时出现“关注 + 推荐”“推荐 + 直播”时返回（**可能误伤**） |

> 注：GKD 默认会把系统设置、桌面、SystemUI 和 BrainGuard 自身加入不匹配名单（`app_blocked`）。Android 14 模拟器实测：**简单模式下仍可以在系统设置里打开 BrainGuard 应用信息页并手动卸载**（规则里系统设置/vivo 桌面的卸载入口规则默认不生效）；要防卸载/禁止强停必须使用 DO 拦截。DO 模式下卸载由系统直接拒绝。
>
> 你可能会发现：装上 BrainGuard 后，知乎、小红书、抖音、快手、红果、淘宝、支付宝、美团、拼多多等 App 里一进视频/短剧页面就会被弹回来。这是预期行为。

---

## 如何调整屏蔽范围（配置文件）

BrainGuard 追求的就是“不让你在冲动时改设置”，所以 **App 里没有任何修改入口**：没有设置页、没有订阅编辑、没有 App 列表，写死订阅不能删除也不能关闭，用户规则覆盖会被忽略。要调整只能改配置文件。

### 规则存在哪里？

| 位置 | 地址 | 说明 |
|---|---|---|
| 在线规则源（App 实际拉取） | GitHub 仓库 [tianyuez/gkd-rules](https://github.com/tianyuez/gkd-rules) 的 `main` 分支 | 规则仓库，存放 `rules2.json5`（以及同内容的 `rules.json5`、`gkd-rules.json5`） |
| **国内可用的 CDN 订阅地址** | `https://cdn.jsdelivr.net/gh/tianyuez/gkd-rules@main/rules2.json5` | **App 内置订阅指向这里**；走 jsDelivr CDN，国内无需访问 GitHub |
| 本仓库规则备份 | [`rules/gkd-rules.json5`](rules/gkd-rules.json5) | 当前 v23，与在线 `rules2.json5` 同步；只改这里不会自动影响 App，需要同步推到规则仓库才会生效 |
| 源码里的硬编码地址 | `source/gkd-app/src/commonMain/kotlin/li/gkd/app/subscription/HardcodedSubscription.kt` | 固定为上面的 jsDelivr `@main` 地址 |

> **国内网络说明**：GitHub 网页和 Releases 在国内经常打不开，但 **App 更新规则不访问 github.com**，而是直接访问 jsDelivr CDN。已实测 `cdn.jsdelivr.net`、`fastly.jsdelivr.net`、`gcore.jsdelivr.net`、`testingcf.jsdelivr.net` 四个 jsDelivr 节点均可正常返回规则文件（HTTP 200，约 0.4~1.8 秒）；App 默认使用 `cdn.jsdelivr.net`，如果个别地区偶尔缓慢，可自行测试其他节点。**APK 下载目前走 GitHub Releases**，国内如果打不开，需要自备网络加速，或自行编译源码（见[自己编译](#自己编译)）。

### 修改步骤

1. 编辑 `rules2.json5`（或在本地改好 `rules/gkd-rules.json5` 后同步过去）：
   - **去掉某个 App**：删除 `apps` 数组里对应的整个 `{ id: '...', name: '...', groups: [...] }` 对象。
   - **去掉某条规则**：删除该 `group`，或 `group.rules` 里对应的 `rule`。
   - **去掉全应用兜底**（它最容易误伤其他 App）：删除文件末尾的 `globalGroups` 整个数组，或只删其中 key 为 1 的那一项。
   - **新增 App / 关键词**：仿照现有项添加。`activityIds` 匹配页面 Activity；`matches` 用选择器文本匹配，例如 `'[text="短剧"][top<300]'` 表示顶部 300px 内出现“短剧”二字；`action: 'back'` 表示自动返回，`action: 'click'` 表示点击，`actionMaximum: 1` 表示每个页面最多触发一次。
2. **把顶部的 `version` 加 1**（例如 `23` → `24`），`id: 2026121101` 保持不变。
3. 提交并推送到规则仓库的 `main` 分支。
4. App 会在下一次自动检查时拉取：启动时、回到桌面时、进程内每小时 tick（实际间隔锁定为每天一次）；jsDelivr 分支缓存最长约 12 小时，App 检查前会 best-effort 请求 purge。想立刻生效，可以自己重新编译 APK 并修改 `source/gkd-app/src/commonMain/kotlin/li/gkd/app/subscription/HardcodedSubscription.kt` 里的订阅地址，指向你自己的规则文件。

更详细说明见 [`rules/README.md`](rules/README.md)。

---

## 📥 安装与快速开始

**下载：** [GitHub Releases](https://github.com/tianyuez/BrainGuard/releases/latest)（`BrainGuard.apk`），或直接使用仓库里的 [`apk/BrainGuard.apk`](apk/BrainGuard.apk)。

> **国内网络提示**：GitHub 在国内可能无法直连，导致打不开本页面或下载不了 APK；但装好之后**规则订阅走 jsDelivr CDN，不依赖 GitHub，可以正常自动更新**（详见[规则存在哪里](#规则存在哪里)）。如果下载不了 APK，可以尝试 GitHub 加速方式，或 clone 源码自行编译。

| 项目 | 值 |
|---|---|
| 应用名 | BrainGuard |
| 包名 | `com.brainguard.app` |
| 版本 | 1.0.3（versionCode 5） |
| APK SHA-256 | `ACC80C3306C6930A341465582CAE7904ABBCE974D0E527289791A3987A3DD593` |
| 签名证书 | `CN=BrainGuard, O=BrainGuard, C=CN`（V2 + V3） |
| 证书 SHA-256 | `3FC01113C0B042F80A080D09EECB100DB9670B5BF5A926E3A666A892F76295A3` |

- BrainGuard 使用独立包名，**可以和官方 GKD（`li.songe.gkd`）同时安装**；但如果旧 GKD 的无障碍还开着，两个引擎会重复拦截，建议先停用或卸载旧 GKD；如果旧 GKD 或其他 App 占用了 Device Owner，需要先解除它的 DO。
- 侧载安装：下载 APK 到手机，允许“安装未知应用”后安装。首次启动会弹出“使用条款”和“无障碍说明”两个一次性确认，点 Agree 后不再出现。

### 推荐使用顺序

1. **先点“简单拦截”**：
   - 如果无障碍没开，会跳到系统无障碍设置，找到 BrainGuard 并开启；Android 13+ 如果被“受限设置”拦住，先到应用信息里允许一次。
   - 返回 App，状态显示“运行中”即可。之后打开抖音 / 小红书 / 知乎 / 短剧等页面，会被自动弹回。
   - 想增强“关不掉”的效果：点“DO 拦截”会进入无线调试配对页，只填 6 位配对码即可授权 `WRITE_SECURE_SETTINGS`（**这一步只是启动权限服务，不会自动获取 DO**），然后返回点“简单拦截”。此时关闭无障碍会被自动写回，无障碍设置页会被自动关闭，但 App 仍然可以直接卸载。
   - 只用无障碍、从未用无线调试授权过的话，普通 App 在 Android 上无权自行重开无障碍，你仍可以在系统设置里关掉它。
2. **确认合适、下定决心后，再点“DO 拦截”**：
   - 没有权限服务时会打开“无线调试激活”页。系统设置 → 开发者选项 → 无线调试 → **使用配对码配对设备**，把 6 位配对码填进 App，点“配对并启动”。
   - 成功后再点“DO 拦截”，等待 2~5 秒，“防卸载”变成“已开启”即完成。手机会出现“此设备受组织管理”的提示，属正常现象。
   - 手机没有“无线调试”入口时，可用电脑 ADB 启动一次权限服务：

     ```bash
     adb shell "abi=$(getprop ro.product.cpu.abi); p=$(pm path com.brainguard.app | cut -d: -f2); d=${p%/base.apk}; $d/lib/$abi/libprivkitstarter.so"
     ```

   - **常见失败原因：**
     - `Not allowed to set the device owner because there are already some accounts`：手机已登录账号 / 已完成设置，Android 拒绝设置 DO。需要删除所有账号，或**恢复出厂后在登录账号前**设置 DO（成功后再登录账号）。
     - DO 已被其他 App 占用（一台手机同一时间只能有一个 DO）：先解除那个应用的 DO。
     - vivo 等系统拦截 shell 的 `dpm` / `cmd` 命令：App 会优先尝试反射路径，绕过命令封锁，但账号检查仍可能拒绝。
     - vivo i管家“自启动 / 后台高耗电”是厂商私有策略，无法程序化修改；如果后台被杀，需要手动在 i管家里允许一次。
3. **解除与卸载**：详见 [docs/使用文档.md](docs/使用文档.md)。
   - 简单模式：直接在系统设置里关闭无障碍 / 卸载；如果之前用无线调试授权过 `WRITE_SECURE_SETTINGS`，先执行 `adb shell pm revoke com.brainguard.app android.permission.WRITE_SECURE_SETTINGS` 再关闭无障碍，否则会被自动写回。
   - DO 模式：用 ADB 解除 DO（并撤销 `WRITE_SECURE_SETTINGS`、清空无障碍设置）后才能卸载；否则只能恢复出厂设置。完整命令见使用文档第 4、9 节。

---

## Viewer Discretion / 免责声明

**请在使用前阅读以下内容。使用本软件即表示你理解并接受这些风险。**

1. **Viewer Discretion（请自行斟酌是否使用）**
   - 本项目是一个**自我约束 / 数字极简工具**，不是安全软件，也不是医疗或心理治疗产品；不承诺“治愈”短视频 / 短剧成瘾，效果取决于你自己的决心和规则是否适合你。
   - **DO 拦截具有强不可逆性**：开启后普通用户在系统里无法卸载、无法强行停止、无法清除数据、无法关闭无障碍，**除非恢复出厂设置（会丢失全部数据）**。请只在备份好数据、真正下定决心后使用。
   - **仅限用于自己的设备**，或在设备所有者完全知情并同意的前提下使用。不要把它装到家人、孩子、员工或他人的手机上进行未经同意的管控；由此产生的纠纷由使用者自行承担。
   - 规则可能**误拦截**：尤其是 `globalGroups` 全应用兜底规则，只根据文字 / 界面结构判断，任何 App 里出现“全屏观看”“短剧”“关注 + 推荐”等字样都可能被返回。使用前先用简单模式确认；误伤时修改规则文件。
   - 规则也可能**漏拦截 / 失效**：第三方 App 一改版，Activity 名、文字或界面结构变了，规则就可能失效或行为异常。
   - 依赖 Android 隐藏 API、无线调试、Device Owner、无障碍等系统能力：不同厂商（vivo、小米、OPPO、华为、荣耀等）和不同 Android 版本表现可能不同，系统升级后也可能失效。目前只在 Android 14 / 15 / 16 模拟器上验证了核心流程，**不保证所有机型都能正常开启 DO 或稳定运行**。
   - ADB 解除后门未在真机 / 各厂商系统完整测试；如果你不是开发者，请把“恢复出厂设置”当作 DO 模式的唯一退路。

2. **代码开源，风险自担**
   - BrainGuard 的完整源码在本仓库公开（GPL-3.0），App 原理（无障碍规则匹配 + 无线调试 / ADB 启动权限服务 + 反射调用 Device Owner）在本文档和 [设计文档](docs/设计文档.md) 中都有说明。**使用者应当自行阅读源码和文档、理解其原理与风险后再决定是否安装和使用。**
   - 本软件按“现状（AS IS）”提供，不附带任何明示或暗示的担保，包括但不限于适销性、特定用途适用性和不侵权。**因安装、使用或无法使用本软件造成的任何直接或间接损失（包括但不限于数据丢失、设备无法正常使用、需要恢复出厂、误拦截 / 漏拦截、账号或第三方服务受限、设备保修问题等），均由使用者自行承担；作者与贡献者不承担任何责任。**
   - 本项目不是 GKD 官方项目，与 GKD 官方无关；使用本分支产生的任何问题请不要去 GKD 官方渠道反馈。
   - 许可证为 GPL-3.0：你可以自由使用、修改、再分发（包括商业分发），但必须保留许可证与版权声明、标明修改，并向接收者提供完整对应源码。免责条款详见 [LICENSE](LICENSE) 第 15、16 条及 [NOTICE](NOTICE)。

---

## 项目结构

```text
BrainGuard/
├─ README.md                本文件（简体中文 + English，单页锚点切换）
├─ LICENSE                  GPL-3.0 许可证全文
├─ NOTICE                   上游 GKD 归属与修改声明
├─ assets/
│  ├─ banner.svg            README 横幅（中文）
│  ├─ banner-en.svg         English README banner
│  ├─ how-it-works.svg      原理示意图（中文）
│  └─ how-it-works-en.svg   How-it-works diagram (English)
├─ apk/
│  ├─ BrainGuard.apk        构建好的安装包（v1.0.3 / versionCode 5）
│  └─ SHA256.txt            版本与哈希
├─ rules/
│  ├─ gkd-rules.json5       规则备份（v23 / id 2026121101）
│  └─ README.md             规则仓库与修改说明
├─ docs/
│  ├─ 使用文档.md           安装、DO、ADB 解除、保活、FAQ
│  ├─ 升级文档.md           构建、签名、版本升级
│  ├─ 设计文档.md           模块架构、启动链路、DO 获取、安全边界
│  └─ 模拟器测试记录.md     Android 14 模拟器实测步骤与结果
├─ tools/
│  ├─ sign-apk.bat          重新签名脚本（从环境变量读取密码）
│  └─ apksigner/            apksigner + zipalign
└─ source/                  可构建的 Android 源码（GPL-3.0）
   ├─ README.md             构建与签名说明
   ├─ LICENSE               GPL-3.0
   └─ ...                   gkd-app / gkd-android / gkd-db / gkd-selector 等模块
```

> 发布密钥（`*.keystore`）、`local.properties` 和 `signing/` 不随仓库分发。源码目录内仍保留 GKD 上游的 Kotlin 包名（`li.gkd.*`）作为技术标识，用户可见的名称、图标、包名、证书均为 BrainGuard。

### 自己编译

需要 JDK 21、Android SDK（compileSdk 37 / build-tools 37.0.0）。在 `source/` 下创建指向本机 SDK 的 `local.properties`，然后：

```bat
gradlew.bat :gkd-android:assembleGkdRelease --console=plain
```

产物在 `source/gkd-android/build/outputs/apk/gkd/release/`。不配置签名时使用 debug 签名；使用自己的发布密钥请通过环境变量 `GKD_STORE_FILE` / `GKD_STORE_PASSWORD` / `GKD_KEY_ALIAS` / `GKD_KEY_PASSWORD` 配置（详见 [source/README.md](source/README.md) 和 [docs/升级文档.md](docs/升级文档.md)）。

---

## 许可证与致谢

- **BrainGuard** 以 **GNU General Public License v3.0（GPL-3.0）** 发布，全文见 [LICENSE](LICENSE)。
- 基于 **[GKD](https://github.com/gkd-kit/gkd) 1.13.2**（GPL-3.0）修改，感谢 GKD 及其贡献者提供的选择器引擎、规则格式与 Android 实现基础。修改日期：**2026-12-18**，具体修改内容见 [NOTICE](NOTICE)。
- 规则订阅仓库：[tianyuez/gkd-rules](https://github.com/tianyuez/gkd-rules)。
- 本项目是非官方的极简定制分支，与 GKD 官方无关联。

<div align="center">
  <sub>把注意力还给自己。如果觉得有用，点个 ⭐ Star 或到 <a href="https://github.com/tianyuez/BrainGuard/issues">Issues</a> 反馈问题 / 规则失效。</sub>
</div>

---

<!-- ==================== English ==================== -->

<a name="en"></a>

<div align="center">
  <img src="assets/banner-en.svg" alt="BrainGuard — keep short videos and micro-dramas out of your attention" width="100%">
  <h1>BrainGuard</h1>
  <p><strong>A minimalist, uninstall-resistant short-video / micro-drama feed blocker for Android</strong></p>
  <p>
    <a href="#zh"><img src="https://img.shields.io/badge/%E7%AE%80%E4%BD%93%E4%B8%AD%E6%96%87-EA580C?style=for-the-badge" alt="简体中文"></a>
  </p>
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
> Note: the detailed documents under `docs/` are currently in Chinese only.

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
├─ README.md                Chinese + English README (single page, anchor switch)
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
