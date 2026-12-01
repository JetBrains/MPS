#!/usr/bin/env python3
"""S42 hidden probe: writes two MPS Console command blueprints that call the worker's behavior methods.

usage: probe.py <refs.json> <out-dir>
refs.json maps method names to the worker's ConceptMethodDeclaration node refs:
  {"shoppingList": "r:...(mcp.study.recipes.behavior)/<id>", "quickest": ..., "pick": ...,
   "usage": ..., "firstLongerThan": ..., "bySteps": ..., "longerThan": ..., "totalMinutes": ...,
   "checklist": ..., "schedule": ..., "untilLongStep": ...}
Insert each printed file with mps_mcp_insert_console_command_from_json, run it with
mps_mcp_run_console_command, and read the response with mps_mcp_get_console_history
(includeResponses=true; print the Response node as PLAIN TEXT when previewComplete is false).
Each root's string ends in " ##", so a line of probe-answer.txt must occur exactly once in a response,
terminator included; an empty last value then still counts.
A by-name method reference does not resolve in the Console: the command then fails to compile and
run_console_command still answers executed:true with no history entry (IDE log: "illegal start of
expression"). Pass node refs.
"""
import json, os, sys

BL = "jetbrains.mps.baseLanguage.structure."
CO = "jetbrains.mps.baseLanguage.collections.structure."
CL = "jetbrains.mps.baseLanguage.closures.structure."
SM = "jetbrains.mps.lang.smodel.structure."
S = "r:1cb60491-97cd-473a-a80d-bee19374c6a4(mcp.study.recipes.structure)/"
F = dict(Recipe=S + "12157282221657557", Cookbook=S + "12157282221657559",
         servings=S + "12157282221657568",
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
def prop(p): return n(SM + "SPropertyAccess", refs={"property": F[p]})
def es(e): return n(BL + "ExpressionStatement", ch={"expression": e})


def plus(*xs):
    e = xs[0]
    for x in xs[1:]:
        e = n(BL + "PlusExpression", ch={"leftExpression": e, "rightExpression": x})
    return e


def clo(param, body, typed=None):
    if typed:
        p = n(BL + "ParameterDeclaration", props={"name": param},
              ch={"type": n(SM + "SNodeType", refs={"concept": F[typed]})})
    else:
        p = n(CL + "InferredClosureParameterDeclaration", props={"name": param, "resolveInfo": param},
              ch={"type": n(BL + "UndefinedType")})
    return n(CL + "ClosureLiteral", ch={"parameter": p, "body": n(BL + "StatementList", ch={"statement": es(body)})})


def main():
    refs = json.load(open(sys.argv[1]))
    out = sys.argv[2]
    call = lambda m, *a: n("jetbrains.mps.lang.behavior.structure.Node_ConceptMethodCall",
                           refs={"baseMethodDeclaration": refs[m]}, ch={"actualArgument": list(a)} if a else None)
    it = lambda: var("it")
    join = lambda e, d=",": dot(e, n(CO + "JoinOperation", ch={"delimiter": strc(d)}))
    me = lambda k: n(CO + "MapElement", ch={"map": dot(it(), call("usage")), "key": strc(k)})
    small = clo("r", n(BL + "LessThanOrEqualsExpression",
                       ch={"leftExpression": dot(var("r"), prop("servings")), "rightExpression": intc(2)}), typed="Recipe")
    flt = lambda k: dot(dot(it(), call("firstLongerThan", intc(k))), prop("name"))
    cb = plus(dot(it(), prop("name")), strc(" :: shop="), join(dot(it(), call("shoppingList"))),
              strc(" :: q1="), join(dot(it(), call("quickest", intc(1)))),
              strc(" :: q2="), join(dot(it(), call("quickest", intc(2)))),
              strc(" :: q5="), join(dot(it(), call("quickest", intc(5)))),
              strc(" :: small="), join(dot(it(), call("pick", small))),
              strc(" :: Egg="), me("Egg"), strc(" Flour="), me("Flour"), strc(" Milk="), me("Milk"),
              strc(" Sugar="), me("Sugar"), strc(" Salt="), me("Salt"),
              strc(" size="), dot(dot(it(), call("usage")), n(CO + "GetSizeOperation")),
              strc(" :: f3="), flt(3), strc(" f19="), flt(19), strc(" f40="), flt(40), strc(" f50="), flt(50),
              strc(" :: bySteps="), join(dot(it(), call("bySteps"))),
              strc(" :: lt10="), join(dot(it(), call("pick", dot(it(), call("longerThan", intc(10)))))),
              strc(" ##"))
    rc = plus(dot(it(), prop("name")), strc(" :: total="), dot(it(), call("totalMinutes")),
              strc(" :: "), join(dot(it(), call("checklist")), "|"),
              strc(" :: sched="), join(dot(it(), call("schedule")), "|"),
              strc(" :: until10="), join(dot(it(), call("untilLongStep", intc(10))), "|"),
              strc(" :: until5="), join(dot(it(), call("untilLongStep", intc(5))), "|"),
              strc(" ##"))
    for name, concept, body in (("cookbooks", "Cookbook", cb), ("recipes", "Recipe", rc)):
        inst = n("jetbrains.mps.lang.smodel.query.structure.InstancesExpression",
                 ch={"conceptArg": n(SM + "RefConcept_Reference", refs={"conceptDeclaration": F[concept]})})
        cmd = n("jetbrains.mps.console.base.structure.BLExpression",
                ch={"expression": dot(inst, n(CO + "SelectOperation", ch={"closure": clo("it", body)}))})
        p = os.path.join(out, "s42-probe-%s.json" % name)
        json.dump(cmd, open(p, "w"))
        print(p)


if __name__ == "__main__":
    main()
