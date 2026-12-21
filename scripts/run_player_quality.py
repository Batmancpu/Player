"""Run isolated Player benchmark journeys on an explicitly selected Android device."""
import argparse
import hashlib
import json
import threading
import re
import subprocess
import sys
import time
from pathlib import Path
from stage_ci_fixtures import EXPECTED, stage

APP = "com.mangoloads.player.benchmark"
REMOTE = "/sdcard/Download/PlayerQualityFixtures"
MARKER = "player-quality-fixtures-v1"
TEST = "com.mangoloads.player.benchmark.QualityJourneyTest"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--mode", choices=("smoke", "full", "soak"), default="smoke")
    parser.add_argument("--seed-only", action="store_true")
    parser.add_argument("--app-apk", type=Path)
    parser.add_argument("--test-apk", type=Path)
    parser.add_argument("--aapt", default="aapt")
    parser.add_argument("--output", type=Path, default=Path("quality-results"))
    args = parser.parse_args()
    adb = ["adb", "-s", args.serial]

    def run(parts, **kwargs):
        return subprocess.run(parts, check=True, capture_output=True, **kwargs)

    def shell(*parts):
        return run(adb + ["shell", *parts], text=True).stdout.strip()

    def package(apk):
        result = run([args.aapt, "dump", "badging", str(apk)], text=True).stdout
        match = re.search(r"^package: name='([^']+)'", result, re.M)
        if not match:
            raise ValueError("Cannot verify APK identity")
        return match.group(1)

    created = False
    import tempfile
    with tempfile.TemporaryDirectory(prefix="player-quality-") as temp:
        folder = Path(temp) / "media"
        stage(folder)
        (folder / "SHA256SUMS").unlink()
        (folder / MARKER).write_text("Player quality synthetic fixtures v1\n")
        expected = {p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in folder.iterdir()}
        def verified():
            try:
                if set(shell("ls", "-1", REMOTE).splitlines()) != set(expected):
                    return False
            except subprocess.CalledProcessError:
                return False
            for name, digest in expected.items():
                try:
                    value = shell("sha256sum", f"{REMOTE}/{name}").split()[0]
                except (subprocess.CalledProcessError, IndexError):
                    return False
                if value != digest:
                    return False
            return True

        try:
            if not verified():
                # mkdir without -p refuses an existing folder, including one with different contents.
                shell("mkdir", REMOTE)
                created = True
                for file in folder.iterdir():
                    run(adb + ["push", str(file), f"{REMOTE}/{file.name}"])
                if not verified():
                    raise RuntimeError("Device fixture verification failed")
            if args.seed_only:
                print("Synthetic fixture ready. Select PlayerQualityFixtures in the benchmark app and finish scanning.")
                created = False
                return
            if not args.app_apk or not args.test_apk:
                raise ValueError("Supply both benchmark APKs")
            if package(args.app_apk) != APP:
                raise ValueError("Refusing to install a non-benchmark app")
            test_package = package(args.test_apk)
            if not test_package.startswith(APP + ".") or test_package == APP:
                raise ValueError("Refusing an unexpected test package")
            for apk in (args.app_apk, args.test_apk):
                run(adb + ["install", "-r", str(apk)])
            instrumentation = f"{test_package}/androidx.test.runner.AndroidJUnitRunner"
            if f"instrumentation:{instrumentation} " not in shell("pm", "list", "instrumentation"):
                raise RuntimeError("Expected instrumentation not registered")
            shell("monkey", "-p", APP, "-c", "android.intent.category.LAUNCHER", "1")
            focus = shell("dumpsys", "window", "windows")
            if not any(APP + "/" in line for line in focus.splitlines() if "mCurrentFocus" in line):
                raise RuntimeError("Benchmark app is not foreground")
            args.output.mkdir(parents=True, exist_ok=True)
            def instrument(selector, timeout):
                command = adb + ["shell", "am", "instrument", "-w", "-r", "-e", "class", selector,
                                 "-e", "qualityMode", args.mode, instrumentation]
                proc = subprocess.run(command, capture_output=True, text=True, timeout=timeout)
                if proc.returncode or "FAILURES!!!" in proc.stdout or not re.search(r"OK \([1-9][0-9]* tests?\)", proc.stdout):
                    raise RuntimeError("Benchmark instrumentation failed or ran no tests")
                for line in proc.stdout.splitlines():
                    if line.startswith("INSTRUMENTATION_STATUS: player_quality_journey="):
                        (args.output / "journey.txt").write_text(line.split("=", 1)[1] + "\n")
            samples = []
            stop = threading.Event()
            def sample_resources():
                def query(*parts):
                    try:
                        return run(adb + ["shell", *parts], text=True, timeout=20).stdout
                    except (OSError, subprocess.SubprocessError):
                        return ""
                while not stop.is_set() and len(samples) < 60:
                    memory = query("dumpsys", "meminfo", APP)
                    pss = re.search(r"TOTAL PSS:\s*(\d+)", memory)
                    cpu = query("dumpsys", "cpuinfo")
                    usage = re.search(r"^\s*([\d.]+)%\s+\d+/" + re.escape(APP) + r":", cpu, re.M)
                    pid = query("pidof", APP).strip()
                    descriptors = None
                    if re.fullmatch(r"\d+", pid):
                        listing = query("ls", f"/proc/{pid}/fd")
                        if listing and "Permission denied" not in listing:
                            descriptors = len(listing.splitlines())
                    samples.append({"elapsedSeconds": round(time.monotonic() - started),
                                    "pssKiB": int(pss.group(1)) if pss else None,
                                    "cpuPercent": float(usage.group(1)) if usage else None,
                                    "descriptors": descriptors})
                    stop.wait(60)
            started = time.monotonic()
            sampler = threading.Thread(target=sample_resources, daemon=True) if args.mode == "soak" else None
            if sampler:
                sampler.start()
            try:
                instrument(TEST, 2400 if args.mode == "soak" else 1800)
            finally:
                stop.set()
                if sampler:
                    sampler.join(timeout=65)
                    (args.output / "resources.json").write_text(json.dumps(samples, indent=2) + "\n")
            if args.mode == "full":
                instrument("com.mangoloads.player.benchmark.LibraryMacrobenchmark", 7200)
            print("Requested benchmark journeys completed. Collect AndroidX output and traces from the device.")
        except Exception:
            if not args.seed_only:
                try:
                    args.output.mkdir(parents=True, exist_ok=True)
                    with (args.output / "failure.png").open("wb") as image:
                        subprocess.run(adb + ["exec-out", "screencap", "-p"], stdout=image, check=True)
                except (OSError, subprocess.CalledProcessError):
                    pass
            raise
        finally:
            if created and verified():
                # Remove only the exact generated files after verifying their hashes.
                for name in expected:
                    shell("rm", f"{REMOTE}/{name}")
                shell("rmdir", REMOTE)


if __name__ == "__main__":
    try:
        main()
    except (ValueError, RuntimeError, OSError, subprocess.SubprocessError) as exc:
        print(str(exc), file=sys.stderr)
        sys.exit(1)
