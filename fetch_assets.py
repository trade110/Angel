"""Restore public dependencies for a lightweight Git checkout. Reject changed downloads."""
from pathlib import Path
import hashlib, io, json, urllib.request, wave
base = Path(__file__).resolve().parent
for filename, (url, checksum) in json.loads((base / 'assets.lock.json').read_text()).items():
    path = base / filename
    if path.exists():
        data = path.read_bytes()
    else:
        with urllib.request.urlopen(url, timeout=180) as response:
            data = response.read()
        if path.suffix == '.pcm':
            with wave.open(io.BytesIO(data)) as audio:
                data = audio.readframes(audio.getnframes())
    if hashlib.sha256(data).hexdigest() != checksum:
        raise SystemExit('Checksum mismatch: ' + filename)
    if not path.exists():
        path.parent.mkdir(exist_ok=True, parents=True)
        path.write_bytes(data)
    print('Verified', filename)

# Check uncompressed files rather than archive timestamps or ZIP compression.
import tarfile, zipfile, tempfile
def voice_digest(path):
    h = hashlib.sha256()
    with zipfile.ZipFile(path) as archive:
        for name in sorted(n for n in archive.namelist() if not n.endswith('/')):
            h.update(name.encode() + b'\0' + hashlib.sha256(archive.read(name)).digest())
    return h.hexdigest()

for filename, (url, checksum) in json.loads((base / 'voices.lock.json').read_text()).items():
    path = base / filename
    if not path.exists():
        with tempfile.TemporaryDirectory(dir=path.parent) as tmp:
            stage = Path(tmp) / 'voice.zip'
            with urllib.request.urlopen(url, timeout=300) as src, tarfile.open(fileobj=src, mode='r|bz2') as tar, zipfile.ZipFile(stage, 'w', zipfile.ZIP_DEFLATED) as dst:
                for member in tar:
                    if not member.isfile():
                        continue
                    name = Path(member.name)
                    if name.is_absolute() or '..' in name.parts or member.size > 150000000:
                        raise ValueError('Unexpected voice archive entry')
                    dst.writestr(name.as_posix(), tar.extractfile(member).read())
            if voice_digest(stage) != checksum:
                raise SystemExit('Unexpected upstream voice contents: ' + filename)
            stage.replace(path)
    if voice_digest(path) != checksum:
        raise SystemExit('Voice mismatch: ' + filename)
    print('Verified', filename)
