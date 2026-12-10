#!/usr/bin/env python3
"""Build the `control` fixture (G11 / S48) through MPS MCP, logging every call.

usage: MPS_MCP_URL=... [CONTROL_PROJ=<dir>] build_control.py <log-file> <phase> [args]
phase: language | editors | editors2 | parse <java-file> | convert <Samples-ref> [m1,m2,...] |
       method <Samples-ref> <method-name> <java-file>
Assumes <BUILD>/control (or CONTROL_PROJ) is synthesized and open in MPS with no other copy of the language open.
Checking, closing and tarring are manual (FIXTURE.md step 6).
"""
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged, BUILD  # noqa: E402

PROJ = Path(os.environ["CONTROL_PROJ"]) if os.environ.get("CONTROL_PROJ") else BUILD / "control"
L = "mcp.study.control"
BL = "jetbrains.mps.baseLanguage"
S = f"{BL}.structure"


def main():
    log, phase = sys.argv[1], sys.argv[2]
    call = Logged(log, PROJ)
    if phase == "language":
        r = call("mps_mcp_create_module", {"type": "language", "name": L, "directory": str(PROJ / "languages" / L),
                                           "withSandbox": True})
        print(json.dumps(r["data"].get("models")))
        print(call("mps_mcp_module_dependency", {"operation": "ADD", "moduleName": L, "targetModule": BL,
                                                 "scope": "Extends"}))
        concepts = [
            {"name": "LoopStatement", "extends": f"{S}.AbstractLoopStatement", "conceptAlias": "loop"},
            {"name": "WhenStatement", "extends": f"{S}.Statement", "conceptAlias": "when",
             "children": [{"role": "clauses", "target": "WhenClause", "multiple": True, "optional": False},
                          {"role": "otherwise", "target": f"{S}.StatementList", "multiple": False, "optional": True}]},
            {"name": "WhenClause",
             "children": [{"role": "condition", "target": f"{S}.Expression", "multiple": False, "optional": False},
                          {"role": "body", "target": f"{S}.StatementList", "multiple": False, "optional": False}]},
        ]
        r = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": json.dumps(
            {"structureModelRef": f"{L}.structure", "make": True, "conceptsJson": concepts})})
        print(json.dumps(r)[:2000])
    elif phase == "editors":
        for c in ("LoopStatement", "WhenStatement", "WhenClause"):
            r = call("mps_mcp_scaffold_editor", {"conceptRef": f"{L}.structure.{c}", "modelReference": f"{L}.editor"})
            print(c, json.dumps(r)[:600])
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [L], "rebuild": True})})
        print("make", json.dumps(r)[:800])

    elif phase == "editors2":
        ED = "jetbrains.mps.lang.editor.structure."
        STR = "r:0c729c4d-e872-49a3-badf-c23f3e509c55(mcp.study.control.structure)/"
        def const(t, nl=False, indent=False):
            d = {"concept": ED + "CellModel_Constant", "properties": [{"name": "text", "value": t}]}
            st = []
            if nl:
                st.append({"concept": ED + "IndentLayoutOnNewLineStyleClassItem", "properties": [{"name": "flag", "value": "true"}]})
            if st:
                d["children"] = [{"role": "styleItem", "nodes": st}]
            return d
        def ref(link, nl=False, indent=False, newline_children=False, lst=False):
            d = {"concept": ED + ("CellModel_RefNodeList" if lst else "CellModel_RefNode"),
                 "references": [{"role": "relationDeclaration", "target": link}]}
            st = []
            if nl:
                st.append({"concept": ED + "IndentLayoutOnNewLineStyleClassItem", "properties": [{"name": "flag", "value": "true"}]})
            if indent:
                st.append({"concept": ED + "IndentLayoutIndentStyleClassItem", "properties": [{"name": "flag", "value": "true"}]})
            if newline_children:
                st.append({"concept": ED + "IndentLayoutNewLineChildrenStyleClassItem", "properties": [{"name": "flag", "value": "true"}]})
            ch = []
            if lst:
                ch.append({"role": "cellLayout", "nodes": [{"concept": ED + "CellLayout_Indent"}]})
            if st:
                ch.append({"role": "styleItem", "nodes": st})
            if ch:
                d["children"] = ch
            return d
        def coll(cells):
            return {"concept": ED + "CellModel_Collection", "children": [
                {"role": "cellLayout", "nodes": [{"concept": ED + "CellLayout_Indent"}]},
                {"role": "childCellModel", "nodes": cells}]}
        body = "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1154032183016"
        eds = {
            "1628067716209010597": coll([const("loop"), const("{"), ref(body, nl=True, indent=True), const("}", nl=True)]),
            "1628067716209010617": coll([const("when"), const("{"),
                                         ref(STR + "1628067716209002593", nl=True, indent=True, newline_children=True, lst=True),
                                         const("}", nl=True), const("otherwise"), const("{"),
                                         ref(STR + "1628067716209002594", nl=True, indent=True), const("}", nl=True)]),
        }
        clause = coll([ref(STR + "1628067716209002595"), const("->"), const("{"), ref(STR + "1628067716209002596", nl=True, indent=True), const("}", nl=True)])
        eds["1628067716209010638"] = clause
        import tempfile, os
        for root, cm in eds.items():
            ref_ = f"r:8ba38bde-bf64-4de3-83a5-a87b356f957a(mcp.study.control.editor)/{root}"
            cells = {"1628067716209010597": "1628067716209010599", "1628067716209010617": "1628067716209010619",
                     "1628067716209010638": "1628067716209010640"}
            cref = f"r:8ba38bde-bf64-4de3-83a5-a87b356f957a(mcp.study.control.editor)/{cells[root]}"
            fd, path = tempfile.mkstemp(suffix=".json", dir=os.environ.get("TMPDIR"))
            os.write(fd, json.dumps(cm).encode()); os.close(fd)
            r = call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": cref, "childJson": path})
            print(root, json.dumps(r)[:300])
        r = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": [L], "rebuild": True})})
        print("make", json.dumps(r)[:500])
    elif phase == "parse":
        code = Path(sys.argv[3]).read_text()
        r = call("mps_mcp_parse_java_and_insert", {"parameters": json.dumps({
            "code": code, "featureKind": "CLASS", "insert": {"mode": "root", "modelRef": f"{L}.sandbox"}})})
        print(json.dumps(r)[:1500])

    elif phase == "convert":
        cls = sys.argv[3]
        WHEN_METHODS = set(sys.argv[4].split(",")) if len(sys.argv) > 4 else {"pick", "sign", "name"}

        def deep(ref):
            r = call("mps_mcp_print_node", {"nodeReference": ref, "format": "JSON", "deep": True, "maxInlineBytes": 10})
            return r["data"]

        def kids(node, role):
            for c in node.get("children", []):
                if c["role"] == role:
                    return c["nodes"]
            return []

        def add(parent, role, concept, pos=None):
            args = {"operation": "ADD", "kind": "CHILD", "nodeReference": parent, "childRole": role,
                    "childJson": json.dumps({"concept": concept}), "responseDetail": "summary"}
            if pos is not None:
                args["position"] = pos
            r = call("mps_mcp_update_node", args)
            return r["data"]["nodes"][0]["reference"]

        def move(node, parent, role):
            r = call("mps_mcp_alter_nodes", {"operation": "MOVE_NODE_TO_PARENT", "parameters": json.dumps(
                {"nodeReference": node, "newParentRef": parent, "role": role})}, must=False)
            if not r.get("ok") and r.get("details", {}).get("occupant"):
                call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": r["details"]["occupant"]})
                r = call("mps_mcp_alter_nodes", {"operation": "MOVE_NODE_TO_PARENT", "parameters": json.dumps(
                    {"nodeReference": node, "newParentRef": parent, "role": role})})
            elif not r.get("ok"):
                raise SystemExit(json.dumps(r)[:1500])

        def delete(node):
            call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": node})

        root = deep(cls)
        for m in kids(root, "member"):
            mname = m["name"] if "name" in m else next(p["value"] for p in m["properties"] if p["name"] == "name")
            if mname not in WHEN_METHODS and len(sys.argv) > 4:
                continue
            body = kids(m, "body")[0]
            stmts = kids(body, "statement")
            for idx, st in enumerate(stmts):
                c = st["concept"].split(".")[-1]
                if c == "WhileStatement":
                    loop = add(body["reference"], "statement", f"{L}.structure.LoopStatement", idx)
                    move(kids(st, "body")[0]["reference"], loop, "body")
                    delete(st["reference"])
                    print(mname, "loop", loop)
                elif c == "IfStatement" and mname in WHEN_METHODS:
                    when = add(body["reference"], "statement", f"{L}.structure.WhenStatement", idx)
                    cur, other = st, None
                    branches = []
                    while True:
                        branches.append((kids(cur, "condition")[0], kids(cur, "ifTrue")[0]))
                        for e in kids(cur, "elsifClauses"):
                            branches.append((kids(e, "condition")[0], kids(e, "statementList")[0]))
                        fals = kids(cur, "ifFalseStatement")
                        if not fals:
                            break
                        if fals[0]["concept"].split(".")[-1] == "IfStatement":
                            cur = fals[0]
                            continue
                        other = kids(fals[0], "statements")[0]
                        break
                    for cond, blk in branches:
                        cl = add(when, "clauses", f"{L}.structure.WhenClause")
                        move(cond["reference"], cl, "condition")
                        move(blk["reference"], cl, "body")
                    if other:
                        move(other["reference"], when, "otherwise")
                    delete(st["reference"])
                    print(mname, "when", when)

    elif phase == "method":
        # replace one method of the class by a freshly parsed one at the same position
        cls, mname, javafile = sys.argv[3], sys.argv[4], sys.argv[5]
        r = call("mps_mcp_print_node", {"nodeReference": cls, "format": "JSON", "deep": True, "maxInlineBytes": 10})
        members = next(c["nodes"] for c in r["data"]["children"] if c["role"] == "member")
        idx, old = next((i, m) for i, m in enumerate(members) if m.get("name") == mname)
        call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": old["reference"]})
        r = call("mps_mcp_parse_java_and_insert", {"parameters": json.dumps({
            "code": Path(javafile).read_text(), "featureKind": "METHOD",
            "insert": {"mode": "child", "parentRef": cls, "role": "member", "position": idx}})})
        print(json.dumps(r)[:600])


if __name__ == "__main__":
    main()
