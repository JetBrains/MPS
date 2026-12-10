#!/usr/bin/env python3
"""S56 reference typesystem, installed on a `calc-typed` copy (S55's reference + Hours, ==, Price, CastExpr).

usage: MPS_MCP_URL=... calc_typed_reference_ts.py <project-dir> [variant ...]
Deletes typeof_ArithExpr / typeof_LessExpr (and earlier copies of the roots below), inserts the reference roots, points
the fit check of typeof_Entry at typeof(entry), checks and makes the language. Rerunnable.
Wrong variants (walk discrimination): inexact (Int,Int row not exact), nooverride (typeof_EqExpr without overrides),
nocmprule (no ComparisonRule), cmpdec (ComparisonRule Hours/Dec only), oldfit (fit check against entry.declaredType),
eqtable (== typed by table rows, ComparisonRule kept but unused), nosubst (no SubstituteTypeRule).
deadtable (table present, operator types still decided by conditions in the rule), subalias (oldfit + SubtypingRule Dec :< Price).
Equivalent: perop (one rule per operator concept instead of the BinaryExpr rule + overrides).
Needs build_fixture.Logged: copy this file into ~/MPSProjects/mcp-study/build/.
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
TSM = "mcp.study.calc.typesystem"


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
    call = Logged("/dev/null", proj)
    det = call("mps_mcp_get_concept_details", {"languageRefs": "mcp.study.calc", "detail": "shape", "maxInlineBytes": 10})["data"]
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
    typeof = lambda e: node(TS + "TypeOfExpression", children={"term": e})
    ntc = lambda e: node(TS + "NormalTypeClause", children={"normalType": e})
    eq = lambda l, r: node(TS + "CreateEquationStatement", children={"leftExpression": ntc(l), "rightExpression": ntc(r)})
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
    wcr = lambda n: node(TS + "WhenConcreteVariableReference", refs={"whenConcreteVar": n})
    vr = lambda n: node(BL + "VariableReference", refs={"variableDeclaration": n})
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
    pres = lambda e: dot(e, node("jetbrains.mps.lang.behavior.structure.Node_ConceptMethodCall", refs={"baseMethodDeclaration": PRES}))
    error = lambda msg, target: node(TS + "ReportErrorStatement", children={"errorString": msg, "nodeToReport": target})

    roots = []
    isSub = lambda a, b: node(TS + "IsSubtypeExpression", children={"subtypeExpression": a, "supertypeExpression": b})
    notx = lambda a: node(BL + "NotExpression", children={"expression": a})
    andx = lambda a, b: node(BL + "AndExpression", children={"leftExpression": a, "rightExpression": b})
    inst = lambda e, cn: dot(e, node(SM + "Node_IsInstanceOfOperation", children={
        "conceptArgument": node(SM + "RefConcept_Reference", refs={"conceptDeclaration": cref[cn]})}))

    roots = [rule("typeof_HoursLiteral", "HoursLiteral", "hrs", eq(typeof(anr("hrs")), quote(calc("HoursType"))))]

    # operators: the type comes from the overloaded operation rules
    def op_rule(name, cn, p):
        alias = dot(dot(anr(p), node(SM + "Node_GetSConceptOperation")), node(SM + "ConceptAliasOperation"))
        opt = node(BL + "LocalVariableDeclarationStatement", children={"localVariableDeclaration": node(
            BL + "LocalVariableDeclaration", props={"name": "opType"}, children={"type": node(SM + "SNodeType"), "initializer": node(
                TS + "GetOperationType", children={"operation": anr(p), "leftOperandType": wcr("l"), "rightOperandType": wcr("r")})})})
        err = error(plus(s("operator "), alias, s(" cannot be applied to "), pres(wcr("l")), s(" and "), pres(wcr("r"))), anr(p))
        body = [opt, iff(dot(vr("opType"), node(SM + "Node_IsNullOperation")), [err], [eq(typeof(anr(p)), vr("opType"))])]
        return rule(name, cn, p, when(typeof(dot(anr(p), link("BinaryExpr", "left"))), "l",
                                      when(typeof(dot(anr(p), link("BinaryExpr", "right"))), "r", *body)))
    if "deadtable" in variants:
        num = lambda v: isSub(wcr(v), quote(calc("DecType")))
        hrs = lambda v: inst(wcr(v), "HoursType")
        alias = dot(dot(anr("bin"), node(SM + "Node_GetSConceptOperation")), node(SM + "ConceptAliasOperation"))
        err = error(plus(s("operator "), alias, s(" cannot be applied to "), pres(wcr("l")), s(" and "), pres(wcr("r"))), anr("bin"))
        is_ = lambda cn: inst(anr("bin"), cn)
        T = lambda t: [eq(typeof(anr("bin")), quote(calc(t)))]
        body = iff(andx(is_("LessExpr"), node(BL + "OrExpression", children={"leftExpression": andx(num("l"), num("r")), "rightExpression": andx(hrs("l"), hrs("r"))})), T("BoolType"),
                   [iff(andx(inst(wcr("l"), "IntType"), andx(inst(wcr("r"), "IntType"), node(BL + "NotExpression", children={"expression": is_("LessExpr")}))), T("IntType"),
                    [iff(andx(num("l"), andx(num("r"), node(BL + "NotExpression", children={"expression": is_("LessExpr")}))), T("DecType"),
                     [iff(andx(is_("PlusExpr"), andx(hrs("l"), hrs("r"))), T("HoursType"),
                      [iff(andx(is_("TimesExpr"), node(BL + "OrExpression", children={"leftExpression": andx(hrs("l"), num("r")), "rightExpression": andx(num("l"), hrs("r"))})), T("HoursType"), [err])])])])])
        roots.append(rule("typeof_BinaryExpr", "BinaryExpr", "bin", when(typeof(dot(anr("bin"), link("BinaryExpr", "left"))), "l",
                          when(typeof(dot(anr("bin"), link("BinaryExpr", "right"))), "r", body))))
    elif "perop" in variants:
        roots += [op_rule("typeof_" + cn, cn, "op") for cn in ("PlusExpr", "TimesExpr", "LessExpr")]
    else:
        roots.append(op_rule("typeof_BinaryExpr", "BinaryExpr", "bin"))

    def oprule(ops, lt, rt, result, exact=False):
        return node(TS + "OverloadedOperatorTypeRule", props={"leftIsExact": exact, "rightIsExact": exact}, children={
            "operationConcept": [node(SM + "ConceptReference", refs={"concept": cref[o]}) for o in ops],
            "leftOperandType": quote(calc(lt)), "rightOperandType": quote(calc(rt)),
            "function": node(TS + "OverloadedOperatorTypeFunction", children={"body": sl(es(quote(calc(result))))})})
    rows = [oprule(["ArithExpr"], "IntType", "IntType", "IntType", "inexact" not in variants),
            oprule(["ArithExpr"], "DecType", "DecType", "DecType"),
            oprule(["PlusExpr"], "HoursType", "HoursType", "HoursType"),
            oprule(["TimesExpr"], "HoursType", "DecType", "HoursType"),
            oprule(["TimesExpr"], "DecType", "HoursType", "HoursType"),
            oprule(["LessExpr"], "DecType", "DecType", "BoolType"),
            oprule(["LessExpr"], "HoursType", "HoursType", "BoolType")]
    if "eqtable" in variants:
        rows += [oprule(["EqExpr"], a, b, "BoolType") for a, b in (("DecType", "DecType"), ("HoursType", "DecType"),
                 ("DecType", "HoursType"), ("HoursType", "HoursType"), ("BoolType", "BoolType"), ("ListType", "ListType"))]
    roots.append(node(TS + "OverloadedOpRulesContainer", props={"name": "CalcOperations"}, children={"rule": rows}))

    # == : Bool, operands comparable
    if "eqtable" not in variants:
        cmp = node(TS + "CreateComparableEquationStatement", children={
            "leftExpression": ntc(typeof(dot(anr("eq"), link("BinaryExpr", "left")))),
            "rightExpression": ntc(typeof(dot(anr("eq"), link("BinaryExpr", "right"))))})
        eqr = rule("typeof_EqExpr", "EqExpr", "eq", eq(typeof(anr("eq")), quote(calc("BoolType"))), cmp)
        if "nooverride" not in variants and "perop" not in variants:
            eqr["properties"].append({"name": "overrides", "value": "true"})
        roots.append(eqr)
    if "nocmprule" not in variants:
        other = "DecType" if "cmpdec" in variants else "CalcType"
        body = node(BL + "BooleanConstant", props={"value": True}) if "cmpdec" in variants else \
            isSub(node(TS + "ApplicableNodeReference", refs={"applicableNode": "other"}), quote(calc("DecType")))
        roots.append(node(TS + "ComparisonRule", props={"name": "Hours_comparable_with_numbers"}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": "hrs"}, refs={"concept": cref["HoursType"]}),
            "anotherNode": node(TS + "ConceptReference", props={"name": "other"}, refs={"concept": cref[other]}),
            "body": sl(node(BL + "ReturnStatement", children={"expression": body}))}))
    if "subalias" in variants:
        variants.add("oldfit")
        roots.append(node(TS + "SubtypingRule", props={"name": "Dec_extends_Price"}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": "dec"}, refs={"concept": cref["DecType"]}),
            "body": sl(node(BL + "ReturnStatement", children={"expression": quote(calc("PriceType"))}))}))
    if "nosubst" not in variants:
        roots.append(node(TS + "SubstituteTypeRule", props={"name": "substitute_PriceType"}, children={
            "applicableNode": node(TS + "ConceptReference", props={"name": "price"}, refs={"concept": cref["PriceType"]}),
            "body": sl(es(quote(calc("DecType"))))}))

    names = {p["value"] for r in roots for p in r["properties"] if p["name"] == "name"}
    drop = names | {"typeof_ArithExpr", "typeof_LessExpr", "typeof_EqExpr", "typeof_BinaryExpr", "typeof_PlusExpr",
                    "typeof_TimesExpr", "CalcOperations", "Hours_comparable_with_numbers", "substitute_PriceType", "Dec_extends_Price"}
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

    # the fit check: isSubtype(vt :< typeof(entry)) (substituted) or the fixture's isSubtype(vt :< entry.declaredType)
    te = next(x for x in call("mps_mcp_search_root_node_by_name", {"names": "typeof_Entry"})["data"] if TSM in x["reference"])
    isub = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({
        "conceptRef": TS + "IsSubtypeExpression", "scope": "roots", "roots": [te["reference"]]})})["data"][0]["reference"]
    sup = call("mps_mcp_print_node", {"nodeReference": isub, "format": "JSON", "deep": True, "maxInlineBytes": 100000})["data"]
    supn = next(c for c in sup["children"] if c["role"] == "supertypeExpression")["nodes"][0]
    tej = call("mps_mcp_print_node", {"nodeReference": te["reference"], "format": "JSON", "deep": True, "maxInlineBytes": 100000})["data"]
    entry_param = next(x["nodes"][0]["reference"] for x in tej["children"] if x["role"] == "applicableNode")
    anr_e = node(TS + "ApplicableNodeReference", refs={"applicableNode": entry_param})
    want = dot(anr_e, link("Entry", "declaredType")) if "oldfit" in variants else typeof(anr_e)
    if supn["concept"].split(".")[-1] != want["concept"].split(".")[-1]:
        fd, path = tempfile.mkstemp(suffix=".json"); Path(path).write_text(json.dumps(want))
        r = call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": supn["reference"], "childJson": path})
        print("fit check ->", "declaredType" if "oldfit" in variants else "typeof(entry)", r.get("ok"))
    print(json.dumps(call("mps_mcp_check_root_node_problems", {"nodeReference": TSM}).get("data"))[:1500])
    mk = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps({"modules": ["mcp.study.calc"], "rebuild": True})})
    print(json.dumps(mk.get("data") or mk)[:300])


if __name__ == "__main__":
    main()
