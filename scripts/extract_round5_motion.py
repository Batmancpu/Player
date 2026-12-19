"""Extract synthetic motion sheets using visible test-only synchronization markers."""
import pathlib
import subprocess
import sys

root = pathlib.Path(sys.argv[1])
times = next((root / "player-screens").rglob("round5-motion-times.txt"))
recording = root / "player-round5-motion.mp4"
if not recording.is_file():
    raise SystemExit("Missing synthetic screen recording")

# Markers are 24 px squares at (12, 40) in the landscape test window.
# Read the recording at 30 Hz and detect their first appearance. The
# screenrecord process starts asynchronously, so host uptime is insufficient.
width, height = 160, 90
frame_size = width * height * 3
process = subprocess.Popen([
    "ffmpeg", "-v", "error", "-i", str(recording), "-vf",
    f"fps=30,scale={width}:{height}", "-pix_fmt", "rgb24", "-f", "rawvideo", "-"
], stdout=subprocess.PIPE)
found = {}
index = 0
try:
    while True:
        frame = process.stdout.read(frame_size)
        if not frame:
            break
        if len(frame) != frame_size:
            raise SystemExit("Incomplete recorded frame")
        counts = [0, 0, 0]
        for y in range(9, 22):
            for x in range(2, 12):
                p = (y * width + x) * 3
                r, g, b = frame[p:p+3]
                if r > 180 and g < 75 and b < 75:
                    counts[0] += 1
                elif r > 180 and g < 75 and b > 180:
                    counts[1] += 1
                elif r > 180 and g > 180 and b < 75:
                    counts[2] += 1
        for name, count in zip(("skip-forward", "speed-open", "speed-close"), counts):
            if count >= 8:
                found.setdefault(name, index / 30)
        index += 1
finally:
    process.stdout.close()
    if process.wait() != 0:
        raise SystemExit("Could not decode the recording")
if len(found) != 3:
    raise SystemExit(f"Missing recorded motion markers: {found}")
for name, at in found.items():
    offset = max(0.0, at - 0.25)
    output = times.parent / f"round5-frames-{name}.png"
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-ss", f"{offset:.3f}",
                    "-i", str(recording), "-t", "1.25", "-vf",
                    "fps=20,scale=320:-2,tile=5x5", "-frames:v", "1", str(output)], check=True)
    if not output.is_file():
        raise SystemExit(f"No recorded frames for {name}")
    print(f"{name}: optical marker {at:.3f}s, chronological 20 Hz sheet")
