"""Extract chronological synthetic motion contact sheets from the device recording."""
import pathlib
import re
import subprocess
import sys

root = pathlib.Path(sys.argv[1])
times = next((root / "player-screens").rglob("round5-motion-times.txt"))
start = float((root / "round5-record-start").read_text().strip())
recording = root / "player-round5-motion.mp4"
if not recording.is_file():
    raise SystemExit("Missing synthetic screen recording")
markers = dict(re.findall(r"^(round5-(?:speed-open|speed-close|skip-forward)) bootMs=(\d+)$",
                          times.read_text(), re.MULTILINE))
if len(markers) != 3:
    raise SystemExit("Missing synthetic action timestamps")
for name, boot_ms in markers.items():
    # The recording process starts just after the uptime sample. Include lead-in
    # frames to make its startup offset visible in the chronological sheet.
    offset = max(0.0, int(boot_ms) / 1000 - start - 0.6)
    output = times.parent / f"round5-frames-{name.removeprefix('round5-')}.png"
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-ss", f"{offset:.3f}",
                    "-i", str(recording), "-t", "1.25", "-vf",
                    "fps=20,scale=320:-2,tile=5x5", "-frames:v", "1", str(output)], check=True)
    if not output.is_file():
        raise SystemExit(f"No recorded frames for {name}")
    print(f"{name}: recording offset {offset:.3f}s, chronological 20 Hz contact sheet")
