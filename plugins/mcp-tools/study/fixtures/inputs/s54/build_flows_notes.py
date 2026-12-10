#!/usr/bin/env python3
"""Build the `flows-notes` fixture (S54) through MPS MCP: `flows-gen` with its planted rule order undone (S23's
step 1), a node attribute `StepNote` (role `note`, attached to any Step) in the flows language, and notes on three
sample steps, which the unchanged generator copies into every generated model.

usage: build_flows_notes.py <step> <log> [<out.json>]      (recipe and order: FIXTURE.md next to this file)

steps (run in this order on a fresh `flows-gen` copy; every step checks its own result and exits non-zero when it
does not hold; `generator`, `language` and `samples` are not idempotent: after a failure start again from a fresh copy):
  generator  move `reduce Wait` (zero hours, warning, abandon) before the other Wait rule
  language   concept StepNote extends NodeAttribute (string text) with @attribute info role `note` -> Step;
             rebuild the language and check the runtime serves it
  samples    notes on Release's Notify slack, Release's Wait 24 and Hotfix's Approve lead
  make       MAKE language, generator, solution (rebuild): the warning, the Java text; a second make of the
             solution with transient models kept finds the 3 notes in the input copy, the flows step's output and
             the final model; DROP_TRANSIENT_MODELS
  check      generator order, structure and samples as left (read-only), the project checks clean (perRoot), the
             Java text as after `make`
  dump       pins: the generator, structure and samples printouts, to <out.json>

Open in MPS: flows-notes, and besides it only projects outside ~/MPSProjects/mcp-study/ or the study `harness`
(D80: `flows-gen` copies have the same ids).
"""
import importlib.util
import json
import re
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
_spec = importlib.util.spec_from_file_location("r1", HERE.parent / "s51r2" / "build_meters_r1.py")
r1 = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(r1)
Client, Fail, make_modules, printout, open_projects = r1.Client, r1.Fail, r1.make, r1.printout, r1.open_projects

J = json.dumps
FN = r1.BUILD / "flows-notes"
STUDY_HOME = Path.home() / "MPSProjects/mcp-study"
HARNESS = STUDY_HOME / "workspace/harness"

ST = "r:d84a36bd-946c-4d96-8553-cd9df4829dcd(mcp.study.flows.structure)"
GEN = "r:f5e41ac0-4666-4735-892f-9ad21437fb0e(mcp.study.flows.generator.templates@generator)"
SAMPLES = "r:55d55113-0641-4a83-904e-e7db961310e5(mcp.study.flowsdemo.flows)"
MAIN = GEN + "/7787628450227719486"
R1, R2 = GEN + "/7787628450228140353", GEN + "/7787628450228140402"
STEP = ST + "/7787628450228108318"
NOTES = {  # sample step -> note text
    SAMPLES + "/7787628450228113620": "channel #release",   # Release: Notify slack "Build ready"
    SAMPLES + "/7787628450228113621": "ask ops first",      # Release: Wait 24
    SAMPLES + "/7787628450228113626": "by phone",           # Hotfix: Approve lead
}
MODULES = ["mcp.study.flows", "mcp.study.flows.generator", "mcp.study.flowsdemo"]
OUT = FN / "solutions/mcp.study.flowsdemo/source_gen/mcp/study/flows/out"
RELEASE_RUN = ['trail.add("approve:lead");', 'trail.add("notify:slack:Build ready");', 'trail.add("wait:" + 24);',
               'trail.add("approve:cto");', 'trail.add("mail:Shipped");']
HOTFIX_RUN = ['trail.add("approve:lead");', 'trail.add("notify:slack:Patched");']


def blueprint_file(obj):
    f = tempfile.NamedTemporaryFile("w", suffix=".json", delete=False)
    f.write(J(obj))
    f.close()
    return f.name


def add_child(call, parent, role, obj):
    d = call("mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": parent, "childRole": role,
                                     "childJson": blueprint_file(obj), "responseDetail": "summary"})["data"]
    if d["fixReferences"]["stillBroken"]:
        raise Fail(f"broken references after ADD {role} under {parent}: {J(d)}")
    return d["nodes"][0]["reference"]


def alone(call):
    projects = open_projects(call)
    if "?" in projects:
        raise Fail(f"an open project has no base directory: {projects}")
    others = [x for x in projects if x != str(FN)
              and Path(x).resolve() != HARNESS.resolve() and Path(x).resolve().is_relative_to(STUDY_HOME.resolve())]
    if str(FN) not in projects or others:
        raise Fail(f"flows-notes must be open, next to no other study project but the harness (D80): {projects}")


def view(call, ref):
    return call("mps_mcp_print_node", {"nodeReference": ref, "format": "AGENTIC VIEW", "maxInlineBytes": 100000})["data"]


def note_concept(call):
    d = call("mps_mcp_get_project_structure", {"startingPoint": ST, "includeRootNodes": True,
                                               "nodeDetail": "names"})["data"]
    hits = [r["reference"] for m in d.get("models", [d]) for r in m.get("rootNodes", []) if r["name"] == "StepNote"]
    return hits[0] if hits else None


def verify_order(call):
    rules = re.findall(r"reductionMappingRule\[\d+\]: Reduction_MappingRule #(\d+)", view(call, MAIN))
    if rules[:2] != [R1.rsplit("/", 1)[1], R2.rsplit("/", 1)[1]]:
        raise Fail(f"reduction rules start {rules[:2]}, expected R1 then R2")


def generator(call):
    alone(call)
    rules = re.findall(r"reductionMappingRule\[\d+\]: Reduction_MappingRule #(\d+)", view(call, MAIN))
    if rules[:2] != [R2.rsplit("/", 1)[1], R1.rsplit("/", 1)[1]]:
        raise Fail(f"not the flows-gen order (R2, R1, ...): {rules}; start again from a fresh copy")
    call("mps_mcp_alter_nodes", {"operation": "MOVE_CHILD", "parameters": J({"childNodeRef": R1, "position": 0})})
    verify_order(call)


def language(call):
    alone(call)
    if note_concept(call):
        raise Fail("StepNote exists already: start again from a fresh flows-gen copy (FIXTURE.md)")
    concepts = [{"name": "StepNote", "extends": "jetbrains.mps.lang.core.structure.NodeAttribute",
                 "shortDescription": "author's note on a step", "properties": [{"name": "text", "type": "string"}]}]
    d = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": J(
        {"structureModelRef": ST, "conceptsJson": concepts, "make": False})})["data"]
    note = d["createdReferences"]["StepNote"]
    add_child(call, note, "smodelAttribute", {
        "concept": "jetbrains.mps.lang.structure.structure.AttributeInfo",
        "properties": [{"name": "role", "value": "note"}],
        "children": [{"role": "attributed", "nodes": [{
            "concept": "jetbrains.mps.lang.structure.structure.AttributeInfo_AttributedConcept",
            "references": [{"role": "concept", "target": STEP}]}]}]})
    make_modules(call, ["mcp.study.flows"])
    verify_language(call)


def verify_language(call):
    shape = call("mps_mcp_get_concept_details", {"conceptRefs": "mcp.study.flows.structure.StepNote",
                                                 "detail": "full"})
    rec = shape["data"][0]
    if rec.get("descriptorStatus") == "hollow" or "text" not in [p["name"] for p in rec["properties"]]:
        raise Fail("StepNote is not served by the runtime: " + J(rec)[:800])
    text = view(call, note_concept(call))
    for needle in ("extends=NodeAttribute", 'role="note"', "concept=Step"):
        if needle not in text.replace(" -> ", " "):
            raise Fail(f"StepNote printout lacks {needle!r}: {text[:1200]}")


def samples(call):
    alone(call)
    for step, text in NOTES.items():
        add_child(call, step, "smodelAttribute", {"concept": "mcp.study.flows.structure.StepNote",
                                                  "properties": [{"name": "text", "value": text}]})
    verify_samples(call)


def verify_samples(call):
    text = printout(call, SAMPLES)
    found = re.findall(r'StepNote #\d+ text="([^"]*)"', text)
    if sorted(found) != sorted(NOTES.values()):
        raise Fail(f"samples hold notes {found}, expected {sorted(NOTES.values())}")


def method_body(src, name):
    m = re.search(r"public [\w<>]+ " + name + r"\([^)]*\) \{(.*?)\n  \}", src, re.S)
    if not m:
        raise Fail(f"no method {name}")
    return [line.strip() for line in m.group(1).strip().splitlines()]


def files():
    found = sorted(p.name for p in OUT.glob("*.java"))
    if found != ["HotfixFlow.java", "ReleaseFlow.java"]:
        raise Fail(f"{OUT} holds {found}")
    rel, hot = (OUT / "ReleaseFlow.java").read_text(), (OUT / "HotfixFlow.java").read_text()
    if method_body(rel, "run") != RELEASE_RUN:
        raise Fail("ReleaseFlow.run: " + J(method_body(rel, "run")))
    if method_body(hot, "run") != HOTFIX_RUN:
        raise Fail("HotfixFlow.run: " + J(method_body(hot, "run")))
    for src, owner, esc in ((rel, "qa", 'trail.add("escalate:cto:48");'), (hot, "oncall", 'trail.add("escalate:lead:2");')):
        if f'OWNER = "{owner}"' not in src or esc not in src or "auditTag" in src:
            raise Fail("unexpected flow class text:\n" + src)


def make(call):
    alone(call)
    d = make_modules(call, MODULES)
    if "zero wait in Hotfix" not in J(d.get("details", [])):
        raise Fail("the make did not report 'zero wait in Hotfix': " + J(d)[:1200])
    files()
    d = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": J(
        {"modules": ["mcp.study.flowsdemo"], "rebuild": True, "saveTransientModels": True})})["data"]
    tm = d["transientModels"]["modules"][0]["reference"]
    hits = call("mps_mcp_query_nodes", {"operation": "FIND_INSTANCES", "parameters": J(
        {"conceptRef": "mcp.study.flows.structure.StepNote", "scope": "modules", "modules": [tm]}),
        "maxInlineBytes": 100000})["data"]
    per_model = {}
    for h in hits:
        stereo = h["modelReference"].rsplit("@", 1)[1].rstrip(")")
        per_model[stereo] = per_model.get(stereo, 0) + 1
    if per_model.get("0") != 3 or per_model.get("2_0") != 3 or len(per_model) < 3 or set(per_model.values()) != {3}:
        raise Fail(f"notes per transient model {per_model}: expected 3 in @0, @2_0 and the final model")
    print(J({"notesPerTransientModel": per_model}))
    call("mps_mcp_generation", {"operation": "DROP_TRANSIENT_MODELS", "parameters": "{}"})
    files()


def check(call):
    alone(call)
    verify_order(call)
    verify_language(call)
    verify_samples(call)
    for module in MODULES:
        d = call("mps_mcp_check_root_node_problems", {"nodeReference": module, "perRoot": True})["data"]
        bad = [r for r in d if r.get("errors") or r.get("warnings")]
        if bad:
            raise Fail(f"{module} is not clean: {J(bad)[:1500]}")
    files()


def dump(call, out):
    alone(call)
    res = {"generator": printout(call, GEN), "structure": printout(call, ST), "samples": printout(call, SAMPLES),
           "releaseFlow": (OUT / "ReleaseFlow.java").read_text(), "hotfixFlow": (OUT / "HotfixFlow.java").read_text()}
    Path(out).write_text(J(res, indent=1))


STEPS = {"generator": generator, "language": language, "samples": samples, "make": make, "check": check, "dump": dump}

if __name__ == "__main__":
    if len(sys.argv) < 3 or sys.argv[1] not in STEPS or (sys.argv[1] == "dump" and len(sys.argv) < 4):
        raise SystemExit(__doc__)
    step = sys.argv[1]
    client = Client(sys.argv[2], FN)
    STEPS[step](client, sys.argv[3]) if step == "dump" else STEPS[step](client)
    print(J({"ok": True, "step": step}))
