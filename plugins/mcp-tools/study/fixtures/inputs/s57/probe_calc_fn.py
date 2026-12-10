#!/usr/bin/env python3
"""Hidden probe for S57: insert a Probe sheet into a scratch model of the sandbox solution, read the checker's
verdict, where each problem sits and each value's type, compare them with the expected answer, then delete the
scratch model.

usage: MPS_MCP_URL=... python3 -I probe_calc_fn.py <project-dir> [--keep]
Prints one JSON object:
  rows       {entry: [type, ["<severity>@<where>: <message>[ [fix]]", ...]]}  (info items dropped)
             <where> is the node the problem is reported on, relative to its entry: `entry`, `value`, `value.<role>`
             (a child of the value), …; a problem filed under a feature of that node adds `[<feature>]`
             (`entry[name]`: highlighted on the entry's name). [fix] = the fit check's quick fix.
  inner      {entry: type of the value's only child}  for the rows in INNER (an erroring call inside `round`)
  ops / sub  OPERATION_TYPE answers; [isSubtype, isStrongSubtype] per type pair
  mismatches {key: {"expected": ..., "actual": ...}}  (cells marked RECORDED are not compared)
  verdict    the check's answer when it was a string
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
SCRATCH = "mcp.study.calc.sandbox.probe57"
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
rng = lambda a, z: n("RangeLiteral", ch={"from": i(a), "to": i(z)})
ty = lambda c, el=None: n(c, ch={"elementType": el} if el else None)
cast = lambda v, t: n("CastExpr", ch={"value": v, "type": t})
SUM = lambda x: n("SumExpr", ch={"list": x})
AVG = lambda x: n("AvgExpr", ch={"list": x})
ROUND = lambda x: n("RoundExpr", ch={"value": x})
ABS = lambda x: n("AbsExpr", ch={"value": x})


def e(name, val, t=None):
    ch = {}
    if t:
        ch["declaredType"] = t
    ch["value"] = val
    return n("Entry", {"name": name}, ch=ch)


ENTRIES = [
    # list functions (coerce, helper)
    e("s", SUM(rng(1, 3))),
    e("ld", lst(i(1), i(2)), ty("ListType", ty("DecType"))),
    e("sd", SUM(r("ld"))),
    e("hs", SUM(lst(h(1), h(2)))),
    e("a", AVG(lst(i(1), d("2.5")))),
    e("a3", AVG(rng(1, 3))),
    e("ah", AVG(lst(h(1)))),
    e("n", SUM(lst(b(True)))),
    e("nv", AVG(b(True))),
    # round (weak rule, strong check-only inequation)
    e("r", ROUND(d("2.5"))),
    e("pr", d("2.5"), ty("PriceType")),
    e("rp", ROUND(r("pr"))),
    e("r1", ROUND(i(1))),
    e("rh", ROUND(h(1))),
    e("ri", ROUND(SUM(b(True)))),
    # abs (join)
    e("ad", ABS(d("2.5"))),
    e("ai", ABS(i(1))),
    e("ahr", ABS(h(2))),
    e("al", ABS(lst(i(1)))),
    e("ar", ABS(rng(1, 3))),
    # message target
    e("y", i(1), ty("BoolType")),
    e("dd", i(3), ty("DecType")),
    # regressions of S55/S56 behaviour under the weak rule
    e("l", lst(i(1), d("2.5"))),
    e("m", op("PlusExpr", i(1), d("2.5"))),
    e("mi", op("PlusExpr", i(2), i(3))),
    e("lt", op("LessExpr", i(1), d("2.5"))),
    e("eh", op("EqExpr", h(8), i(8))),
    e("el", op("EqExpr", lst(i(1)), lst(d("2.5")))),
    e("pc", cast(i(3), ty("PriceType"))),
    e("p", i(2), ty("PriceType")),
    e("q", lst(i(1), i(2)), ty("ListType", ty("DecType"))),
]

# probe-answer.md, row for row
STRONG = "type {} is not a strong subtype of Dec"
EXPECTED = {
    "s": ["Int", []],
    "ld": ["List<Int>", []],
    "sd": ["Dec", []],
    "hs": ["Hours", []],
    "a": ["Dec", []],
    "a3": ["Dec", []],
    "ah": ["Hours", []],
    "n": [None, ["error@value: sum needs a list of numbers or hours, got List<Bool>"]],
    "nv": [None, ["error@value: avg needs a list of numbers or hours, got Bool"]],
    "r": ["Int", []],
    "pr": ["Dec", []],
    "rp": ["Int", []],
    "r1": ["Int", ["error@value.value: " + STRONG.format("Int")]],
    "rh": ["Int", ["error@value.value: " + STRONG.format("Hours")]],
    "ri": ["Int", ["error@value.value: sum needs a list of numbers or hours, got Bool"]],
    "ad": ["Dec", []],
    "ai": ["Int", []],
    "ahr": ["Hours", []],
    "al": [RECORDED, ["error@value.value: abs needs a number or hours, got List<Int>"]],
    "ar": [RECORDED, ["error@value.value: abs needs a number or hours, got Range"]],
    "y": ["Int", ["error@entry[name]: 'y' is declared Bool but its value is Int [fix]"]],
    "dd": ["Int", []],
    "l": ["List<Dec>", []],
    "m": ["Dec", []],
    "mi": ["Int", []],
    "lt": ["Bool", []],
    "eh": ["Bool", []],
    "el": ["Bool", []],
    "pc": ["Dec", []],
    "p": ["Int", []],
    "q": ["List<Int>", []],
}
# the value's child must stay untyped: `round` only checks (an `infer` would give the open variable Dec)
INNER = {"ri": None}

OPS = [("PlusExpr", "IntType", "IntType", "Int"), ("PlusExpr", "IntType", "DecType", "Dec"),
       ("LessExpr", "IntType", "DecType", "Bool"), ("TimesExpr", "HoursType", "IntType", "Hours")]
# (sub, super, isSubtype, isStrongSubtype); a super of ("ListType", "IntType") is List<Int>
SUB = [("IntType", "DecType", True, False), ("IntType", "IntType", True, RECORDED),
       ("RangeType", ("ListType", "IntType"), True, True), ("DecType", "IntType", False, False)]


def short(bp):
    if not bp:
        return None
    nm = bp["concept"].split(".")[-1].replace("Type", "")
    ch = [x for x in bp.get("children", []) if x.get("nodes")]
    return nm + "".join("<" + short(x["nodes"][0]) + ">" for x in ch)


def operand(t):
    if isinstance(t, tuple):
        return {"blueprint": {"concept": S + t[0], "children": [{"role": "elementType", "nodes": [{"concept": S + t[1]}]}]}}
    return {"typeConceptRef": S + t}


def located(record):
    """(feature or None, problem) for the node-, property-, reference- and child-level problems of one record."""
    found = [(None, p) for p in record.get("problems") or []]
    for kind in ("properties", "references", "children"):
        for feature in record.get(kind) or []:
            if isinstance(feature, dict):
                found += [(feature.get("name") or feature.get("role"), p) for p in feature.get("problems") or []]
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

    out = {"rows": {}, "inner": {}, "mismatches": {}}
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
        where, values, inner = {}, {}, {}

        def walk(node, entry, path):
            where[node["reference"]] = (entry, path)
            for c in node.get("children", []):
                for k in c.get("nodes", []):
                    walk(k, entry, (path + "." if path != "entry" else "") + c["role"])

        for c in printed["children"]:
            if c["role"] != "entries":
                continue
            for en in c["nodes"]:
                nm = next(p["value"] for p in en["properties"] if p["name"] == "name")
                walk(en, nm, "entry")
                val = next(x["nodes"][0] for x in en["children"] if x["role"] == "value")
                values[nm] = val["reference"]
                kids = [k for x in val.get("children", []) for k in x.get("nodes", [])]
                if nm in INNER and kids:
                    inner[nm] = kids[0]["reference"]
        chk = call("mps_mcp_check_root_node_problems", {"nodeReference": root, "maxInlineBytes": 10})
        data = chk.get("data")
        per_entry, elsewhere = {nm: [] for nm in values}, []
        if isinstance(data, str):
            out["verdict"] = data
        for rec in (data if isinstance(data, list) else []):
            nm, pth = where.get(rec.get("reference"), (None, "?"))
            for feat, p in located(rec):
                if p.get("severity") == "info":
                    continue
                fixes = [q.get("description") for q in p.get("quickFixes") or []]
                at = pth + (f"[{feat}]" if feat else "")
                text = f"{p.get('severity')}@{at}: {str(p.get('message', '')).removeprefix('Error: ').removeprefix('Warning: ')}"
                text += " [fix]" if FIX in fixes else ""
                (per_entry[nm] if nm in per_entry else elsewhere).append(text)
        out["problemsElsewhere"] = elsewhere
        gt = lambda ref: call("mps_mcp_query_nodes", {"operation": "GET_TYPE", "parameters": json.dumps({"nodeReference": ref})}).get("data")
        for nm, vr in values.items():
            t = gt(vr)
            row = [short(t["blueprint"]) if isinstance(t, dict) else None, sorted(per_entry[nm])]
            out["rows"][nm] = row
            exp = EXPECTED.get(nm)
            if exp is None or (exp[0] != RECORDED and exp[0] != row[0]) or sorted(exp[1]) != row[1]:
                out["mismatches"][nm] = {"expected": exp, "actual": row}
        for nm, want in INNER.items():
            t = gt(inner[nm]) if nm in inner else "missing"
            got = short(t["blueprint"]) if isinstance(t, dict) else t
            out["inner"][nm] = got
            if got != want:
                out["mismatches"][nm + ".inner"] = {"expected": want, "actual": got}
        out["ops"], out["sub"] = {}, {}
        for o, lt_, rt, want in OPS:
            res = call("mps_mcp_query_types", {"operation": "OPERATION_TYPE", "parameters": json.dumps({
                "operatorConceptRef": S + o, "left": {"typeConceptRef": S + lt_}, "right": {"typeConceptRef": S + rt}})})
            dt = res.get("data") or {}
            got = (dt.get("type") or {}).get("presentation")
            key = f"{o}({lt_},{rt})"
            out["ops"][key] = got
            if got != want or dt.get("ruleConflicts"):
                out["mismatches"][key] = {"expected": want, "actual": got, "ruleConflicts": dt.get("ruleConflicts")}
        for a_, b_, sub, strong in SUB:
            dt = call("mps_mcp_query_types", {"operation": "IS_SUBTYPE", "parameters": json.dumps({
                "sub": operand(a_), "super": operand(b_)})}).get("data") or {}
            key = f"{a_}:<{b_ if isinstance(b_, str) else b_[0] + '<' + b_[1] + '>'}"
            got = [dt.get("isSubtype"), dt.get("isStrongSubtype")]
            out["sub"][key] = got
            if got[0] != sub or (strong != RECORDED and got[1] != strong):
                out["mismatches"][key] = {"expected": [sub, strong], "actual": got}
    except Exception as ex:  # noqa: BLE001 - a blocked probe must still print what it has
        out["error"] = f"{type(ex).__name__}: {ex}"[:800]
    finally:
        if created and not keep:
            out["deleted"] = call("mps_mcp_update_model", {"operation": "DELETE", "modelReference": SCRATCH}).get("ok")
    broken = (out.get("fixReferences") or {}).get("stillBroken", 1)
    out["ok"] = (bool(out.get("deleted")) and broken == 0 and not out.get("problemsElsewhere", [1])
                 and not out["mismatches"] and "error" not in out)
    print(json.dumps(out, indent=1))


if __name__ == "__main__":
    main()
