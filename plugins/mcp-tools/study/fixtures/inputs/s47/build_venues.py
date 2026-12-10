#!/usr/bin/env python3
"""Build the `venues` fixture (G6 / S47) through MPS MCP, logging every call.

usage: MPS_MCP_URL=... build_venues.py <log-file> <phase>
phase: modules | concepts | imports | check | dump
Assumes <BUILD>/venues is synthesized and open in MPS alone.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged, BUILD, NAMED  # noqa: E402

PROJ = BUILD / "venues"
V, O, S, F = "mcp.study.venues", "mcp.study.venues.outdoor", "mcp.study.signage", "mcp.study.venues.festival"


def lang_dir(name):
    return str(PROJ / "languages" / name)


def main():
    log, phase = sys.argv[1], sys.argv[2]
    call = Logged(log, PROJ)
    if phase == "modules":
        for name in (V, O, S, F):
            r = call("mps_mcp_create_module", {"type": "language", "name": name, "directory": lang_dir(name)})
            print(name, json.dumps(r["data"].get("models"))[:400])
        print(call("mps_mcp_module_dependency", {"operation": "ADD", "moduleName": O, "targetModule": V, "scope": "Extends"}))
        print(call("mps_mcp_module_dependency", {"operation": "ADD", "moduleName": F, "targetModule": O, "scope": "Extends"}))
        print(call("mps_mcp_module_dependency", {"operation": "ADD", "moduleName": S, "targetModule": V, "scope": "Default"}))
        print(call("mps_mcp_module_dependency", {"operation": "ADD", "moduleName": F, "targetModule": S, "scope": "Default"}))
    elif phase == "concepts":
        steps = [
            (V, [
                {"name": "Venue", "rootable": True, "conceptAlias": "venue", "implements": [NAMED],
                 "children": [{"role": "spaces", "target": "Space", "multiple": True, "optional": True},
                              {"role": "entrances", "target": "Entrance", "multiple": True, "optional": True}]},
                {"name": "Space", "abstract": True, "implements": [NAMED, "ICapacity"]},
                {"name": "Hall", "extends": "Space", "conceptAlias": "hall"},
                {"name": "Stage", "extends": "Space", "conceptAlias": "stage"},
                {"name": "Entrance", "conceptAlias": "entrance", "implements": [NAMED]},
            ], [
                {"name": "ICapacity", "properties": [{"name": "seats", "type": "integer"}]},
            ]),
            (O, [
                {"name": "OpenAirSpace", "abstract": True, "extends": f"{V}.structure.Space",
                 "implements": ["IWeatherExposed"]},
                {"name": "Lawn", "extends": "OpenAirSpace", "conceptAlias": "lawn"},
                {"name": "Tent", "extends": "OpenAirSpace", "conceptAlias": "tent",
                 "properties": [{"name": "poles", "type": "integer"}]},
            ], [
                {"name": "IWeatherExposed", "properties": [{"name": "rainPlan", "type": "string"}]},
            ]),
            (S, [
                {"name": "Banner", "conceptAlias": "banner", "implements": [NAMED, "ILit"]},
                {"name": "SignedEntrance", "extends": f"{V}.structure.Entrance", "conceptAlias": "signed entrance",
                 "properties": [{"name": "sign", "type": "string"}]},
            ], [
                {"name": "IPowered", "properties": [{"name": "watts", "type": "integer"}]},
                {"name": "ILit", "extendedInterfaces": ["IPowered"], "properties": [{"name": "lumens", "type": "integer"}]},
            ]),
            (F, [
                {"name": "Festival", "rootable": True, "conceptAlias": "festival", "extends": f"{V}.structure.Venue",
                 "children": [{"role": "lighting", "target": f"{S}.structure.ILit", "multiple": True, "optional": True}]},
                {"name": "Camp", "extends": f"{O}.structure.Tent", "conceptAlias": "camp",
                 "implements": [f"{S}.structure.ILit"],
                 "properties": [{"name": "pitches", "type": "integer"}]},
            ], []),
        ]
        for lang, concepts, interfaces in steps:
            params = {"structureModelRef": f"{lang}.structure", "make": True, "conceptsJson": concepts}
            if interfaces:
                params["interfaceConceptsJson"] = interfaces
            r = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": json.dumps(params)})
            print(lang, json.dumps(r)[:1200])
    elif phase == "imports":
        for src, targets in ((O, [V]), (S, [V]), (F, [V, O, S])):
            r = call("mps_mcp_model_dependency", {"operation": "ADD", "modelReference": f"{src}.structure",
                                                  "targetModels": json.dumps([f"{t}.structure" for t in targets])})
            print(src, r)
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps(
            {"modules": [V, O, S, F], "rebuild": True})})
        print("make", json.dumps(r)[:600])
    elif phase == "check":
        for lang in (V, O, S, F):
            r = call("mps_mcp_check_root_node_problems", {"nodeReference": lang, "perRoot": True}, must=False)
            print(lang, json.dumps(r)[:2500])
            r = call("mps_mcp_get_project_structure", {"startingPoint": lang, "includeDependencies": True}, must=False)
            d = r.get("data", {})
            print("   extended:", d.get("extendedLanguages"), "deps:", [(x["name"], x["scope"]) for x in d.get("dependencies", [])])


def dump(out):
    """Save full check and structure outputs (the log keeps only 300 chars per call)."""
    call = Logged("/dev/null", PROJ)
    res = {}
    for lang in (V, O, S, F):
        res[lang] = {
            "moduleCheck": call("mps_mcp_check_root_node_problems", {"nodeReference": lang}, must=False),
            "moduleCheckPerRoot": call("mps_mcp_check_root_node_problems", {"nodeReference": lang, "perRoot": True}, must=False),
            "structureModelCheck": call("mps_mcp_check_root_node_problems", {"nodeReference": f"{lang}.structure"}, must=False),
        }
    res["languages"] = call("mps_mcp_get_project_structure", {"moduleKind": "Language", "includeDependencies": True})
    Path(out).write_text(json.dumps(res, indent=1))


if __name__ == "__main__":
    if sys.argv[2] == "dump":
        dump(sys.argv[3])
        sys.exit(0)
    main()
