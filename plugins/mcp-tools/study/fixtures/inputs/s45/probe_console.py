#!/usr/bin/env python3
"""S45 hidden behavior probe: writes one MPS Console command (a BLExpression) that exercises the worker's
property setter, property getter, default concrete concept and referent set handler on free nodes, through
smodel (SNodeAccessUtil), and returns one line of text.

usage: probe_console.py <refs.json> <out-dir>
refs.json maps keys to the worker's declarations (sourceNode values of mps_mcp_get_concept_details,
languageRefs mcp.study.tickets):
  concepts: Event Perk EarlyBird Backstage Bundle PerkRef   (ConceptDeclaration node refs)
  features: limit size caption (PropertyDeclaration), perk (PerkRef's reference LinkDeclaration),
            eventPerks bundlePerks (the `perks` LinkDeclarations of Event and Bundle)
Prints the path of s45-probe-console.json. Insert it with mps_mcp_insert_console_command_from_json, run it with
mps_mcp_run_console_command, and read the response with mps_mcp_get_console_history (includeResponses=true,
limit=1). The expected line is in probe-answer.md. The nodes it creates have no model and are dropped.
"""
import json, os, sys

BL = "jetbrains.mps.baseLanguage.structure."
CL = "jetbrains.mps.baseLanguage.closures.structure."
SM = "jetbrains.mps.lang.smodel.structure."
NAME = "r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1169194664001"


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
    neg = lambda x: n(BL + "UnaryMinus", ch={"expression": i(x)})
    es = lambda e: n(BL + "ExpressionStatement", ch={"expression": e})
    prop = lambda o, p: dot(o, n(SM + "SPropertyAccess", refs={"property": p}))
    ref = lambda o: dot(o, n(SM + "SLinkAccess", refs={"link": R["perk"]}))
    asg = lambda l, r: es(n(BL + "AssignmentExpression", ch={"lValue": l, "rValue": r}))
    nt = lambda c: n(SM + "SNodeType", refs={"concept": R[c]})
    new = lambda c: n(BL + "GenericNewExpression", ch={"creator": n(SM + "SNodeCreator", ch={"createdType": nt(c)})})
    addnew = lambda o, link, c=None: dot(dot(o, n(SM + "SLinkListAccess", refs={"link": R[link]})),
                                        n(SM + "LinkList_AddNewChildOperation", refs={"concept": R[c]} if c else None))
    par = lambda e: n(BL + "ParenthesizedExpression", ch={"expression": e})
    isa = lambda e: dot(e, n(SM + "Node_IsInstanceOfOperation", ch={"conceptArgument": n(
        SM + "RefConcept_Reference", refs={"conceptDeclaration": R["EarlyBird"]})}))
    eq = lambda a, b: par(n(BL + "EqualsExpression", ch={"leftExpression": a, "rightExpression": b}))

    def local(nm, c, init):
        return n(BL + "LocalVariableDeclarationStatement", ch={"localVariableDeclaration": n(
            BL + "LocalVariableDeclaration", props={"name": nm}, ch={"type": nt(c), "initializer": init})})

    def strlocal(nm, init):
        return n(BL + "LocalVariableDeclarationStatement", ch={"localVariableDeclaration": n(
            BL + "LocalVariableDeclaration", props={"name": nm}, ch={"type": n(BL + "StringType"), "initializer": init})})

    def plus(*xs):
        e = xs[0]
        for x in xs[1:]:
            e = n(BL + "PlusExpression", ch={"leftExpression": e, "rightExpression": x})
        return e

    st = [
        # setter on ILimited.limit, seen through two implementors
        local("b", "Backstage", new("Backstage")), asg(prop(var("b"), R["limit"]), neg(3)),
        strlocal("l1", plus(s(""), prop(var("b"), R["limit"]))),
        asg(prop(var("b"), R["limit"]), i(5)), strlocal("l2", plus(s(""), prop(var("b"), R["limit"]))),
        local("u", "Bundle", new("Bundle")), asg(prop(var("u"), R["limit"]), neg(1)),
        strlocal("l3", plus(s(""), prop(var("u"), R["limit"]))),
        # getter on Bundle.size: 0, then 3 after three perks are added
        strlocal("z0", plus(s(""), prop(var("u"), R["size"]))),
        es(addnew(var("u"), "bundlePerks", "EarlyBird")), es(addnew(var("u"), "bundlePerks", "EarlyBird")),
        es(addnew(var("u"), "bundlePerks", "Backstage")),
        strlocal("z3", plus(s(""), prop(var("u"), R["size"]))),
        # default concrete concept: add new() without a concept into Event.perks and Bundle.perks
        local("e", "Event", new("Event")),
        local("p", "Perk", addnew(var("e"), "eventPerks")),
        local("q", "Perk", addnew(var("u"), "bundlePerks")),
        # referent set handler
        local("a", "EarlyBird", new("EarlyBird")), asg(prop(var("a"), NAME), s("alpha")),
        local("w", "Backstage", new("Backstage")), asg(prop(var("w"), NAME), s("omega")),
        local("r", "PerkRef", new("PerkRef")),
        asg(ref(var("r")), var("a")), strlocal("c1", prop(var("r"), R["caption"])),
        asg(ref(var("r")), var("w")), strlocal("c2", prop(var("r"), R["caption"])),
        asg(prop(var("r"), R["caption"]), s("Star")), asg(ref(var("r")), var("a")),
        strlocal("c3", prop(var("r"), R["caption"])),
        asg(prop(var("r"), R["caption"]), s("")), asg(ref(var("r")), var("w")),
        strlocal("c4", prop(var("r"), R["caption"])),
        n(BL + "ReturnStatement", ch={"expression": plus(
            s("limit="), var("l1"), s(","), var("l2"), s(","), var("l3"),
            s(" size="), var("z0"), s(","), var("z3"),
            s(" default="), isa(var("p")), s(","), isa(var("q")),
            s(" caption="), var("c1"), s(","), var("c2"), s(","), var("c3"), s(","), var("c4"),
            s(" target="), eq(ref(var("r")), var("w")), s(" ##"))})]
    clo = n(CL + "ClosureLiteral", ch={"body": n(BL + "StatementList", ch={"statement": st})})
    cmd = n("jetbrains.mps.console.base.structure.BLExpression",
            ch={"expression": dot(clo, n(CL + "InvokeFunctionOperation"))})
    p = os.path.join(out, "s45-probe-console.json")
    with open(p, "w") as f:
        json.dump(cmd, f)
    print(p)


if __name__ == "__main__":
    main()
