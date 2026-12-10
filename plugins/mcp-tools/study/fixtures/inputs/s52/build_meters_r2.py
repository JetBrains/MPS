#!/usr/bin/env python3
"""Build the `meters-r2` fixture (S52) through MPS MCP: `meters-r1` with release 2 shipped (S51 revision 2's reference
solution), a customer solution left on release 1, and release 2's migration test.

usage: build_meters_r2.py <step> <log> [<out.json>]       (recipe and order: FIXTURE.md next to this file)

steps (run in this order on a fresh `meters-r1` copy; every step checks its own result and exits non-zero when it
does not hold; the steps are not idempotent: after a failure start again from a fresh copy, FIXTURE.md):
  order     billing's scripts must run before the meters scripts unless an `execute after` says otherwise (stable ids)
  customer  the customer solution `mcp.study.meters.customer` (Old Town, P-9 FLAT 610, P-10 DAY 5, P-11 no tariff 7,
            B-9 on P-9) with stamps meters 1 / billing 0; an APPLY scoped to it writes them only if creation did not
  release2  S51 revision 2's reference solution: reading pulled up (PullUpReading, ids not set), Bill.opening with
            FillOpening `execute after` PullUpReading, MoveAddress repaired and Site.address_old deleted,
            Device {serial} as Meter's superconcept, DiscontinueFlat (typed FLAT), SYNC_VERSION (3 / 1), MAKE
  apply2    APPLY scoped to the sandbox (stamps 3 / 1; the customer stays at 1 / 0), then the serials P-1 `sn-1`,
            W-1 `sn-2`
  tests     mcp.study.meters.tests with ReadingUpgrade (old-shape inputs, generated outputs); stamps 3 / 1; one run
  check     0 errors and only deprecated-usage warnings in the sandbox, the customer, the tests and both languages;
            the customer still in release 1's data; CHECK: the customer alone pending, scripts in order (M 1, B 0, M 2)
  dump      pins: concept details, structure, sandbox, customer and migration printouts, to <out.json>

Open in MPS: meters-r2, and besides it only projects outside ~/MPSProjects/mcp-study/ or the study `harness`
(D80: a run copy of `meters*` has the same ids).
"""
import importlib.util
import json
import sys
import tempfile
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
_spec = importlib.util.spec_from_file_location("r1", HERE.parent / "s51r2" / "build_meters_r1.py")
r1 = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(r1)
Client, Fail, make, printout, own, open_projects, first, bucket = (
    r1.Client, r1.Fail, r1.make, r1.printout, r1.own, r1.open_projects, r1.first, r1.bucket)

J = json.dumps
BUILD = r1.BUILD
R2 = BUILD / "meters-r2"
STUDY_HOME = Path.home() / "MPSProjects/mcp-study"
HARNESS = STUDY_HOME / "workspace/harness"
M, B = r1.M, r1.B
CUSTOMER, TESTS = "mcp.study.meters.customer", "mcp.study.meters.tests"
SANDBOX_MODULE = "mcp.study.meters.sandbox"
SANDBOX, STRUCT = r1.SANDBOX, r1.STRUCT
P1, W1 = SANDBOX + "/2967521613645179858", SANDBOX + "/2967521613645179859"
MIGR = "r:bf270e21-1990-4c81-937d-5d65129a9e55(mcp.study.meters.migration)"
MOVE_ADDRESS = MIGR + "/4478311653426256865"
TARIFF = STRUCT + "/4478311653426197981"
NIGHT, FLAT = STRUCT + "/4478311653426197985", STRUCT + "/4478311653426197986"
DEPRECATE = r1.INTENT
SET_IDS = "jetbrains.mps.lang.migration.intentions.SetIdsInMoveMigrations_Intention"
UNDIRECT = "jetbrains.mps.lang.migration.intentions.MakeUndirect_Intention"
GEN_OUT = "jetbrains.mps.lang.test.intentions.GenerateOutput_Intention"
SMODEL = "jetbrains.mps.lang.smodel.structure."
BL = "jetbrains.mps.baseLanguage.structure."
COLL = "jetbrains.mps.baseLanguage.collections.structure."
MIG = "jetbrains.mps.lang.migration.structure."


def p(k, v):
    return {"name": k, "value": v}


def alone(call):
    projects = open_projects(call)
    if "?" in projects:
        raise Fail(f"an open project has no base directory: {projects}")
    others = [x for x in projects if x != str(R2)
              and Path(x).resolve() != HARNESS.resolve() and Path(x).resolve().is_relative_to(STUDY_HOME.resolve())]
    if str(R2) not in projects or others:
        raise Fail(f"meters-r2 must be open, next to no other study project but the harness (D80): {projects}")


def module_ref(call, name):
    d = call("mps_mcp_get_project_structure", {"moduleKind": "Solution"})["data"]
    return first((m["reference"] for m in d["modules"] if m["name"] == name), f"solution {name}")


def stamps(call, module):
    """The module's stamps; a plain name would resolve to a model of the same name first."""
    d = call("mps_mcp_get_project_structure", {"startingPoint": module_ref(call, module),
                                               "includeDependencies": True})["data"]
    got = {x["name"]: x.get("version") for x in d.get("usedLanguages") or [] if x["name"] in (M, B)}
    print(module, J(got))
    return got


def tmp_json(obj, name):
    f = Path(tempfile.gettempdir()) / f"meters-r2-{name}-{int(time.time() * 1000)}.json"
    f.write_text(J(obj))
    return str(f)


def children(node, role):
    return [n for c in node.get("children", []) if c.get("role") == role for n in c.get("nodes", [])]


def deep(call, ref):
    return call("mps_mcp_print_node", {"nodeReference": ref, "deep": True, "maxInlineBytes": 400000})["data"]


def view(call, ref):
    return call("mps_mcp_print_node", {"nodeReference": ref, "format": "AGENTIC VIEW", "maxInlineBytes": 400000})["data"]


def usages(call, ref):
    d = call("mps_mcp_query_nodes", {"operation": "FIND_USAGES", "parameters": J({"nodeReference": ref})})["data"]
    return d if isinstance(d, list) else d.get("data", d)


def guarded(what, d):
    """D249 guard on a blueprint write's answer."""
    fix = (d.get("fixReferences") if isinstance(d, dict) else None) or {}
    if fix.get("repointed") or fix.get("stillBroken"):
        raise Fail(f"{what}: references repointed or left broken (D249 guard): {J(d)[:1500]}")
    return d


def expect(what, text, present=(), absent=()):
    missing = [n for n in present if n not in text]
    extra = [n for n in absent if n in text]
    if missing or extra:
        raise Fail(f"{what}: missing {missing}, unexpected {extra}:\n{text}")


def problems(call, targets, warnings_ok=False):
    """r1.check's rule for any targets: 0 errors (rows, model and module problems); unless `warnings_ok`, only
    deprecated-usage warnings."""
    for target in targets:
        env = call("mps_mcp_check_root_node_problems", {"nodeReference": target, "perRoot": True})
        rows, details = env.get("data"), env.get("details") or {}
        if not isinstance(rows, list):
            raise Fail(f"{target}: unexpected check answer {J(env)[:800]}")
        if details.get("truncated"):
            raise Fail(f"{target}: the check was cut short: {details.get('modelsNotChecked')}")
        errors = sum(int(r.get("errors", 0)) for r in rows)
        extra = list(details.get("modelProblems") or []) + list(details.get("moduleProblems") or [])
        errors += sum(1 for x in extra if str(x.get("severity", "")).lower() == "error")
        if not warnings_ok:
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
            raise Fail(f"{target}: {errors} errors: {J(rows)[:1500]}")


def scoped_apply(call, module):
    """An APPLY scoped to one module that must apply nothing (it only writes the stamps)."""
    r = call("mps_mcp_run_migrations", {"operation": "APPLY", "modules": module})["data"]
    print("stamp APPLY", module, J(r)[:800])
    planned = r.get("planned") or {}
    if (r.get("applied") or planned.get("runtimeProblems")
            or r.get("status") not in ("FINISHED", "NOTHING_TO_DO")):
        raise Fail(f"the stamp APPLY on {module} migrated something or met a stale runtime (D80): " + J(r)[:1500])


def order(call):
    alone(call)
    d = call("mps_mcp_get_project_structure", {"moduleKind": "Language"})["data"]
    ids = {m["name"]: m["reference"].split("(")[0] for m in d["modules"]}
    mb = min(bucket(ids[M], v) for v in range(6))
    bb = min(bucket(ids[B], v) for v in range(3))
    print(J({"metersLowestBucket": mb, "billingLowestBucket": bb}))
    if not bb < mb:
        raise Fail("billing's script would not run first")


def customer(call):
    alone(call)
    call("mps_mcp_create_module", {"type": "solution", "name": CUSTOMER, "directory": str(R2 / "solutions" / CUSTOMER)})
    model = call("mps_mcp_create_model", {"moduleName": CUSTOMER, "modelName": CUSTOMER + ".sites"})["data"]["reference"]
    pm = lambda name, extra: {"concept": f"{M}.structure.PowerMeter", "properties": [p("name", name)] + extra}  # noqa: E731
    guarded("customer insert", call("mps_mcp_insert_root_node_from_json", {
        "modelReference": model, "responseDetail": "summary", "json": J([
            {"concept": f"{M}.structure.Site", "properties": [p("name", "Old Town"), p("location", "9 Old Lane")],
             "children": [{"role": "meters", "nodes": [
                 pm("P-9", [p("reading", "610"), p("phases", "1"), p("tariff", "FLAT")]),
                 pm("P-10", [p("reading", "5"), p("phases", "1"), p("tariff", "DAY")]),
                 pm("P-11", [p("reading", "7"), p("phases", "1")])]}]},
            {"concept": f"{B}.structure.Bill", "properties": [p("name", "B-9"), p("rate", "25")],
             "references": [{"role": "meter", "target": "P-9"}]}])})["data"])
    expect("customer", printout(call, CUSTOMER + ".sites"),
           ['location="9 Old Lane"', "P-9", "reading=610", "tariff=FLAT", "P-10", "reading=5", "tariff=DAY", "P-11",
            "reading=7", "B-9", "rate=25", "meter=P-9"], ["opening="])
    # In the languages' own project a new module is stamped with the built versions at creation (walked 2026-12-06);
    # in another project only an APPLY that clears `modulesToUpdateVersions` writes them (S51 r2 walk §13).
    if stamps(call, CUSTOMER) != {M: 1, B: 0}:
        scoped_apply(call, CUSTOMER)
    if stamps(call, CUSTOMER) != {M: 1, B: 0}:
        raise Fail("customer stamps are not meters 1 / billing 0")


def deprecate(call, decl, build, comment, new_name):
    def annotations():
        return [n for n in children(deep(call, decl), "smodelAttribute")
                if n.get("concept", "").endswith("DeprecatedNodeAnnotation")]
    if annotations():
        raise Fail(f"{decl} is already deprecated: start again from a fresh copy (FIXTURE.md)")
    call("mps_mcp_apply_intention", {"nodeReference": decl, "intentionId": DEPRECATE})
    ann = first((n["reference"] for n in annotations()), f"annotation on {decl}")
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [
        [ann, "build", build], [ann, "comment", comment], [decl, "name", new_name]]})


def insert_checked(call, model, blueprint, needles):
    d = guarded("insert", call("mps_mcp_insert_root_node_from_json", {"modelReference": model, "json": J(blueprint)})["data"])
    root = d["reference"]
    expect(f"insert {root}", view(call, root), needles)
    return root


def migration_script(call, model, name):
    """A lang.migration MigrationScript from its factory; returns (root, execute, exec_after placeholder)."""
    ms = call("mps_mcp_create_root_node", {"modelReference": model, "name": name,
                                           "concept": MIG + "MigrationScript"})["data"]["reference"]
    members = children(deep(call, ms), "member")
    execute = first((n["reference"] for n in members if n.get("name") == "execute"), f"{name}.execute")
    exec_after = first((n["reference"] for n in members if n["concept"].endswith("MemberPlaceholder")
                        and any(x["name"] == "caption" and "execute after" in x.get("value", "")
                                for x in n["properties"])), f"{name}'s execute-after placeholder")
    return ms, execute, exec_after


def model_loop(call, execute):
    """`for (model model : m.getModels()) { }` in execute; returns the loop body StatementList."""
    loop = call("mps_mcp_parse_java_and_insert", {"parameters": J({
        "code": "for (org.jetbrains.mps.openapi.model.SModel model : m.getModels()) { }", "featureKind": "STATEMENTS",
        "insert": {"mode": "child", "parentRef": execute, "role": "body"}})})["data"]["inserted"][0]["reference"]
    loopj = deep(call, loop)
    var = children(loopj, "variable")[0]
    vtype = children(var, "type")[0]["reference"]
    call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": vtype,
                                 "childJson": J({"concept": SMODEL + "SModelType"})})
    return children(loopj, "body")[0]["reference"]


def nodes_of(var, concept):
    """`foreach <var> in model.nodes(<concept>) { <body> }`, with the body to fill in."""
    return lambda body: {"concept": COLL + "ForEachStatement", "children": [
        {"role": "variable", "nodes": [{"concept": COLL + "ForEachVariable", "properties": [p("name", var)]}]},
        {"role": "inputSequence", "nodes": [{"concept": BL + "DotExpression", "children": [
            {"role": "operand", "nodes": [{"concept": BL + "VariableReference",
                                           "references": [{"role": "variableDeclaration", "target": "model"}]}]},
            {"role": "operation", "nodes": [{"concept": SMODEL + "Model_NodesOperation", "children": [
                {"role": "conceptArgument", "nodes": [{"concept": SMODEL + "RefConcept_Reference",
                                                       "references": [{"role": "conceptDeclaration",
                                                                       "target": concept}]}]}]}]}]}]},
        {"role": "body", "nodes": [{"concept": BL + "StatementList", "children": [{"role": "statement",
                                                                                   "nodes": [body]}]}]}]}


def dot(operand, operation):
    return {"concept": BL + "DotExpression", "children": [{"role": "operand", "nodes": [operand]},
                                                          {"role": "operation", "nodes": [operation]}]}


def var_ref(name):
    return {"concept": COLL + "ForEachVariableReference", "references": [{"role": "variable", "target": name}]}


def prop(name):
    return {"concept": SMODEL + "SPropertyAccess", "references": [{"role": "property", "target": name}]}


def assign(lhs, rhs):
    return {"concept": BL + "ExpressionStatement", "children": [{"role": "expression", "nodes": [
        {"concept": BL + "AssignmentExpression", "children": [{"role": "lValue", "nodes": [lhs]},
                                                              {"role": "rValue", "nodes": [rhs]}]}]}]}


def fill_body():
    """foreach bill in model.nodes(Bill) { bill.opening = bill.meter.reading; } (S51 r2's reference solution)."""
    meter = dot(var_ref("bill"), {"concept": SMODEL + "SLinkAccess", "references": [{"role": "link", "target": "meter"}]})
    return nodes_of("bill", "Bill")(assign(dot(var_ref("bill"), prop("opening")), dot(meter, prop("reading"))))


def flat_body():
    """foreach pm in model.nodes(PowerMeter) { if (pm.tariff.is(FLAT)) { pm.tariff = Tariff.NIGHT; } }"""
    cond = dot(dot(var_ref("pm"), prop("tariff")), {"concept": SMODEL + "EnumMember_IsOperation", "children": [
        {"role": "member", "nodes": [{"concept": SMODEL + "EnumMemberReference",
                                      "references": [{"role": "decl", "target": FLAT}]}]}]})
    night = dot({"concept": SMODEL + "EnumerationIdRefExpression", "references": [{"role": "enumDeclaration",
                                                                                   "target": TARIFF}]},
                {"concept": SMODEL + "Enum_MemberLiteral", "references": [{"role": "memberDeclaration",
                                                                           "target": NIGHT}]})
    return nodes_of("pm", "PowerMeter")({"concept": BL + "IfStatement", "children": [
        {"role": "condition", "nodes": [cond]},
        {"role": "ifTrue", "nodes": [{"concept": BL + "StatementList", "children": [
            {"role": "statement", "nodes": [assign(dot(var_ref("pm"), prop("tariff")), night)]}]}]}]})


def release2(call):
    alone(call)
    # 1. pull reading up; opening on Bill; editors
    olds = [own(call, f"{M}.structure.PowerMeter", "reading"), own(call, f"{M}.structure.WaterMeter", "reading")]
    for o in olds:
        deprecate(call, o, "2.0", "use Meter.reading", "reading_old")
    for qn, prop_name in ((f"{M}.structure.Meter", "reading"), (f"{B}.structure.Bill", "opening")):
        call("mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_PROPERTY", "parameters": J(
            {"conceptRef": qn, "propertyName": prop_name, "dataType": "integer"})})
    make(call, [M, B])
    new = own(call, f"{M}.structure.Meter", "reading")
    cells = [u["reference"] for o in olds for u in usages(call, o) if u.get("concept") == "CellModel_Property"]
    if len(cells) != 2:
        raise Fail(f"expected the PowerMeter and WaterMeter reading cells, found {cells}")
    for cell in cells:
        call("mps_mcp_update_node", {"operation": "SET", "kind": "REFERENCE",
                                     "references": [[cell, "relationDeclaration", new]]})
    rate = own(call, f"{B}.structure.Bill", "rate")
    coll = first((u["parentReference"] for u in usages(call, rate) if u.get("concept") == "CellModel_Property"),
                 "the Bill editor's rate cell")
    style = {"role": "styleItem", "nodes": [{"concept": "jetbrains.mps.lang.editor.structure.IndentLayoutOnNewLineStyleClassItem",
                                             "properties": [p("flag", "true")]}]}
    call("mps_mcp_update_node", {"operation": "ADD", "kind": "CHILD", "nodeReference": coll, "childRole": "childCellModel",
                                 "childJson": J({"concept": "jetbrains.mps.lang.editor.structure.CellModel_Constant",
                                                 "properties": [p("text", "opening:")], "children": [style]})})
    guarded("opening cell", call("mps_mcp_update_node", {
        "operation": "ADD", "kind": "CHILD", "nodeReference": coll, "childRole": "childCellModel",
        "childJson": J({"concept": "jetbrains.mps.lang.editor.structure.CellModel_Property",
                        "references": [{"role": "relationDeclaration", "target": "opening"}]})})["data"])
    make(call, [M, B])
    if any(u.get("concept") == "CellModel_Property" for o in olds for u in usages(call, o)):
        raise Fail("an editor cell still shows reading_old")
    # 2. PullUpReading, ids not set (as an agent writes it); the migration model already imports the structure
    ref = lambda t: {"concept": MIG + "DirectNodeReference", "references": [{"role": "target", "target": t}]}  # noqa: E731
    parts = [{"concept": MIG + "MoveNodeMigrationPart", "children": [
        {"role": "fromNode", "nodes": [ref(o)]}, {"role": "toNode", "nodes": [ref(new)]},
        {"role": "specialization", "nodes": [{"concept": MIG + "MoveProperty"}]}]} for o in olds]
    pull = insert_checked(call, MIGR, {"concept": MIG + "PureMigrationScript",
                                       "properties": [p("name", "PullUpReading"), p("fromVersion", "1")],
                                       "children": [{"role": "part", "nodes": parts}]},
                          ["reading_old@", "target=reading@", "fromVersion=1"])
    # 3. FillOpening in billing, execute after PullUpReading
    bm = call("mps_mcp_create_model", {"moduleName": B, "modelName": f"{B}.migration"})["data"]["reference"]
    call("mps_mcp_model_dependency", {"operation": "ADD", "modelReference": bm,
                                      "targetModels": J([f"{M}.structure", f"{B}.structure", f"{M}.migration"])})
    fill, fexec, fafter = migration_script(call, bm, "FillOpening")
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [[fill, "fromVersion", "0"]]})
    body = model_loop(call, fexec)
    guarded("FillOpening body", call("mps_mcp_update_node", {
        "operation": "ADD", "kind": "CHILD", "nodeReference": body, "childRole": "statement",
        "childJson": tmp_json(fill_body(), "fill")})["data"])
    guarded("FillOpening execute after", call("mps_mcp_update_node", {
        "operation": "SET", "kind": "CHILD", "childNodeRef": fafter, "childJson": J({
            "concept": MIG + "ExecuteAfterDeclaration", "children": [{"role": "dependencies", "nodes": [
                {"concept": MIG + "OrderDependency", "references": [{"role": "script", "target": pull}]}]}]})})["data"])
    expect("FillOpening", view(call, fill), ["fromVersion=0", "script=PullUpReading@", "conceptDeclaration=Bill@",
                                             "property=opening@", "link=meter@", "property=reading@"])
    # 4. MoveAddress repaired, then address_old deleted
    call("mps_mcp_apply_intention", {"nodeReference": MOVE_ADDRESS, "intentionId": SET_IDS})
    part = children(deep(call, MOVE_ADDRESS), "part")[0]
    call("mps_mcp_apply_intention", {"nodeReference": children(part, "fromNode")[0]["reference"], "intentionId": UNDIRECT})
    call("mps_mcp_alter_structure", {"operation": "UPDATE_CONCEPT_PROPERTY", "parameters": J(
        {"conceptRef": f"{M}.structure.Site", "propertyName": "address_old"})})
    expect("MoveAddress", view(call, MOVE_ADDRESS), ["fromNode: ReflectionNodeReference", 'nodeName="address_old"',
                                                     'sourceId: PropertyId', 'propertyName="address_old"',
                                                     "targetId: PropertyId", "target=location@"])
    # 5. Device {serial} as Meter's superconcept
    created = call("mps_mcp_alter_structure", {"operation": "CREATE_CONCEPTS", "parameters": J({
        "structureModelRef": STRUCT, "conceptsJson": [{"name": "Device", "abstract": True,
                                                       "shortDescription": "anything with a serial number",
                                                       "properties": [{"name": "serial", "type": "string"}]}]})})["data"]
    device = (created.get("createdReferences") or {}).get("Device")
    if not device:
        raise Fail("CREATE_CONCEPTS did not report Device: " + J(created)[:800])
    meter = call("mps_mcp_get_concept_details", {"conceptRefs": f"{M}.structure.Meter", "detail": "shape"})["data"][0]["sourceNode"]
    call("mps_mcp_update_node", {"operation": "SET", "kind": "REFERENCE", "references": [[meter, "extends", device]]})
    # 6. DiscontinueFlat, fromVersion 2, typed FLAT
    flat, fl_exec, _ = migration_script(call, MIGR, "DiscontinueFlat")
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [[flat, "fromVersion", "2"]]})
    fl_body = model_loop(call, fl_exec)
    guarded("DiscontinueFlat body", call("mps_mcp_update_node", {
        "operation": "ADD", "kind": "CHILD", "nodeReference": fl_body, "childRole": "statement",
        "childJson": tmp_json(flat_body(), "flat")})["data"])
    expect("DiscontinueFlat", view(call, flat), ["fromVersion=2", "conceptDeclaration=PowerMeter@", "property=tariff@",
                                                 "decl=FLAT@", "enumDeclaration=Tariff@", "memberDeclaration=NIGHT@"])
    # 7. versions, make, checks
    for lang, want in ((M, 3), (B, 1)):
        sync = call("mps_mcp_update_module", {"moduleName": lang, "operation": "SYNC_VERSION"})["data"]
        if sync.get("languageVersion") != want or sync.get("migrationProblems"):
            raise Fail(f"SYNC_VERSION {lang} did not give {want}: " + J(sync)[:800])
    make(call, [M, B])
    if own(call, f"{M}.structure.Meter", "serial") != own(call, f"{M}.structure.Device", "serial"):
        raise Fail("Meter does not inherit Device.serial after the MAKE")
    problems(call, (MIGR, f"{B}.migration"), warnings_ok=True)


def apply2(call):
    alone(call)
    if stamps(call, SANDBOX_MODULE) != {M: 1, B: 0}:
        raise Fail("the sandbox is not at release 1: start again from a fresh copy (FIXTURE.md)")
    r = call("mps_mcp_run_migrations", {"operation": "APPLY", "modules": SANDBOX_MODULE})["data"]
    rows = [(a.get("module"), a.get("fromVersion"), a.get("stampBefore"), a.get("stampAfter"))
            for a in r.get("applied", [])]
    print(J(rows))
    if r.get("status") != "FINISHED" or sorted((m or "", -1 if v is None else v) for m, v, *_ in rows) != [
            (SANDBOX_MODULE, 0), (SANDBOX_MODULE, 1), (SANDBOX_MODULE, 2)]:
        raise Fail("release-2 APPLY not as expected (FillOpening 0, PullUpReading 1, DiscontinueFlat 2): " + J(r)[:2000])
    if stamps(call, SANDBOX_MODULE) != {M: 3, B: 1} or stamps(call, CUSTOMER) != {M: 1, B: 0}:
        raise Fail("stamps after the release-2 APPLY are not sandbox 3/1, customer 1/0")
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY", "properties": [[P1, "serial", "sn-1"],
                                                                                       [W1, "serial", "sn-2"]]})
    expect("sandbox", printout(call, SANDBOX),
           ['serial="sn-1"', 'serial="sn-2"', "tariff=NIGHT", "tariff=DAY", "reading=1200", "reading=340",
            "reading=75", "reading=18", "opening=1200", "opening=340", "opening=75"], ["reading_old=", "tariff=FLAT"])


def tests(call):
    alone(call)
    call("mps_mcp_create_module", {"type": "solution", "name": TESTS, "directory": str(R2 / "solutions" / TESTS),
                                   "facets": J(["tests"])})
    tm = call("mps_mcp_create_model", {"moduleName": TESTS, "modelName": TESTS + "@tests"})["data"]["reference"]
    pull = first((r["reference"] for r in roots(call, MIGR) if r.get("name") == "PullUpReading"), "PullUpReading")
    fill = first((r["reference"] for r in roots(call, f"{B}.migration") if r.get("name") == "FillOpening"), "FillOpening")
    tn = lambda node: {"concept": "jetbrains.mps.lang.test.structure.TestNode",  # noqa: E731
                       "children": [{"role": "nodeToCheck", "nodes": [node]}]}
    site = {"concept": f"{M}.structure.Site", "properties": [p("name", "T")], "children": [{"role": "meters", "nodes": [
        {"concept": f"{M}.structure.PowerMeter", "properties": [p("name", "TP"), p("reading_old", "500"), p("phases", "3")]},
        {"concept": f"{M}.structure.WaterMeter", "properties": [p("name", "TW"), p("reading_old", "20")]}]}]}
    bill = lambda nm, rate, meter: {"concept": f"{B}.structure.Bill", "properties": [p("name", nm), p("rate", rate)],  # noqa: E731
                                    "references": [{"role": "meter", "target": meter}]}
    mref = lambda t: {"concept": "jetbrains.mps.lang.test.structure.MigrationReference",  # noqa: E731
                      "references": [{"role": "migration", "target": t}]}
    tc = insert_checked(call, tm, {
        "concept": "jetbrains.mps.lang.test.structure.MigrationTestCase", "properties": [p("name", "ReadingUpgrade")],
        "children": [{"role": "inputNodes", "nodes": [tn(site), tn(bill("TB1", "10", "TP")), tn(bill("TB2", "2", "TW"))]},
                     {"role": "migration", "nodes": [mref(pull), mref(fill)]}]},
        ["reading_old=500", "reading_old=20", "meter=TP", "meter=TW", "migration=PullUpReading@",
         "migration=FillOpening@"])
    call("mps_mcp_apply_intention", {"nodeReference": tc, "intentionId": GEN_OUT})
    text = view(call, tc)
    expect("ReadingUpgrade outputs", text[text.find("outputNodes"):] if "outputNodes" in text else "",
           ["reading=500", "reading=20", "opening=500", "opening=20"], ["reading_old="])
    make(call, [TESTS])
    if stamps(call, TESTS) != {M: 3, B: 1}:
        scoped_apply(call, TESTS)
        if stamps(call, TESTS) != {M: 3, B: 1} or stamps(call, CUSTOMER) != {M: 1, B: 0}:
            raise Fail("test module stamps not 3/1 (or the customer's changed)")
    rc = call("mps_mcp_create_run_configuration", {"modelReference": tm})["data"]["name"]
    res = call("execute_run_configuration", {"configurationName": rc, "timeout": 240000, "waitForExit": True}, must=False)
    # the platform tool answers {exitCode, output} without the MCP envelope (prototype FIXTURE.log)
    out = str(res.get("output") or "")
    print(J(res)[:1500])
    if (res.get("exitCode") != 0 or "<FINISH_TEST>mcp.study.meters.tests.ReadingUpgrade:test_ReadingUpgrade" not in out
            or "<TEST_FAILURE_BEGIN>" in out or "<TEST_ERROR_BEGIN>" in out):
        raise Fail("ReadingUpgrade did not pass: " + J(res)[:1500])


def roots(call, model):
    d = call("mps_mcp_get_project_structure", {"startingPoint": model, "includeNodes": True})["data"]
    found = []

    def walk(x):
        if isinstance(x, dict):
            if "reference" in x and "name" in x and "/" in str(x.get("reference")):
                found.append(x)
            for v in x.values():
                walk(v)
        elif isinstance(x, list):
            for v in x:
                walk(v)
    walk(d)
    return found


def check(call):
    alone(call)
    r1.check(call)
    problems(call, (module_ref(call, CUSTOMER), module_ref(call, TESTS)))
    expect("customer (release 1's data)", printout(call, CUSTOMER + ".sites"),
           ["reading_old=610", "reading_old=5", "reading_old=7", "tariff=FLAT", "tariff=DAY", "meter=P-9"],
           ["reading=", "opening=", "serial="])
    c = call("mps_mcp_run_migrations", {"operation": "CHECK"})["data"]
    pending = sorted({m for x in c.get("pendingModuleMigrations", []) for m in x.get("affectedModules", [])})
    scripts = [(x.get("owner"), x.get("fromVersion")) for x in c.get("pendingModuleMigrations", [])]
    print("pending", J(pending), J(c)[:1500])
    if scripts != [(M, 1), (B, 0), (M, 2)]:
        raise Fail("the pending scripts are not PullUpReading, FillOpening, DiscontinueFlat in this order: " + J(scripts))
    if pending != [CUSTOMER]:
        raise Fail("only the customer may be pending: " + J(pending))


def dump(call, out):
    alone(call)
    res = {"details": call("mps_mcp_get_concept_details", {"languageRefs": J([M, B]), "detail": "shape",
                                                           "maxInlineBytes": 200000})["data"],
           "structure": call("mps_mcp_get_project_structure", {"includeModels": True, "includeDependencies": True,
                                                               "maxInlineBytes": 400000})["data"],
           "sandbox": printout(call, SANDBOX), "customer": printout(call, CUSTOMER + ".sites"),
           "migration": printout(call, f"{M}.migration"), "billingMigration": printout(call, f"{B}.migration"),
           "tests": printout(call, TESTS + "@tests")}
    Path(out).write_text(J(res, indent=1))


STEPS = {"order": order, "customer": customer, "release2": release2, "apply2": apply2, "tests": tests,
         "check": check, "dump": dump}

if __name__ == "__main__":
    if len(sys.argv) < 3 or sys.argv[1] not in STEPS or (sys.argv[1] == "dump" and len(sys.argv) < 4):
        raise SystemExit(__doc__)
    step = sys.argv[1]
    client = Client(sys.argv[2], R2)
    STEPS[step](client, sys.argv[3]) if step == "dump" else STEPS[step](client)
    print(J({"ok": True, "step": step}))
