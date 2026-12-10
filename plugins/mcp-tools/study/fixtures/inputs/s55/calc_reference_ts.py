#!/usr/bin/env python3
"""Reference typesystem for the G9 walk (calc language), emitted as one JSON array of roots.

usage: MPS_MCP_URL=... calc_reference_ts.py <project-dir> <out.json> [variant ...] [insert]
With `insert` it replaces every typesystem root and makes the language; `byname` keeps the TypeVarReferences as names
(no post-insert SET REFERENCE), to confirm D257's fix live.
Fetches the calc structure ids over MCP and writes the blueprint array; insert it with
mps_mcp_insert_root_node_from_json into mcp.study.calc.typesystem.
Variants (walk discrimination): see VARIANTS below.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from build_fixture import Logged  # noqa: E402

BL = "jetbrains.mps.baseLanguage.structure."
TS = "jetbrains.mps.lang.typesystem.structure."
SM = "jetbrains.mps.lang.smodel.structure."
Q = "jetbrains.mps.lang.quotation.structure."
C = "mcp.study.calc.structure."
PRES = "r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/1213877396640"
NAME = "r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1169194664001"


def node(concept, props=None, refs=None, children=None):
    d = {"concept": concept}
    if props:
        d["properties"] = [{"name": k, "value": ("true" if v is True else "false" if v is False else str(v))}
                           for k, v in props.items() if v is not None]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if children:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in children.items()]
    return d


def main():
    proj, out = sys.argv[1], sys.argv[2]
    variants = set(sys.argv[3:])
    call = Logged("/dev/null", proj)
    det = call("mps_mcp_get_concept_details", {"languageRefs": "mcp.study.calc", "detail": "shape",
                                               "maxInlineBytes": 10})["data"]
    feat, cref = {}, {}
    for c in det:
        cn = c["qualifiedName"].split(".")[-1]
        cref[cn] = c["sourceNode"]
        for kind in ("properties", "children", "references"):
            for f in c[kind]:
                feat[(cn, f["name"])] = f["sourceNode"]

    anr = lambda n: node(TS + "ApplicableNodeReference", refs={"applicableNode": n})
    dot = lambda o, op: node(BL + "DotExpression", children={"operand": o, "operation": op})
    link = lambda cn, l: node(SM + "SLinkAccess", refs={"link": feat[(cn, l)]})
    links = lambda cn, l: node(SM + "SLinkListAccess", refs={"link": feat[(cn, l)]})
    typeof = lambda e: node(TS + "TypeOfExpression", children={"term": e})
    ntc = lambda e: node(TS + "NormalTypeClause", children={"normalType": e})
    eq = lambda l, r: node(TS + "CreateEquationStatement", children={"leftExpression": ntc(l), "rightExpression": ntc(r)})
    ge = lambda l, r: node(TS + "CreateGreaterThanInequationStatement", children={"leftExpression": ntc(l), "rightExpression": ntc(r)})
    le = lambda l, r: node(TS + "CreateLessThanInequationStatement", children={"leftExpression": ntc(l), "rightExpression": ntc(r)})
    quote = lambda n: node(Q + "Quotation", children={"quotedNode": n})
    calc = lambda cn, **kw: node(C + cn, **kw)
    sl = lambda *st: node(BL + "StatementList", children={"statement": list(st)} if st else None)
    es = lambda e: node(BL + "ExpressionStatement", children={"expression": e})
    s = lambda v: node(BL + "StringLiteral", props={"value": v})
    def plus(*xs):
        e = xs[0]
        for x in xs[1:]:
            e = node(BL + "PlusExpression", children={"leftExpression": e, "rightExpression": x})
        return e
    andx = lambda a, b: node(BL + "AndExpression", children={"leftExpression": a, "rightExpression": b})
    notx = lambda a: node(BL + "NotExpression", children={"expression": a})
    isSub = lambda a, b: node(TS + "IsSubtypeExpression", children={"subtypeExpression": a, "supertypeExpression": b})
    inst = lambda e, cn: dot(e, node(SM + "Node_IsInstanceOfOperation", children={
        "conceptArgument": node(SM + "RefConcept_Reference", refs={"conceptDeclaration": cref[cn]})}))
    wcr = lambda n: node(TS + "WhenConcreteVariableReference", refs={"whenConcreteVar": n})
    def when(arg, var, *body):
        return node(TS + "WhenConcreteStatement", children={
            "argument": arg,
            "argumentRepresentator": node(TS + "WhenConcreteVariableDeclaration", props={"name": var},
                                          children={"type": node(BL + "UndefinedType")}),
            "body": sl(*body)})
    def iff(cond, then, elifs=(), other=None):
        ch = {"condition": cond, "ifTrue": sl(*then)}
        if elifs:
            ch["elsifClauses"] = [node(BL + "ElsifClause", children={"condition": c, "statementList": sl(*b)}) for c, b in elifs]
        if other is not None:
            ch["ifFalseStatement"] = node(BL + "BlockStatement", children={"statements": sl(*other)})
        return node(BL + "IfStatement", children=ch)
    def rule(name, cn, param, *body):
        return node(TS + "InferenceRule", props={"name": name}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": param}, refs={"concept": cref[cn]}),
            "body": sl(*body)})
    def error(msg, target, fix=None):
        ch = {"errorString": msg, "nodeToReport": target}
        if fix:
            ch["helginsIntention"] = fix
        return node(TS + "ReportErrorStatement", children=ch)

    roots = []
    roots_extra = []
    for cn, t in (("IntLiteral", "IntType"), ("DecLiteral", "DecType"), ("BoolLiteral", "BoolType")):
        p = "lit" + cn[0]
        roots.append(rule("typeof_" + cn, cn, p, eq(typeof(anr(p)), quote(calc(t)))))
    roots.append(rule("typeof_EntryRef", "EntryRef", "ref", eq(typeof(anr("ref")), typeof(dot(anr("ref"), link("EntryRef", "entry"))))))

    vtref = (lambda: node(BL + "VariableReference", refs={"variableDeclaration": "vt"})) if "checkrule" in variants else (lambda: wcr("vt"))
    fix = node(TS + "TypesystemIntention", refs={"quickFix": "ChangeDeclaredType"}, children={"actualArgument": [
        node(TS + "TypesystemIntentionArgument", refs={"quickFixArgument": "entryArg"}, children={"value": anr("entry")}),
        node(TS + "TypesystemIntentionArgument", refs={"quickFixArgument": "typeArg"}, children={"value": node(
            SM + "SNodeTypeCastExpression", children={"leftExpression": vtref(), "conceptArgument": node(
                SM + "RefConcept_Reference", refs={"conceptDeclaration": cref["CalcType"]})})})]})
    declared = lambda: dot(anr("entry"), link("Entry", "declaredType"))
    pres = (lambda e: e) if "toString" in variants else (lambda e: dot(e, node(
        "jetbrains.mps.lang.behavior.structure.Node_ConceptMethodCall", refs={"baseMethodDeclaration": PRES})))
    msg = plus(s("'"), dot(anr("entry"), node(SM + "SPropertyAccess", refs={"property": NAME})),
               s("' is declared "), pres(declared()), s(" but its value is "), pres(vtref()))
    if "checkrule" in variants:
        entry_with = [eq(typeof(anr("entry")), declared())]
        lvd = node(BL + "LocalVariableDeclarationStatement", children={"localVariableDeclaration": node(
            BL + "LocalVariableDeclaration", props={"name": "vt"}, children={
                "type": node(SM + "SNodeType"),
                "initializer": dot(dot(anr("entry"), link("Entry", "value")), node(TS + "Node_TypeOperation"))})})
        roots_extra = [node(TS + "NonTypesystemRule", props={"name": "check_Entry"}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": "entry"}, refs={"concept": cref["Entry"]}),
            "body": sl(iff(dot(declared(), node(SM + "Node_IsNotNullOperation")), [lvd,
                iff(andx(dot(vtref(), node(SM + "Node_IsNotNullOperation")), notx(isSub(vtref(), declared()))),
                    [error(msg, anr("entry"), fix)])]))})]
    elif "ineq" in variants:
        # V: the fit as an inequation with errorString + quick fix (no when concrete for the check)
        check = le(typeof(dot(anr("entry"), link("Entry", "value"))), declared())
        check["children"].append({"role": "errorString", "nodes": [s("value does not fit the declared type")]})
        entry_with = [eq(typeof(anr("entry")), declared()), check]
    else:
        entry_with = [eq(typeof(anr("entry")), declared())] + (
            [le(typeof(dot(anr("entry"), link("Entry", "value"))), declared())] if "double" in variants else []) + [
                      when(typeof(dot(anr("entry"), link("Entry", "value"))), "vt",
                           iff(notx(isSub(wcr("vt"), declared())), [error(msg, anr("entry"), fix)]))]
    roots.append(rule("typeof_Entry", "Entry", "entry",
                      iff(dot(declared(), node(SM + "Node_IsNotNullOperation")), entry_with,
                          other=[eq(typeof(anr("entry")), typeof(dot(anr("entry"), link("Entry", "value"))))])))

    roots.extend(roots_extra)

    def binop(name, cn, p, int_result, both_result):
        alias = dot(dot(anr(p), node(SM + "Node_GetSConceptOperation")), node(SM + "ConceptAliasOperation"))
        err = error(plus(s("operator "), alias, s(" cannot be applied to "), pres(wcr("l")), s(" and "), pres(wcr("r"))), anr(p))
        num = andx(isSub(wcr("l"), quote(calc("DecType"))), isSub(wcr("r"), quote(calc("DecType"))))
        if int_result and "nointcase" not in variants:
            body = iff(andx(inst(wcr("l"), "IntType"), inst(wcr("r"), "IntType")),
                       [eq(typeof(anr(p)), quote(calc(int_result)))],
                       elifs=[(num, [eq(typeof(anr(p)), quote(calc(both_result)))])], other=[err])
        else:
            body = iff(num, [eq(typeof(anr(p)), quote(calc(both_result)))], other=[err])
        return rule(name, cn, p, when(typeof(dot(anr(p), link("BinaryExpr", "left"))), "l",
                                      when(typeof(dot(anr(p), link("BinaryExpr", "right"))), "r", body)))
    roots.append(binop("typeof_ArithExpr", "ArithExpr", "arith", "IntType", "DecType"))
    roots.append(binop("typeof_LessExpr", "LessExpr", "less", None, "BoolType"))

    tv = node(TS + "TypeVarDeclaration", props={"name": "T"})
    tvr = lambda: node(TS + "TypeVarReference", refs={"typeVarDeclaration": "T"})
    placeholder = calc("CalcType")
    placeholder["children"] = [{"role": "smodelAttribute", "nodes": [node(Q + "Antiquotation", children={"expression": tvr()})]}]
    lt = quote(calc("ListType", children={"elementType": placeholder}))
    each = node(BL + "ForeachStatement", children={
        "variable": node(BL + "LocalVariableDeclaration", props={"name": "el"},
                         children={"type": node(SM + "SNodeType", refs={"concept": cref["CalcExpr"]})}),
        "iterable": dot(anr("list"), links("ListLiteral", "elements")),
        "body": sl((eq if "eqlist" in variants else ge)(tvr(), typeof(node(BL + "VariableReference", refs={"variableDeclaration": "el"}))))})
    roots.append(rule("typeof_ListLiteral", "ListLiteral", "list", tv, each, eq(typeof(anr("list")), lt)))

    if "nosubtype" not in variants: roots.append(node(TS + "SubtypingRule", props={"name": "Int_extends_Dec"}, children={
        "applicableNode": node(TS + "ConceptReference", props={"name": "intType"}, refs={"concept": cref["IntType"]}),
        "body": sl(node(BL + "ReturnStatement", children={"expression": quote(calc("DecType"))}))}))
    if "subcov" in variants:
        sv = lambda: node(BL + "VariableReference", refs={"variableDeclaration": "sup"})
        ph = calc("CalcType")
        ph["children"] = [{"role": "smodelAttribute", "nodes": [node(Q + "Antiquotation", children={"expression": node(
            SM + "SNodeTypeCastExpression", children={"leftExpression": sv(), "conceptArgument": node(
                SM + "RefConcept_Reference", refs={"conceptDeclaration": cref["CalcType"]})})})]}]
        roots.append(node(TS + "SubtypingRule", props={"name": "supertypes_of_List"}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": "lt"}, refs={"concept": cref["ListType"]}),
            "body": sl(node(BL + "ForeachStatement", children={
                "variable": node(BL + "LocalVariableDeclaration", props={"name": "sup"}, children={"type": node(SM + "SNodeType")}),
                "iterable": node(TS + "ImmediateSupertypesExpression", children={"subtypeExpression": dot(anr("lt"), link("ListType", "elementType"))}),
                "body": sl(node(BL + "ReturnStatement", children={"expression": quote(calc("ListType", children={"elementType": ph}))}))}),
                node(BL + "ReturnStatement", children={"expression": node(BL + "NullLiteral")}))}))
    elif "noreplace" not in variants:
        roots.append(node(TS + "InequationReplacementRule", props={"name": "List_subtypeOf_List"}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": "subList"}, refs={"concept": cref["ListType"]}),
            "supertypeNode": node(TS + "ConceptReference", props={"name": "superList"}, refs={"concept": cref["ListType"]}),
            "body": sl(le(dot(anr("subList"), link("ListType", "elementType")), dot(anr("superList"), link("ListType", "elementType"))))}))

    qar = lambda n: node(TS + "QuickFixArgumentReference", refs={"quickFixArgument": n})
    roots.append(node(TS + "TypesystemQuickFix", props={"name": "ChangeDeclaredType"}, children={
        "quickFixArgument": [
            node(TS + "QuickFixArgument", props={"name": "entryArg"}, children={"argumentType": node(SM + "SNodeType", refs={"concept": cref["Entry"]})}),
            node(TS + "QuickFixArgument", props={"name": "typeArg"}, children={"argumentType": node(SM + "SNodeType", refs={"concept": cref["CalcType"]})})],
        "descriptionBlock": node(TS + "QuickFixDescriptionBlock", children={"body": sl(es(s("Change the declared type to the value's type")))}),
        "executeBlock": node(TS + "QuickFixExecuteBlock", children={"body": sl(es(node(BL + "AssignmentExpression", children={
            "lValue": dot(qar("entryArg"), link("Entry", "declaredType")),
            "rValue": dot(qar("typeArg"), node(SM + "Node_CopyOperation"))})))})}))
    Path(out).write_text(json.dumps(roots, indent=1))
    print(json.dumps({"roots": len(roots), "path": out, "bytes": Path(out).stat().st_size}))
    if "insert" in variants:
        TSM = "mcp.study.calc.typesystem"
        old = call("mps_mcp_get_project_structure", {"startingPoint": TSM, "includeNodes": True, "nodeDetail": "names"})["data"]
        olds = [n["reference"] for n in _roots(old)]
        for r in olds:
            call("mps_mcp_update_root_node_from_json", {"operation": "DELETE", "nodeReference": r})
        res = call("mps_mcp_insert_root_node_from_json", {"modelReference": TSM, "json": out, "responseDetail": "summary"})
        print(json.dumps(res["data"]["fixReferences"]), res.get("warnings"))
        tl = next(x["reference"] for x in res["data"]["roots"] if x["name"] == "typeof_ListLiteral")
        decl = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({
            "conceptRef": TS + "TypeVarDeclaration", "scope": "roots", "roots": [tl]})})["data"]
        refs = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({
            "conceptRef": TS + "TypeVarReference", "scope": "roots", "roots": [tl]})})["data"]
        if "byname" not in variants:
            call("mps_mcp_update_node", {"operation": "SET", "kind": "REFERENCE", "references": [
                [r["reference"], "typeVarDeclaration", decl[0]["reference"]] for r in refs]})
        print(json.dumps(call("mps_mcp_check_root_node_problems", {"nodeReference": TSM})["data"])[:800])
        mk = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": ["mcp.study.calc"], "rebuild": True})})
        print(json.dumps(mk["data"])[:400])


def _roots(m):
    out = []
    def walk(x):
        if isinstance(x, dict):
            if x.get("isRoot") or (x.get("reference", "").count("/") and x.get("concept") in (
                    "InferenceRule", "SubtypingRule", "InequationReplacementRule", "TypesystemQuickFix", "ComparisonRule",
                    "NonTypesystemRule", "SubstituteTypeRule")):
                out.append(x)
                return
            for v in x.values():
                walk(v)
        elif isinstance(x, list):
            for v in x:
                walk(v)
    walk(m)
    return out


if __name__ == "__main__":
    main()
