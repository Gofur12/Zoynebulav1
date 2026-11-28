#!/usr/bin/env python3
"""
Fills gradle.properties with the REAL latest Fabric versions for the target Minecraft version,
queried from the official Fabric metadata. Used by the GitHub Actions build so nobody has to guess
version numbers. Usage: python3 tools/resolve_versions.py [minecraft_version]
"""
import json
import re
import sys
import urllib.request

MC = sys.argv[1] if len(sys.argv) > 1 else "1.21.11"
PROPS = "gradle.properties"


def get(url):
    with urllib.request.urlopen(url, timeout=30) as r:
        return r.read().decode("utf-8")


def latest_yarn(text):
    return json.loads(text)[0]["version"]


def latest_loader(text):
    items = json.loads(text)
    for it in items:
        if it.get("stable"):
            return it["version"]
    return items[0]["version"]


def latest_fabric_api(xml, mc):
    versions = re.findall(r"<version>([^<]+)</version>", xml)
    matching = [v for v in versions if v.endswith("+" + mc)]
    if not matching:
        raise SystemExit(f"No Fabric API build found for Minecraft {mc}")
    return matching[-1]


def latest_loom(xml):
    m = re.search(r"<latest>([^<]+)</latest>", xml) or re.search(r"<release>([^<]+)</release>", xml)
    if not m:
        raise SystemExit("Could not read Loom version")
    return m.group(1)


def set_prop(text, key, value):
    pattern = re.compile(rf"^{re.escape(key)}=.*$", re.M)
    line = f"{key}={value}"
    return pattern.sub(line, text) if pattern.search(text) else text + "\n" + line + "\n"


def main():
    yarn = latest_yarn(get(f"https://meta.fabricmc.net/v2/versions/yarn/{MC}"))
    loader = latest_loader(get("https://meta.fabricmc.net/v2/versions/loader"))
    api = latest_fabric_api(get("https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml"), MC)
    loom = latest_loom(get("https://maven.fabricmc.net/net/fabricmc/fabric-loom/maven-metadata.xml"))
    text = open(PROPS, encoding="utf-8").read()
    for k, v in (("minecraft_version", MC), ("yarn_mappings", yarn), ("loader_version", loader),
                 ("fabric_version", api), ("loom_version", loom)):
        text = set_prop(text, k, v)
        print(f"{k}={v}")
    open(PROPS, "w", encoding="utf-8").write(text)


if __name__ == "__main__":
    main()
