"""从项目技能入口调用 TV Games 的 APK 检查工具，保持两处验收规则一致。"""

from pathlib import Path
import runpy


if __name__ == "__main__":
    root = Path(__file__).resolve().parents[4]
    runpy.run_path(str(root / "tools" / "check_tv_apk.py"), run_name="__main__")
