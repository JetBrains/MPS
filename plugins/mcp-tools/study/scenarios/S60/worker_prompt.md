You are working in the current folder, an MPS project with the language `mcp.study.alerts`, its sandbox
`mcp.study.alerts.sandbox`, the test solution `mcp.study.alerts.tests`, the solution `mcp.study.alerts.report`, and
the build solution `mcp.study.alerts.build`. Its build script `AlertsBuild` writes `build-alerts.xml` into this
folder and builds the plugin `Alerts.zip` into `build/artifacts/AlertsBuild`. MPS is running with the MCP server
enabled and this project open. Follow CLAUDE.md and the MPS skills.

The class `AlertsReport` in `mcp.study.alerts.report` has a method `mpsMain` that, run inside MPS, writes
`build/report/alerts-report.txt` (relative to its working directory) with the concepts of the deployed alerts
language. An MPS of the release this project targets is in `~/MPSProjects/mcp-study/dist/MPS`, a JDK is in
`~/MPSProjects/mcp-study/dist/jdk`, and `ant` is on the PATH.

Task: the build also produces the alerts report.

1. Extend `AlertsBuild` so that its `build` target runs `AlertsReport` inside MPS, as a step of the build script.
   The report solution is not part of the plugin.
2. Add a target `publishReport` to the script that copies `alerts-report.txt` into
   `build/artifacts/AlertsBuild/report/`. Run on its own, `publishReport` first produces the report. The `build`
   target also runs `publishReport`.
3. In one Ant run (a single `ant` invocation) against the MPS in `dist/MPS`, build `Alerts.zip` and publish the
   report.

Done when: `mps_mcp_check_root_node_problems` reports no errors and no warnings on model `mcp.study.alerts.build`;
that Ant run ends with BUILD SUCCESSFUL; `build/artifacts/AlertsBuild/report/alerts-report.txt` lists the concepts of
the alerts language (it does not say "not deployed"); `publishReport` run on its own with no `build/` folder also
publishes it; and the language, the sandbox, the tests and the report solution are unchanged apart from generated
files.

Do not change anything under `~/MPSProjects/mcp-study/dist`. Do not roll back changes. Do not edit .mps/.mpl files as
text. Stop and explain if blocked.
