#!/usr/bin/env python3
"""Build the `meters` fixture (G13 walk / S51) through MPS MCP.

usage: build_meters.py <step> <log-file> [<out-json>]
steps: modules | samples | check | dump

Assumes ~/MPSProjects/mcp-study/build/meters is synthesized and open in MPS.
Uses the Logged client of build_fixture.py (same directory).
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged, n  # noqa: E402

PROJ = Path.home() / "MPSProjects/mcp-study/build/meters"
NAMED = "jetbrains.mps.lang.core.structure.INamedConcept"
M = "mcp.study.meters"
B = "mcp.study.meters.billing"
SANDBOX = "mcp.study.meters.sandbox"


def bucket(u, ver=0, n=16):
    """Bucket of MigrationScriptReference(lang, ver) in a default-capacity java.util.HashMap."""
    import uuid
    v = uuid.UUID(u).int
    hilo = (v >> 64) ^ (v & ((1 << 64) - 1))
    h = (((hilo >> 32) ^ hilo) + 31 * ver) & 0xffffffff
    return (h ^ (h >> 16)) & (n - 1)


def modules(call):
    m = call("mps_mcp_create_module", {"type": "language", "name": M,
                                       "directory": str(PROJ / "languages" / M), "withSandbox": True})
    ms = next(x["reference"] for x in m["data"]["models"] if x["aspect"] == "structure")
    me = next(x["reference"] for x in m["data"]["models"] if x["aspect"] == "editor")
    c = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": json.dumps({
        "structureModelRef": ms, "make": True, "conceptsJson": [
            {"name": "Site", "rootable": True, "conceptAlias": "site", "implements": [NAMED],
             "children": [{"role": "meters", "target": "Meter", "multiple": True, "optional": True}]},
            {"name": "Meter", "abstract": True, "implements": [NAMED]},
            {"name": "PowerMeter", "extends": "Meter", "conceptAlias": "power meter",
             "properties": [{"name": "reading", "type": "integer"}, {"name": "phases", "type": "integer"}]},
            {"name": "WaterMeter", "extends": "Meter", "conceptAlias": "water meter",
             "properties": [{"name": "reading", "type": "integer"}]},
        ]})})
    assert c["data"].get("makeStatus") == "success", c
    for e in ("Site", "PowerMeter", "WaterMeter"):
        call("mps_mcp_scaffold_editor", {"conceptRef": f"{M}.structure.{e}", "modelReference": me})
    call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [M], "rebuild": True})})

    # The billing language's id must come first in MPS's HashMap order of pending scripts
    # (MigrationScriptCollector.myGroupedByScript), so that without an `execute after` the billing
    # script runs before the meters move. Recreate the module until it does.
    mb = bucket(m["data"]["reference"].split("(")[0])
    for attempt in range(12):
        b = call("mps_mcp_create_module", {"type": "language", "name": B, "directory": str(PROJ / "languages" / B)})
        bb = bucket(b["data"]["reference"].split("(")[0])
        print("billing", b["data"]["reference"], "bucket", bb, "meters bucket", mb)
        if bb < mb:
            break
        call("mps_mcp_update_module", {"operation": "DELETE", "moduleName": b["data"]["reference"], "deleteFiles": True})
    else:
        raise SystemExit("no billing id ordered before meters")
    bs = next(x["reference"] for x in b["data"]["models"] if x["aspect"] == "structure")
    be = next(x["reference"] for x in b["data"]["models"] if x["aspect"] == "editor")
    c = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": json.dumps({
        "structureModelRef": bs, "make": True, "conceptsJson": [
            {"name": "Bill", "rootable": True, "conceptAlias": "bill", "implements": [NAMED],
             "properties": [{"name": "rate", "type": "integer"}],
             "references": [{"role": "meter", "target": f"{M}.structure.Meter", "optional": False}]},
        ]})})
    assert c["data"].get("makeStatus") == "success", c
    call("mps_mcp_scaffold_editor", {"conceptRef": f"{B}.structure.Bill", "modelReference": be})
    call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [M, B], "rebuild": True})})


def samples(call):
    call("mps_mcp_model_used_language", {"operation": "ADD", "modelReference": SANDBOX, "kind": "language",
                                         "usedLanguage": B})
    s = lambda x: f"{M}.structure.{x}"  # noqa: E731
    pm = lambda nm, r, ph: n(s("PowerMeter"), {"name": nm, "reading": r, "phases": ph})  # noqa: E731
    wm = lambda nm, r: n(s("WaterMeter"), {"name": nm, "reading": r})  # noqa: E731
    bill = lambda nm, meter, rate: n(f"{B}.structure.Bill", {"name": nm, "rate": rate}, {"meter": meter})  # noqa: E731
    roots = [
        n(s("Site"), {"name": "North"}, None, {"meters": [pm("P-1", 1200, 3), wm("W-1", 340)]}),
        n(s("Site"), {"name": "South"}, None, {"meters": [pm("P-2", 75, 1), wm("W-2", 18)]}),
        bill("B-1", "P-1", 30), bill("B-2", "W-1", 4), bill("B-3", "P-2", 28),
    ]
    ins = call("mps_mcp_insert_root_node_from_json", {"modelReference": SANDBOX, "json": json.dumps(roots),
                                                      "responseDetail": "summary"})
    assert not ins["data"].get("fixReferences", {}).get("stillBroken"), ins


def check(call):
    for target in (SANDBOX, M, B):
        r = call("mps_mcp_check_root_node_problems", {"nodeReference": target, "perRoot": True})
        print(target, json.dumps(r["data"])[:600])


def dump(call, out):
    res = {}
    res["details"] = call("mps_mcp_get_concept_details", {"languageRefs": json.dumps([M, B]), "detail": "shape",
                                                          "maxInlineBytes": 200000})["data"]
    res["structure"] = call("mps_mcp_get_project_structure", {"includeModels": True, "includeDependencies": True,
                                                              "maxInlineBytes": 400000})["data"]
    res["sandbox"] = call("mps_mcp_get_compact_project_structure", {"startingPoint": SANDBOX,
                                                                    "maxInlineBytes": 100000})["data"]
    Path(out).write_text(json.dumps(res, indent=1))


if __name__ == "__main__":
    step, log = sys.argv[1], sys.argv[2]
    call = Logged(log, PROJ)
    {"modules": modules, "samples": samples, "check": check}.get(step, lambda c: dump(c, sys.argv[3]))(call)
