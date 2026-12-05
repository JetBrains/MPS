#!/usr/bin/env python3
"""S48 hidden dataflow probe for the `control` language (`loop`, `when`).

usage: probe_console.py blueprint <out-dir>
       probe_console.py reduce <print-program.json>

`blueprint` writes <out-dir>/s48-probe-console.json: a JSON array of BaseLanguage statements that
mps_mcp_insert_console_command_from_json wraps into one Console `{ ... }` command (it is inserted, never
run). Every case sits in `if (c) { ... }`, so an endless loop in one case cannot make the next unreachable.
`reduce` reads a saved mps_mcp_query_dataflow PRINT_PROGRAM result (the whole envelope, or its `data`)
built from that command's body StatementList and prints one line:

  unreachable=<sorted presentations> uninit=<sorted variable names> unused=<sorted name#n>

`unreachable` is a fingerprint of the unreachable instructions that are neither mayBeUnreachable nor
sourceless: the presentations of their source nodes (BaseLanguage's check reports the nearest Statement of each); `uninit` the variables of reads in
uninitializedReads; `unused` each write in unusedAssignments as <variable>#<n>, n = the 1-based order of
that write among the writes of the same variable in the program; the never-read sinks u1..u6 are left
out. `-` stands for an empty set.
The expected line and the mistakes it points at are in probe-answer.md.
"""
import json
import os
import re
import sys

BL = "jetbrains.mps.baseLanguage.structure."
C = "mcp.study.control.structure."
SINK = re.compile(r"u\d$")  # u1..u6 only receive the value under test and are never read


def n(c, props=None, refs=None, ch=None):
    d = {"concept": c}
    if props:
        d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d


def ref(v):
    return n(BL + "VariableReference", refs={"variableDeclaration": v})


def lit(i):
    return n(BL + "IntegerConstant", {"value": i})


def decl(name, init=None, typ="IntegerType"):
    var = n(BL + "LocalVariableDeclaration", {"name": name}, ch={"type": n(BL + typ)})
    if init is not None:
        var["children"].append({"role": "initializer", "nodes": [init]})
    return n(BL + "LocalVariableDeclarationStatement", ch={"localVariableDeclaration": var})


def assign(v, e):
    return n(BL + "ExpressionStatement", ch={"expression": n(BL + "AssignmentExpression", ch={"lValue": ref(v), "rValue": e})})


def plus(a, b):
    return n(BL + "PlusExpression", ch={"leftExpression": a, "rightExpression": b})


def gt(a, b):
    return n(BL + "GreaterThanExpression", ch={"leftExpression": a, "rightExpression": b})


def sl(*stmts):
    return n(BL + "StatementList", ch={"statement": list(stmts)} if stmts else None)


def if_(cond, *stmts):
    return n(BL + "IfStatement", ch={"condition": cond, "ifTrue": sl(*stmts)})


def brk():
    return n(BL + "BreakStatement")


def loop(*stmts):
    return n(C + "LoopStatement", ch={"body": sl(*stmts)})


def when(clauses, otherwise=None):
    ch = {"clauses": [n(C + "WhenClause", ch={"condition": c, "body": sl(*b)}) for c, b in clauses]}
    if otherwise is not None:
        ch["otherwise"] = sl(*otherwise)
    return n(C + "WhenStatement", ch=ch)


def blueprint():
    c = ref("c")
    stmts = [
        decl("c", n(BL + "BooleanConstant", {"value": "true"}), "BooleanType"),
        # P1: break out of a loop from inside a when clause; found is assigned before the only exit
        if_(c, decl("i1", lit(0)), decl("found"),
            loop(when([(gt(ref("i1"), lit(3)), [assign("found", ref("i1")), brk()])],
                      [assign("i1", plus(ref("i1"), lit(1)))])),
            decl("u1", ref("found"))),
        # P2: a loop without break: what follows it is unreachable
        if_(ref("c"), decl("x2"), loop(assign("x2", lit(1))), decl("u2", ref("x2"))),
        # P3: when without otherwise: x3 is assigned on some paths only
        if_(ref("c"), decl("x3"),
            when([(ref("c"), [assign("x3", lit(1))]), (n(BL + "NotExpression", ch={"expression": ref("c")}), [assign("x3", lit(2))])]),
            decl("u3", ref("x3"))),
        # P4: an empty clause keeps the initial value; otherwise overwrites it (no constant condition: a builder
        # may fold constants as BaseLanguage's loops do)
        if_(ref("c"), decl("x4", lit(0)),
            when([(ref("c"), [assign("x4", lit(1))]), (n(BL + "NotExpression", ch={"expression": ref("c")}), [])],
                 [assign("x4", lit(3))]),
            decl("u4", ref("x4"))),
        # P5: values read on the next iteration
        if_(ref("c"), decl("x5", lit(0)), decl("s5", lit(0)),
            loop(assign("s5", plus(ref("s5"), ref("x5"))), assign("x5", plus(ref("x5"), lit(1))),
                 if_(gt(ref("s5"), lit(10)), brk())),
            decl("u5", ref("s5"))),
        # P6: a loop whose body always breaks; the loop-back is unreachable but not reported
        if_(ref("c"), decl("x6", lit(0)), loop(assign("x6", lit(6)), brk()), decl("u6", ref("x6"))),
    ]
    return stmts


def reduce(path):
    d = json.load(open(path))
    d = d.get("data", d)
    if isinstance(d, str):
        d = json.load(open(d))
        d = d.get("data", d)
    ins = d["instructions"]
    by = {i["index"]: i for i in ins}
    unreach = sorted({by[i]["source"]["presentation"] for i in d["unreachable"]
                      if not by[i].get("mayBeUnreachable") and by[i].get("source")})
    uninit = sorted({by[i]["variable"]["name"] for i in d["uninitializedReads"] if by[i].get("variable")})
    order, unused = {}, []
    for i in ins:
        if i["kind"] == "write" and i.get("variable"):
            v = i["variable"]["name"]
            order[v] = order.get(v, 0) + 1
            if i["index"] in d["unusedAssignments"] and not SINK.match(v):
                unused.append(f"{v}#{order[v]}")
    j = lambda xs: ",".join(xs) if xs else "-"  # noqa: E731
    print(f"unreachable={j(unreach)} uninit={j(uninit)} unused={j(sorted(unused))}")


if __name__ == "__main__":
    if sys.argv[1] == "blueprint":
        out = os.path.join(sys.argv[2], "s48-probe-console.json")
        json.dump(blueprint(), open(out, "w"))
        print(out)
    elif sys.argv[1] == "reduce":
        reduce(sys.argv[2])
    else:
        raise SystemExit(__doc__)
