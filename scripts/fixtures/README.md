# Synthetic Android test media

The archive contains only original programmatically generated color patterns and a 440 Hz tone. It is not production or user media. Routine CI reads it offline; it is copied only into androidTest assets, not an application source set. The fixed archive and per-file hashes in stage_ci_fixtures.py are the reviewed fixture identity, not a cache key.

Generation: install a trusted FFmpeg with libx264, native AAC and MPEG-4 encoders and ffprobe on a maintainer machine. Run bash scripts/generate_ci_fixtures.sh OUTPUT_DIRECTORY. The 30s H.264 baseline fixture uses a repeated short 440 Hz AAC tone to keep the repository archive compact; XVID is video-only and the glass fixture changes from red to blue with a white stripe. The generator validates stream metadata. Decode each file with ffmpeg -v error -xerror -i FILE -f null - and review frame colors before changing the fixture.

Repack from the output directory:
    tar --sort=name --mtime=@0 --owner=0 --group=0 --numeric-owner -cf - SHA256SUMS synthetic-video.mp4 synthetic-xvid.avi synthetic-glass-colors.mp4 | xz -9 > android-media.tar.xz

Update the archive and reviewed hashes together in one commit; FFmpeg versions may produce different valid bytes. Verify the staging and Android playback tests. No CI job needs to install a host encoder.
