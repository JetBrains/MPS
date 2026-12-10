#!/usr/bin/env python3
"""S57 criterion 2: structural check of mcp.study.calc.typesystem (read-only).

usage: MPS_MCP_URL=... python3 -I structure_check.py <project-dir>
Reads every root of the typesystem model as PLAIN TEXT and prints one JSON object with per-gate booleans, the facts
they were read from, and `ok`. A false gate is a reason to read the rules by hand (done criteria, criterion 2), not
a FAIL by itself.
"""
import json, re, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "scripts"))
from tools_inventory import McpClient, env_url  # noqa: E402

TSM = "mcp.study.calc.typesystem"
TS = "jetbrains.mps.lang.typesystem.structure."
FIXTURE_TEXT = {  # fixture rules that must not change: root name -> statements its PLAIN TEXT must hold
    "typeof_CastExpr": ["typeof(cast) :==: cast.type;"],
    "typeof_RangeLiteral": ["typeof(range) :==: <Range>;"],
    "Range_extends_List": ["return <List<Int>>;"],
}
NEW_CONCEPTS = ("SumExpr", "AvgExpr", "RoundExpr", "AbsExpr")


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
    text, refs = {}, {}
    for concept, nid, name in roots:
        refs[(concept, name)] = f"{model_ref}/{nid}"
        text[(concept, name)] = call("mps_mcp_print_node", {"nodeReference": refs[(concept, name)], "format": "PLAIN TEXT",
                                                             "maxInlineBytes": 100000})["data"]
    out = {"roots": [f"{c} {n}" for c, _, n in roots]}

    def applicable(t):
        m = re.search(r"applicable for concept = (\w+)", t)
        return m.group(1) if m else None

    # weak Int -> Dec
    weak = [n for (c, n), t in text.items() if c == "SubtypingRule" and applicable(t) == "IntType"]
    out["intSubtypingRules"] = {n: bool(re.search(r"weak = true", text[("SubtypingRule", n)])) for n in weak}
    out["intToDecWeak"] = bool(weak) and all(out["intSubtypingRules"].values()) and \
        any("<Dec>" in text[("SubtypingRule", n)] for n in weak)

    rules = {cn: [(n, t) for (c, n), t in text.items() if c == "InferenceRule" and applicable(t) == cn] for cn in NEW_CONCEPTS}
    out["functionRules"] = {cn: [n for n, _ in rs] for cn, rs in rules.items()}
    classes = {n: t for (c, n), t in text.items() if c == "ClassConcept"}
    out["helperClasses"] = sorted(classes)
    calls = lambda t, cls: bool(re.search(r"\b" + re.escape(cls) + r"\s*\.\s*\w+\s*\(", t))
    shared = [cls for cls in classes if all(rules[cn] and any(calls(t, cls) for _, t in rules[cn]) for cn in ("SumExpr", "AvgExpr"))]
    out["sharedHelpers"] = shared
    out["helperShared"] = bool(shared)
    out["coerceInHelper"] = any(re.search(r"\bcoerce\w*\b", classes[cls]) and "ListType" in classes[cls] for cls in shared)
    new_texts = [t for rs in rules.values() for _, t in rs] + [classes[cls] for cls in classes]
    out["noRangeInNewRoots"] = not any(re.search(r"\bRange(Type|Literal)?\b", t) for t in new_texts)
    round_texts = [t for _, t in rules["RoundExpr"]]
    out["roundStrongCheck"] = any(re.search(r"check\s*\([^;]*:(<<=|>>=):", t) for t in round_texts)
    abs_texts = [t for _, t in rules["AbsExpr"]] + [classes[c] for c in classes if any(calls(t, c) for _, t in rules["AbsExpr"])]
    out["absJoinDecides"] = any(re.search(r"(:<|:<=:|:<<=:|:<<)\s*<join\((?=[^)]*Dec)(?=[^)]*Hours)", t) for t in abs_texts)
    out["fixtureRulesUnchanged"] = {n: any(nm == n and all(s in t for s in want) for (c, nm), t in text.items())
                                    for n, want in FIXTURE_TEXT.items()}
    # recorded: message targets in the model (concept and the reporting rule)
    mt = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({
        "conceptRef": TS + "MessageTarget", "scope": "models", "models": [model_ref]}), "maxInlineBytes": 200000}).get("data") or []
    out["messageTargets"] = [[h.get("concept"), h.get("rootName") or h.get("root") or h.get("reference")] for h in mt] \
        if isinstance(mt, list) else mt
    hits = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": json.dumps({"conceptRefs": [
        TS + "AbstractRule", TS + "TypesystemQuickFix", TS + "OverloadedOpRulesContainer"], "scope": "editable", "rootsOnly": True}),
        "maxInlineBytes": 200000}).get("data") or []
    out["rootsElsewhere"] = sorted({h.get("modelReference") for h in hits} - {model_ref})
    out["allRootsInModel"] = bool(hits) and not out["rootsElsewhere"]
    gates = ["intToDecWeak", "helperShared", "coerceInHelper", "noRangeInNewRoots", "roundStrongCheck", "absJoinDecides",
             "allRootsInModel"]
    out["ok"] = all(out[g] for g in gates) and all(out["fixtureRulesUnchanged"].values())
    print(json.dumps(out, indent=1))


if __name__ == "__main__":
    main()
