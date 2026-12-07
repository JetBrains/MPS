#!/usr/bin/env python3
"""Build the `calc-typed` fixture (S56) as a delta on an extracted `calc` tarball with S55's reference typesystem.

usage: MPS_MCP_URL=... build_calc_typed.py <log.jsonl> <phase> [args]
  (PROJ = $CALC_PROJ, default ~/MPSProjects/mcp-study/build/calc-typed/calc; run calc_reference_ts.py <PROJ> <out> insert first)
phases: concepts | editors | castrule | sandbox | check
Needs build_fixture.Logged: copy this file into ~/MPSProjects/mcp-study/build/.
"""
import json, os, sys, tempfile
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged  # noqa: E402

PROJ = Path(os.environ.get("CALC_PROJ", str(Path.home() / "MPSProjects/mcp-study/build/calc-typed/calc")))
L = "mcp.study.calc"
C = L + ".structure."
ED = "jetbrains.mps.lang.editor.structure."
BL = "jetbrains.mps.baseLanguage.structure."
TS = "jetbrains.mps.lang.typesystem.structure."
SM = "jetbrains.mps.lang.smodel.structure."
NEW = ["HoursLiteral", "HoursType", "EqExpr", "PriceType", "CastExpr"]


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
    if phase == "concepts":
        concepts = [
            {"name": "HoursLiteral", "extends": "CalcExpr", "properties": [{"name": "value", "type": "integer"}]},
            {"name": "HoursType", "extends": "CalcType", "conceptAlias": "Hours"},
            {"name": "EqExpr", "extends": "BinaryExpr", "conceptAlias": "=="},
            {"name": "PriceType", "extends": "CalcType", "conceptAlias": "Price"},
            {"name": "CastExpr", "extends": "CalcExpr", "conceptAlias": "as",
             "children": [{"role": "value", "target": "CalcExpr", "multiple": False, "optional": False},
                          {"role": "type", "target": "CalcType", "multiple": False, "optional": False}]},
        ]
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
        prop = lambda cn, n: nd(ED + "CellModel_Property", refs={"relationDeclaration": feat[(cn, n)]})
        ref = lambda cn, n: nd(ED + "CellModel_RefNode", refs={"relationDeclaration": feat[(cn, n)]})
        coll = lambda cells: nd(ED + "CellModel_Collection", ch={"cellLayout": nd(ED + "CellLayout_Indent"), "childCellModel": cells})
        cells = {
            "HoursLiteral": coll([prop("HoursLiteral", "value"), const("h", "PunctuationLeftStyleClassItem")]),
            "EqExpr": coll([ref("BinaryExpr", "left"), const("=="), ref("BinaryExpr", "right")]),
            "CastExpr": coll([ref("CastExpr", "value"), const("as"), ref("CastExpr", "type")]),
        }
        for c in NEW:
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
    elif phase == "castrule":
        feat, cref = shapes(call)
        anr = nd(TS + "ApplicableNodeReference", refs={"applicableNode": "cast"})
        ntc = lambda e: nd(TS + "NormalTypeClause", ch={"normalType": e})
        rule = nd(TS + "InferenceRule", props={"name": "typeof_CastExpr"}, ch={
            "applicableNode": nd(TS + "ConceptReference", props={"name": "cast"}, refs={"concept": cref["CastExpr"]}),
            "body": nd(BL + "StatementList", ch={"statement": nd(TS + "CreateEquationStatement", ch={
                "leftExpression": ntc(nd(TS + "TypeOfExpression", ch={"term": anr})),
                "rightExpression": ntc(nd(BL + "DotExpression", ch={"operand": anr, "operation": nd(SM + "SLinkAccess", refs={"link": feat[("CastExpr", "type")]})}))})})})
        r = call("mps_mcp_insert_root_node_from_json", {"modelReference": f"{L}.typesystem", "json": tmp(rule)})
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
