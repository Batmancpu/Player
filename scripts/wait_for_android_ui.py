"""Require a responsive, focused Android home window before UI instrumentation."""
import re
import subprocess
import sys
import time


class ReadinessError(RuntimeError):
    pass


def adb(*args):
    result = subprocess.run(["adb", *args], capture_output=True, text=True, timeout=15, check=True)
    return result.stdout


def home_package(output):
    for line in reversed(output.splitlines()):
        component = line.strip()
        if re.fullmatch(r"[\w.]+/[\w.$]+", component) and "FallbackHome" not in component:
            return component.split("/", 1)[0]
    return None


def focused_home(output, package):
    for name in ("mCurrentFocus", "mFocusedApp"):
        matches = re.findall(rf"^\s*{name}=(.*)$", output, re.MULTILINE)
        if not any(f" {package}/" in line for line in matches):
            return False
    return True


def require_no_anr(events):
    if re.search(r"\bam_anr\s*:", events):
        raise ReadinessError("ANR before instrumentation; discard this emulator:\n" + events)


def wait_for_ui(run=adb, pause=time.sleep, attempts=30):
    stable = 0
    package = None
    for _ in range(attempts):
        try:
            require_no_anr(run("logcat", "-b", "events", "-d", "-s", "am_anr"))
            resolved = home_package(run("shell", "cmd", "package", "resolve-activity", "--brief",
                                        "-a", "android.intent.action.MAIN", "-c", "android.intent.category.HOME"))
            if resolved and resolved != package:
                # Unlike an injected key event, this does not dispatch input to an unfocused launcher.
                run("shell", "wm", "dismiss-keyguard")
                package = resolved
                stable = 0
            if resolved and focused_home(run("shell", "dumpsys", "window"), resolved):
                stable += 1
                if stable >= 3:
                    require_no_anr(run("logcat", "-b", "events", "-d", "-s", "am_anr"))
                    print(f"UI ready: {resolved}, {stable} consecutive focused samples, no boot ANR")
                    return
            else:
                stable = 0
        except (subprocess.SubprocessError, OSError) as exc:
            stable = 0
            print(f"Waiting for UI services: {exc}", file=sys.stderr)
        pause(2)
    raise ReadinessError("No stable focused home window before instrumentation")


if __name__ == "__main__":
    try:
        wait_for_ui()
    except ReadinessError as exc:
        print(exc, file=sys.stderr)
        sys.exit(1)
