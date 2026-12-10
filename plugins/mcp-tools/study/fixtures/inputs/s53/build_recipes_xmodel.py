#!/usr/bin/env python3
"""Build the `recipes-xmodel` fixture (S53) through MPS MCP: `recipes-gen` with a generator that is ready for
cross-model use (the mapping label `recipeClass` on the Recipe root rule, and a Cookbook root rule whose template
looks each listed recipe's class up through that label), the samples cookbook renamed `WeeknightBasics`, and the
kitchen made with the default plan.

usage: build_recipes_xmodel.py <step> <log> [<out.json>]      (recipe and order: FIXTURE.md next to this file)

steps (run in this order on a fresh `recipes-gen` copy; every step checks its own result and exits non-zero when it
does not hold; `generator` and `samples` are not idempotent: after a failure start again from a fresh copy):
  generator  label `recipeClass` (Recipe -> ClassConcept) on `map Recipe`; root template `CookbookMenu` with
             $PROPERTY$ name, $LOOP$ node.recipes and $REF$ genContext.get output recipeClass for (node.recipe);
             root rule `map Cookbook`; the generator model checks clean
  samples    the Cookbook `Weeknight Basics` renamed `WeeknightBasics`
  make       MAKE mcp.study.recipes, its generator and mcp.study.kitchen (rebuild); the four Java files with the
             expected contents, no checkpoint file anywhere; DROP_TRANSIENT_MODELS
  check      the generator as `generator` leaves it (read-only), the project checks clean (perRoot), the default plan
             on the samples model, the files as after `make`
  dump       pins: the generator, structure and samples printouts, to <out.json>

Open in MPS: recipes-xmodel, and besides it only projects outside ~/MPSProjects/mcp-study/ or the study `harness`
(D80: every `recipes*` copy has the same ids).
"""
import importlib.util
import json
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
_spec = importlib.util.spec_from_file_location("r1", HERE.parent / "s51r2" / "build_meters_r1.py")
r1 = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(r1)
Client, Fail, make_modules, printout, open_projects, first = (
    r1.Client, r1.Fail, r1.make, r1.printout, r1.open_projects, r1.first)

J = json.dumps
XM = r1.BUILD / "recipes-xmodel"
STUDY_HOME = Path.home() / "MPSProjects/mcp-study"
HARNESS = STUDY_HOME / "workspace/harness"

GEN = "r:98539ed4-bf63-4715-a114-6d1e7a8ca01d(mcp.study.recipes.generator.templates@generator)"
MAIN = GEN + "/12157282221657534"
MAP_RECIPE = GEN + "/4956319657763003572"
ST = "r:1cb60491-97cd-473a-a80d-bee19374c6a4(mcp.study.recipes.structure)"
RECIPE, COOKBOOK = ST + "/12157282221657557", ST + "/12157282221657559"
COOKBOOK_RECIPES, RECIPEREF_RECIPE = ST + "/12157282221657573", ST + "/12157282221657567"
CLASS_CONCEPT = "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068390468198"
NAME = "r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1169194664001"
SAMPLES = "r:38cfdf05-3b6a-4864-b1ba-70dca7ae70da(mcp.study.kitchen.samples)"
COOKBOOK_NODE = SAMPLES + "/12157282221949781"
KITCHEN = XM / "solutions/mcp.study.kitchen"
EXPECTED = {
    "Pancakes.java": ["PORTIONS = 2"],
    "Crepes.java": ["PORTIONS = 4"],
    "Omelette.java": ["PORTIONS = 1"],
    "WeeknightBasicsMenu.java": ["return new Class<?>[]{Crepes.class, Pancakes.class, Omelette.class};"],
}
G, B, S = "jetbrains.mps.lang.generator.structure.", "jetbrains.mps.baseLanguage.structure.", "jetbrains.mps.lang.smodel.structure."
GC = "jetbrains.mps.lang.generator.generationContext.structure."


def n(concept, props=None, refs=None, **children):
    d = {"concept": concept}
    if props:
        d["properties"] = [{"name": k, "value": v} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if children:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in children.items()]
    return d


def body(expr):
    return n(B + "StatementList", statement=n(B + "ExpressionStatement", expression=expr))


def src():
    return n(G + "TemplateFunctionParameter_sourceNode")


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
    others = [x for x in projects if x != str(XM)
              and Path(x).resolve() != HARNESS.resolve() and Path(x).resolve().is_relative_to(STUDY_HOME.resolve())]
    if str(XM) not in projects or others:
        raise Fail(f"recipes-xmodel must be open, next to no other study project but the harness (D80): {projects}")


def roots(call, model):
    d = call("mps_mcp_get_project_structure", {"startingPoint": model, "includeRootNodes": True,
                                               "nodeDetail": "names"})["data"]
    return [(r["name"], r["reference"]) for m in d.get("models", [d]) for r in m.get("rootNodes", [])]


def clean(call, ref):
    d = call("mps_mcp_check_root_node_problems", {"nodeReference": ref, "perRoot": True})["data"]
    bad = [r for r in d if r.get("errors") or r.get("warnings")] if isinstance(d, list) else [d]
    if bad:
        raise Fail(f"{ref} is not clean: {J(bad)[:1500]}")


def generator(call):
    alone(call)
    if any(name == "CookbookMenu" for name, _ in roots(call, GEN)) or "recipeClass" in printout(call, GEN):
        raise Fail("CookbookMenu or recipeClass exists already: start again from a fresh recipes-gen copy (FIXTURE.md)")
    label = add_child(call, MAIN, "mappingLabel", n(G + "MappingLabelDeclaration", {"name": "recipeClass"},
                                                    {"sourceConcept": RECIPE, "targetConcept": CLASS_CONCEPT}))
    call("mps_mcp_update_node", {"operation": "SET", "kind": "REFERENCE",
                                 "references": [[MAP_RECIPE, "labelDeclaration", label]]})
    code = ("package mcp.study.generated;\npublic class CookbookMenu {\n  public static Class<?>[] recipes() {\n"
            "    return new Class<?>[]{ Object.class };\n  }\n}")
    ins = call("mps_mcp_parse_java_and_insert", {"parameters": J({"code": code, "featureKind": "CLASS",
                                                                  "insert": {"mode": "root", "modelRef": GEN}})})
    if ins["data"].get("problems"):
        raise Fail("CookbookMenu parsed with problems: " + J(ins["data"]["problems"]))
    tpl = ins["data"]["inserted"][0]["reference"]
    view = call("mps_mcp_print_node", {"nodeReference": tpl, "format": "JSON", "deep": True})["data"]
    literal = first(_find(view, "jetbrains.mps.baseLanguage.structure.ClassifierClassExpression"),
                    "the Object.class literal of CookbookMenu")
    add_child(call, tpl, "smodelAttribute", n(G + "RootTemplateAnnotation", refs={"applicableConcept": COOKBOOK}))
    add_child(call, tpl, "smodelAttribute", n(
        G + "PropertyMacro", {"propertyId": "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001",
                              "name_DebugInfo": "name"},
        propertyValueFunction=n(G + "PropertyMacro_GetPropertyValue", body=body(n(
            B + "PlusExpression",
            leftExpression=n(B + "DotExpression", operand=src(), operation=n(S + "SPropertyAccess", refs={"property": NAME})),
            rightExpression=n(B + "StringLiteral", {"value": "Menu"}))))))
    add_child(call, literal, "smodelAttribute", n(
        G + "LoopMacro", sourceNodesQuery=n(G + "SourceSubstituteMacro_SourceNodesQuery", body=body(n(
            B + "DotExpression", operand=src(), operation=n(S + "SLinkListAccess", refs={"link": COOKBOOK_RECIPES}))))))
    add_child(call, literal, "smodelAttribute", n(
        G + "ReferenceMacro", {"linkId": "f3061a53-9226-4cc5-a443-f952ceaf5816/1116615150612/1116615189566"},
        referentFunction=n(G + "ReferenceMacro_GetReferent", body=body(n(
            B + "DotExpression", operand=n(GC + "TemplateFunctionParameter_generationContext"),
            operation=n(GC + "GenerationContextOp_GetOutputByLabelAndInput", refs={"label": label},
                        inputNode=n(B + "DotExpression", operand=src(),
                                    operation=n(S + "SLinkAccess", refs={"link": RECIPEREF_RECIPE}))))))))
    add_child(call, MAIN, "rootMappingRule", n(G + "Root_MappingRule",
                                               refs={"applicableConcept": COOKBOOK, "template": tpl}))
    verify_generator(call)


def verify_generator(call):
    clean(call, GEN)
    text = "\n".join(line for line in printout(call, GEN).splitlines() if not line.startswith("#"))
    for needle, count in (("MappingLabelDeclaration", 1), ("applicableConcept=Cookbook", 2),
                          ("GenerationContextOp_GetOutputByLabelAndInput", 1), ("label=recipeClass", 1)):
        if text.count(needle) != count:
            raise Fail(f"generator printout has {text.count(needle)} x {needle!r}, expected {count}")
    rule = call("mps_mcp_print_node", {"nodeReference": MAP_RECIPE, "format": "AGENTIC VIEW"})["data"]
    if "labelDeclaration=recipeClass" not in rule:
        raise Fail("map Recipe does not carry the recipeClass label: " + rule[:600])


def _find(obj, concept):
    if isinstance(obj, dict):
        if obj.get("concept", "").endswith(concept.rsplit(".", 1)[-1]) and obj.get("reference"):
            yield obj["reference"]
        for v in obj.values():
            yield from _find(v, concept)
    elif isinstance(obj, list):
        for v in obj:
            yield from _find(v, concept)


def samples(call):
    alone(call)
    call("mps_mcp_update_node", {"operation": "SET", "kind": "PROPERTY",
                                 "properties": [[COOKBOOK_NODE, "name", "WeeknightBasics"]]})
    if "WeeknightBasics" not in [name for name, _ in roots(call, SAMPLES)]:
        raise Fail("the samples cookbook is not named WeeknightBasics")


def files():
    out = KITCHEN / "source_gen/mcp/study/generated"
    found = sorted(p.name for p in out.glob("*.java"))
    if found != sorted(EXPECTED):
        raise Fail(f"{out} holds {found}, expected {sorted(EXPECTED)}")
    for name, needles in EXPECTED.items():
        text = (out / name).read_text()
        for needle in needles:
            if needle not in text:
                raise Fail(f"{name} lacks {needle!r}")
    stray = [str(p) for p in (XM / "solutions").rglob("checkpoints")] + [str(p) for p in XM.glob("solutions/*/export_gen")]
    if stray:
        raise Fail(f"checkpoint index or export folder present: {stray}")


def make(call):
    alone(call)
    stale = KITCHEN / "source_gen/mcp/study/generated/Weeknight BasicsMenu.java"
    make_modules(call, ["mcp.study.recipes", "mcp.study.recipes.generator", "mcp.study.kitchen"])
    if stale.exists():
        raise Fail(f"stale {stale} exists: the cookbook was not renamed before the make")
    files()
    call("mps_mcp_generation", {"operation": "DROP_TRANSIENT_MODELS", "parameters": "{}"})


def check(call):
    alone(call)
    verify_generator(call)
    for module in ("mcp.study.recipes", "mcp.study.recipes.generator", "mcp.study.kitchen"):
        d = call("mps_mcp_check_root_node_problems", {"nodeReference": module, "perRoot": True})["data"]
        bad = [r for r in d if r.get("errors") or r.get("warnings")]
        if bad:
            raise Fail(f"{module} is not clean: {J(bad)[:1500]}")
    plan = call("mps_mcp_generation", {"operation": "PLAN", "parameters": J({"model": SAMPLES, "detail": "steps"})})
    if plan["data"].get("planSource") != "DEFAULT":
        raise Fail("the samples model has an explicit plan: " + J(plan["data"])[:800])
    files()


def dump(call, out):
    alone(call)
    res = {"generator": printout(call, GEN), "structure": printout(call, ST), "samples": printout(call, SAMPLES),
           "generatorRoots": roots(call, GEN)}
    Path(out).write_text(J(res, indent=1))


STEPS = {"generator": generator, "samples": samples, "make": make, "check": check, "dump": dump}

if __name__ == "__main__":
    if len(sys.argv) < 3 or sys.argv[1] not in STEPS or (sys.argv[1] == "dump" and len(sys.argv) < 4):
        raise SystemExit(__doc__)
    step = sys.argv[1]
    client = Client(sys.argv[2], XM)
    STEPS[step](client, sys.argv[3]) if step == "dump" else STEPS[step](client)
    print(J({"ok": True, "step": step}))
