#!/usr/bin/env python3
"""S58 criteria 1-3 (read-only): the facets of the four modules, the module list, `mcp.study.kitchen.tools`' dependencies,
used languages and models, every model's root count, and `PantryReport` as PLAIN TEXT, against `pins.json` next to this
file. Prints {"ok": bool, "mismatches": [...]} and exits 0 when ok, 1 otherwise.

usage: MPS_MCP_URL=<url> python3 -I structure_check.py <project-dir>
"""
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
STUDY = HERE.parents[2]
sys.path.insert(0, str(STUDY / "scripts"))
from tools_inventory import McpClient, env_url  # noqa: E402

TOOLS = "mcp.study.kitchen.tools"


def call(mcp, project, tool, args):
    res = mcp.call("tools/call", {"name": tool, "arguments": dict(args, projectPath=project)})
    text = next((c.get("text", "") for c in res.get("content", []) if c.get("type") == "text"), "")
    env = json.loads(text)
    data = env.get("data")
    if isinstance(data, str) and data.startswith("/") and "\n" not in data and Path(data).is_file():
        loaded = json.loads(Path(data).read_text())
        env = loaded if isinstance(loaded, dict) and "ok" in loaded else dict(env, data=loaded)
    if not env.get("ok"):
        raise SystemExit(json.dumps({"ok": False, "error": f"{tool}: {text[:800]}"}))
    return env["data"]


def canon(memento):
    return {"properties": memento.get("properties", {}),
            "children": sorted(memento.get("children", []), key=lambda c: json.dumps(c, sort_keys=True))}


def strip(entries):
    return [{k: e[k] for k in ("reference", "scope", "reexport", "version") if k in e} for e in entries]


def main(project):
    pins = json.loads((HERE / "pins.json").read_text())
    mcp = McpClient(env_url(), timeout=300)
    mcp.initialize()
    bad = []
    for module, expected in pins["expectedFacets"].items():
        d = call(mcp, project, "mps_mcp_get_module_facets", {"moduleName": module})
        persisted = [{"type": f["type"], "memento": canon(f["memento"])} for f in d["persistedFacets"]]
        if sorted(persisted, key=lambda f: f["type"]) != sorted(expected, key=lambda f: f["type"]):
            bad.append({"criterion": 1 if module == TOOLS else 2, "module": module, "persistedFacets": persisted})
        active = {f["type"]: canon(f["stateMemento"]) for f in d["activeFacets"]}
        if any(active.get(f["type"]) != f["memento"] for f in expected) or set(active) != {f["type"] for f in expected}:
            bad.append({"criterion": 1 if module == TOOLS else 2, "module": module, "activeFacets": active})
        if d["discrepancies"]:
            bad.append({"criterion": 1 if module == TOOLS else 2, "module": module, "discrepancies": d["discrepancies"]})
    struct = call(mcp, project, "mps_mcp_get_project_structure",
                  {"includeModels": True, "includeDependencies": True, "maxInlineBytes": 400000})
    mods = {m["name"]: m for m in struct["modules"]}
    if sorted(mods) != sorted(pins["modules"]):
        bad.append({"criterion": 2, "modules": sorted(mods)})
    for name, pin in pins["modules"].items():
        m = mods.get(name)
        if m is None:
            continue
        got = {"reference": m["reference"], "models": sorted(x["name"] for x in m.get("models", [])),
               "dependencies": strip(m.get("dependencies", [])), "usedLanguages": strip(m.get("usedLanguages", [])),
               "usedDevkits": strip(m.get("usedDevkits", []))}
        for key, value in got.items():
            same = (sorted(json.dumps(v, sort_keys=True) for v in value) == sorted(json.dumps(v, sort_keys=True) for v in pin[key])
                    if isinstance(value, list) else value == pin[key])
            if not same:
                bad.append({"criterion": 2, "module": name, key: value, "pinned": pin[key]})
    roots = call(mcp, project, "mps_mcp_get_project_structure",
                 {"includeModels": True, "includeRootNodes": True, "nodeDetail": "names", "maxInlineBytes": 400000})
    counts = {mm["name"]: len(mm.get("rootNodes", [])) for m in roots["modules"] for mm in m.get("models", [])}
    if counts != pins["rootCounts"]:
        bad.append({"criterion": 3, "rootCounts": counts})
    text = call(mcp, project, "mps_mcp_print_node", {"nodeReference": pins["pantryReport"]["reference"],
                                                     "format": "PLAIN TEXT"})
    if text != pins["pantryReport"]["text"]:
        bad.append({"criterion": 3, "pantryReport": text})
    class_file = Path(project) / pins["classFile"]
    print(json.dumps({"ok": not bad, "mismatches": bad,
                      "classFile": {"path": str(class_file), "exists": class_file.is_file(),
                                    "mtime": class_file.stat().st_mtime if class_file.is_file() else None}}, indent=1))
    return 0 if not bad else 1


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    sys.exit(main(sys.argv[1]))
