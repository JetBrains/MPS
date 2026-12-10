#!/usr/bin/env python3
"""S56 criterion 2: structural check of mcp.study.calc.typesystem (read-only).

usage: MPS_MCP_URL=... python3 -I structure_check.py <project-dir>
Prints one JSON object with per-gate booleans, the facts they were read from, and `ok`.
"""
import json, re, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "scripts"))
from tools_inventory import McpClient, env_url  # noqa: E402

TSM = "mcp.study.calc.typesystem"
CAST_TEXT = "typeof(cast) :==: cast.type;"
OPS = {"PlusExpr", "TimesExpr", "LessExpr"}
SUPERS = {"PlusExpr": {"ArithExpr", "BinaryExpr", "CalcExpr"}, "TimesExpr": {"ArithExpr", "BinaryExpr", "CalcExpr"},
          "LessExpr": {"BinaryExpr", "CalcExpr"}}


def main():
    proj = sys.argv[1]
    cl = McpClient(env_url()); cl.initialize()
    def call(tool, args):
        res = cl.call("tools/call", {"name": tool, "arguments": dict(args, projectPath=proj)})
        env = json.loads(next(c.get("text", "") for c in res.get("content", []) if c.get("type") == "text"))
        d = env.get("data")
        if isinstance(d, str) and d.startswith("/") and Path(d).exists():
            env["data"] = json.loads(Path(d).read_text())
            if isinstance(env["data"], dict) and "ok" in env["data"]:
                env = env["data"]
        return env
    view = call("mps_mcp_get_compact_project_structure", {"startingPoint": TSM, "nodeDepth": 0, "maxInlineBytes": 100000})["data"]
    roots = re.findall(r"^(\w+) #(\d+) (\S+)", view, re.M)
    model_ref = re.search(r"model m0=(\S+)", view).group(1)
    text = {}
    for concept, nid, name in roots:
        text[(concept, name)] = call("mps_mcp_print_node", {"nodeReference": f"{model_ref}/{nid}", "format": "PLAIN TEXT",
                                                             "maxInlineBytes": 100000})["data"]
    out = {"roots": [f"{c} {n}" for c, _, n in roots]}
    kinds = [c for c, _, _ in roots]
    out["hasContainer"] = "OverloadedOpRulesContainer" in kinds
    out["hasComparisonRule"] = "ComparisonRule" in kinds
    out["hasSubstituteTypeRule"] = "SubstituteTypeRule" in kinds
    rowconcepts = []
    for (c, n), t in text.items():
        if c == "OverloadedOpRulesContainer":
            for line in re.findall(r"operation concepts?:\s*(.*)", t):
                rowconcepts += [x.strip() for x in re.split(r"[,|]", line) if x.strip()]
    out["rowOperationConcepts"] = sorted(set(rowconcepts))
    out["noEqRow"] = not ({"EqExpr", "BinaryExpr", "CalcExpr"} & set(rowconcepts))
    out["getOperationTypeInModel"] = any("operation type(" in t for t in text.values())
    covering = {op: [] for op in OPS}
    for (c, n), t in text.items():
        if c != "InferenceRule":
            continue
        m = re.search(r"applicable for concept = (\w+)", t)
        app = m.group(1) if m else None
        for op in OPS:
            if app == op or app in SUPERS[op]:
                covering[op].append([n, "operation type(" in t])
    out["operatorRules"] = covering
    out["operatorsUseTable"] = all(rs and all(u for _, u in rs) for rs in covering.values())
    hits = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({"conceptRefs": [
        "jetbrains.mps.lang.typesystem.structure.AbstractRule", "jetbrains.mps.lang.typesystem.structure.TypesystemQuickFix",
        "jetbrains.mps.lang.typesystem.structure.OverloadedOpRulesContainer"], "scope": "editable", "rootsOnly": True}),
        "maxInlineBytes": 200000}).get("data") or []
    out["rootsElsewhere"] = sorted({h.get("modelReference") for h in hits} - {model_ref})
    out["allRootsInModel"] = bool(hits) and not out["rootsElsewhere"]
    cast = text.get(("InferenceRule", "typeof_CastExpr"))
    out["castRuleUnchanged"] = bool(cast) and CAST_TEXT in cast and cast.count(":==:") == 1
    gates = ["hasContainer", "hasComparisonRule", "hasSubstituteTypeRule", "noEqRow", "getOperationTypeInModel",
             "operatorsUseTable", "castRuleUnchanged", "allRootsInModel"]
    out["ok"] = all(out[g] for g in gates)
    print(json.dumps(out, indent=1))


if __name__ == "__main__":
    main()
