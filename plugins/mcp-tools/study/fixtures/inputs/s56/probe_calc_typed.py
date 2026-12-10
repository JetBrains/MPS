#!/usr/bin/env python3
"""Hidden probe for S56: insert a Probe sheet into a scratch model of the sandbox solution, read the checker's
verdict and each value's type, compare them with the expected answer, then delete the scratch model.

usage: MPS_MCP_URL=... python3 -I probe_calc_typed.py <project-dir> [--keep]
Prints one JSON object:
  ops / cmp  OPERATION_TYPE answers per (operator, left, right); [isSubtype, isComparable] per type pair
  rows       {entry: [type, ["<severity>: <message>[ [fix]]", ...]]}  (info items dropped; [fix] = the fit check's quick fix)
  mismatches {entry: {"expected": ..., "actual": ...}}  (cells marked RECORDED are not compared)
  verdict    the check's answer when it was a string (clean, or clean with unchecked subtrees)
  problemsElsewhere  problems on nodes of the sheet that belong to no entry
  ok         the scratch model was deleted, no reference of the insert stayed broken, nothing elsewhere, no mismatch
--keep leaves the model in place and therefore never answers ok.
"""
import json
import os
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "scripts"))
from tools_inventory import McpClient, env_url  # noqa: E402

S = "mcp.study.calc.structure."
SCRATCH = "mcp.study.calc.sandbox.probe56"
FIX = "Change the declared type to the value's type"
RECORDED = "recorded"


def n(c, props=None, refs=None, ch=None):
    d = {"concept": S + c}
    if props:
        d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d


i = lambda v: n("IntLiteral", {"value": v})
d = lambda v: n("DecLiteral", {"value": v})
b = lambda v: n("BoolLiteral", {"value": "true" if v else "false"})
h = lambda v: n("HoursLiteral", {"value": v})
r = lambda x: n("EntryRef", refs={"entry": x})
op = lambda c, l, rr: n(c, ch={"left": l, "right": rr})
lst = lambda *es: n("ListLiteral", ch={"elements": list(es)})
ty = lambda c, el=None: n(c, ch={"elementType": el} if el else None)
cast = lambda v, t: n("CastExpr", ch={"value": v, "type": t})


def e(name, val, t=None):
    ch = {}
    if t:
        ch["declaredType"] = t
    ch["value"] = val
    return n("Entry", {"name": name}, ch=ch)


ENTRIES = [
    e("c", i(3)),
    e("s", op("PlusExpr", i(2), i(3))),
    e("t", op("TimesExpr", i(2), d("0.5"))),
    e("hh", op("PlusExpr", h(2), h(3))),
    e("hm", op("TimesExpr", h(2), i(3))),
    e("mh", op("TimesExpr", d("0.5"), h(2))),
    e("hl", op("LessExpr", h(1), h(2))),
    e("x1", op("PlusExpr", h(1), i(1))),
    e("x2", op("TimesExpr", h(1), h(1))),
    e("x3", op("LessExpr", h(1), i(1))),
    e("e1", op("EqExpr", i(1), d("2.5"))),
    e("e2", op("EqExpr", h(1), i(1))),
    e("e3", op("EqExpr", d("0.5"), h(1))),
    e("e4", op("EqExpr", b(True), i(1))),
    e("e5", op("EqExpr", b(True), b(False))),
    e("e6", op("EqExpr", lst(i(1)), lst(d("2.5")))),
    e("e7", op("EqExpr", h(1), b(True))),
    e("p", i(2), ty("PriceType")),
    e("pc", cast(i(3), ty("PriceType"))),
    e("pe", op("EqExpr", r("pc"), h(1))),
    e("pq", b(True), ty("PriceType")),
    e("xd", h(1), ty("DecType")),
    e("pm", op("TimesExpr", r("p"), i(2))),
]

# probe-answer.md, row for row
EXPECTED = {
    "c": ["Int", []],
    "s": ["Int", []],
    "t": ["Dec", []],
    "hh": ["Hours", []],
    "hm": ["Hours", []],
    "mh": ["Hours", []],
    "hl": ["Bool", []],
    "x1": [RECORDED, ["error: operator + cannot be applied to Hours and Int"]],
    "x2": [RECORDED, ["error: operator * cannot be applied to Hours and Hours"]],
    "x3": [RECORDED, ["error: operator < cannot be applied to Hours and Int"]],
    "e1": ["Bool", []],
    "e2": ["Bool", []],
    "e3": ["Bool", []],
    "e4": [RECORDED, ["error: type Bool is not comparable with Int"]],
    "e5": ["Bool", []],
    "e6": ["Bool", []],
    "e7": [RECORDED, ["error: type Hours is not comparable with Bool"]],
    "p": ["Int", []],
    "pc": ["Dec", []],
    "pe": ["Bool", []],
    "pq": ["Bool", ["error: 'pq' is declared Price but its value is Bool [fix]"]],
    "xd": ["Hours", ["error: 'xd' is declared Dec but its value is Hours [fix]"]],
    "pm": ["Dec", []],
}

# operator table through mps_mcp_query_types OPERATION_TYPE: (operator, left, right) -> type or None
OPS = [("PlusExpr", "IntType", "IntType", "Int"), ("TimesExpr", "IntType", "DecType", "Dec"),
       ("PlusExpr", "HoursType", "HoursType", "Hours"), ("TimesExpr", "IntType", "HoursType", "Hours"),
       ("TimesExpr", "HoursType", "DecType", "Hours"), ("LessExpr", "HoursType", "HoursType", "Bool"),
       ("LessExpr", "IntType", "DecType", "Bool"), ("PlusExpr", "HoursType", "IntType", None),
       ("TimesExpr", "HoursType", "HoursType", None), ("PlusExpr", "BoolType", "IntType", None),
       ("EqExpr", "IntType", "IntType", None), ("EqExpr", "BoolType", "BoolType", None)]
# comparability through IS_SUBTYPE: (sub, super) -> (isSubtype, isComparable)
CMP = [("HoursType", "DecType", False, True), ("DecType", "HoursType", False, True), ("HoursType", "IntType", False, True),
       ("HoursType", "BoolType", False, False), ("DecType", "PriceType", False, None)]  # None: isComparable recorded


def short(bp):
    if not bp:
        return None
    nm = bp["concept"].split(".")[-1].replace("Type", "")
    ch = [x for x in bp.get("children", []) if x.get("nodes")]
    return nm + "".join("<" + short(x["nodes"][0]) + ">" for x in ch)


def problems_of(record):
    """Node-, property-, reference- and child-level problems of one node record of a check report."""
    found = list(record.get("problems") or [])
    for kind in ("properties", "references", "children"):
        for feature in record.get(kind) or []:
            if isinstance(feature, dict):
                found += feature.get("problems") or []
    return found


def main():
    proj = sys.argv[1]
    keep = "--keep" in sys.argv
    cl = McpClient(env_url())
    cl.initialize()

    def call(tool, args):
        res = cl.call("tools/call", {"name": tool, "arguments": dict(args, projectPath=proj)})
        text = next((c.get("text", "") for c in res.get("content", []) if c.get("type") == "text"), "")
        env = json.loads(text)
        data = env.get("data")
        if isinstance(data, str) and data.startswith("/") and Path(data).exists():
            env["data"] = json.loads(Path(data).read_text())
            if isinstance(env["data"], dict) and "ok" in env["data"]:
                env = env["data"]
        return env

    out = {"rows": {}, "mismatches": {}}
    created = False
    try:
        m = call("mps_mcp_create_model", {"moduleName": "mcp.study.calc.sandbox", "modelName": SCRATCH})
        if not m.get("ok") and (m.get("details") or {}).get("existingModel"):
            out["leftoverDeleted"] = call("mps_mcp_update_model", {"operation": "DELETE", "modelReference": SCRATCH}).get("ok")
            m = call("mps_mcp_create_model", {"moduleName": "mcp.study.calc.sandbox", "modelName": SCRATCH})
        if not m.get("ok"):
            raise SystemExit(json.dumps(m)[:800])
        created = True
        call("mps_mcp_model_used_language", {"operation": "ADD", "kind": "language", "modelReference": SCRATCH,
                                             "usedLanguage": "mcp.study.calc"})
        fd, path = tempfile.mkstemp(suffix=".json")
        os.write(fd, json.dumps(n("Sheet", {"name": "Probe"}, ch={"entries": ENTRIES})).encode())
        os.close(fd)
        ins = call("mps_mcp_insert_root_node_from_json", {"modelReference": SCRATCH, "json": path})
        root = ins["data"]["reference"]
        out["fixReferences"] = ins["data"].get("fixReferences")
        printed = call("mps_mcp_print_node", {"nodeReference": root, "format": "JSON", "deep": True,
                                              "maxInlineBytes": 10})["data"]
        owner, values = {}, {}

        def walk(node, entry):
            owner[node["reference"]] = entry
            for c in node.get("children", []):
                for k in c.get("nodes", []):
                    walk(k, entry)

        for c in printed["children"]:
            if c["role"] != "entries":
                continue
            for en in c["nodes"]:
                nm = next(p["value"] for p in en["properties"] if p["name"] == "name")
                walk(en, nm)
                values[nm] = next(x["nodes"][0]["reference"] for x in en["children"] if x["role"] == "value")
        chk = call("mps_mcp_check_root_node_problems", {"nodeReference": root})
        data = chk.get("data")
        per_entry, elsewhere = {nm: [] for nm in values}, []
        if isinstance(data, str):
            out["verdict"] = data
        for rec in (data if isinstance(data, list) else []):
            for p in problems_of(rec):
                if p.get("severity") == "info":
                    continue
                fixes = [q.get("description") for q in p.get("quickFixes") or []]
                text = f"{p.get('severity')}: {str(p.get('message', '')).removeprefix('Error: ').removeprefix('Warning: ')}"
                text += " [fix]" if FIX in fixes else ""
                nm = owner.get(rec.get("reference"))
                (per_entry[nm] if nm in per_entry else elsewhere).append(text)
        out["problemsElsewhere"] = elsewhere
        for nm, vr in values.items():
            t = call("mps_mcp_query_nodes", {"operation": "GET_TYPE", "parameters": json.dumps({"nodeReference": vr})}).get("data")
            row = [short(t["blueprint"]) if isinstance(t, dict) else None, sorted(per_entry[nm])]
            out["rows"][nm] = row
            exp = EXPECTED.get(nm)
            if exp is None or (exp[0] != RECORDED and exp[0] != row[0]) or sorted(exp[1]) != row[1]:
                out["mismatches"][nm] = {"expected": exp, "actual": row}
        out["ops"], out["cmp"] = {}, {}
        for o, lt, rt, want in OPS:
            res = call("mps_mcp_query_types", {"operation": "OPERATION_TYPE", "parameters": json.dumps({
                "operatorConceptRef": S + o, "left": {"typeConceptRef": S + lt}, "right": {"typeConceptRef": S + rt}})})
            dt = res.get("data") or {}
            got = (dt.get("type") or {}).get("presentation")
            key = f"{o}({lt},{rt})"
            out["ops"][key] = got
            if got != want or dt.get("ruleConflicts"):
                out["mismatches"][key] = {"expected": want, "actual": got, "ruleConflicts": dt.get("ruleConflicts")}
        for a_, b_, sub, comp in CMP:
            dt = call("mps_mcp_query_types", {"operation": "IS_SUBTYPE", "parameters": json.dumps({
                "sub": {"typeConceptRef": S + a_}, "super": {"typeConceptRef": S + b_}})}).get("data") or {}
            key = f"{a_}:<{b_}"
            got = [dt.get("isSubtype"), dt.get("isComparable")]
            out["cmp"][key] = got
            if (got != [sub, comp]) if comp is not None else (got[0] != sub):
                out["mismatches"][key] = {"expected": [sub, comp], "actual": got}
    except Exception as e:  # noqa: BLE001 - a blocked probe must still print what it has
        out["error"] = f"{type(e).__name__}: {e}"[:800]
    finally:
        if created and not keep:
            out["deleted"] = call("mps_mcp_update_model", {"operation": "DELETE", "modelReference": SCRATCH}).get("ok")
    broken = (out.get("fixReferences") or {}).get("stillBroken", 1)
    out["ok"] = (bool(out.get("deleted")) and broken == 0 and not out.get("problemsElsewhere", [1])
                 and not out["mismatches"] and "error" not in out)
    print(json.dumps(out, indent=1))


if __name__ == "__main__":
    main()
