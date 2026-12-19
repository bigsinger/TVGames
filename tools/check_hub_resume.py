"""在正式合集的进行中对局上核对暂停、退出、重入与续玩。只模拟遥控器，不安装包或清档。"""
import argparse
import re
import subprocess
import time

HUB = "com.bigsinger.tvgames"
KEYS = {"A": 23, "U": 19, "B": 4}


def adb(serial, *args):
    return subprocess.check_output(["adb", "-s", serial, "shell", *args],
                                   timeout=15).decode("utf-8", "replace")


def current(serial):
    foreground = adb(serial, "dumpsys", "activity", "activities")
    match = re.search(r"mResumedActivity:.*? (com\.bigsinger\.tvgames/\S+)", foreground)
    if not match:
        return "", {}
    component = match.group(1)
    state = adb(serial, "dumpsys", "activity", "top")
    block = state.rsplit("ACTIVITY " + component + " ", 1)[-1].split("ACTIVITY ")[0]
    row = next((s.strip() for s in block.splitlines() if s.strip().startswith("TVG ")), "")
    return component, dict(re.findall(r"(\w+)=(\S+)", row))


def wait_for(serial, component, page=None):
    stop = time.monotonic() + 5
    while time.monotonic() < stop:
        top, state = current(serial)
        if top == component and (page is None or state.get("page") == str(page)):
            return state
        time.sleep(.12)
    raise RuntimeError(f"等待 {component} 页面 {page} 超时，实际为 {top} {state}")


def press(serial, component, sequence):
    if current(serial)[0] != component:
        raise RuntimeError("前台已切换，停止输入")
    adb(serial, "input", "keyevent", *(str(KEYS[k]) for k in sequence))


def verify(serial):
    lobby = HUB + "/.LobbyActivity"
    game, start = current(serial)
    if start.get("page") != "1":
        raise RuntimeError("请在正式合集内开始一局。坦克和两个旧入口使用独立菜单，按文档手动核对。")

    def pause():
        press(serial, game, "B")
        state = wait_for(serial, game, 2)
        if state.get("saved") != "true" or state.get("focus") != "0":
            raise RuntimeError("保存异常或暂停菜单的默认焦点变化")
        return state

    def leave():
        press(serial, game, "UUA")
        wait_for(serial, lobby)

    saved = pause()
    leave()
    press(serial, lobby, "A")
    restored = wait_for(serial, game, 2)
    for k in ("mode", "t", "level", "score"):
        if saved[k] != restored[k]:
            raise RuntimeError(f"{k} 存档与恢复值不一致，{saved[k]} / {restored[k]}")
    press(serial, game, "A")
    wait_for(serial, game, 1)
    time.sleep(.35)
    final = pause()
    if int(final["t"]) <= int(restored["t"]):
        raise RuntimeError("恢复后游戏时钟未前进")
    leave()
    print(f"{game} 模式 {saved['mode']}，保存 {saved['t']} 帧，重入 {restored['t']} 帧，"
          f"续玩 {final['t']} 帧，已回到大厅")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", default="emulator-5554")
    verify(parser.parse_args().serial)
