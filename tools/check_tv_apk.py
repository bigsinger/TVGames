"""只读检查 Android TV 游戏 APK。只使用 Python 标准库、Android SDK 和 JDK。"""
import argparse
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path
from zipfile import BadZipFile, ZipFile


def build_tools(explicit):
    if explicit:
        return explicit
    home = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if home:
        root = Path(home) / "build-tools"
        versions = [d for d in root.glob("*") if re.fullmatch(r"\d+(?:\.\d+)+", d.name)]
        if versions:
            return max(versions, key=lambda d: tuple(map(int, d.name.split("."))))
    aapt = shutil.which("aapt")
    if aapt:
        return Path(aapt).parent
    raise ValueError("请传入 --build-tools 或配置 ANDROID_HOME")


def run(args):
    result = subprocess.run(args, stdout=subprocess.PIPE, stderr=subprocess.PIPE,
                            encoding="utf-8", errors="replace", timeout=90)
    if result.returncode:
        raise ValueError((result.stderr or result.stdout or "外部工具执行失败").strip()[:1000])
    return result.stdout


def inspect(aapt, path):
    data = run([aapt, "dump", "badging", path.resolve(strict=True)])
    info = re.search(r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']*)'", data, re.M)
    if not info:
        raise ValueError(f"无法识别包名或版本 {path}")
    return data, info[1], int(info[2]), info[3]


def check(args):
    tools = build_tools(args.build_tools)
    aapt = tools / ("aapt.exe" if os.name == "nt" else "aapt")
    data, package, code, version = inspect(aapt, args.apk)
    print(f"{package}  versionName={version}  versionCode={code}")
    failures = []

    def require(pattern, message):
        if not re.search(pattern, data, re.M):
            failures.append(message)

    require(r"^leanback-launchable-activity: name='[^']+'", "未检测到电视启动入口")
    if package == "com.bigsinger.tvgames":
        manifest = run([aapt, "dump", "xmltree", args.apk.resolve(), "AndroidManifest.xml"])
        for kind in ("LAUNCHER", "LEANBACK_LAUNCHER"):
            entries = [line for line in manifest.splitlines()
                       if f'"android.intent.category.{kind}"' in line]
            if len(entries) != 1:
                failures.append(f"合集 {kind} 应只有一个入口，实际 {len(entries)}")
        require(r"^launchable-activity: name='com\.bigsinger\.tvgames\.LobbyActivity'", "手机入口必须是大厅")
        require(r"^leanback-launchable-activity: name='com\.bigsinger\.tvgames\.LobbyActivity'", "电视入口必须是大厅")
        if "INSTALL_SHORTCUT" in manifest or "REQUEST_INSTALL_PACKAGES" in manifest:
            failures.append("合集不得请求创建快捷方式或安装子包")
        if not failures:
            print("电视和手机均只有一个大厅入口")
    require(r"^(?:application|leanback-launchable-activity): .*banner='[^']+'", "未检测到电视横幅")
    require(r"^\s*uses-feature-not-required: name='android\.hardware\.touchscreen'",
            "未明确声明触摸屏可选")
    if args.phone:
        require(r"^launchable-activity: name='[^']+'", "未检测到手机启动入口")
        require(r"^\s*uses-feature-not-required: name='android\.software\.leanback'",
                "未明确声明 Leanback 可选")
    if args.previous:
        _, previous_package, previous_code, _ = inspect(aapt, args.previous)
        if package != previous_package:
            failures.append("包名与上一版不同")
        if code <= previous_code:
            failures.append(f"versionCode 未超过上一版 {previous_code}")

    with ZipFile(args.apk) as apk:
        abis = sorted({name.split("/")[1] for name in apk.namelist()
                       if re.fullmatch(r"lib/[^/]+/[^/]+\.so", name)})
    print("原生库 ABI", ", ".join(abis) if abis else "无")
    if args.arm64_only and set(abis) - {"arm64-v8a"}:
        failures.append("包含 arm64-v8a 以外的原生库")
    if args.release:
        if re.search(r"^application-debuggable", data, re.M):
            failures.append("APK 可调试")
        home = os.environ.get("JAVA_HOME")
        java = Path(home) / "bin" / ("java.exe" if os.name == "nt" else "java") if home else "java"
        signer = tools / "lib" / "apksigner.jar"
        if not signer.is_file():
            raise ValueError(f"未找到 {signer}")
        try:
            run([java, "-jar", signer, "verify", args.apk.resolve()])
        except ValueError as error:
            failures.append(f"签名检查未通过 {error}")
        else:
            print("签名验证通过")
    for message in failures:
        print("检查未通过", message, file=sys.stderr)
    if not failures:
        print("所选静态检查通过")
    return int(bool(failures))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path, help="待检查的 APK")
    parser.add_argument("--previous", type=Path, help="上一版 APK")
    parser.add_argument("--build-tools", type=Path, help="SDK build-tools 下的版本目录")
    parser.add_argument("--release", action="store_true", help="检查可调试标志和签名")
    parser.add_argument("--phone", action="store_true", help="检查双端启动条件")
    parser.add_argument("--arm64-only", action="store_true", help="只接受 arm64-v8a 或无原生库")
    try:
        return check(parser.parse_args())
    except (OSError, ValueError, BadZipFile, subprocess.TimeoutExpired) as error:
        print("无法完成检查", error, file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
