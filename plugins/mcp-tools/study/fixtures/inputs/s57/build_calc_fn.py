#!/usr/bin/env python3
"""Build the `calc-fn` fixture (G31 cell) as a delta on an extracted `calc-typed` tarball with S56's reference.

usage: MPS_MCP_URL=... build_calc_fn.py <log.jsonl> <phase> [args]
  (PROJ = $CALC_PROJ, default ~/MPSProjects/mcp-study/build/calc-fn/calc;
   run calc_typed_reference_ts.py <PROJ> first)
phases: concepts | editors [c1,c2,…] | rules | sandbox <entries.json> | check
Needs build_fixture.Logged: copy this file into ~/MPSProjects/mcp-study/build/.
"""
import json, os, sys, tempfile
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged  # noqa: E402

PROJ = Path(os.environ.get("CALC_PROJ", str(Path.home() / "MPSProjects/mcp-study/build/calc-fn/calc")))
L = "mcp.study.calc"
C = L + ".structure."
ED = "jetbrains.mps.lang.editor.structure."
BL = "jetbrains.mps.baseLanguage.structure."
TS = "jetbrains.mps.lang.typesystem.structure."
SM = "jetbrains.mps.lang.smodel.structure."
Q = "jetbrains.mps.lang.quotation.structure."
FUNS = [("SumExpr", "sum", "list"), ("AvgExpr", "avg", "list"), ("RoundExpr", "round", "value"), ("AbsExpr", "abs", "value")]
NEW = ["RangeLiteral", "RangeType"] + [f[0] for f in FUNS]


def nd(c, props=None, refs=None, ch=None):
    d = {"concept": c}
    if props: d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs: d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch: d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d


def tmp(obj):
    fd, path = tempfile.mkstemp(suffix=".json"); os.write(fd, json.dumps(obj).encode()); os.close(fd)
    return path


def shapes(call):
    det = call("mps_mcp_get_concept_details", {"languageRefs": L, "detail": "shape", "maxInlineBytes": 10})["data"]
    feat, cref = {}, {}
    for c in det:
        cn = c["qualifiedName"].split(".")[-1]
        cref[cn] = c["sourceNode"]
        for kind in ("properties", "children", "references"):
            for f in c[kind]:
                feat[(cn, f["name"])] = f["sourceNode"]
    return feat, cref


def main():
    log, phase = sys.argv[1], sys.argv[2]
    call = Logged(log, PROJ)
    one = lambda role: {"role": role, "target": "CalcExpr", "multiple": False, "optional": False}
    if phase == "concepts":
        concepts = [
            {"name": "RangeLiteral", "extends": "CalcExpr", "conceptAlias": "..", "children": [one("from"), one("to")]},
            {"name": "RangeType", "extends": "CalcType", "conceptAlias": "Range"},
        ] + [{"name": cn, "extends": "CalcExpr", "conceptAlias": alias, "children": [one(role)]} for cn, alias, role in FUNS]
        r = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": json.dumps(
            {"structureModelRef": f"{L}.structure", "make": True, "conceptsJson": concepts})})
        print(json.dumps(r)[:1500])
    elif phase == "editors":
        feat, _ = shapes(call)
        st = lambda *items: [nd(ED + it, props={"flag": "true"}) for it in items]
        def const(t, *style):
            d = nd(ED + "CellModel_Constant", props={"text": t})
            if style: d["children"] = [{"role": "styleItem", "nodes": st(*style)}]
            return d
        ref = lambda cn, n: nd(ED + "CellModel_RefNode", refs={"relationDeclaration": feat[(cn, n)]})
        coll = lambda cells: nd(ED + "CellModel_Collection", ch={"cellLayout": nd(ED + "CellLayout_Indent"), "childCellModel": cells})
        cells = {"RangeLiteral": coll([ref("RangeLiteral", "from"), const(".."), ref("RangeLiteral", "to")])}
        for cn, alias, role in FUNS:
            cells[cn] = coll([const(alias), const("(", "PunctuationLeftStyleClassItem", "PunctuationRightStyleClassItem"), ref(cn, role), const(")", "PunctuationLeftStyleClassItem")])
        for c in (sys.argv[3].split(",") if len(sys.argv) > 3 else NEW):
            r = call("mps_mcp_scaffold_editor", {"conceptRef": C + c, "modelReference": f"{L}.editor"})
            ref_ = r["data"]["editorNodeRef"] if r.get("ok") else None
            print(c, json.dumps(r)[:200])
            if c in cells and ref_:
                node = call("mps_mcp_print_node", {"nodeReference": ref_, "format": "JSON", "deep": False})["data"]
                cm = next(x for x in node["children"] if x["role"] == "cellModel")["children"][0]
                cmr = cm["reference"] if isinstance(cm, dict) else cm
                r = call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": cmr, "childJson": tmp(cells[c])})
                print("  set", json.dumps(r)[:200])
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [L], "rebuild": True})})
        print("make", json.dumps(r)[:400])
    elif phase == "rules":
        feat, cref = shapes(call)
        anr = nd(TS + "ApplicableNodeReference", refs={"applicableNode": "range"})
        ntc = lambda e: nd(TS + "NormalTypeClause", ch={"normalType": e})
        quote = lambda n: nd(Q + "Quotation", ch={"quotedNode": n})
        rng = nd(TS + "InferenceRule", props={"name": "typeof_RangeLiteral"}, ch={
            "applicableNode": nd(TS + "ConceptReference", props={"name": "range"}, refs={"concept": cref["RangeLiteral"]}),
            "body": nd(BL + "StatementList", ch={"statement": nd(TS + "CreateEquationStatement", ch={
                "leftExpression": ntc(nd(TS + "TypeOfExpression", ch={"term": anr})),
                "rightExpression": ntc(quote(nd(C + "RangeType")))})})})
        sub = nd(TS + "SubtypingRule", props={"name": "Range_extends_List"}, ch={
            "applicableNode": nd(TS + "ConceptReference", props={"name": "range"}, refs={"concept": cref["RangeType"]}),
            "body": nd(BL + "StatementList", ch={"statement": nd(BL + "ReturnStatement", ch={
                "expression": quote(nd(C + "ListType", ch={"elementType": nd(C + "IntType")}))})})})
        r = call("mps_mcp_insert_root_node_from_json", {"modelReference": f"{L}.typesystem", "json": tmp([rng, sub]), "responseDetail": "summary"})
        print(json.dumps(r)[:600])
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [L], "rebuild": True})})
        print("make", json.dumps(r)[:400])
    elif phase == "sandbox":
        e = json.loads(Path(sys.argv[3]).read_text())
        root = "r:92b6d74a-13bd-4645-ad24-5618d62b7496(mcp.study.calc.sandbox)/1767126669939088619"  # Budget (calc pin)
        for entry in e:
            r = call("mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": root, "childRole": "entries",
                                             "childJson": tmp(entry), "responseDetail": "summary"})
            print(json.dumps(r)[:300])
    elif phase == "check":
        for m in (L, L + ".sandbox"):
            print(m, json.dumps(call("mps_mcp_check_root_node_problems", {"nodeReference": m, "perRoot": True}).get("data"))[:3000])


if __name__ == "__main__":
    main()
