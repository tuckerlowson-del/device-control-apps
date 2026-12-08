from pathlib import Path
import json
root = Path(__file__).resolve().parent
manifest = json.loads((root / "source-parts/manifest.json").read_text(encoding="utf-8"))
for dest, parts in manifest.items():
    target = root / dest
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text("".join((root / part).read_text(encoding="utf-8") for part in parts), encoding="utf-8")
    print("Restored", dest)
