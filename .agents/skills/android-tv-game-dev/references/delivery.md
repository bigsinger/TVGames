# 工程与验收

## 先读目标项目

读取仓库约定、Manifest、构建脚本、签名来源、版本递增机制、设备脚本和存档入口。优先复用已有命令，检查脚本是否会清空或重开用户对局。只做设计或调研时无需构建。

电视和手机共用 APK 时，核对普通 LAUNCHER 和 LEANBACK_LAUNCHER 两个入口、可用的电视横幅、可选触屏与可选 Leanback 特性。仅靠遥控器可玩时，不应把外接手柄声明为必需。目标游戏支持横屏手机时验证自动横屏、刘海和系统栏。检查方式见 [Android TV 应用入口](https://developer.android.com/training/tv/get-started/create) 和 [控制器适配](https://developer.android.com/training/tv/get-started/controllers)。

## 只读检查 APK

仓库的 [APK 检查脚本](../../../../tools/check_tv_apk.py) 使用 Python 3、Android SDK Build Tools 的 aapt 和 JDK。可设置 ANDROID_HOME、ANDROID_SDK_ROOT 或传入 --build-tools。从仓库根目录运行以下 PowerShell 命令，按版本文件定位当前合集。

```powershell
$version = (ConvertFrom-StringData (Get-Content -Raw hub/version.properties)).VERSION_NAME
python tools/check_tv_apk.py "release/TVGames-release-$version.apk" --phone --arm64-only --release
```

默认检查电视入口、横幅和触屏要求。双端加 --phone。项目限定原生库架构时加 --arm64-only，无原生库也符合。--release 检查调试标志和签名有效性。--previous 比较包名和 versionCode。退出 0 代表所选静态检查通过，1 代表发现不符，2 代表缺少工具或解析失败。脚本不安装、不联网、不访问用户存档。签名有效并不能证明使用了正式密钥或支持升级，仍需确认签名配置并实测覆盖安装。

## 最小验证顺序

| 场景 | 关注点 |
| --- | --- |
| 纯规则测试 | 新旧存档、计分幂等、最后一步胜负、模式特殊条件、速度上限和暂停计时 |
| 只用遥控器 | 从启动到退出无组合键依赖。按住不重复确认。切至菜单后松手无穿透 |
| 只用手机 | 验证触点边界、首局默认、双指先后抬起、屏幕比例和暂停遮挡 |
| 混合输入 | 触摸后第一个方向键生效。切回触摸时不保留按住的方向。已保存设置不变 |
| 生命周期 | 切后台、焦点丢失、暂停、恢复、结算、切模式，期间没有多扣时间或重复奖励 |
| 升级 | 记录升级前状态，覆盖安装后对比模式、地图、计分、名次和选项。新手路径使用隔离的规则测试 |

使用 adb devices -l 确认目标。多设备时指定序列号。上下左右键码分别是 19、20、21、22，确认 23，返回 4。验证按键前先确认前台应用属于测试包。用真实抬起与按下检查双击。模拟器只能提供部分设备证据。

雷电上只用 `tools/install-hub.ps1` 覆盖安装正式合集 `com.bigsinger.tvgames`，从大厅进入子游戏。保持独立包停用，独立 APK 只做静态检查。批量新局、死亡和重开测试使用隔离数据。用户包升级失败时先查签名、版本与包名，避免卸载丢档。本地 OCR 优先，需查看或提交截图时先压缩，窗口截图按用户环境要求使用句柄方式。

交付写明包路径与版本、操作变化、已测路径、未测设备和签名性质。若用户需要仓库操作，检查 diff 和 Markdown LF，避免提交本地 SDK 路径、临时数据、密钥或测试包。
