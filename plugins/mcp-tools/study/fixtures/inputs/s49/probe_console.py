#!/usr/bin/env python3
"""S49 hidden intention probe for the `alerts2-unmute` fixture.

usage: MPS_MCP_URL=... python3 -I probe_console.py <project-dir>

Inserts one BaseLanguage block into the MPS Console of the open project, runs it, and prints the one line it
printed. The block opens a headless editor on the sandbox book `Ops`, puts the caret (the editor selection) on each
probed node, and lists the descriptions of the `mcp.study.alerts.*` intentions offered there:

  A<id>  the Alt+Enter query (IntentionsManager, ancestors included, like the editor's popup)
  S<id>  the Surround with... query (surround-with intentions, the selected node only, like Ctrl+Alt+T)

<id> is the last three digits of the node id 6330044388206401xxx. Descriptions are sorted and joined by `|`;
`-` is none. A `!` after the case (`A733!=…`) means the caret could not be put on the node (it has no cell in
the editor), so that case is not valid. It writes only to the Console (input and history); no project model changes. The expected line and
what each case catches are in probe-answer.md.
"""
import json
import os
import re
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[3] / "scripts"))
from tools_inventory import McpClient, env_url  # noqa: E402

SANDBOX = "r:272ea7c7-e020-4801-a685-96fc12a16f3c(mcp.study.alerts.sandbox)/"
BOOK = "6330044388206401724"
CASES = ["A731", "A736", "A733", "A734", "A735", "A737", "A751", "A752", "A753", "A754", "S739", "S740", "S731"]
IMPORTS = [
    "8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.module(MPS.OpenAPI/)",
    "8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)",
    "8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.persistence(MPS.OpenAPI/)",
    "6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)",
    "6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.util(MPS.Core/)",
    "1ed103c3-3aa6-49b7-9c21-6765ee11f224/java:jetbrains.mps.intentions(MPS.Editor/)",
    "1ed103c3-3aa6-49b7-9c21-6765ee11f224/java:jetbrains.mps.openapi.intentions(MPS.Editor/)",
    "1ed103c3-3aa6-49b7-9c21-6765ee11f224/java:jetbrains.mps.openapi.editor(MPS.Editor/)",
    "jetbrains.mps.editor.runtime",
]
JAVA = '''org.jetbrains.mps.openapi.module.SRepository repo = jetbrains.mps.smodel.MPSModuleRepository.getInstance();
org.jetbrains.mps.openapi.persistence.PersistenceFacade pf = org.jetbrains.mps.openapi.persistence.PersistenceFacade.getInstance();
org.jetbrains.mps.openapi.model.SNode book = pf.createNodeReference("@S@@B@").resolve(repo);
String[] cases = new String[]{@C@};
StringBuilder sb = new StringBuilder();
for (String c : cases) {
  boolean surround = c.startsWith("S");
  org.jetbrains.mps.openapi.model.SNode n = pf.createNodeReference("@S@6330044388206401" + c.substring(1)).resolve(repo);
  jetbrains.mps.editor.runtime.HeadlessEditorComponent ec = new jetbrains.mps.editor.runtime.HeadlessEditorComponent(repo);
  ec.editNode(book);
  ec.selectNode(n);
  jetbrains.mps.intentions.IntentionsManager.QueryDescriptor q = new jetbrains.mps.intentions.IntentionsManager.QueryDescriptor();
  q.setSurroundWith(surround);
  q.setCurrentNodeOnly(surround);
  java.util.List<String> found = new java.util.ArrayList<String>();
  for (jetbrains.mps.util.Pair<jetbrains.mps.openapi.intentions.IntentionExecutable, org.jetbrains.mps.openapi.model.SNode> p : jetbrains.mps.intentions.IntentionsManager.getInstance().getAvailableIntentions(q, n, ec.getEditorContext())) {
    if (p.o1.getDescriptor().getPersistentStateKey().startsWith("mcp.study.alerts.")) {
      found.add(p.o1.getDescription(p.o2, ec.getEditorContext()));
    }
  }
  java.util.Collections.sort(found);
  sb.append(c).append(ec.getEditorContext().getSelectedNode() == n ? "" : "!").append("=").append(found.isEmpty() ? "-" : String.join("|", found)).append(" ");
  ec.dispose();
}
System.out.println(sb.toString().trim());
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
    code = JAVA.replace("@S@", SANDBOX).replace("@B@", BOOK).replace("@C@", ",".join(f'"{c}"' for c in CASES))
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
    fd, path = tempfile.mkstemp(suffix=".json", prefix="s49-probe-")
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
