#!/usr/bin/env python3
"""S46 hidden behavior probe: writes one MPS Console command (a BLExpression) that calls the worker's behavior
methods on free nodes with values the prompt never names, and returns one line of text.

usage: probe_console.py <refs.json> <out-dir>
refs.json maps keys to node references:
  concepts: Event EarlyBird Backstage Perk    (ConceptDeclaration sourceNode values, get_concept_details)
  features: name cutoffDays percent passes eventPerks   (PropertyDeclaration / LinkDeclaration sourceNode values;
            `name` is INamedConcept's, eventPerks is Event's `perks`)
  methods:  saving summary kind totalSaving   (the worker's ConceptMethodDeclarations in Perk's ConceptBehavior)
            badge                             (the one in IBadged's ConceptBehavior)
            priceFor                          (the one in Event's ConceptBehavior)
getPresentation is BaseConcept's own declaration and needs no entry. Prints the path of s46-probe-console.json.
Insert it with mps_mcp_insert_console_command_from_json, run it with mps_mcp_run_console_command, and read the
response with mps_mcp_get_console_history (includeResponses=true, limit=1). The expected line is in
probe-answer.md. The nodes it creates have no model and are dropped.
"""
import json, os, sys

BL = "jetbrains.mps.baseLanguage.structure."
BH = "jetbrains.mps.lang.behavior.structure."
CL = "jetbrains.mps.baseLanguage.closures.structure."
SM = "jetbrains.mps.lang.smodel.structure."
GETPRES = "r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/1213877396640"


def n(c, props=None, refs=None, ch=None):
    d = {"concept": c}
    if props:
        d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d


def main():
    R = json.load(open(sys.argv[1]))
    out = sys.argv[2]
    dot = lambda o, op: n(BL + "DotExpression", ch={"operand": o, "operation": op})
    var = lambda x: n(BL + "VariableReference", refs={"variableDeclaration": x})
    s = lambda x: n(BL + "StringLiteral", props={"value": x})
    i = lambda x: n(BL + "IntegerConstant", props={"value": x})
    es = lambda e: n(BL + "ExpressionStatement", ch={"expression": e})
    prop = lambda o, p: dot(o, n(SM + "SPropertyAccess", refs={"property": R[p]}))
    asg = lambda l, r: es(n(BL + "AssignmentExpression", ch={"lValue": l, "rValue": r}))
    nt = lambda c: n(SM + "SNodeType", refs={"concept": R[c]})
    new = lambda c: n(BL + "GenericNewExpression", ch={"creator": n(SM + "SNodeCreator", ch={"createdType": nt(c)})})
    perks = lambda o: dot(o, n(SM + "SLinkListAccess", refs={"link": R["eventPerks"]}))
    addnew = lambda o, c: dot(perks(o), n(SM + "LinkList_AddNewChildOperation", refs={"concept": R[c]}))
    call = lambda o, m, *args: dot(o, n(BH + "Node_ConceptMethodCall", refs={"baseMethodDeclaration": m},
                                        ch={"actualArgument": list(args)} if args else None))
    cref = lambda c: n(SM + "ConceptIdRefExpression", refs={"conceptDeclaration": R[c]})
    getc = lambda o: dot(o, n(SM + "Node_GetSConceptOperation"))

    def local(nm, t, init):
        return n(BL + "LocalVariableDeclarationStatement", ch={"localVariableDeclaration": n(
            BL + "LocalVariableDeclaration", props={"name": nm}, ch={"type": t, "initializer": init})})

    def plus(*xs):
        e = xs[0]
        for x in xs[1:]:
            e = n(BL + "PlusExpression", ch={"leftExpression": e, "rightExpression": x})
        return e

    st = [
        local("ev", nt("Event"), new("Event")),
        # constructors: add new() into Event.perks runs Perk's and the sub-concept's constructor
        local("e", nt("EarlyBird"), addnew(var("ev"), "EarlyBird")),
        local("b", nt("Backstage"), addnew(var("ev"), "Backstage")),
        local("c1", n(BL + "StringType"), plus(s(""), prop(var("e"), "name"), s("/"), prop(var("e"), "cutoffDays"),
                                             s("/"), prop(var("e"), "percent"), s(","), prop(var("b"), "name"),
                                             s("/"), prop(var("b"), "passes"))),
        asg(prop(var("e"), "name"), s("alpha")), asg(prop(var("e"), "percent"), i(20)),
        asg(prop(var("b"), "name"), s("beta")), asg(prop(var("b"), "passes"), i(3)),
        local("p", nt("Perk"), var("b")),
        n(BL + "ReturnStatement", ch={"expression": plus(
            s("ctor="), var("c1"),
            s(" saving="), call(var("e"), R["saving"], i(50)), s(","), call(var("p"), R["saving"], i(50)),
            s(" summary="), call(var("e"), R["summary"]), s("|"), call(var("p"), R["summary"]),
            s(" pres="), call(var("e"), GETPRES), s("|"), call(var("p"), GETPRES),
            s(" kind="), call(cref("Perk"), R["kind"]), s(","), call(cref("EarlyBird"), R["kind"]), s(","),
            call(getc(var("p")), R["kind"]),
            s(" badge="), call(var("e"), R["badge"]), s(","), call(var("b"), R["badge"]),
            s(" total="), call(cref("Perk"), R["totalSaving"], perks(var("ev")), i(100)),
            s(" price="), call(var("ev"), R["priceFor"], i(100)), s(","), call(var("ev"), R["priceFor"], i(10)),
            s(" ##"))})]
    clo = n(CL + "ClosureLiteral", ch={"body": n(BL + "StatementList", ch={"statement": st})})
    cmd = n("jetbrains.mps.console.base.structure.BLExpression",
            ch={"expression": dot(clo, n(CL + "InvokeFunctionOperation"))})
    p = os.path.join(out, "s46-probe-console.json")
    with open(p, "w") as f:
        json.dump(cmd, f)
    print(p)


if __name__ == "__main__":
    main()
