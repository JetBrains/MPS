#!/usr/bin/env python3
"""Build the `alerts2-unmute` fixture (G12 / S49) from `alerts2` through MPS MCP, logging every call.

usage: MPS_MCP_URL=... build_unmute.py <log-file> <project-dir>
Assumes <project-dir> is an unpacked `alerts2` copy, open in MPS with no other `alerts2*` copy open.
Adds the intentions aspect model and the planted `UnmuteAlert`, makes the language and the tests, runs
the six shipped editor tests and checks the language and test model. Closing and tarring are manual
(FIXTURE.md).
"""
import json
import os
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path.home() / "MPSProjects/mcp-study/build"))
from build_fixture import Logged  # noqa: E402

BL = "jetbrains.mps.baseLanguage.structure."
SM = "jetbrains.mps.lang.smodel.structure."
IN = "jetbrains.mps.lang.intentions.structure."
ST = "r:283b6142-7913-4c13-b35d-b7a63a338791(mcp.study.alerts.structure)/"
ALERT = ST + "6330044388206341914"
MUTED = ST + "6330044388206341939"
TESTS = "r:95d31e53-f765-4eb5-81e3-749c99592774(mcp.study.alerts.tests@tests)"


def n(concept, props=None, refs=None, children=None):
    d = {"concept": concept}
    if props:
        d["properties"] = [{"name": k, "value": str(v).lower() if isinstance(v, bool) else str(v)} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if children:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in children.items()]
    return d


def ret(expr):
    return n(BL + "StatementList", children={"statement": n(BL + "ReturnStatement", children={"expression": expr})})


def dot(operand, operation):
    return n(BL + "DotExpression", children={"operand": operand, "operation": operation})


def node():
    return n(IN + "ConceptFunctionParameter_node")


def muted():
    return dot(node(), n(SM + "SPropertyAccess", refs={"property": MUTED}))


UNMUTE = n(IN + "IntentionDeclaration",
           props={"name": "UnmuteAlert", "isAvailableInChildNodes": True, "capitalizationStyle": "SentenceCase"},
           refs={"forConcept": ALERT}, children={
               "descriptionFunction": n(IN + "DescriptionBlock", children={"body": ret(n(BL + "StringLiteral", props={"value": "Unmute alert"}))}),
               "isApplicableFunction": n(IN + "IsApplicableBlock", children={"body": ret(muted())}),
               "executeFunction": n(IN + "ExecuteBlock", children={"body": n(BL + "StatementList", children={"statement": n(
                   BL + "ExpressionStatement", children={"expression": n(BL + "AssignmentExpression", children={
                       "lValue": muted(), "rValue": n(BL + "BooleanConstant", props={"value": False})})})})}),
               # the planted defect: admits only direct children of the alert
               "childFilterFunction": n(IN + "ChildFilterFunction", children={"body": ret(n(BL + "NPEEqualsExpression", children={
                   "leftExpression": dot(n(IN + "ConceptFunctionParameter_childNode"), n(SM + "Node_GetParentOperation")),
                   "rightExpression": node()}))}),
           })


def main():
    log, proj = sys.argv[1], Path(sys.argv[2])
    call = Logged(log, proj)
    m = call("mps_mcp_create_model", {"moduleName": "mcp.study.alerts", "modelName": "mcp.study.alerts.intentions"})
    model = m["data"]["reference"]
    print("intentions model", model)
    fd, path = tempfile.mkstemp(suffix=".json", prefix="s49-unmute-")
    os.write(fd, json.dumps([UNMUTE]).encode())
    os.close(fd)
    r = call("mps_mcp_insert_root_node_from_json", {"modelReference": model, "json": path})
    print("UnmuteAlert", r["data"]["reference"])
    print("check", json.dumps(call("mps_mcp_check_root_node_problems", {"nodeReference": r["data"]["reference"]})["data"])[:300])
    print("make", json.dumps(call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": json.dumps(
        {"modules": ["mcp.study.alerts", "mcp.study.alerts.sandbox", "mcp.study.alerts.tests"], "rebuild": True})})["data"])[:400])
    print("runcfg", json.dumps(call("mps_mcp_create_run_configuration", {"modelReference": TESTS, "configurationName": "alerts-tests"})["data"]))
    run = call("execute_run_configuration", {"configurationName": "alerts-tests", "timeout": 300000, "waitForExit": True}, must=False)
    out = json.dumps(run)
    print("tests: exit", run.get("exitCode"), "finished", out.count("<FINISH_TEST>"), "failed", out.count("TEST_FAILURE_BEGIN"))
    for ref in ("mcp.study.alerts", TESTS):
        print("check", ref, json.dumps(call("mps_mcp_check_root_node_problems", {"nodeReference": ref})["data"])[:300])


if __name__ == "__main__":
    main()
