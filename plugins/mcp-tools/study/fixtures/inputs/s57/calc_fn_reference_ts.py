#!/usr/bin/env python3
"""G31-cell reference typesystem, installed on a `calc-fn` copy (calc-typed + S56 reference + ranges and functions).

usage: MPS_MCP_URL=... calc_fn_reference_ts.py <project-dir> [variant ...]
Rerunnable: lets CalcType implement IType (once, with a rebuild), deletes the roots it owns, inserts them again, sets
Int_extends_Dec's weak flag, rewrites the fit check's message target, checks and makes the language.
The prompt's reference is the variant `joinwhen` (abs by when concrete + isSubtype(… join …)); without it abs is the
inequation form, whose errorString is lost (W2).
Variants: see VARIANTS.
"""
import json, sys, tempfile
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
TSM = "mcp.study.calc.typesystem"
VARIANTS = {
    # wrong
    "strongrule": "Int_extends_Dec stays strong (round(count) accepted)",
    "weakineq": "round checks with a weak :<=: (round(count) accepted)",
    "instof": "helper tests isInstanceOf(ListType) instead of coerce (sum(days) fails)",
    "notarget": "fit check without a message target",
    "infer": "round / abs use infer instead of check",
    "nojoin": "abs checks :<=: <Dec> only (abs(week) fails)",
    "inline": "no helper: sum and avg each carry the coerce code",
    # probes of the engine
    "reftarget": "fit check targets the declaredType child (ReferenceMessageTarget on a containment link)",
    "coercestmt": "helper uses a coerce statement instead of the expression",
    "joinmsg": "abs keeps the engine's default message (no errorString)",
    "joinwhen": "abs as when concrete + isSubtype(t :< join(Dec | Hours)) + error",
    "doubleabs": "joinwhen plus check(typeof(abs.value) :<=: join) (two errors on flag)",
    "wrongnode": "sum/avg error on the argument, abs error on the call",
}


def node(concept, props=None, refs=None, children=None):
    d = {"concept": concept}
    if props:
        d["properties"] = [{"name": k, "value": ("true" if v is True else "false" if v is False else str(v))} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if children:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in children.items()]
    return d


def main():
    proj = sys.argv[1]
    variants = set(sys.argv[2:])
    bad = variants - set(VARIANTS)
    if bad:
        sys.exit(f"unknown variants {bad}; known: {json.dumps(VARIANTS, indent=1)}")
    call = Logged("/dev/null", proj)
    det = call("mps_mcp_get_concept_details", {"languageRefs": "mcp.study.calc", "detail": "shape", "maxInlineBytes": 10})["data"]
    feat, cref = {}, {}
    for c in det:
        cn = c["qualifiedName"].split(".")[-1]
        cref[cn] = c["sourceNode"]
        for kind in ("properties", "children", "references"):
            for f in c[kind]:
                feat[(cn, f["name"])] = f["sourceNode"]
    # join(...) needs IType on the calc types (W1): CalcType implements IType, then rebuild
    ITYPE = "r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1234971358450"
    ct = call("mps_mcp_print_node", {"nodeReference": cref["CalcType"], "format": "JSON", "deep": True, "maxInlineBytes": 100000})["data"]
    impl = [x for c in ct["children"] if c["role"] == "implements" for x in c.get("nodes", [])]
    if not any(r.get("targetReference") == ITYPE or r.get("target") == "IType" for x in impl for r in x.get("references", [])):
        fd, path = tempfile.mkstemp(suffix=".json"); Path(path).write_text(json.dumps(node(
            "jetbrains.mps.lang.structure.structure.InterfaceConceptReference", refs={"intfc": ITYPE})))
        r = call("mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": cref["CalcType"],
                                         "childRole": "implements", "childJson": path})
        print("CalcType implements IType", r.get("ok"))
        mk = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": ["mcp.study.calc"], "rebuild": True})})
        print("structure make", (mk.get("data") or mk).get("success"))
    anr = lambda n: node(TS + "ApplicableNodeReference", refs={"applicableNode": n})
    dot = lambda o, op: node(BL + "DotExpression", children={"operand": o, "operation": op})
    link = lambda cn, l: node(SM + "SLinkAccess", refs={"link": feat[(cn, l)]})
    typeof = lambda e: node(TS + "TypeOfExpression", children={"term": e})
    ntc = lambda e: node(TS + "NormalTypeClause", children={"normalType": e})
    eq = lambda l, r: node(TS + "CreateEquationStatement", children={"leftExpression": ntc(l), "rightExpression": ntc(r)})
    quote = lambda n: node(Q + "Quotation", children={"quotedNode": n})
    calc = lambda cn, **kw: node(C + cn, **kw)
    sl = lambda *st: node(BL + "StatementList", children={"statement": list(st)} if st else None)
    s = lambda v: node(BL + "StringLiteral", props={"value": v})
    plus = lambda a, b: node(BL + "PlusExpression", children={"leftExpression": a, "rightExpression": b})
    wcr = lambda n: node(TS + "WhenConcreteVariableReference", refs={"whenConcreteVar": n})
    vr = lambda n: node(BL + "VariableReference", refs={"variableDeclaration": n})
    pres = lambda e: dot(e, node("jetbrains.mps.lang.behavior.structure.Node_ConceptMethodCall", refs={"baseMethodDeclaration": PRES}))
    isnull = lambda e: dot(e, node(SM + "Node_IsNullOperation"))
    ntype = lambda cn=None: node(SM + "SNodeType", refs={"concept": cref[cn]} if cn else None)
    isSub = lambda a, b: node(TS + "IsSubtypeExpression", children={"subtypeExpression": a, "supertypeExpression": b})
    ret = lambda e=None: node(BL + "ReturnStatement", children={"expression": e} if e else None)
    def local(name, t, init):
        return node(BL + "LocalVariableDeclarationStatement", children={"localVariableDeclaration": node(
            BL + "LocalVariableDeclaration", props={"name": name}, children={"type": t, "initializer": init})})
    def when(arg, var, *body):
        return node(TS + "WhenConcreteStatement", children={
            "argument": arg, "argumentRepresentator": node(TS + "WhenConcreteVariableDeclaration", props={"name": var},
                                                           children={"type": node(BL + "UndefinedType")}), "body": sl(*body)})
    def iff(cond, then, other=None):
        ch = {"condition": cond, "ifTrue": sl(*then)}
        if other is not None:
            ch["ifFalseStatement"] = node(BL + "BlockStatement", children={"statements": sl(*other)})
        return node(BL + "IfStatement", children=ch)
    def rule(name, cn, param, *body):
        return node(TS + "InferenceRule", props={"name": name}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": param}, refs={"concept": cref[cn]}), "body": sl(*body)})
    error = lambda msg, target: node(TS + "ReportErrorStatement", children={"errorString": msg, "nodeToReport": target})

    roots = []
    # helper class: the element type of anything that is a list of numbers or hours, else null
    def elem_body(tparam):
        t = vr(tparam)
        if "instof" in variants:
            get_lt = [local("lt", ntype("ListType"), node(SM + "SNodeTypeCastExpression", refs={"concept": cref["ListType"]},
                                                          children={"leftExpression": t, }))]
            get_lt = [iff(node(BL + "NotExpression", children={"expression": dot(vr(tparam), node(SM + "Node_IsInstanceOfOperation", children={
                "conceptArgument": node(SM + "RefConcept_Reference", refs={"conceptDeclaration": cref["ListType"]})}))}), [ret(node(BL + "NullLiteral"))])] + get_lt
        else:
            get_lt = [local("lt", ntype("ListType"), node(TS + "CoerceExpression", children={
                "nodeToCoerce": t, "pattern": node(TS + "ConceptReference", props={"name": "list"}, refs={"concept": cref["ListType"]})}))]
        if "coercestmt" in variants:
            ltref = node(TS + "ApplicableNodeReference", refs={"applicableNode": "lt"})
            return [node(TS + "CoerceStatement", children={
                "nodeToCoerce": t, "pattern": node(TS + "ConceptReference", props={"name": "lt"}, refs={"concept": cref["ListType"]}),
                "body": sl(local("et", ntype("CalcType"), dot(ltref, link("ListType", "elementType"))),
                           iff(node(BL + "OrExpression", children={"leftExpression": isSub(vr("et"), quote(calc("DecType"))),
                                                                    "rightExpression": isSub(vr("et"), quote(calc("HoursType")))}), [ret(vr("et"))]))}),
                    ret(node(BL + "NullLiteral"))]
        et = dot(vr("lt"), link("ListType", "elementType"))
        return get_lt + [
            iff(isnull(vr("lt")), [ret(node(BL + "NullLiteral"))]),
            local("et", ntype("CalcType"), et),
            iff(node(BL + "OrExpression", children={"leftExpression": isSub(vr("et"), quote(calc("DecType"))),
                                                     "rightExpression": isSub(vr("et"), quote(calc("HoursType")))}), [ret(vr("et"))]),
            ret(node(BL + "NullLiteral"))]
    pub = lambda: node(BL + "PublicVisibility")
    method = node(BL + "StaticMethodDeclaration", props={"name": "numericElementType"}, children={
        "returnType": ntype("CalcType"), "visibility": pub(),
        "parameter": node(BL + "ParameterDeclaration", props={"name": "type"}, children={"type": ntype()}),
        "body": sl(*elem_body("type"))})
    helper_ref = "CalcTypes.numericElementType"
    if "inline" not in variants:
        roots.append(node(BL + "ClassConcept", props={"name": "CalcTypes"}, children={"visibility": pub(), "member": [method]}))

    def elem_of(tvar):
        if "inline" in variants:
            return None
        return node(BL + "StaticMethodCall", refs={"classConcept": "CalcTypes", "baseMethodDeclaration": "numericElementType"},
                    children={"actualArgument": wcr(tvar)})

    def list_rule(name, cn, p, alias, result):
        lt = wcr("lt")
        if "inline" in variants:
            pre = [local("l2", ntype("ListType"), node(TS + "CoerceExpression", children={
                "nodeToCoerce": wcr("lt"), "pattern": node(TS + "ConceptReference", props={"name": "list"}, refs={"concept": cref["ListType"]})})),
                local("et", ntype("CalcType"), node(BL + "TernaryOperatorExpression", children={
                    "condition": isnull(vr("l2")), "ifTrue": node(BL + "NullLiteral"), "ifFalse": dot(vr("l2"), link("ListType", "elementType"))}))]
        else:
            pre = [local("et", ntype("CalcType"), elem_of("lt"))]
        err = error(plus(s(alias + " needs a list of numbers or hours, got "), pres(lt)), dot(anr(p), link(cn, "list")) if "wrongnode" in variants else anr(p))
        return rule(name, cn, p, when(typeof(dot(anr(p), link(cn, "list"))), "lt",
                                      *pre, iff(isnull(vr("et")), [err], result(p))))
    roots.append(list_rule("typeof_SumExpr", "SumExpr", "sum", "sum", lambda p: [eq(typeof(anr(p)), vr("et"))]))
    roots.append(list_rule("typeof_AvgExpr", "AvgExpr", "avg", "avg", lambda p: [
        iff(isSub(vr("et"), quote(calc("HoursType"))), [eq(typeof(anr(p)), quote(calc("HoursType")))],
            [eq(typeof(anr(p)), quote(calc("DecType")))])]))

    check = "infer" not in variants
    strong = TS + ("CreateLessThanInequationStatement" if "weakineq" in variants else "CreateStrongLessThanInequationStatement")
    round_ineq = node(strong, props={"checkOnly": check}, children={
        "leftExpression": ntc(typeof(dot(anr("round"), link("RoundExpr", "value")))), "rightExpression": ntc(quote(calc("DecType")))})
    roots.append(rule("typeof_RoundExpr", "RoundExpr", "round", round_ineq, eq(typeof(anr("round")), quote(calc("IntType")))))
    sup = quote(calc("DecType")) if "nojoin" in variants else quote(node(TS + "JoinType", children={"argument": [calc("DecType"), calc("HoursType")]}))
    abs_ch = {"leftExpression": ntc(typeof(dot(anr("abs"), link("AbsExpr", "value")))), "rightExpression": ntc(sup)}
    if "joinmsg" not in variants:
        abs_ch["errorString"] = plus(s("abs needs a number or hours, got "), pres(typeof(dot(anr("abs"), link("AbsExpr", "value")))))
    if "joinwhen" in variants:
        jt = quote(node(TS + "JoinType", children={"argument": [calc("DecType"), calc("HoursType")]}))
        aerr = error(plus(s("abs needs a number or hours, got "), pres(wcr("vt"))), anr("abs") if "wrongnode" in variants else dot(anr("abs"), link("AbsExpr", "value")))
        extra = [node(TS + "CreateLessThanInequationStatement", props={"checkOnly": True}, children={
            "leftExpression": ntc(typeof(dot(anr("abs"), link("AbsExpr", "value")))), "rightExpression": ntc(quote(node(TS + "JoinType", children={"argument": [calc("DecType"), calc("HoursType")]})))})] if "doubleabs" in variants else []
        roots.append(rule("typeof_AbsExpr", "AbsExpr", "abs",
                          when(typeof(dot(anr("abs"), link("AbsExpr", "value"))), "vt",
                               iff(node(BL + "NotExpression", children={"expression": isSub(wcr("vt"), jt)}), [aerr])),
                          *extra, eq(typeof(anr("abs")), typeof(dot(anr("abs"), link("AbsExpr", "value"))))))
    else:
        roots.append(rule("typeof_AbsExpr", "AbsExpr", "abs", node(TS + "CreateLessThanInequationStatement", props={"checkOnly": check}, children=abs_ch),
                      eq(typeof(anr("abs")), typeof(dot(anr("abs"), link("AbsExpr", "value"))))))

    names = {p["value"] for r in roots for p in r["properties"] if p["name"] == "name"}
    drop = names | {"CalcTypes", "typeof_SumExpr", "typeof_AvgExpr", "typeof_RoundExpr", "typeof_AbsExpr"}
    old = call("mps_mcp_get_project_structure", {"startingPoint": TSM, "includeNodes": True, "nodeDetail": "names"})["data"]
    def walk(x):
        if isinstance(x, dict):
            if x.get("name") in drop and x.get("reference", "").count("/"):
                call("mps_mcp_update_root_node_from_json", {"operation": "DELETE", "nodeReference": x["reference"]})
                return
            for v in x.values(): walk(v)
        elif isinstance(x, list):
            for v in x: walk(v)
    walk(old)
    fd, path = tempfile.mkstemp(suffix=".json"); Path(path).write_text(json.dumps(roots))
    res = call("mps_mcp_insert_root_node_from_json", {"modelReference": TSM, "json": path, "responseDetail": "summary"})
    print(json.dumps({"inserted": res["data"]["inserted"], "fixReferences": res["data"]["fixReferences"]}))

    # Int_extends_Dec weak flag
    ied = next(x for x in call("mps_mcp_search_root_node_by_name", {"names": "Int_extends_Dec"})["data"] if TSM in x["reference"])
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [[ied["reference"], "isWeak", "false" if "strongrule" in variants else "true"]]})

    # fit check message target
    te = next(x for x in call("mps_mcp_search_root_node_by_name", {"names": "typeof_Entry"})["data"] if TSM in x["reference"])
    rep = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({
        "conceptRef": TS + "ReportErrorStatement", "scope": "roots", "roots": [te["reference"]]})})["data"][0]["reference"]
    repj = call("mps_mcp_print_node", {"nodeReference": rep, "format": "JSON", "deep": True, "maxInlineBytes": 100000})["data"]
    cur = next((c["nodes"][0] for c in repj["children"] if c["role"] == "messageTarget" and c.get("nodes")), None)
    if cur:
        call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": cur["reference"]})
    if "notarget" not in variants:
        tgt = node(TS + "ReferenceMessageTarget", refs={"linkDeclaration": feat[("Entry", "declaredType")]}) if "reftarget" in variants \
            else node(TS + "PropertyMessageTarget", refs={"propertyDeclaration": NAME})
        fd, path = tempfile.mkstemp(suffix=".json"); Path(path).write_text(json.dumps(tgt))
        r = call("mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": rep, "childRole": "messageTarget", "childJson": path})
        print("message target", r.get("ok"), json.dumps(r.get("data", {}).get("fixReferences")))
    print(json.dumps(call("mps_mcp_check_root_node_problems", {"nodeReference": TSM}).get("data"))[:2500])
    mk = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": ["mcp.study.calc"], "rebuild": True})})
    print(json.dumps(mk.get("data") or mk)[:600])


if __name__ == "__main__":
    main()
