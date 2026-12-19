#!/usr/bin/env python3
"""Download the jars this addon compiles against when they are not already in libs/."""

from __future__ import annotations

import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LIBS = ROOT / "libs"


def read_properties(path: Path) -> dict[str, str]:
    values: dict[str, str] = {}
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        values[key.strip()] = value.strip()
    return values


def cdn_url(file_id: int, filename: str) -> str:
    return f"https://edge.forgecdn.net/files/{file_id // 1000}/{file_id % 1000}/{filename}"


def download(file_id: str, filename: str) -> None:
    destination = LIBS / filename
    if destination.is_file() and destination.stat().st_size > 0:
        print(f"Already present: {destination.name}")
        return
    LIBS.mkdir(parents=True, exist_ok=True)
    url = cdn_url(int(file_id), filename)
    print(f"Downloading {filename}")
    request = urllib.request.Request(url, headers={"User-Agent": "PenchantAddonRelease/1.0"})
    with urllib.request.urlopen(request) as response:
        destination.write_bytes(response.read())
    if destination.stat().st_size == 0:
        raise SystemExit(f"Downloaded file is empty: {destination}")


def main() -> None:
    props = read_properties(ROOT / "gradle.properties")
    minecraft = props["minecraft_version"]
    download(props["penchant_file"], f"penchant-neoforge-{props['penchant_version']}.jar")
    download(props["apothic_file"], f"ApothicEnchanting-{minecraft}-{props['apothic_version']}.jar")
    download(props["attributes_file"], f"ApothicAttributes-{props['apothic_attributes_version']}.jar")
    download(props["placebo_file"], f"Placebo-{props['placebo_version']}.jar")


if __name__ == "__main__":
    main()
