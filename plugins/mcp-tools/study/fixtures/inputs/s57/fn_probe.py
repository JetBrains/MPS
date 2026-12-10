#!/usr/bin/env python3
"""Walk probe: every Budget entry's type and the Budget problems with where they sit; IS_SUBTYPE pairs.
usage: MPS_MCP_URL=... fn_probe.py <project-dir>"""
import json, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged  # noqa: E402

BUDGET = "r:92b6d74a-13bd-4645-ad24-5618d62b7496(mcp.study.calc.sandbox)/1767126669939088619"
C = "mcp.study.calc.structure."


def main():
    call = Logged("/dev/null", sys.argv[1])
    b = call("mps_mcp_print_node", {"nodeReference": BUDGET, "format": "JSON", "deep": False, "maxInlineBytes": 200000})["data"]
    entries = next(c for c in b["children"] if c["role"] == "entries")["children"]
    for e in entries:
        r = call("mps_mcp_query_nodes", {"operation": "GET_TYPE", "parameters": json.dumps({"nodeReference": e["reference"]})})
        t = r.get("data")
        print(f"{e.get('name', '?'):10} {t['presentation'] if t else None}{' (vars)' if t and t.get('hasTypeVariables') else ''}")
    rep = call("mps_mcp_check_root_node_problems", {"nodeReference": BUDGET, "maxInlineBytes": 400000})["data"]
    def where(n, path):
        out = []
        for p in n.get("problems", []):
            out.append((path, p["message"]))
        for k in ("properties", "references", "children"):
            for f in n.get(k, []):
                for p in f.get("problems", []):
                    out.append((path + f"[{k}:{f.get('name') or f.get('role')}]", p["message"]))
                for c in f.get("nodes", []) or []:
                    out += where(c, path + "/" + (c.get("name") or "?"))
        return out
    if isinstance(rep, list):
        for n in rep:
            for path, m in where(n, f"{n['concept']}#{n['reference'].split('/')[-1]}({n.get('name')})"):
                print("  ", path, "|", m)
    else:
        print(rep)
    j = lambda *a: {"blueprint": {"concept": "jetbrains.mps.lang.typesystem.structure.JoinType",
                                  "children": [{"role": "argument", "nodes": [{"concept": C + x} for x in a]}]}}
    t = lambda x: {"typeConceptRef": C + x}
    for sub, sup, label in [(t("BoolType"), j("DecType", "HoursType"), "Bool:<join(Dec|Hours)"),
                            (t("IntType"), j("DecType", "HoursType"), "Int:<join(Dec|Hours)"),
                            (t("HoursType"), j("DecType", "HoursType"), "Hours:<join(Dec|Hours)"),
                            (t("IntType"), t("DecType"), "Int:<Dec"),
                            (t("RangeType"), {"blueprint": {"concept": C + "ListType", "children": [{"role": "elementType", "nodes": [{"concept": C + "DecType"}]}]}}, "Range:<List<Dec>")]:
        r = call("mps_mcp_query_types", {"operation": "IS_SUBTYPE", "parameters": json.dumps({"sub": sub, "super": sup})})
        d = r.get("data") or r
        print(f"{label:26}", {k: d.get(k) for k in ("isSubtype", "isStrongSubtype", "isComparable")} if isinstance(d, dict) else d)
    r = call("mps_mcp_query_types", {"operation": "COERCE", "parameters": json.dumps({"type": t("RangeType"), "conceptRef": C + "ListType"})})
    print("COERCE Range->ListType", (r.get("data") or {}).get("coerced", {}) and r["data"]["coerced"].get("presentation"))
    r = call("mps_mcp_query_types", {"operation": "COMMON_SUPERTYPE", "parameters": json.dumps({"types": [t("IntType"), t("DecType")]})})
    print("COMMON_SUPERTYPE Int,Dec", [x.get("presentation") for x in (r.get("data") or {}).get("result", [])])


if __name__ == "__main__":
    main()
