# Phase 3 — Parallel Explore Agent Prompts

Scope every MPS Explore investigation to `<worktreePath>` at the pinned `<analysisCommit>` (with target-release baseline `<baseCommit>`) resolved in Phase 1 (`references/worktrees.md`). Confirm `git -C <worktreePath> rev-parse HEAD` equals `<analysisCommit>` first, instruct subagents to pass `projectPath="<worktreePath>"` on any IDEA or MPS MCP call (using `mps_mcp_*` only after `references/worktrees.md` §3 confirms no sibling checkout of this repo is co-open in that MPS instance), and when `<analysisCommit> != <baseCommit>` (continuing a ticket branch) include `git -C <worktreePath> diff <baseCommit>..<analysisCommit> --` so subagents evaluate prior ticket changes. If a `temporary-worktree` was deferred until Phase 5 rather than materialized for RCA, tell subagents to read target files strictly from `<analysisCommit>` via `git show <analysisCommit>:<path>` / `git grep <pattern> <analysisCommit>` and state that limitation.

When independent Explore agents are available, launch 2–3 focused MPS investigations:

- **Reproduction path**: “In the MPS target checkout at `<worktreePath>`, trace the path described in issue `<issue-id>` from entry point to failure. Return relevant files (relative to `<worktreePath>`) and line ranges, including assumptions and state transitions.”
- **Similar handling**: “In the MPS target checkout at `<worktreePath>`, find analogous cases and existing error handling for issue `<issue-id>`. Return relevant files, line ranges, and the invariant or pattern they establish.”
- **Test coverage**: “In the MPS target checkout at `<worktreePath>`, find tests covering this subsystem or path. Return test files, method names, local run configuration or suite names, and identify the smallest useful regression-test location.”

Adapt the prompts to the issue: name the classes, actions, or UI from the report instead of sending the generic text. When the issue says that something should behave like an existing feature (“as the project pane does”), replace *Similar handling* with **Reference behavior**: “Find where `<reference feature>` implements `<behavior>` — in `<worktreePath>`, and in the version-matched platform sources at `<path>` when it is platform code. Return files, line ranges, the exact rule it applies (ordering, comparator, filter), and whether that code is MPS or platform.”

Read every source file returned under `<worktreePath>` yourself and synthesize the findings; agent summaries are not a substitute for inspecting the code. The analysis itself does not add or edit tests: if the user asked for reproduction tests, they already exist from Phase 2 — give their location in `<worktreePath>` and failure output to the Explore agents; otherwise only identify and describe a possible test. Test cases covering the fix are written in Phase 6, after the Phase 4 authorization.

Only when platform behavior is needed and the platform sources have been version-matched using `platform-sources.md` (the bundled zip, extracted, or a matched checkout), launch a separate Explore agent:

- “In the IntelliJ platform sources at `<absolute platform path>`, inspect the APIs/classes used by the MPS path above. Could platform behavior explain the symptom? Return evidence with file and line references; do not assume a different platform revision is representative.”

If the host cannot spawn Explore agents, perform the investigations sequentially, time-box them, and state that the analysis was single-threaded. This fallback is separate from the independent reviewer protocol; do not describe an Explore agent as a reviewer.
