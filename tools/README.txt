BrainGuard 工具目录
====================

sign-apk.bat      重新签名脚本
                  用法（cmd / PowerShell）:
                    set GKD_STORE_PASSWORD=你的密钥库密码
                    set GKD_KEY_PASSWORD=你的密钥密码
                    sign-apk.bat input.apk output.apk
                  需要 JAVA_HOME 指向 JDK 21
                  使用 ../signing/brainguard-release.keystore
                  （发布密钥不随仓库分发，请使用自己的密钥）
                  输出 V1+V2+V3 签名（minSdk 26 不需要 V1）

apksigner/        随包 apksigner、apksigner.jar、zipalign.exe
                  用法:
                  apksigner\apksigner.bat verify -v output.apk
                  apksigner\apksigner.bat sign --help

签名后校验:
  apksigner\apksigner.bat verify -v apk\BrainGuard.apk

ADB 命令见 docs/使用文档.md 第 9 节。
