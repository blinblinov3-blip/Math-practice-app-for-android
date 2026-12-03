#!/usr/bin/env python3
"""
Builds the bundled Eedi misconception subset for the pilot lesson.

Input: the Learning Commons Knowledge Graph JSONL export (v1.17.0), which includes the "Eedi Misconceptions Graph v1.0"
(c) 2026 Eedi Ltd., CC BY 4.0. Pass the folder holding pre-extracted eedi_nodes.json / eedi_hinders.json (built from
nodes.jsonl / rels.jsonl: Misconception and Construct nodes, and "hinders" relationships).

Only misconceptions referenced by the lesson's content pool ("eedi" in a step's misconceptions) are bundled, each
with the constructs it hinders. Usage: python3 tools/course/build_eedi_subset.py /tmp/integ
"""
import glob, json, os, sys

SRC = sys.argv[1] if len(sys.argv) > 1 else "/tmp/integ"
POOL = "app/src/main/assets/course/im-g6/lessons/6.1.1/content-pool"
OUT = "app/src/main/assets/course/im-g6/misconceptions/eedi_subset.json"

ids = set()
for path in glob.glob(os.path.join(POOL, "*", "steps", "*", "*.json")):
    for m in json.load(open(path)).get("misconceptions", []):
        if m.get("eedi"):
            ids.add(m["eedi"])

nodes = json.load(open(os.path.join(SRC, "eedi_nodes.json")))
hinders = json.load(open(os.path.join(SRC, "eedi_hinders.json")))
by_pub = {v["publisherIdentifier"]: v for v in nodes["mis"].values()}
cons = nodes["con"]
missing = sorted(ids - by_pub.keys())
if missing:
    sys.exit(f"unknown Eedi misconception ids: {missing}")

# Constructs kept: the ones about this lesson's skills (area as covering, comparing areas, tiling, congruence).
KEYWORDS = ("area", "tessellat", "congruen", "unit of area", "rectilinear")
def RELEVANT(desc):
    d = desc.lower()
    return any(k in d for k in KEYWORDS) and "surface area" not in d and "circle" not in d and "cylinder" not in d \
        and "trapezium" not in d and "triangle" not in d and "parallelogram" not in d and "sector" not in d

index = {}
for rel in hinders:
    if rel.get("label") == "hinders":
        index.setdefault(rel["source_identifier"], []).append(rel["target_identifier"])

attribution = None
out = []
for pub in sorted(ids, key=int):
    m = by_pub[pub]
    attribution = m["attributionStatement"]
    constructs = [cons[cid] for cid in index.get(m["identifier"], []) if cid in cons and RELEVANT(cons[cid]["description"])]
    out.append({
        "identifier": m["identifier"], "publisherIdentifier": pub, "description": m["description"],
        "constructs": sorted(({"identifier": c["identifier"], "publisherIdentifier": c["publisherIdentifier"], "description": c["description"]}
                              for c in constructs), key=lambda c: int(c["publisherIdentifier"])),
    })

os.makedirs(os.path.dirname(OUT), exist_ok=True)
json.dump({
    "source": "Eedi Misconceptions Graph v1.0, via the Learning Commons Knowledge Graph v1.17.0",
    "license": "CC BY 4.0",
    "licenseUrl": "https://creativecommons.org/licenses/by/4.0/",
    "attribution": attribution,
    "changes": "Subset: only the misconceptions used by this lesson's feedback, each with the constructs it hinders that are about this lesson's skills (area, comparing areas, tiling, congruence). Descriptions unchanged.",
    "misconceptions": out,
}, open(OUT, "w"), ensure_ascii=False, indent=2)
print(f"wrote {len(out)} misconceptions ({sum(len(o['constructs']) for o in out)} construct links) to {OUT}")
