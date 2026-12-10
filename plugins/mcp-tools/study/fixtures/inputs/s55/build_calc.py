#!/usr/bin/env python3
"""Build the `calc` fixture (G9) through MPS MCP, logging every call.

usage: MPS_MCP_URL=... [CALC_PROJ=<dir>] build_calc.py <log-file> <phase> [args]
phase: language | editors <C1,C2,...> | editors2 <json-list-of-editor-roots> | behavior | sandbox <json-file> | make
Replay: language; editors Sheet,Entry,IntType,DecType,BoolType,ListType,IntLiteral,DecLiteral,BoolLiteral,EntryRef,ListLiteral;
editors PlusExpr,TimesExpr,LessExpr; editors2 <the ten editor roots of FIXTURE.md>; behavior; sandbox <budget.json>; make.
Assumes <BUILD>/calc (or CALC_PROJ) is synthesized and open in MPS with no other copy of the language open.
"""
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged, BUILD  # noqa: E402

PROJ = Path(os.environ["CALC_PROJ"]) if os.environ.get("CALC_PROJ") else BUILD / "calc"
L = "mcp.study.calc"
NAMED = "jetbrains.mps.lang.core.structure.INamedConcept"


def main():
    log, phase = sys.argv[1], sys.argv[2]
    call = Logged(log, PROJ)
    if phase == "language":
        r = call("mps_mcp_create_module", {"type": "language", "name": L, "directory": str(PROJ / "languages" / L),
                                           "withSandbox": True})
        print(json.dumps(r["data"].get("models")))
        concepts = [
            {"name": "Sheet", "rootable": True, "conceptAlias": "sheet", "implements": [NAMED],
             "children": [{"role": "entries", "target": "Entry", "multiple": True, "optional": True}]},
            {"name": "Entry", "implements": [NAMED],
             "children": [{"role": "declaredType", "target": "CalcType", "multiple": False, "optional": True},
                          {"role": "value", "target": "CalcExpr", "multiple": False, "optional": False}]},
            {"name": "CalcType", "abstract": True},
            {"name": "IntType", "extends": "CalcType", "conceptAlias": "Int"},
            {"name": "DecType", "extends": "CalcType", "conceptAlias": "Dec"},
            {"name": "BoolType", "extends": "CalcType", "conceptAlias": "Bool"},
            {"name": "ListType", "extends": "CalcType", "conceptAlias": "List",
             "children": [{"role": "elementType", "target": "CalcType", "multiple": False, "optional": False}]},
            {"name": "CalcExpr", "abstract": True},
            {"name": "IntLiteral", "extends": "CalcExpr", "properties": [{"name": "value", "type": "integer"}]},
            {"name": "DecLiteral", "extends": "CalcExpr", "properties": [{"name": "value", "type": "string"}]},
            {"name": "BoolLiteral", "extends": "CalcExpr", "properties": [{"name": "value", "type": "boolean"}]},
            {"name": "EntryRef", "extends": "CalcExpr",
             "references": [{"role": "entry", "target": "Entry", "optional": False}]},
            {"name": "BinaryExpr", "extends": "CalcExpr", "abstract": True,
             "children": [{"role": "left", "target": "CalcExpr", "multiple": False, "optional": False},
                          {"role": "right", "target": "CalcExpr", "multiple": False, "optional": False}]},
            {"name": "ArithExpr", "extends": "BinaryExpr", "abstract": True},
            {"name": "PlusExpr", "extends": "ArithExpr", "conceptAlias": "+"},
            {"name": "TimesExpr", "extends": "ArithExpr", "conceptAlias": "*"},
            {"name": "LessExpr", "extends": "BinaryExpr", "conceptAlias": "<"},
            {"name": "ListLiteral", "extends": "CalcExpr", "conceptAlias": "[",
             "children": [{"role": "elements", "target": "CalcExpr", "multiple": True, "optional": True}]},
        ]
        r = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": json.dumps(
            {"structureModelRef": f"{L}.structure", "make": True, "conceptsJson": concepts})})
        print(json.dumps(r)[:3000])
    elif phase == "editors":
        names = sys.argv[3].split(",")
        for c in names:
            r = call("mps_mcp_scaffold_editor", {"conceptRef": f"{L}.structure.{c}", "modelReference": f"{L}.editor"})
            print(c, json.dumps(r)[:400])
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [L], "rebuild": True})})
        print("make", json.dumps(r)[:800])
    elif phase == "editors2":
        import tempfile
        ED = "jetbrains.mps.lang.editor.structure."
        BLS = "jetbrains.mps.baseLanguage.structure."
        EDM = "mcp.study.calc.editor"
        det = call("mps_mcp_get_concept_details", {"languageRefs": L, "detail": "shape", "maxInlineBytes": 10})["data"]
        feat = {}
        for c in det:
            cn = c["qualifiedName"].split(".")[-1]
            for kind in ("properties", "children", "references"):
                for f in c[kind]:
                    feat[(cn, f["name"])] = f["sourceNode"]
        def st(*items):
            return [{"concept": ED + it, "properties": [{"name": "flag", "value": "true"}]} for it in items]
        def const(t, *style):
            d = {"concept": ED + "CellModel_Constant", "properties": [{"name": "text", "value": t}]}
            if style:
                d["children"] = [{"role": "styleItem", "nodes": st(*style)}]
            return d
        def prop(cn, name, *style):
            d = {"concept": ED + "CellModel_Property", "references": [{"role": "relationDeclaration", "target": feat[(cn, name)]}]}
            if style:
                d["children"] = [{"role": "styleItem", "nodes": st(*style)}]
            return d
        def ref(cn, link, *style, lst=False, sep=None):
            d = {"concept": ED + ("CellModel_RefNodeList" if lst else "CellModel_RefNode"),
                 "references": [{"role": "relationDeclaration", "target": feat[(cn, link)]}]}
            ch = []
            if lst:
                ch.append({"role": "cellLayout", "nodes": [{"concept": ED + "CellLayout_Indent"}]})
                if sep:
                    d["properties"] = [{"name": "separatorText", "value": sep}]
            if style:
                ch.append({"role": "styleItem", "nodes": st(*style)})
            if ch:
                d["children"] = ch
            return d
        def coll(cells, cond=None):
            ch = [{"role": "cellLayout", "nodes": [{"concept": ED + "CellLayout_Indent"}]},
                  {"role": "childCellModel", "nodes": cells}]
            if cond:
                ch.append({"role": "renderingCondition", "nodes": [cond]})
            return {"concept": ED + "CellModel_Collection", "children": ch}
        notnull = {"concept": ED + "QueryFunction_NodeCondition", "children": [{"role": "body", "nodes": [{
            "concept": BLS + "StatementList", "children": [{"role": "statement", "nodes": [{
                "concept": BLS + "ExpressionStatement", "children": [{"role": "expression", "nodes": [{
                    "concept": BLS + "DotExpression", "children": [
                        {"role": "operand", "nodes": [{"concept": BLS + "DotExpression", "children": [
                            {"role": "operand", "nodes": [{"concept": "jetbrains.mps.lang.editor.structure.ConceptFunctionParameter_node"}]},
                            {"role": "operation", "nodes": [{"concept": "jetbrains.mps.lang.smodel.structure.SLinkAccess",
                                                             "references": [{"role": "link", "target": feat[("Entry", "declaredType")]}]}]}]}]},
                        {"role": "operation", "nodes": [{"concept": "jetbrains.mps.lang.smodel.structure.Node_IsNotNullOperation"}]}]}]}]}]}]}]}]}
        cells = {
            "Sheet": coll([const("sheet"), prop("Sheet", "name"),
                           ref("Sheet", "entries", "IndentLayoutOnNewLineStyleClassItem", "IndentLayoutIndentStyleClassItem",
                               "IndentLayoutNewLineChildrenStyleClassItem", lst=True)]),
            "Entry": coll([prop("Entry", "name"), coll([const(":"), ref("Entry", "declaredType")], notnull),
                           const("="), ref("Entry", "value")]),
            "ListType": coll([const("List", "PunctuationRightStyleClassItem"), const("<", "PunctuationLeftStyleClassItem", "PunctuationRightStyleClassItem"),
                              ref("ListType", "elementType"), const(">", "PunctuationLeftStyleClassItem")]),
            "ListLiteral": coll([const("[", "PunctuationRightStyleClassItem"), ref("ListLiteral", "elements", lst=True, sep=","),
                                 const("]", "PunctuationLeftStyleClassItem")]),
            "PlusExpr": coll([ref("BinaryExpr", "left"), const("+"), ref("BinaryExpr", "right")]),
            "TimesExpr": coll([ref("BinaryExpr", "left"), const("*"), ref("BinaryExpr", "right")]),
            "LessExpr": coll([ref("BinaryExpr", "left"), const("<"), ref("BinaryExpr", "right")]),
            "IntLiteral": prop("IntLiteral", "value"),
            "DecLiteral": prop("DecLiteral", "value"),
            "BoolLiteral": prop("BoolLiteral", "value"),
        }
        for root in json.loads(sys.argv[3]):
            r = call("mps_mcp_print_node", {"nodeReference": root, "format": "JSON", "deep": False})
            node = r["data"]
            cname = next(x for x in node["references"] if x["role"] == "conceptDeclaration")["target"]
            cm = next(c for c in node["children"] if c["role"] == "cellModel")["children"][0]
            cref = cm["reference"] if isinstance(cm, dict) else cm
            print(root, cname, cref)
            if cname not in cells:
                continue
            fd, path = tempfile.mkstemp(suffix=".json", dir=os.environ.get("TMPDIR"))
            os.write(fd, json.dumps(cells[cname]).encode()); os.close(fd)
            r = call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": cref, "childJson": path})
            print("  set", json.dumps(r)[:300])
    elif phase == "behavior":
        import tempfile
        BLS = "jetbrains.mps.baseLanguage.structure."
        BH = "jetbrains.mps.lang.behavior.structure."
        PRES = "r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/1213877396640"
        det = call("mps_mcp_get_concept_details", {"conceptRefs": f"{L}.structure.ListType", "detail": "shape"})["data"][0]
        elem = next(c["sourceNode"] for c in det["children"] if c["name"] == "elementType")
        def nd(c, props=None, refs=None, ch=None):
            d = {"concept": c}
            if props: d["properties"] = [{"name": k, "value": v} for k, v in props.items()]
            if refs: d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
            if ch: d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
            return d
        dot = lambda o, op: nd(BLS + "DotExpression", ch={"operand": o, "operation": op})
        plus = lambda a, b: nd(BLS + "PlusExpression", ch={"leftExpression": a, "rightExpression": b})
        sl = lambda v: nd(BLS + "StringLiteral", props={"value": v})
        inner = dot(dot(nd(BH + "ThisNodeExpression"), nd("jetbrains.mps.lang.smodel.structure.SLinkAccess", refs={"link": elem})),
                    nd(BH + "Node_ConceptMethodCall", refs={"baseMethodDeclaration": PRES}))
        method = nd(BH + "ConceptMethodDeclaration", props={"name": "getPresentation", "isVirtual": "true"},
                    refs={"overriddenMethod": PRES},
                    ch={"returnType": nd(BLS + "StringType"), "visibility": nd(BLS + "PublicVisibility"),
                        "body": nd(BLS + "StatementList", ch={"statement": nd(BLS + "ReturnStatement", ch={
                            "expression": plus(plus(sl("List<"), inner), sl(">"))})})})
        ctor = nd(BH + "ConceptConstructorDeclaration", ch={"body": nd(BLS + "StatementList")})
        root = nd(BH + "ConceptBehavior", refs={"concept": det["sourceNode"]}, ch={"constructor": ctor, "method": method})
        fd, path = tempfile.mkstemp(suffix=".json", dir=os.environ.get("TMPDIR")); os.write(fd, json.dumps(root).encode()); os.close(fd)
        r = call("mps_mcp_insert_root_node_from_json", {"modelReference": f"{L}.behavior", "json": path})
        print(json.dumps(r)[:600])
        print(json.dumps(call("mps_mcp_check_root_node_problems", {"nodeReference": f"{L}.behavior"})["data"])[:800])
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [L], "rebuild": True})})
        print("make", json.dumps(r["data"])[:400])
    elif phase == "sandbox":
        r = call("mps_mcp_insert_root_node_from_json", {"modelReference": f"{L}.sandbox", "json": sys.argv[3]})
        print(json.dumps(r)[:1500])
    elif phase == "make":
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [L], "rebuild": True})})
        print("make", json.dumps(r)[:1500])


if __name__ == "__main__":
    main()
