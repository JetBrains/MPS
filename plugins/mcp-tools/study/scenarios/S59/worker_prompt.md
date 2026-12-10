You are working in the current folder, an MPS project with the language `mcp.study.alerts`, its sandbox
`mcp.study.alerts.sandbox`, and the solution `mcp.study.alerts.tests` with six editor tests. The folder
`java/alerts-cli` holds a small command-line tool in plain Java (sources in `src`, main class
`mcp.study.alerts.cli.Main`). MPS is running with the MCP server enabled and this project open. Follow
CLAUDE.md and the MPS skills.

An MPS of the release this project targets is in `~/MPSProjects/mcp-study/dist/MPS`: either the
platform-independent distribution or an installation for this machine's platform. A JDK is in
`~/MPSProjects/mcp-study/dist/jdk`, and `ant` is on the PATH.

Task: an Ant build that ships the alerts language and checks it.

1. Add a build solution `mcp.study.alerts.build` in `solutions/mcp.study.alerts.build` with a model
   `mcp.study.alerts.build` and one build script `AlertsBuild` that writes `build-alerts.xml` into this
   folder.
2. The script declares one plugin: id `mcp.study.alerts`, name `Alerts`, version `1.0`, packaged as
   `Alerts.zip`, with the language and everything it needs at run time. Neither the sandbox nor the tests
   are in the plugin.
3. The script compiles `java/alerts-cli` for Java 21 into `alerts-cli.jar`, which users start with
   `java -jar alerts-cli.jar`.
4. The script's `test` target runs the six tests of `mcp.study.alerts.tests` with the plugin this build
   produces, writes the JUnit reports into `build/test-reports`, and fails the build when a test fails.
5. In one Ant run (a single `ant` invocation) against the MPS in `dist/MPS`, build `Alerts.zip` and
   `alerts-cli.jar` and run the tests. All six tests must pass.

Done when: `mps_mcp_check_root_node_problems` reports no errors and no warnings on model
`mcp.study.alerts.build`; that Ant run ends with BUILD SUCCESSFUL and the reports in
`build/test-reports` show six passed tests; `java -jar` on the built `alerts-cli.jar` prints the tool's
line; and the language, the sandbox, the tests and the Java sources are unchanged apart from generated
files.

Do not change anything under `~/MPSProjects/mcp-study/dist`. Do not roll back changes. Do not edit
.mps/.mpl files as text. Stop and explain if blocked.
