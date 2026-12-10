#!/usr/bin/env python3
"""S50 hidden runtime probe for the `recipes-gen` fixture after an S50 run.

usage: MPS_MCP_URL=... python3 -I probe_console.py <project-dir>

Inserts one BaseLanguage block into the MPS Console of the open project, runs it, and prints the one line it
printed:

  RT=<runtime modules the deployed language mcp.study.recipes reports>
  AM=<accessory models of its module descriptor>
  <Recipe>=<value of mcp.study.generated.<Recipe>.time() loaded through the module class loader of the
            solution that owns the recipe, or FAIL <exception>>

RT is read from the deployed language runtime in the LanguageRegistry (what deployed consumers' class loaders and
compile classpaths use). A descriptor change re-deploys the language at once (`setModuleDescriptor`), so RT follows
the descriptor without a make. The recipes probed are `mcp.study.diner`'s Toast and BreadPudding and
`mcp.study.kitchen`'s Pancakes. The three `time()` values come out right even WITHOUT the runtime declaration (MPS
loads generated code with the dependencies recorded in source_gen.caches), so RT is the only field that tells a
declared runtime from a missing one. It writes only to the Console (input and history); no project model changes.
The expected line and what each field separates are in probe-answer.md.
"""
import json
import os
import re
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "scripts"))
from tools_inventory import McpClient, env_url  # noqa: E402

LANGUAGE = "d723428a-5d9b-4750-9dd9-f09f6644bf03(mcp.study.recipes)"
CASES = [("mcp.study.diner", "Toast"), ("mcp.study.diner", "BreadPudding"), ("mcp.study.kitchen", "Pancakes")]
IMPORTS = [
    "8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.module(MPS.OpenAPI/)",
    "8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.persistence(MPS.OpenAPI/)",
    "6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)",
    "6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel.language(MPS.Core/)",
    "6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.module(MPS.Core/)",
]
JAVA = '''org.jetbrains.mps.openapi.module.SRepository repo = jetbrains.mps.smodel.MPSModuleRepository.getInstance();
jetbrains.mps.smodel.Language lang = (jetbrains.mps.smodel.Language) org.jetbrains.mps.openapi.persistence.PersistenceFacade.getInstance().createModuleReference("@L@").resolve(repo);
StringBuilder sb = new StringBuilder();
jetbrains.mps.smodel.language.LanguageRuntime lr = jetbrains.mps.smodel.language.LanguageRegistry.getInstance(repo).getLanguage(lang);
java.util.List<String> rt = new java.util.ArrayList<String>();
if (lr != null) {
  for (org.jetbrains.mps.openapi.module.SModuleReference r : lr.getRuntimeModules()) {
    rt.add(r.getModuleName());
  }
}
java.util.Collections.sort(rt);
java.util.List<String> am = new java.util.ArrayList<String>();
for (org.jetbrains.mps.openapi.model.SModelReference r : lang.getModuleDescriptor().getAccessoryModels()) {
  am.add(r.getModelName());
}
java.util.Collections.sort(am);
sb.append("RT=").append(lr == null ? "no-runtime" : String.join(",", rt)).append(" AM=").append(String.join(",", am));
String[] cases = new String[]{@C@};
for (String c : cases) {
  String module = c.substring(0, c.indexOf(':'));
  String recipe = c.substring(c.indexOf(':') + 1);
  String value;
  try {
    org.jetbrains.mps.openapi.module.SModule m = null;
    for (org.jetbrains.mps.openapi.module.SModule candidate : repo.getModules()) {
      if (candidate.getModuleName().equals(module)) {
        m = candidate;
      }
    }
    Class<?> k = ((jetbrains.mps.module.ReloadableModule) m).getOwnClass("mcp.study.generated." + recipe);
    value = String.valueOf(k.getMethod("time").invoke(null));
  } catch (Throwable t) {
    Throwable cause = t.getCause() == null ? t : t.getCause();
    value = "FAIL " + cause.getClass().getSimpleName() + ": " + cause.getMessage();
  }
  sb.append(" ").append(recipe).append("=").append(value);
}
System.out.println(sb.toString());
'''
PRINT_TEXT = {"concept": "jetbrains.mps.console.base.structure.PrintTextExpression", "children": [{"role": "object", "nodes": [
    {"concept": "jetbrains.mps.baseLanguage.structure.DotExpression", "children": [
        {"role": "operand", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
                                       "references": [{"role": "variableDeclaration", "target": "sb"}]}]},
        {"role": "operation", "nodes": [{"concept": "jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation",
                                         "references": [{"role": "baseMethodDeclaration",
                                                         "target": "6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)/~StringBuilder.toString()"}]}]}]}]}]}


def main():
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    project = sys.argv[1]
    client = McpClient(env_url(), timeout=300)
    client.initialize()

    def call(tool, args):
        res = client.call("tools/call", {"name": tool, "arguments": dict(args, projectPath=project)})
        text = next((c.get("text", "") for c in res.get("content", []) if c.get("type") == "text"), "")
        env = json.loads(text)
        if not env.get("ok"):
            raise SystemExit(f"{tool} failed: {text[:1500]}")
        return env

    call("mps_mcp_model_dependency", {"operation": "ADD", "modelReference": "console", "targetModels": IMPORTS})
    code = JAVA.replace("@L@", LANGUAGE).replace("@C@", ",".join(f'"{m}:{r}"' for m, r in CASES))
    r = call("mps_mcp_parse_java_and_insert", {"parameters": json.dumps(
        {"code": code, "featureKind": "STATEMENTS", "insert": {"mode": "console"}})})
    errors = [p for p in r["data"].get("problems", []) if p.get("severity") == "error"]
    if errors:
        raise SystemExit(f"probe code does not resolve: {errors[:3]}")
    command = r["data"]["inserted"][0]["reference"]
    model = command.rsplit("/", 1)[0]
    lines = call("mps_mcp_print_node", {"nodeReference": command, "format": "AGENTIC VIEW"})["data"].splitlines()
    last = max(i for i, line in enumerate(lines) if re.match(r"^\s{4}statement\[\d+\]: ExpressionStatement", line))
    expression = re.search(r"#(\d+)", lines[last + 1]).group(1)
    fd, path = tempfile.mkstemp(suffix=".json", prefix="s50-probe-")
    os.write(fd, json.dumps(PRINT_TEXT).encode())
    os.close(fd)
    call("mps_mcp_update_node", {"operation": "SET", "kind": "CHILD", "childNodeRef": f"{model}/{expression}", "childJson": path})
    call("mps_mcp_run_console_command", {})
    history = call("mps_mcp_get_console_history", {"includeResponses": True, "limit": 2})["data"]
    entries = history.get("entries", history) if isinstance(history, dict) else history
    responses = [e for e in entries if e.get("kind") == "response"]
    if not responses:
        raise SystemExit(f"no Console response: {json.dumps(history)[:1500]}")
    response = responses[-1]
    if response.get("previewComplete"):
        print(response["preview"])
    else:  # the preview is cut at 200 characters: read the response node
        print(call("mps_mcp_print_node", {"nodeReference": response["reference"], "format": "PLAIN TEXT"})["data"].strip())


if __name__ == "__main__":
    main()
