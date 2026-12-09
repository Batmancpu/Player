#!/usr/bin/env bash
# Owned synthetic test media only; no production or user assets.
set -euo pipefail
out=${1:?Usage: generate_ci_fixtures.sh OUTPUT_DIRECTORY}
mkdir -p "$out"
command -v ffmpeg >/dev/null
command -v ffprobe >/dev/null
# Maintainer-only generator; routine CI stages the reviewed archive instead.
# A short repeated 440 Hz AAC tone keeps the test archive small while exercising
# the same real H.264 video and selectable AAC audio track for 30 seconds.
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
timeout 60 ffmpeg -nostdin -hide_banner -loglevel error -y -f lavfi \
  -i sine=frequency=440:sample_rate=44100 -t 0.25 -c:a aac -b:a 32k "$tmp/tone.m4a"
timeout 60 ffmpeg -nostdin -hide_banner -loglevel error -y -f lavfi -i color=c=0x31415a:s=320x180:r=24 \
  -stream_loop -1 -i "$tmp/tone.m4a" -t 30 -map 0:v:0 -map 1:a:0 \
  -c:v libx264 -preset ultrafast -profile:v baseline -pix_fmt yuv420p \
  -c:a copy -movflags +faststart "$out/synthetic-video.mp4"
timeout 60 ffmpeg -nostdin -hide_banner -loglevel error -y -f lavfi -i color=c=0x31415a:s=320x180:r=12 \
  -t 4 -an -c:v mpeg4 -vtag XVID -q:v 5 "$out/synthetic-xvid.avi"
timeout 60 ffmpeg -nostdin -hide_banner -loglevel error -y -f lavfi -i color=c=red:s=320x180:r=24:d=10 \
  -f lavfi -i color=c=blue:s=320x180:r=24:d=4 \
  -filter_complex '[0:v][1:v]concat=n=2:v=1:a=0,drawbox=x=iw/2-8:y=0:w=2:h=ih:color=white:t=fill' \
  -c:v libx264 -preset ultrafast -profile:v baseline -pix_fmt yuv420p -movflags +faststart "$out/synthetic-glass-colors.mp4"
python3 - "$out" <<'PY'
import json
import pathlib
import subprocess
import sys

root = pathlib.Path(sys.argv[1])
for name, codec, duration, audio in (
    ("synthetic-video.mp4", "h264", 30, "aac"),
    ("synthetic-xvid.avi", "mpeg4", 4, None),
    ("synthetic-glass-colors.mp4", "h264", 14, None),
):
    report = json.loads(subprocess.check_output([
        "ffprobe", "-v", "error", "-show_streams", "-show_format", "-of", "json", str(root / name),
    ]))
    video = [s for s in report["streams"] if s["codec_type"] == "video"]
    sound = [s["codec_name"] for s in report["streams"] if s["codec_type"] == "audio"]
    if (len(video) != 1 or video[0]["codec_name"] != codec or
            (video[0]["width"], video[0]["height"]) != (320, 180) or
            abs(float(report["format"]["duration"]) - duration) > .2 or
            sound != ([audio] if audio else [])):
        raise SystemExit(f"Unexpected synthetic fixture properties: {name}")
    if name.endswith(".avi") and video[0].get("codec_tag_string") != "XVID":
        raise SystemExit("Xvid fixture lost its XVID tag")
    print(f"Verified {name}: {codec}, {duration}s, audio={audio}")
PY
(cd "$out" && sha256sum synthetic-video.mp4 synthetic-xvid.avi synthetic-glass-colors.mp4 > SHA256SUMS)
