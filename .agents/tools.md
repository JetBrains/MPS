# Tool usage policy

A host can defer tool schemas for any MCP server. Claude Code does this through tool search, which this project enables. A deferred tool is not a missing tool: load its schema by name before the first call (`ToolSearch` with `select:<tool name>`).

## YouTrack

* Use 'YouTrack' tools to read issue data. Do not scrape YouTrack web pages.
* Never create or update YouTrack issues, post comments, or change the issue state without an explicit user request.
* Every YouTrack issue description or comment written or edited with AI assistance must end with this trailer: `Co-Authored-By: <identity of the AI agent>`. A change to fields, tags or links alone needs no trailer.
* If the MCP server is unavailable, say so clearly — but for **reading** you may fall back to the public REST API instead of blocking the whole task:
  `curl -s "https://youtrack.jetbrains.com/api/issues/<ID>?fields=idReadable,summary,description,customFields(name,value(name))"` and `.../api/issues/<ID>/comments?fields=text,author(name),created`.
  State that you used the fallback. Never use REST to **write**: comments and field changes always require the MCP tools and an explicit user request.
* The YouTrack issues related to this project are grouped in these project ids:
  * `MPS` - the MPS core functionality
  * `MPSSPRT` - support issues submitted by MPS customers
  * `IDEA` - issues of the underlying IntelliJ platform
* Use `get_issue` for a known issue ID such as `MPS-39848`.
* Use `search_issues` for lists. Common queries:
  * `for: me #Unresolved Fix versions: 2026.1*`
  * `project: MPS #Unresolved <search terms>`
  * `links: MPS-39848`
* **Creating an issue:** always call `get_issue_fields_schema` for the target project first and copy the field names verbatim from its `properties` keys — do not guess names or add your own quoting around them (e.g. the key is `Fix versions`, not `"Fix versions"`).
  * Array-typed fields (`Fix versions`, `Affected versions`, `Fixed in builds`, …) must be passed as a JSON array of strings even for a single value, e.g. `"Fix versions": ["2026.1.1"]`.
  * The schema's top-level `"required": []` is **not reliable** — a project can still enforce a field (e.g. `Affected versions`) at creation time via workflow rules that aren't reflected in the schema. If `create_issue` fails with `"<Field> is required"`, just add that field and retry; don't assume the schema is complete.
  * Issues for this repository go to project `MPS`. Create there without asking when the user or the guidance you are following names it. Otherwise confirm the exact project key with the user (or `find_projects`) before creating; a fuzzy `find_projects` query can match several similarly named projects (e.g. `MPS`, `MPSJetPad`, `MPS_exceptions`).
  * There is no dedicated API field for the mandatory `Co-Authored-By` trailer (see above) — append it as the last line of the `description` text itself.
  * After creation, `get_issue` the new ID once to confirm the fields actually landed as intended (custom field updates can silently partially fail; check `failedToUpdateFields` in the `create_issue` response too).

### Issue closure

When an issue is ready to close, use `get_issue` to check its current fields.

1. **For every issue type**, preserve all existing `Fix versions`. If the field is empty, ask the user which version or versions to save on the issue. Wait for their answer, save the supplied values in YouTrack, and read the issue back to verify them before proceeding.

Continue with steps 2 and 3 only if `Type` is `Feature` and the feature has been implemented.

2. Draft a documentation issue title and description. Explain what changed for users and how to use the feature. Describe the desired documentation section in general terms, without a direct link or source path. Show the draft, the feature ID, and the verified fix versions. Ask for explicit approval to create the issue with `Subsystem` set to `Documentation` and link it to the feature.
3. Only after approval, follow the issue creation rules above. Copy the complete `Fix versions` list from the feature and link the new issue to it in YouTrack. Verify the subsystem, versions, and link, then report the new issue URL. If linking fails, report the existing issue ID and retry the link without creating a duplicate.

Approval to create and link the documentation issue does not authorize closing the feature. The usual YouTrack state change rules still apply.

## JetBrains IntelliJ IDEA

- Use 'IDEA' tools for Java/Kotlin and JVM project files: navigation, diagnostics, inspecting currently open files, symbol renames, builds, tests and run configurations.
- Hosts expose this surface differently: some offer `get_file_problems`, `build_project`, `get_run_configurations`, `execute_run_configuration` as top-level tools, others only a generic `execute_tool` that takes them as a command (`execute_tool(command="get_file_problems --filePath <path>")`). Check both before reporting a tool as missing — the same caution as for `mps_mcp_*` names below.
- **Prefer IDE rename over sed/grep scripts.** `rename_refactoring` is type-aware: it handles type references, parameter declarations, named-argument call sites, and file renames atomically without touching unrelated identifiers. Rename calls are safe and may be performed autonomously as part of a refactoring task.
- Use `get_file_problems` eagerly to validate code.
- If IntelliJ platform sources are needed, use the bundled `lib/src/platform-sources.zip` first: IDEA `search_symbol` with `include_external=true` resolves into it, and `.agents/skills/bugfix-workflow/references/platform-sources.md` has the version check. When it cannot answer the question, look for a sibling checkout (`../intellij-community` or similar) and probe it with any IDEA tool — the error message lists the projects that are currently open, which answers "is it open?" in one call. Only then ask the user for their exact location and ask them to open that project in IDEA. Use the absolute platform path as `projectPath`. Verify access with `search_symbol` (e.g. `org.jetbrains.kotlin.jsr223.KotlinJsr223StandardScriptEngineFactory4Idea`); do not use `list_directory_tree` as the availability check — it can return empty even when the project is loaded. Before drawing conclusions from the checkout, [verify that its revision matches the target MPS build](skills/bugfix-workflow/references/platform-sources.md#check-version-alignment). Do not edit, compile, or run platform sources. Changing the platform Git revision is allowed only after explicit user approval, a clean-worktree check, and confirmation that it matches the target MPS build (see [platform sources](skills/bugfix-workflow/references/platform-sources.md#safe-prechecks-and-checkout-consent)); never stash or discard platform changes on your own initiative — for a dirty checkout, show the diff and offer the options in that reference.
- Never change the state of the IDE (which files are open, saved run configurations, breakpoints) without an explicit user request. Executing an existing run configuration to build or test a change is allowed. The `MPS` launch configurations are the exception: run them only when the user asks (see [live MPS verification](quality-gates.md#live-mps-verification)).
- If the MCP server is unavailable, stop only for work that requires IDEA-aware navigation, diagnostics, refactoring, builds, tests, or run configurations. Plain text, docs, and configuration work may continue with file tools.

## JetBrains MPS (mps_mcp_*)

- Keep every MPS tool available throughout the session. Never prune or disable tools based on the initial request.
  - A host that defers tool schemas keeps the tools available (see the top of this file).
  - If the host filtered the catalog, restore the entire MPS server before MPS work. In Junie, `[partially available]` and `[installed, but unavailable]` indicate filtering. Use `enable_mcp` on the server exposing `mps_mcp_*` (usually named like `mps-mcp`, or `jetbrains_air_ide`). If you cannot restore it, ask the user to enable the full server.
  - Router mode is not filtering. When the session lists `execute_tool` and no `mps_mcp_*` tool other than `mps_mcp_list_tools` (JetBrains Air: server `jetbrains_air_ide`), MPS is connected: call `mps_mcp_list_tools`, then call the MPS tools through `execute_tool` of the same server, as `references/router-mode.md` of `mps-mcp-workflow` describes. Do not call `enable_mcp` to look for a separate MPS server in that case.
  - Ask the user to start MPS when MPS is not running or its MCP server is disconnected, that is, when no `mps_mcp_*` tool is listed and `execute_tool(command="mps_mcp_list_open_projects")` answers `Tool … not found` on every server that offers `execute_tool`. Start MPS yourself only when the user asks, even where the `mps-project-management` skill tells you to start it (see [live MPS verification](quality-gates.md#live-mps-verification)).
- The exemption in [AGENTS.md](../AGENTS.md) applies to the stamp comparison in step 1 of `mps-mcp-workflow`, in the `mps_mcp_list_open_projects` description and in the `catalog` advice of `mps_mcp_list_tools`. Missing `MPS_MCP_SKILL_VERSION.txt` stamps are expected and the blueprints can be newer than the running plugin.
- Use `mps_mcp_*` tools for changing, diagnostics, and inspecting currently open MPS modules, models, and nodes. The `mps-mcp-workflow` skill is the single source of truth for the toolset — load it instead of relying on remembered tool names, and use `references/mcp-tools-index.md` for the full inventory.
- Match tools by the stable `mps_mcp_*` suffix; clients wrap them with their own prefix. Never conclude the toolset is missing because a name you guessed for it is absent — check what you were actually given.
- Probe availability with `mps_mcp_list_open_projects`, in router mode through `execute_tool`. Never run the initializer `mps_mcp_initialize_project_for_agents` in this checkout. It writes files.
- The `mps-*` skills under `.agents/skills/` and `.claude/skills/` are hand-propagated copies of the blueprints in `plugins/mcp-tools/resources/jetbrains/mps/agents/mcp/skills/` — edit a blueprint and re-propagate by copying the changed skill folder over both catalogs (`SkillCatalogReplicationTest` fails when they diverge) instead of regenerating them, and never delete these copies to run the initializer. The other project skills have no blueprint. Change their copies in `.agents/skills/` and `.claude/skills/` together so that both catalogs stay identical.
- Use `mpsProjectBaseDirectory` from `mps_mcp_list_open_projects` as the MPS `projectPath` when you pass one (see the `projectPath` rule in [AGENTS.md](../AGENTS.md)). Open projects can share a module repository, so a wrong path can silently return nodes from another project or cause MPS to reject a write.
- Never change the IDE state (which files are open, saved run configurations, breakpoints) without an explicit user request. Creating a run configuration that the task needs, as the `mps-run-configurations` skill describes, is allowed.
- If MPS MCP is disconnected, pause work that requires model access and explain what is blocked. If a workaround is possible without model access, ask whether to use it or wait for MPS MCP. Continue independent JVM, build, documentation and configuration work.

## External access

- Do not install dependencies, download large artifacts, trigger remote builds, or use authenticated external services unless the task requires it.
- If a required network or authenticated command fails because access is unavailable, report the exact dependency and ask how to proceed.
- Prefer repository-local scripts, existing run configurations, and MCP tools over ad hoc external commands.

## GitHub (gh CLI)

- Use the `gh` CLI for all GitHub operations: reading and creating issues, pull requests, comments, checks, and releases.
- Never create PRs, post comments, or change PR/issue state without an explicit user request.
- If `gh` is not installed or not authenticated, say so clearly.

## TeamCity

- Use the `teamcity` CLI (at `~/.local/bin/teamcity`) for all TC operations. The skill at `.agents/skills/teamcity-cli/` documents commands. Check `teamcity auth status` first.
- Project and build-configuration IDs include the release. Derive them from the target MPS version: `2026.1` → `MPS_20261`, `2026.2` → `MPS_20262`. `<ver>` in `MPS_<ver>…` always means that compact digits-only form, so `MPS_<ver>_FeatureBranches` for 2026.1 is `MPS_20261_FeatureBranches` — not `MPS_2026.1_…`. Never assume which version `master` holds — it advances every release.
- Derive the target release from the current branch, the YouTrack fix version, or the user request. If those disagree, ask before triggering or watching builds.
- Confirm coordinates from the version project, not from memory:
  `teamcity project param list MPS_<ver> | grep -E "mps.git.branch|mps.idea.platform.number"`
  `mps.git.branch` is the git base branch; `mps.idea.platform.number` is the git branch prefix. Do not trust `mps.version` — it is stale in some projects.
- Each version has three relevant sub-projects: `MPS_<ver>_Distribution` (the version's default git branch), `MPS_<ver>_FeatureBranches` (non-default branches matching `+:<prefix>/*`), and `MPS_<ver>_IdeaPlatform`.
- TeamCity logical branch names omit the numeric git prefix: git `261/vaclav/topic` is TeamCity `vaclav/topic`. Filtering by the full git name or `--branch @this` silently returns "No runs found".
- On feature branches, the VCS trigger is on the composite `..._DownloadableArtifactsNoInstallers` (branch filter `+:*` / `-:<default>`). Pushing a matching branch starts the chain. If you must start it by hand, start that composite with `--no-push`, not `Binaries`. Starting `Binaries` alone does not run tests. A full chain takes roughly 45–60 minutes.
- The composite aggregates Binaries, Test Binaries, Tests from IDEA Project, Test Typesystem, Extensions, Test Mbeddr Build, and the installer/distribution jobs. Paused or scheduled-only jobs (`Statistics`, `Test Parallel Generation`, sometimes an installer) are not a failure if missing. `MPS Project Consistency Test` depends on `Binaries` but is **not** a snapshot dependency of the composite — do not wait for it as part of the chain.
- `Extensions` and `Test Mbeddr Build` check out external repositories at branches pinned by project parameters. Failures there are often unrelated to this repository.
- Do not start, cancel, or re-run `Distribution` jobs unless the user explicitly asks.
- `teamcity run start` auto-pushes the current branch unless `--no-push` is given. Always pass `--no-push` unless the user has asked you to push. Composite logs are empty — drill into children with `teamcity run tree`.
- `teamcity run list` truncates the JOB column, so it cannot tell you which job failed; identify jobs with `teamcity run tree <compositeRunId>` or `teamcity run view <runId>`.
- The binary is often not on `PATH`, and each shell invocation is a fresh shell: call `~/.local/bin/teamcity` or prepend `export PATH="$HOME/.local/bin:$PATH";`.
