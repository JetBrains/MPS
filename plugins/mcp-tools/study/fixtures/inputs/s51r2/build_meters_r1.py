#!/usr/bin/env python3
"""Build the `meters-r1` fixture and the `meters-customer` solution (S51 revision 2) through MPS MCP.

usage: build_meters_r1.py <step> <log> [<out.json>]       (recipe and order: FIXTURE.md next to this file)

steps (run in this order; every step checks its own result and exits non-zero when it does not hold):
  guard     the running MPS must open a second project in a new window (confirmOpenNewProject2 == 0)
  v0        in <BUILD>/meters-r1 (a `meters` copy, the only open project): Tariff {STANDARD (default), DAY, NIGHT,
            FLAT}, PowerMeter.tariff, Site.address; MAKE; sandbox values P-1 FLAT, P-2 DAY, two addresses
  customer  in <BUILD>/meters-customer (synthesized, opened next to meters-r1): the customer solution, then an APPLY
            that writes its stamps (a new module has none until `modulesToUpdateVersions` is cleared); stamps 0/0
  release1  in meters-r1, the only open project again: deprecate Site.address -> address_old, Site.location and its
            editor cells, MoveAddress (fromVersion 0, ids not set), SYNC_VERSION 1, MAKE, APPLY on the sandbox
  check     0 errors in the sandbox model and both language modules
  order     billing's scripts must run before the meters scripts unless an `execute after` says otherwise
  dump      pins: concept details, structure, sandbox and migration printouts, to <out.json>
"""
import json
import re
import subprocess
import sys
import uuid
from pathlib import Path

STUDY = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(STUDY / "scripts"))
from tools_inventory import McpClient, env_url  # noqa: E402

BUILD = Path.home() / "MPSProjects/mcp-study/build"
R1, CUST = BUILD / "meters-r1", BUILD / "meters-customer"
M, B = "mcp.study.meters", "mcp.study.meters.billing"
CUSTOMER = "mcp.study.meters.customer"
SANDBOX = "r:a1257c37-1217-4595-8783-9ab26cf991c8(mcp.study.meters.sandbox)"
STRUCT = "r:97428440-d522-47b6-99f0-c07e3e1cde65(mcp.study.meters.structure)"
P1, P2 = SANDBOX + "/2967521613645179858", SANDBOX + "/2967521613645179861"
NORTH, SOUTH = SANDBOX + "/2967521613645179857", SANDBOX + "/2967521613645179860"
INTENT = "jetbrains.mps.lang.structure.intentions.AddDeprecatedAnnotation_Intention"
J = json.dumps


class Fail(SystemExit):
    pass


class Client:
    """One MCP session; every call is appended to the log as {tool, args, ok, result (cut at 300)}."""

    def __init__(self, log, project):
        self.mcp = McpClient(env_url(), timeout=900)
        self.mcp.initialize()
        self.log = open(log, "a")
        self.project = project

    def __call__(self, tool, args, must=True):
        args = dict(args, projectPath=str(self.project))
        res = self.mcp.call("tools/call", {"name": tool, "arguments": args})
        text = next((c.get("text", "") for c in res.get("content", []) if c.get("type") == "text"), "")
        try:
            env = json.loads(text)
        except ValueError:
            env = {"ok": False, "error": text[:2000]}
        data = env.get("data")
        if isinstance(data, str) and data.startswith("/") and "\n" not in data and len(data) < 1024:
            try:
                if Path(data).is_file():
                    loaded = json.loads(Path(data).read_text())
                    env = loaded if isinstance(loaded, dict) and "ok" in loaded else dict(env, data=loaded)
            except (OSError, ValueError):
                pass
        self.log.write(J({"tool": tool, "args": {k: v for k, v in args.items() if k != "projectPath"},
                          "ok": env.get("ok"), "result": J(env)[:300]}) + "\n")
        self.log.flush()
        if must and not env.get("ok"):
            raise Fail(f"{tool} failed: {J(env)[:1500]}")
        return env


def make(call, modules):
    d = call("mps_mcp_alter_nodes", {"operation": "MAKE", "parameters": J({"modules": modules, "rebuild": True})})["data"]
    if not (d.get("success") and d.get("runtimeReady")):
        raise Fail("MAKE failed: " + J(d)[:1500])
    return d


def printout(call, ref):
    return call("mps_mcp_get_compact_project_structure", {"startingPoint": ref, "maxInlineBytes": 100000})["data"]


def own(call, qn, name):
    d = call("mps_mcp_get_concept_details", {"conceptRefs": qn, "detail": "shape"})["data"][0]
    hits = [f["sourceNode"] for f in d["properties"] if f["name"] == name]
    if not hits:
        raise Fail(f"{qn} has no property {name}: start again from a fresh copy (FIXTURE.md)")
    return hits[0]


def open_projects(call):
    return [p.get("mpsProjectBaseDirectory") or p.get("ideaBasePath") or "?"
            for p in call("mps_mcp_list_open_projects", {})["data"].get("projects", [])]


def first(seq, what):
    for x in seq:
        return x
    raise Fail(f"not found: {what}")


def guard(call):
    out = subprocess.run([str(STUDY / "scripts/mps_control.sh"), "url", "--json"], capture_output=True, text=True).stdout
    selector = json.loads(out[out.index("{"):]).get("selector")
    if not selector:
        raise Fail("cannot tell the running MPS's config directory (no selector); check confirmOpenNewProject2 by hand")
    f = Path.home() / "Library/Application Support/JetBrains" / selector / "options/ide.general.xml"
    m = re.search(r'confirmOpenNewProject2" value="(-?\d+)"', f.read_text()) if f.is_file() else None
    value = m.group(1) if m else "-1"
    print(J({"selector": selector, "confirmOpenNewProject2": value}))
    if value != "0":  # -1 ask (modal), 1 same window (closes meters-r1), 2 attach; only 0 opens a new window
        raise Fail("set Settings | System | Project: open project in a new window (confirmOpenNewProject2 = 0)")


def v0(call):
    if open_projects(call) != [str(R1)]:
        raise Fail("v0 needs meters-r1 as the only open project")
    call("mps_mcp_alter_structure", {"operation": "CREATE_ENUM", "parameters": J({
        "structureModelRef": STRUCT, "enumName": "Tariff", "defaultEnumName": "STANDARD", "valuesJson": [
            {"enumName": "STANDARD", "enumPresentation": "standard"}, {"enumName": "DAY", "enumPresentation": "day"},
            {"enumName": "NIGHT", "enumPresentation": "night"}, {"enumName": "FLAT", "enumPresentation": "flat"}]})})
    call("mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_PROPERTY", "parameters": J(
        {"conceptRef": f"{M}.structure.PowerMeter", "propertyName": "tariff", "dataType": "Tariff"})})
    call("mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_PROPERTY", "parameters": J(
        {"conceptRef": f"{M}.structure.Site", "propertyName": "address", "dataType": "string"})})
    make(call, [M, B])
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [
        [P1, "tariff", "FLAT"], [P2, "tariff", "DAY"],
        [NORTH, "address", "1 North Road"], [SOUTH, "address", "2 South Street"]]})
    text = printout(call, SANDBOX)
    for needle in ("tariff=FLAT", "tariff=DAY", 'address="1 North Road"', 'address="2 South Street"'):
        if needle not in text:
            raise Fail(f"sandbox lacks {needle}:\n{text}")


def stamps(call):
    d = call("mps_mcp_get_project_structure", {"startingPoint": CUSTOMER, "includeDependencies": True})["data"]
    got = {x["name"]: x.get("version") for x in d.get("usedLanguages") or [] if x["name"] in (M, B)}
    print(J(got))
    if got != {M: 0, B: 0}:
        raise Fail("customer stamps are not meters 0 / billing 0: " + J(got))


def customer(call):
    if sorted(open_projects(call)) != sorted([str(R1), str(CUST)]):
        raise Fail("customer needs exactly meters-r1 and meters-customer open (run guard first)")
    call("mps_mcp_create_module", {"type": "solution", "name": CUSTOMER,
                                   "directory": str(CUST / "solutions" / CUSTOMER)})
    model = call("mps_mcp_create_model", {"moduleName": CUSTOMER, "modelName": CUSTOMER + ".sites"})["data"]["reference"]
    p = lambda k, v: {"name": k, "value": v}  # noqa: E731
    ins = call("mps_mcp_insert_root_node_from_json", {"modelReference": model, "responseDetail": "summary", "json": J([
        {"concept": f"{M}.structure.Site", "properties": [p("name", "Old Town"), p("address", "9 Old Lane")],
         "children": [{"role": "meters", "nodes": [{"concept": f"{M}.structure.PowerMeter", "properties": [
             p("name", "P-9"), p("reading", "610"), p("phases", "1"), p("tariff", "FLAT")]}]}]},
        {"concept": f"{B}.structure.Bill", "properties": [p("name", "B-9"), p("rate", "25")],
         "references": [{"role": "meter", "target": "P-9"}]}])})["data"]
    if (ins.get("fixReferences") or {}).get("stillBroken"):
        raise Fail("customer insert left broken references: " + J(ins)[:800])
    r = call("mps_mcp_run_migrations", {"operation": "APPLY"})["data"]
    if r.get("status") == "NOTHING_TO_DO" or not r.get("versionsUpdated"):
        raise Fail("the APPLY did not write the customer's stamps: " + J(r)[:800])
    stamps(call)


def insert_move_address(call, mm, old, new):
    ref = lambda t: {"concept": "jetbrains.mps.lang.migration.structure.DirectNodeReference",  # noqa: E731
                     "references": [{"role": "target", "target": t}]}
    blueprint = J({"concept": "jetbrains.mps.lang.migration.structure.PureMigrationScript",
                   "properties": [{"name": "name", "value": "MoveAddress"}, {"name": "fromVersion", "value": "0"}],
                   "children": [{"role": "part", "nodes": [{
                       "concept": "jetbrains.mps.lang.migration.structure.MoveNodeMigrationPart", "children": [
                           {"role": "fromNode", "nodes": [ref(old)]}, {"role": "toNode", "nodes": [ref(new)]},
                           {"role": "specialization", "nodes": [{
                               "concept": "jetbrains.mps.lang.migration.structure.MoveProperty"}]}]}]}]})
    # D249: without an import of the structure model, the insert's reference fix-up re-resolves the explicit targets by
    # name in the role's scope and "repoints" them to the DirectNodeReference itself (ok:true, repointed 2). Import first.
    call("mps_mcp_model_dependency", {"operation": "ADD", "modelReference": mm, "targetModels": STRUCT})
    for attempt in range(3):
        d = call("mps_mcp_insert_root_node_from_json", {"modelReference": mm, "json": blueprint})["data"]
        root = d["reference"]
        text = call("mps_mcp_print_node", {"nodeReference": root, "format": "AGENTIC VIEW"})["data"]
        if (not (d.get("fixReferences") or {}).get("repointed") and "address_old@" in text and "location@" in text
                and "fromVersion=0" in text):
            return root
        print(f"MoveAddress attempt {attempt + 1} not as expected, re-inserting:\n{text}")
        call("mps_mcp_update_root_node_from_json", {"operation": "DELETE", "nodeReference": root})
    raise Fail("MoveAddress could not be inserted with resolved targets")


def release1(call):
    if open_projects(call) != [str(R1)]:
        raise Fail("release1 needs meters-r1 as the only open project (close and tar meters-customer first)")
    old = own(call, f"{M}.structure.Site", "address")
    call("mps_mcp_apply_intention", {"nodeReference": old, "intentionId": INTENT})
    printed = call("mps_mcp_print_node", {"nodeReference": old, "deep": True})["data"]
    ann = first((n["reference"] for c in printed.get("children", []) if c.get("role") == "smodelAttribute"
                 for n in c.get("nodes", [])), "the DeprecatedNodeAnnotation on Site.address")
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [
        [ann, "build", "1.0"], [ann, "comment", "use location"], [old, "name", "address_old"]]})
    call("mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_PROPERTY", "parameters": J(
        {"conceptRef": f"{M}.structure.Site", "propertyName": "location", "dataType": "string"})})
    make(call, [M])
    new = own(call, f"{M}.structure.Site", "location")
    meters_link = first((f["sourceNode"] for f in call("mps_mcp_get_concept_details", {
        "conceptRefs": f"{M}.structure.Site", "detail": "shape"})["data"][0]["children"] if f["name"] == "meters"),
        "the Site.meters link")
    us = call("mps_mcp_query_nodes", {"operation": "FIND_USAGES", "parameters": J({"nodeReference": meters_link})})["data"]
    us = us if isinstance(us, list) else us.get("data", us)
    coll = first((u["parentReference"] for u in us if u.get("concept") == "CellModel_RefNodeList"),
                 "the Site editor's meters cell")
    style = {"role": "styleItem", "nodes": [{
        "concept": "jetbrains.mps.lang.editor.structure.IndentLayoutOnNewLineStyleClassItem",
        "properties": [{"name": "flag", "value": "true"}]}]}
    call("mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": coll, "childRole": "childCellModel",
                                 "position": 3, "childJson": J({
                                     "concept": "jetbrains.mps.lang.editor.structure.CellModel_Constant",
                                     "properties": [{"name": "text", "value": "location:"}], "children": [style]})})
    call("mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": coll, "childRole": "childCellModel",
                                 "position": 4, "childJson": J({
                                     "concept": "jetbrains.mps.lang.editor.structure.CellModel_Property",
                                     "references": [{"role": "relationDeclaration", "target": new}]})})
    mm = call("mps_mcp_create_model", {"moduleName": M, "modelName": f"{M}.migration"})["data"]["reference"]
    insert_move_address(call, mm, old, new)
    sync = call("mps_mcp_update_module", {"moduleName": M, "operation": "SYNC_VERSION"})["data"]
    if sync.get("languageVersion") != 1 or sync.get("migrationProblems"):
        raise Fail("SYNC_VERSION did not give 1: " + J(sync)[:800])
    make(call, [M, B])
    r = call("mps_mcp_run_migrations", {"operation": "APPLY", "modules": "mcp.study.meters.sandbox"})["data"]
    applied = [(a.get("module"), a.get("fromVersion"), a.get("stampBefore"), a.get("stampAfter"))
               for a in r.get("applied", [])]
    if r.get("status") != "FINISHED" or applied != [("mcp.study.meters.sandbox", 0, 0, 1)]:
        raise Fail("release-1 APPLY not as expected: " + J(r)[:1500])
    text = printout(call, SANDBOX)
    for needle in ('location="1 North Road"', 'location="2 South Street"'):
        if needle not in text:
            raise Fail(f"sandbox lacks {needle}:\n{text}")


def check(call):
    """0 errors anywhere (rows, model-level and module-level problems), and only deprecated-usage warnings."""
    for target in (SANDBOX, M, B):
        env = call("mps_mcp_check_root_node_problems", {"nodeReference": target, "perRoot": True})
        rows, details = env.get("data"), env.get("details") or {}
        if not isinstance(rows, list):
            raise Fail(f"{target}: unexpected check answer {J(env)[:800]}")
        if details.get("truncated"):
            raise Fail(f"{target}: the check was cut short: {details.get('modelsNotChecked')}")
        errors = sum(int(r.get("errors", 0)) for r in rows)
        extra = list(details.get("modelProblems") or []) + list(details.get("moduleProblems") or [])
        errors += sum(1 for x in extra if str(x.get("severity", "")).lower() == "error")
        odd = [x for x in extra if str(x.get("severity", "")).lower() == "warning"
               and "deprecated" not in str(x.get("message", "")).lower()]
        if odd:
            raise Fail(f"{target}: unexpected model or module warnings {J(odd)[:800]}")
        for r in rows:
            if r.get("moreMessages"):
                raise Fail(f"{target}: more messages than listed in {r.get('model') or r.get('root')}")
            deprecated = sum(int(m.get("count", 1)) for m in r.get("messages", [])
                             if m.get("severity") == "warning" and "deprecated" in m.get("message", "").lower())
            if int(r.get("warnings", 0)) != deprecated:
                raise Fail(f"{target}: unexpected warnings in {J(r)[:800]}")
        print(target, "errors", errors)
        if errors:
            raise Fail(f"{target}: {errors} errors")


def bucket(u, ver, n=16):
    v = uuid.UUID(u).int
    hilo = (v >> 64) ^ (v & ((1 << 64) - 1))
    h = (((hilo >> 32) ^ hilo) + 31 * ver) & 0xffffffff
    return (h ^ (h >> 16)) & (n - 1)


def order(call):
    """A language's group takes the place of its first key in HashMap order (16 buckets, up to 12 pending refs):
    meters is pending from 0 (customer) or 1 (sandbox) up to a few worker scripts; billing only from 0."""
    d = call("mps_mcp_get_project_structure", {"moduleKind": "Language"})["data"]
    ids = {m["name"]: m["reference"].split("(")[0] for m in d["modules"]}
    mb = min(bucket(ids[M], v) for v in range(5))
    bb = bucket(ids[B], 0)
    print(J({"metersLowestBucket": mb, "billingBucket": bb}))
    if not bb < mb:
        raise Fail("billing's script would not run first: a fixture-id problem; `meters` itself must be rebuilt")


def dump(call, out):
    res = {"details": call("mps_mcp_get_concept_details", {"languageRefs": J([M, B]), "detail": "shape",
                                                           "maxInlineBytes": 200000})["data"],
           "structure": call("mps_mcp_get_project_structure", {"includeModels": True, "includeDependencies": True,
                                                               "maxInlineBytes": 400000})["data"],
           "sandbox": printout(call, SANDBOX), "migration": printout(call, f"{M}.migration")}
    Path(out).write_text(J(res, indent=1))


STEPS = {"guard": guard, "v0": v0, "customer": customer, "stamps": stamps, "release1": release1, "check": check,
         "order": order, "dump": dump}

if __name__ == "__main__":
    if len(sys.argv) < 3 or sys.argv[1] not in STEPS or (sys.argv[1] == "dump" and len(sys.argv) < 4):
        raise SystemExit(__doc__)
    step = sys.argv[1]
    client = Client(sys.argv[2], CUST if step in ("customer", "stamps") else R1)
    STEPS[step](client, sys.argv[3]) if step == "dump" else STEPS[step](client)
    print(J({"ok": True, "step": step}))
