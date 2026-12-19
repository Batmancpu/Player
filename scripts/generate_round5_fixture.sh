#!/usr/bin/env bash
# Original synthetic footage, for Android instrumentation only.
set -euo pipefail
output="${1:-app/src/androidTest/assets/round5-transport-grid.mp4}"
temporary=$(mktemp --suffix=.mp4)
trap 'rm -f "$temporary"' EXIT
font=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf
test -f "$font"
ffmpeg -nostdin -hide_banner -loglevel error -y \
  -f lavfi -i "color=c=0x487e83:s=480x270:r=15:d=100,drawgrid=w=24:h=24:t=2:c=white@0.8,scroll=horizontal=0.10:vertical=0.06" \
  -f lavfi -i "sine=frequency=440:sample_rate=44100:duration=100" \
  -f lavfi -i "sine=frequency=660:sample_rate=44100:duration=100" \
  -filter_complex "[0:v]drawbox=x=0:y=0:w=80:h=270:color=black:t=fill,drawbox=x=400:y=0:w=80:h=270:color=white:t=fill,drawbox=x=100:y=170:w=120:h=32:color=0xc38e70:t=fill,drawtext=fontfile=$font:text='%{pts\\:hms}':fontcolor=white:fontsize=20:x=100:y=20:box=1:boxcolor=black@0.6,drawtext=fontfile=$font:text='Grid 24 px':fontcolor=white:fontsize=10:x=100:y=50[v]" \
  -map '[v]' -map 1:a -map 2:a -t 100 -c:v libx264 -preset veryfast -crf 28 -pix_fmt yuv420p -threads 2 \
  -c:a aac -b:a 16k -metadata:s:a:0 language=eng -metadata:s:a:1 language=fra \
  -disposition:a:0 default -disposition:a:1 0 -movflags +faststart "$temporary"
ffmpeg -nostdin -hide_banner -loglevel error -y -i "$temporary" \
  -f srt -i scripts/round5-fixture-captions.srt -f ffmetadata -i scripts/round5-fixture-chapters.txt \
  -map 0:v -map 0:a -map 1:s -map_metadata 2 -map_chapters 2 -c copy -c:s mov_text \
  -metadata:s:s:0 language=eng -bsf:v 'h264_metadata=colour_primaries=1:transfer_characteristics=1:matrix_coefficients=1' \
  -color_primaries bt709 -color_trc bt709 -colorspace bt709 -movflags +faststart "$output"
