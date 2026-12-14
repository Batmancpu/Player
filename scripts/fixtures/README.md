# Synthetic Android test media

The archive contains only original programmatically generated color patterns and a 440 Hz tone. It is not production or user media. Routine CI reads it offline; it is copied only into androidTest assets, not an application source set. The fixed archive and per-file hashes in stage_ci_fixtures.py are the reviewed fixture identity, not a cache key.

Generation: install a trusted FFmpeg with libx264, native AAC and MPEG-4 encoders and ffprobe on a maintainer machine. Run bash scripts/generate_ci_fixtures.sh OUTPUT_DIRECTORY. The 30s H.264 baseline fixture uses a repeated short 440 Hz AAC tone to keep the repository archive compact; XVID is video-only and the glass fixture changes from red to blue with a white stripe. The generator validates stream metadata. Decode each file with ffmpeg -v error -xerror -i FILE -f null - and review frame colors before changing the fixture.

Repack from the output directory:
    tar --sort=name --mtime=@0 --owner=0 --group=0 --numeric-owner -cf - SHA256SUMS synthetic-video.mp4 synthetic-xvid.avi synthetic-glass-colors.mp4 | xz -9 > android-media.tar.xz

Update the archive and reviewed hashes together in one commit; FFmpeg versions may produce different valid bytes. Verify the staging and Android playback tests. No CI job needs to install a host encoder.

### C04 resume SDR proof (instrumentation asset)
Generate two seconds red then two seconds blue, synthetic and created without user media:
```sh
ffmpeg -f lavfi -i color=c=red:s=320x180:r=24:d=2 -f lavfi -i color=c=blue:s=320x180:r=24:d=2 \
  -filter_complex '[0:v][1:v]concat=n=2:v=1:a=0' -an -c:v libx264 -preset ultrafast \
  -profile:v baseline -pix_fmt yuv420p -g 24 -keyint_min 24 -sc_threshold 0 \
  -x264-params colorprim=bt709:transfer=bt709:colormatrix=bt709 -colorspace bt709 \
  -color_trc bt709 -color_primaries bt709 -color_range tv -movflags +faststart+write_colr \
  app/src/androidTest/assets/resume-sdr-proof.mp4
```
ffprobe must report 320×180 H.264, 4 seconds, BT.709 primaries, transfer and matrix. This asset is never included in production.

### E05 bilingual audio selection (instrumentation assets)

These four-second videos contain a synthetic slate and two mono AAC tones only: 440 Hz tagged English and 880 Hz tagged French. The second asset swaps actual stream order, with English still flagged as default. Nothing uses user media or an external service. Run these commands inside `app/src/androidTest/assets` with FFmpeg (verified using 7.1.6):

```sh
ffmpeg -nostdin -hide_banner -loglevel error -y -f lavfi -i color=c=0x31415a:s=320x180:r=24 -f lavfi -i sine=frequency=440:sample_rate=44100 -f lavfi -i sine=frequency=880:sample_rate=44100 -map 0:v:0 -map 1:a:0 -map 2:a:0 -t 4 -c:v libx264 -preset ultrafast -profile:v baseline -pix_fmt yuv420p -threads 1 -c:a aac -b:a 24k -metadata:s:a:0 language=eng -metadata:s:a:1 language=fra -disposition:a:0 default -disposition:a:1 0 -movflags +faststart synthetic-bilingual.mp4
ffmpeg -nostdin -hide_banner -loglevel error -y -i synthetic-bilingual.mp4 -map 0:v:0 -map 0:a:1 -map 0:a:0 -c copy -disposition:a:0 0 -disposition:a:1 default -movflags +faststart synthetic-bilingual-reordered.mp4
```

Verify with `ffprobe -v error -show_entries 'stream=index,codec_name,channels:stream_tags=language:stream_disposition=default' -of compact FILE`. Source SHA-256: `fd25ad6c120276cc2d9e17e254a18b02b306d4d6885973909837602703c0509d` (English then French); reordered: `dfb227366d8820a06aab9edc705c3498aa89306efd87683d9ef5b7004879477a` (French then English). These assets are never included in production.

### Owned English soundtrack role fixture

`app/src/androidTest/assets/synthetic-audio-role.mkv` contains a generated blue image and three quiet, synthetic AAC tones. Matroska title tags let the real player distinguish an English commentary default, a French main track, and a non-default English main track without copyrighted media. The checked-in fixture is 69,325 bytes, SHA-256 `6a404ac5434afdef9842c1d8ba620f9be7a4f9e11e7d41319afd529b6c822cee`. No tone measures acoustic or hardware output quality.

```sh
ffmpeg -nostdin -v error -y \
  -f lavfi -i 'color=c=0x28384e:s=320x180:r=24:d=5' \
  -f lavfi -i 'sine=frequency=260:sample_rate=48000:duration=5' \
  -f lavfi -i 'sine=frequency=360:sample_rate=48000:duration=5' \
  -f lavfi -i 'sine=frequency=440:sample_rate=48000:duration=5' \
  -map 0:v:0 -map 1:a:0 -map 2:a:0 -map 3:a:0 \
  -c:v libx264 -preset veryfast -crf 26 -pix_fmt yuv420p -c:a aac -b:a 32k \
  -metadata:s:a:0 language=eng -metadata:s:a:0 title='Director Commentary' -disposition:a:0 default \
  -metadata:s:a:1 language=fra -metadata:s:a:1 title='French Main Track' -disposition:a:1 0 \
  -metadata:s:a:2 language=eng -metadata:s:a:2 title='English Main Track' -disposition:a:2 0 \
  synthetic-audio-role.mkv
```
