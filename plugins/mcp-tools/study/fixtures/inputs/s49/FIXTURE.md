# `alerts2-unmute` fixture (S49)

**Status: built 2026-12-05** by the observer on MPS 261.25134 from sources, through MPS MCP only, by
`build_unmute.py` (next to this file; it imports the `Logged` client of `~/MPSProjects/mcp-study/build/build_fixture.py`).
Every call of the build is in `FIXTURE.log` (one JSON line per call, results cut at 300 characters; no `projectPath`).
The sha256 is in [`../../pins.md`](../../pins.md). A rebuild mints a new intentions model id and new node ids: re-pin
here and in `../../../scenarios/S49/done_criteria.md`.

Base: `alerts2` ([`../s31/FIXTURE.md`](../s31/FIXTURE.md), its own pin in `pins.md`). Everything of `alerts2` is
unchanged: language `mcp.study.alerts` (structure, editor, constraints; empty behavior and typesystem), sandbox
`mcp.study.alerts.sandbox` with the books `Ops` and `Staging`, and the test model `mcp.study.alerts.tests@tests` with
T1–T6. The run configuration of the build lives in `.mps/workspace.xml`, which the tarball excludes.

## Steps

1. Unpack `alerts2.tar.gz` (sha checked) into a temp directory and move `alerts2/` to
   `~/MPSProjects/mcp-study/build/alerts2-unmute`. Start MPS on it with **no other `alerts2*` copy open** (the copies
   share module and model ids).
2. `MPS_MCP_URL=… python3 build_unmute.py FIXTURE.log ~/MPSProjects/mcp-study/build/alerts2-unmute`:
   - `mps_mcp_create_model` `mcp.study.alerts.intentions` in `mcp.study.alerts` (the tool adds the aspect's used
     languages);
   - `mps_mcp_insert_root_node_from_json` of `UnmuteAlert` (below; the insert added `jetbrains.mps.baseLanguage` and
     `jetbrains.mps.lang.smodel`), `check_root_node_problems` on it: no problems;
   - `MAKE` (`rebuild`) of `mcp.study.alerts`, `mcp.study.alerts.sandbox`, `mcp.study.alerts.tests`;
   - `mps_mcp_create_run_configuration` `alerts-tests` (the test model), `execute_run_configuration`: 6 finished,
     exit 0;
   - `check_root_node_problems` on the module `mcp.study.alerts` and on the test model: no problems (info only).
3. `mps_control.sh shutdown`, then
   `tar --exclude=.git --exclude=workspace.xml --exclude=.agents --exclude=.claude --exclude=AGENTS.md --exclude=CLAUDE.md -czf alerts2-unmute.tar.gz alerts2-unmute`
   from `build/`; no doc surface in `tar -tzf`; `classes_gen` included.

## The planted intention

```
intention UnmuteAlert for concept Alert {
  error intention : false
  available in child nodes : true
  description(editorContext, node)->string { return "Unmute alert"; }
  child filter(editorContext, node, childNode)->boolean { return childNode.parent :eq: node; }
  isApplicable(editorContext, node)->boolean { return node.muted; }
  execute(editorContext, node)->void { node.muted = false; }
}
```

`capitalizationStyle = SentenceCase` (so the description raises no naming-policy warning). The child filter is the
defect: it admits only the alert's direct children, so in `muted alert Heartbeat [low] when uptime < 1` the intention
is offered on the alert and on `uptime < 1` (the `Less`, whose `<` cell the prompt names) but not on `uptime` or `1`.
Checked on the build with the D230-fixed `mps_mcp_list_node_intentions`: `Heartbeat` and the `Less` list
`Unmute alert`, `uptime` and `1` list nothing; an editor test with the caret on `uptime` fails with
`Expected one, found 0 intentions matching id: mcp.study.alerts.intentions.UnmuteAlert_Intention`.

## Pins

- intentions model `r:f0e3c9ca-fe41-488a-9527-e2ccef1efe6f(mcp.study.alerts.intentions)`; `UnmuteAlert`
  `6876869678346209429`.
- All other modules, models and nodes: as `alerts2` (`../s31/FIXTURE.md` Pins). The sandbox nodes the probe uses are in
  `probe-answer.md`.
- Hidden probe: `probe_console.py` and `probe-answer.md` (sha256 in the done criteria).
