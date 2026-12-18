# BrainGuard 源码

BrainGuard 是基于 [GKD](https://github.com/gkd-kit/gkd) 1.13.2 的极简定制分支（GPL-3.0），
面向“拦截短视频 / 短剧信息流 + 最小化用户配置 + 自我约束”的使用场景。

- 应用名：BrainGuard
- 包名：`com.brainguard.app`
- 版本：1.0.3（versionCode 5）
- 许可证：GPL-3.0（见 `LICENSE`，基于 GKD）
- 上游：GKD 1.13.2（GPL-3.0），修改日期：2026-12-18，详见仓库根目录 `NOTICE`

## 构建环境

- JDK 21
- Android SDK：compileSdk 37、build-tools 37.0.0
- 首次构建需要联网下载 Gradle/Maven 依赖

`local.properties` 不随仓库提交，需要在本机创建并指向自己的 Android SDK：

```properties
sdk.dir=C:/path/to/Android/Sdk
```

## 构建

在 `source/` 目录执行：

```bat
set JAVA_HOME=C:\path\to\jdk-21
gradlew.bat :gkd-android:assembleGkdRelease --console=plain
```

产物：

```text
gkd-android\build\outputs\apk\gkd\release\gkd-android-gkd-release.apk
```

不配置签名时会回退到 debug 签名，方便本地编译安装。

## 签名

本仓库不包含发布密钥。要用自己的密钥签名 release 包，请通过环境变量或
`~/.gradle/gradle.properties` 提供：

```properties
GKD_STORE_FILE=path/to/your-release.keystore
GKD_STORE_PASSWORD=your-store-password
GKD_KEY_ALIAS=your-key-alias
GKD_KEY_PASSWORD=your-key-password
```

Gradle 构建出的 APK 默认带 V2 签名；交付前可用 `../tools/sign-apk.bat`
重新签名补上 V3（同样需要设置 `GKD_STORE_PASSWORD` / `GKD_KEY_PASSWORD`）：

```bat
set GKD_STORE_PASSWORD=your-store-password
set GKD_KEY_PASSWORD=your-key-password
..\tools\sign-apk.bat gkd-android\build\outputs\apk\gkd\release\gkd-android-gkd-release.apk ..\apk\BrainGuard.apk
```

## 主要改动

- 基于 GKD 的极简定制分支：包名改为 `com.brainguard.app`，应用名 / 图标 / 无障碍标签全部改为 BrainGuard
- 主界面替换为极简两按钮：简单拦截 / DO 拦截
- 移除“设置、订阅编辑、App 列表”等用户可编辑界面（未使用代码由 R8 移除）
- 连接权限服务后不再自动获取 DO，只有点“DO 拦截”才获取
- 点 DO 时如果没有权限服务，打开 Shizuku 同款无线调试配对页（libadb-android，只填 6 位配对码）
- DO 解除只保留 ADB 广播，不提供 App 内按钮
- 订阅固定为 jsDelivr `@main`，自动迁移旧 commit URL，每日自动检查
- 保活：电池白名单、standby active、后台 appops、1px 悬浮窗、无障碍健康检查
- 发布签名使用独立密钥（CN=BrainGuard），V2+V3

## 注意

- 源码不包含 `.git`、构建产物、签名密钥和 GKD 上游文档；首次构建需联网。
- 这是一个 GKD 分支，内部 Kotlin 包名仍为 `li.gkd.app` / `li.gkd.db` 等（技术标识，用户不可见）；
  对外可见的包名、应用名、图标、证书均为 BrainGuard。
- 请遵守 GPL-3.0，二次分发时保留许可证、NOTICE 与源码。
