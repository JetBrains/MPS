#!/usr/bin/env python3
"""S43 hidden probe: writes three MPS Console command blueprints that call the worker's seven behavior methods
on every root Recipe, Cookbook and Ingredient of the project (mcp.study.kitchen.samples and
mcp.study.kitchen.brunch).

usage: probe.py <refs.json> <out-dir>
refs.json maps method names to the worker's ConceptMethodDeclaration node refs:
  {"prepStep": "r:...(mcp.study.recipes.behavior)/<id>", "twin": ..., "prepped": ..., "plus": ...,
   "like": ..., "javaTotal": ..., "note": ...}
Insert each printed file with mps_mcp_insert_console_command_from_json, run it with
mps_mcp_run_console_command, and read the response with mps_mcp_get_console_history
(includeResponses=true; print the Response node as PLAIN TEXT when previewComplete is false).
Each root's string ends in " ##"; a line of probe-answer.txt must occur in the responses at least as many times
as it occurs in the file (the Milk and Egg ingredient lines occur once per model); extra lines are recorded.
Pass node refs: a by-name method reference does not resolve in the Console (S42 W3).
"""
import json, os, sys

BL = "jetbrains.mps.baseLanguage.structure."
CO = "jetbrains.mps.baseLanguage.collections.structure."
CL = "jetbrains.mps.baseLanguage.closures.structure."
SM = "jetbrains.mps.lang.smodel.structure."
S = "r:1cb60491-97cd-473a-a80d-bee19374c6a4(mcp.study.recipes.structure)/"
F = dict(Recipe=S + "12157282221657557", Cookbook=S + "12157282221657559",
         steps=S + "12157282221657570", seeAlso=S + "12157282221657571", servings=S + "12157282221657568",
         difficulty=S + "12157282221657569", uses=S + "12157282221657566", text=S + "12157282221657564",
         minutes=S + "12157282221657565", ingredient=S + "12157282221657563", recipe=S + "12157282221657567",
         recipes=S + "12157282221657573", Ingredient=S + "12157282221657549", unit=S + "12157282221657561",
         name="r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1169194664001")


def n(c, props=None, refs=None, ch=None):
    d = {"concept": c}
    if props:
        d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d


def dot(o, op): return n(BL + "DotExpression", ch={"operand": o, "operation": op})
def var(x): return n(BL + "VariableReference", refs={"variableDeclaration": x})
def strc(s): return n(BL + "StringLiteral", props={"value": s})
def intc(i): return n(BL + "IntegerConstant", props={"value": i})
def prop(p): return lambda e: dot(e, n(SM + "SPropertyAccess", refs={"property": F[p]}))
def kids(l): return lambda e: dot(e, n(SM + "SLinkListAccess", refs={"link": F[l]}))
def ref(l): return lambda e: dot(e, n(SM + "SLinkAccess", refs={"link": F[l]}))
def first(e): return dot(e, n(CO + "GetFirstOperation"))
def size(e): return dot(e, n(CO + "GetSizeOperation"))
def par(e): return n(BL + "ParenthesizedExpression", ch={"expression": e})
def eq(a, b): return par(n(BL + "EqualsExpression", ch={"leftExpression": a, "rightExpression": b}))
BLS = "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/"


def blcast(e, cid):
    return n(SM + "SNodeTypeCastExpression", ch={"conceptArgument": n(SM + "RefConcept_Reference",
             refs={"conceptDeclaration": BLS + cid}), "leftExpression": e})


def bl1(e, l): return dot(e, n(SM + "SLinkAccess", refs={"link": BLS + l}))
def bll(e, l): return dot(e, n(SM + "SLinkListAccess", refs={"link": BLS + l}))
def blp(e, p): return dot(e, n(SM + "SPropertyAccess", refs={"property": BLS + p}))
def last_of(e): return dot(e, n(CO + "GetLastOperation"))


def es(e): return n(BL + "ExpressionStatement", ch={"expression": e})


def plus(*xs):
    e = xs[0]
    for x in xs[1:]:
        e = n(BL + "PlusExpression", ch={"leftExpression": e, "rightExpression": x})
    return e


def clo(param, body):
    p = n(CL + "InferredClosureParameterDeclaration", props={"name": param, "resolveInfo": param},
          ch={"type": n(BL + "UndefinedType")})
    return n(CL + "ClosureLiteral", ch={"parameter": p, "body": n(BL + "StatementList", ch={"statement": es(body)})})


def joined(seq, f, d):
    return dot(dot(seq, n(CO + "SelectOperation", ch={"closure": clo("x", f(var("x")))})),
               n(CO + "JoinOperation", ch={"delimiter": strc(d)}))


def main():
    refs = json.load(open(sys.argv[1]))
    out = sys.argv[2]
    call = lambda on, m, *a: dot(on, n("jetbrains.mps.lang.behavior.structure.Node_ConceptMethodCall",
                                       refs={"baseMethodDeclaration": refs[m]},
                                       ch={"actualArgument": list(a)} if a else None))
    it = lambda: var("it")
    name, servings, difficulty, text, minutes = prop("name"), prop("servings"), prop("difficulty"), prop("text"), prop("minutes")
    steps, seeAlso, uses, recipes = kids("steps"), kids("seeAlso"), kids("uses"), kids("recipes")
    ingredient, recipe = ref("ingredient"), ref("recipe")
    ing = lambda: ingredient(first(uses(first(steps(it())))))
    step_s = lambda x: plus(text(x), strc(":"), minutes(x), strc(":"), joined(uses(x), lambda u: name(ingredient(u)), "+"))
    rdesc = lambda r: plus(name(r), strc("|"), servings(r), strc("|"), difficulty(r), strc("|"),
                           joined(steps(r), step_s, "; "), strc("|see="), joined(seeAlso(r), lambda x: name(recipe(x)), ","))
    tw = call(it(), "twin", strc(" twin"))
    pp = call(it(), "prepped", ing(), intc(7))
    ps = call(it(), "prepStep", ing(), intc(9))
    rc = plus(name(it()), strc(" :: twin="), rdesc(tw),
              strc(" :: prepped="), rdesc(pp),
              strc(" :: ids="), eq(ingredient(first(uses(first(steps(pp))))), ing()), strc(","),
              eq(recipe(first(seeAlso(pp))), it()), strc(","), eq(recipe(first(seeAlso(tw))), it()),
              strc(" :: step="), step_s(ps),
              strc(" :: java="), size(bll(var("jt"), "1068581517665")), strc("|"), name(var("decl")), strc("|"),
              blp(blcast(bl1(var("decl"), "1068431790190"), "1068580320020"), "1068580320021"), strc("|"),
              eq(bl1(blcast(bl1(blcast(last_of(bll(var("jt"), "1068581517665")), "1068581242878"), "1068581517676"),
                                "1068498886296"), "1068581517664"), var("decl")),
              strc(" :: note="), text(var("nt")), strc(":"), minutes(var("nt")),
              strc(" :: orig="), size(steps(it())), strc(","), size(seeAlso(it())), strc(" ##"))
    # the argument is the stored Omelette, so an empty cookbook also gets a real recipe
    allRecipes = n("jetbrains.mps.lang.smodel.query.structure.InstancesExpression",
                   ch={"conceptArg": n(SM + "RefConcept_Reference", refs={"conceptDeclaration": F["Recipe"]})})
    om = dot(allRecipes, n(CO + "FindFirstOperation", ch={"closure": clo("r", n(BL + "EqualsExpression", ch={
        "leftExpression": name(var("r")), "rightExpression": strc("Omelette")}))}))
    last = lambda e: dot(e, n(CO + "GetLastOperation"))
    cp = call(it(), "plus", om)
    cb = plus(name(it()), strc(" :: plus="), name(cp), strc("|"), joined(recipes(cp), lambda x: name(recipe(x)), ","),
              strc(" :: ids="), eq(recipe(last(recipes(cp))), om),
              strc(" :: orig="), size(recipes(it())), strc(" ##"))
    unit = prop("unit")
    lk = call(it(), "like", strc("Rye"))
    ib = plus(name(it()), strc(" :: like="), name(lk), strc("|"), unit(lk), strc("|"), eq(unit(lk), unit(it())),
              strc(" ##"))
    # the recipes command needs three locals per recipe, so its body is a closure with statements
    jt_init = call(it(), "javaTotal")
    decl_init = bl1(blcast(first(bll(var("jt"), "1068581517665")), "1068581242864"), "1068581242865")
    nt_init = call(it(), "note", strc("Rest"))

    def local(nm, typ, init):
        return n(BL + "LocalVariableDeclarationStatement", ch={"localVariableDeclaration": n(
            BL + "LocalVariableDeclaration", props={"name": nm}, ch={"type": typ, "initializer": init})})
    sl_t = n(SM + "SNodeType", refs={"concept": BLS + "1068580123136"})
    decl_t = n(SM + "SNodeType", refs={"concept": BLS + "1068581242863"})
    step_t = n(SM + "SNodeType", refs={"concept": S + "12157282221657553"})
    rc_clo = n(CL + "ClosureLiteral", ch={
        "parameter": n(CL + "InferredClosureParameterDeclaration", props={"name": "it", "resolveInfo": "it"},
                       ch={"type": n(BL + "UndefinedType")}),
        "body": n(BL + "StatementList", ch={"statement": [local("jt", sl_t, jt_init), local("decl", decl_t, decl_init),
                                                          local("nt", step_t, nt_init),
                                                          n(BL + "ReturnStatement", ch={"expression": rc})]})})
    for fname, concept, body in (("recipes", "Recipe", rc_clo), ("cookbooks", "Cookbook", cb), ("ingredients", "Ingredient", ib)):
        inst = n("jetbrains.mps.lang.smodel.query.structure.InstancesExpression",
                 ch={"conceptArg": n(SM + "RefConcept_Reference", refs={"conceptDeclaration": F[concept]})})
        # roots only: a quotation in the worker's behavior model holds a Recipe / Cookbook / Ingredient node too
        roots = dot(inst, n(CO + "WhereOperation", ch={"closure": clo("it", eq(dot(var("it"), n(SM + "Node_GetContainingRootOperation")), var("it")))}))
        cmd = n("jetbrains.mps.console.base.structure.BLExpression",
                ch={"expression": dot(roots, n(CO + "SelectOperation",
                                               ch={"closure": body if body is rc_clo else clo("it", body)}))})
        p = os.path.join(out, "s43-probe-%s.json" % fname)
        json.dump(cmd, open(p, "w"))
        print(p)


if __name__ == "__main__":
    main()
