#!/usr/bin/env python3
"""Walk discrimination: install one typesystem variant, then record the Budget check, the Cases check and the probe.

usage: MPS_MCP_URL=... CALC_PROJ=<walk copy with TypesTest> variants.py <variant>[+<variant>...] ...  (`ref` = the reference)
Needs build_fixture.py and calc_reference_ts.py next to it (copy them into ~/MPSProjects/mcp-study/build/, as for build_calc.py)."""
import json, subprocess, sys, os
sys.path.insert(0, os.environ.get("BUILD", os.path.expanduser("~/MPSProjects/mcp-study/build")))
from build_fixture import Logged
PROJ = os.environ["CALC_PROJ"]
B = os.path.dirname(os.path.abspath(__file__))
env = dict(os.environ, MPS_MCP_URL="http://localhost:64345/stream")
call = Logged("/dev/null", PROJ)
def msgs(model):
    d = call("mps_mcp_check_root_node_problems", {"nodeReference": model, "perRoot": True})["data"]
    return [(m["severity"], m["message"], m.get("count")) for row in d for m in row.get("messages", [])]
def short(bp):
    if not bp: return None
    nm = bp["concept"].split(".")[-1].replace("Type", "")
    ch = [x for x in bp.get("children", []) if x.get("nodes")]
    return nm + "".join("<" + short(x["nodes"][0]) + ">" for x in ch)
res = {}
for v in sys.argv[1:]:
    args = [x for x in v.split("+") if x != "ref"]
    out = subprocess.run(["python3", f"{B}/calc_reference_ts.py", PROJ, f"{os.environ['TMPDIR']}/calc/ts-{v}.json", *args, "insert"],
                         env=env, capture_output=True, text=True, timeout=900)
    tail = out.stdout.strip().splitlines()[-1] if out.stdout.strip() else out.stderr[-400:]
    r = {"make": tail[:200]}
    r["budget"] = msgs("mcp.study.calc.sandbox")
    r["cases"] = msgs("mcp.study.calc.tests@tests")
    cases = call("mps_mcp_search_root_node_by_name", {"names": "Cases", "scope": "models", "models": "mcp.study.calc.tests@tests"})
    # types of the annotated values a, b, d
    tc = call("mps_mcp_search_root_node_by_name", {"names": "TypesTest"})["data"][0]["reference"]
    pr = call("mps_mcp_print_node", {"nodeReference": tc, "format": "JSON", "deep": True, "maxInlineBytes": 10})["data"]
    sheet = pr["children"][0]["nodes"][0]["children"][0]["nodes"][0]
    types = {}
    for c in sheet["children"]:
        if c["role"] == "entries":
            for en in c["nodes"]:
                nm = next(p["value"] for p in en["properties"] if p["name"] == "name")
                val = next(x["nodes"][0]["reference"] for x in en["children"] if x["role"] == "value")
                t = call("mps_mcp_query_nodes", {"operation": "GET_TYPE", "parameters": json.dumps({"nodeReference": val})}).get("data")
                types[nm] = short(t["blueprint"]) if t else None
    r["caseTypes"] = types
    p = subprocess.run(["python3", f"{B}/probe_calc.py", PROJ], env=env, capture_output=True, text=True, timeout=600)
    try:
        pj = json.loads(p.stdout)
        r["probe"] = {k: [x["type"], [m["message"] + (" [fix]" if m["quickFixes"] else "") for m in x["problems"]]] for k, x in pj["entries"].items()}
    except Exception:
        r["probe"] = p.stdout[-500:] + p.stderr[-500:]
    res[v] = r
    print(json.dumps({v: r}), flush=True)
