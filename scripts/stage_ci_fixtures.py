"""Stage immutable, repository-owned synthetic Android test media, offline."""
import argparse
import hashlib
import io
from pathlib import Path
import tarfile

ARCHIVE = Path(__file__).resolve().parent / "fixtures" / "android-media.tar.xz"
ARCHIVE_SHA256 = "c751f5d8817cdae4a06b31c6fccb0b877f86d2cf3890346c2d3f942abbb91343"
EXPECTED = {
    "synthetic-video.mp4": "ed5fe86e31fbd3a57000b4686eb8d7ff785847831e9be9cbaba9c15cfa6c59ae",
    "synthetic-xvid.avi": "d1bd2aa7430f146d7a4fc51f4815e30b7e5392fce1cd489eb1871da2e2b495d6",
    "synthetic-glass-colors.mp4": "ee168ab52f44f6aa1327a890e3915a532c2fcd5e7a4461f766c38734d9da13d5",
}
MAX_BYTES = 1024 * 1024


def stage(output: Path, archive: Path = ARCHIVE) -> None:
    """Verify all bytes and the exact inventory before writing any files."""
    if archive.stat().st_size > MAX_BYTES:
        raise ValueError("Synthetic fixture archive exceeds size limit")
    encoded = archive.read_bytes()
    if hashlib.sha256(encoded).hexdigest() != ARCHIVE_SHA256:
        raise ValueError("Synthetic fixture archive SHA-256 mismatch")
    manifest = "".join(f"{digest}  {name}\n" for name, digest in EXPECTED.items()).encode("ascii")
    payload = {}
    with tarfile.open(fileobj=io.BytesIO(encoded), mode="r:xz") as bundle:
        members = bundle.getmembers()
        if len(members) != len(EXPECTED) + 1 or {m.name for m in members} != set(EXPECTED) | {"SHA256SUMS"}:
            raise ValueError("Unexpected synthetic fixture inventory")
        for member in members:
            if not member.isfile() or not 0 < member.size <= MAX_BYTES:
                raise ValueError(f"Invalid synthetic fixture member: {member.name}")
            with bundle.extractfile(member) as source:
                data = source.read(MAX_BYTES + 1)
            if len(data) != member.size:
                raise ValueError(f"Truncated synthetic fixture: {member.name}")
            if member.name == "SHA256SUMS":
                if data != manifest:
                    raise ValueError("Unexpected synthetic fixture manifest")
            elif hashlib.sha256(data).hexdigest() != EXPECTED[member.name]:
                raise ValueError(f"Synthetic fixture SHA-256 mismatch: {member.name}")
            payload[member.name] = data
    output.mkdir(parents=True, exist_ok=True)
    if any(output.iterdir()):
        raise ValueError("Synthetic fixture output directory must be empty")
    for name, data in payload.items():
        (output / name).write_bytes(data)
    print(f"Verified {len(EXPECTED)} repository-owned synthetic media fixtures")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    stage(parser.parse_args().output)
