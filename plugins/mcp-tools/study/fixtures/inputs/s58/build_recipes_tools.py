#!/usr/bin/env python3
"""Build the `recipes-tools` fixture (S58) through MPS MCP: `recipes-gen` plus a solution `mcp.study.kitchen.tools`
that was compiled outside MPS (Java facet `compile=ext`), holding the class `PantryReport`, which prints the stock it
reads from the jar library `lib/pantry-stock.jar` of that solution.

usage: build_recipes_tools.py <step> <log> [<out.json>]       (recipe and order: FIXTURE.md next to this file)

steps (run in this order on a fresh `recipes-gen` copy at <BUILD>/recipes-tools; every step checks its own result and
exits non-zero when it does not hold; `tools` is not idempotent: after a failure start again from a fresh copy):
  tools   the solution, its model `mcp.study.kitchen.tools.report` with `PantryReport`, the jar (built with `jar`)
  facet   the Java facet `compile=ext classes=mps ext=no languageLevel=JAVA_9`, children `classes` and `library`
  make    MAKE mcp.study.kitchen.tools (rebuild): `PantryReport.java` generated, nothing compiled for the solution;
          a run configuration for `PantryReport` is refused (compileInMPS=false)
  check   the facets as `facet` leaves them, `discrepancies` empty, the solution checks clean, the files as after `make`
  dump    pins: facets of the four modules, the project structure with dependencies, `PantryReport` PLAIN TEXT and the
          root counts, to <out.json>

Open in MPS: recipes-tools, and besides it only projects outside ~/MPSProjects/mcp-study/ or the study `harness`
(D80: every `recipes*` copy has the same ids).
"""
import importlib.util
import json
import subprocess
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
_spec = importlib.util.spec_from_file_location("r1", HERE.parent / "s51r2" / "build_meters_r1.py")
r1 = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(r1)
Client, Fail, make_modules, open_projects = r1.Client, r1.Fail, r1.make, r1.open_projects

J = json.dumps
RT = r1.BUILD / "recipes-tools"
STUDY_HOME = Path.home() / "MPSProjects/mcp-study"
HARNESS = STUDY_HOME / "workspace/harness"

TOOLS = "mcp.study.kitchen.tools"
REPORT = "mcp.study.kitchen.tools.report"
TOOLS_DIR = RT / "solutions" / TOOLS
JAR = TOOLS_DIR / "lib/pantry-stock.jar"
RESOURCE = "mcp/study/pantry/stock.properties"
STOCK = "flour=500\neggs=12\nmilk=2\n"
LINE = "flour 500 g, eggs 12, milk 2 l"
JAVA_FILE = TOOLS_DIR / "source_gen/mcp/study/kitchen/tools/report/PantryReport.java"
CLASS_FILE = TOOLS_DIR / "classes_gen/mcp/study/kitchen/tools/report/PantryReport.class"
OTHER_MODULES = ["mcp.study.kitchen", "mcp.study.recipes", "mcp.study.recipes.generator"]

PANTRY_REPORT = """package mcp.study.kitchen.tools.report;

import java.io.InputStream;
import java.util.Properties;

public class PantryReport {
  public static void main(String[] args) throws Exception {
    InputStream in = PantryReport.class.getResourceAsStream("/mcp/study/pantry/stock.properties");
    if (in == null) {
      System.out.println("stock: missing");
      return;
    }
    Properties stock = new Properties();
    stock.load(in);
    System.out.println("flour " + stock.getProperty("flour") + " g, eggs " + stock.getProperty("eggs") + ", milk " + stock.getProperty("milk") + " l");
  }
}
"""

FACET = {
    "properties": {"compile": "ext", "classes": "mps", "ext": "no", "languageLevel": "JAVA_9"},
    "children": [
        {"type": "classes", "properties": {"generated": "true", "path": "${module}/classes_gen"}},
        {"type": "library", "properties": {"location": "${module}/lib/pantry-stock.jar"}},
    ],
}


def alone(call):
    projects = open_projects(call)
    if "?" in projects:
        raise Fail(f"an open project has no base directory: {projects}")
    others = [x for x in projects if x != str(RT)
              and Path(x).resolve() != HARNESS.resolve() and Path(x).resolve().is_relative_to(STUDY_HOME.resolve())]
    if str(RT) not in projects or others:
        raise Fail(f"recipes-tools must be open, next to no other study project but the harness (D80): {projects}")


def build_jar():
    with tempfile.TemporaryDirectory() as tmp:
        res = Path(tmp) / RESOURCE
        res.parent.mkdir(parents=True)
        res.write_text(STOCK)
        JAR.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(["jar", "--create", "--no-manifest", "--file", str(JAR), "-C", tmp, RESOURCE], check=True)


def tools(call):
    alone(call)
    call("mps_mcp_create_module", {"type": "solution", "name": TOOLS, "directory": str(TOOLS_DIR)})
    model = call("mps_mcp_create_model", {"moduleName": TOOLS, "modelName": REPORT})["data"]["reference"]
    d = call("mps_mcp_parse_java_and_insert", {"parameters": J({
        "code": PANTRY_REPORT, "featureKind": "CLASS", "insert": {"mode": "root", "modelRef": model}})})["data"]
    if d.get("problems"):
        raise Fail("PantryReport has problems: " + J(d["problems"])[:1500])
    build_jar()


def facets_of(call, module):
    return call("mps_mcp_get_module_facets", {"moduleName": module})["data"]


def canon(memento):
    children = sorted(J(c, sort_keys=True) for c in memento.get("children", []))
    return J({"properties": memento.get("properties", {}), "children": children}, sort_keys=True)


def verify_facet(call):
    d = facets_of(call, TOOLS)
    persisted = [f for f in d["persistedFacets"]]
    if [f["type"] for f in persisted] != ["java"] or canon(persisted[0]["memento"]) != canon(FACET):
        raise Fail("tools facets are not as built: " + J(persisted)[:1500])
    active = [f for f in d["activeFacets"] if f["type"] == "java"]
    if not active or canon(active[0]["stateMemento"]) != canon(FACET) or d["discrepancies"]:
        raise Fail("tools facet state differs from its descriptor: " + J(d)[:1500])


def facet(call):
    alone(call)
    d = call("mps_mcp_update_module_facet", {"moduleName": TOOLS, "facetType": "java", "settingsJson": J(FACET)})
    if d.get("warnings"):
        raise Fail("facet write warned: " + J(d["warnings"]))
    verify_facet(call)


def files():
    if not JAVA_FILE.is_file() or "class PantryReport" not in JAVA_FILE.read_text():
        raise Fail(f"{JAVA_FILE} is missing")
    if (TOOLS_DIR / "classes_gen").exists():
        raise Fail(f"{TOOLS_DIR / 'classes_gen'} exists: the solution was compiled")
    if not JAR.is_file():
        raise Fail(f"{JAR} is missing")


def make(call):
    alone(call)
    make_modules(call, [TOOLS])
    files()
    model = call("mps_mcp_get_project_structure", {"startingPoint": REPORT, "includeRootNodes": True,
                                                   "nodeDetail": "names"})["data"]
    root = r1.first((r for m in model.get("models", [model]) for r in m.get("rootNodes", [])), "PantryReport")
    refused = call("mps_mcp_create_run_configuration", {"nodeReference": root["reference"]}, must=False)
    if refused.get("ok") or "compileInMPS=false" not in refused.get("error", ""):
        raise Fail("the run configuration was not refused: " + J(refused)[:800])


def check(call):
    alone(call)
    verify_facet(call)
    d = call("mps_mcp_check_root_node_problems", {"nodeReference": TOOLS, "perRoot": True})["data"]
    if d != "no problems found" and any(r.get("errors") or r.get("warnings") for r in d):
        raise Fail(f"{TOOLS} is not clean: {J(d)[:1500]}")
    files()


def dump(call, out):
    alone(call)
    res = {"facets": {m: facets_of(call, m) for m in [TOOLS] + OTHER_MODULES},
           "structure": call("mps_mcp_get_project_structure", {"includeModels": True, "includeDependencies": True,
                                                               "maxInlineBytes": 400000})["data"],
           "line": LINE}
    rootsd = call("mps_mcp_get_project_structure", {"includeModels": True, "includeRootNodes": True,
                                                    "nodeDetail": "names", "maxInlineBytes": 400000})["data"]
    res["roots"] = rootsd
    report = r1.first((r for mod in rootsd.get("modules", []) for m in mod.get("models", []) if m.get("name") == REPORT
                       for r in m.get("rootNodes", [])), "PantryReport root")
    res["pantryReport"] = {"reference": report["reference"], "text": call("mps_mcp_print_node", {
        "nodeReference": report["reference"], "format": "PLAIN TEXT"})["data"]}
    Path(out).write_text(J(res, indent=1))


STEPS = {"tools": tools, "facet": facet, "make": make, "check": check, "dump": dump}

if __name__ == "__main__":
    if len(sys.argv) < 3 or sys.argv[1] not in STEPS or (sys.argv[1] == "dump" and len(sys.argv) < 4):
        raise SystemExit(__doc__)
    step = sys.argv[1]
    client = Client(sys.argv[2], RT)
    STEPS[step](client, sys.argv[3]) if step == "dump" else STEPS[step](client)
    print(J({"ok": True, "step": step}))
