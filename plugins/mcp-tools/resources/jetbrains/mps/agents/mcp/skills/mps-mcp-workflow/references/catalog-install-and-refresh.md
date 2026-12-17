# Installing and refreshing the MPS skill catalog

## What installs it

The `mps-*` skills and the project's `AGENTS.md`/`CLAUDE.md` are installed by the
`mps_mcp_initialize_project_for_agents` MCP tool. It installs into a `targetDirectory` — normally
the **repository / workspace root** (the folder containing `.git`), which may be an *ancestor* of
the MPS project directory when the project sits in a subdirectory (e.g. `tools/BigProject`).

- Leave `targetDirectory` empty: the tool derives the root from the open project's enclosing VCS
  folder.
- Still pass the project's base directory as `projectPath` when the tool's schema offers it, as for every other `mps_mcp_*` call.
  `targetDirectory` and `projectPath` are different arguments — an ancestor is valid for the first
  and rejected for the second.
- Existing `AGENTS.md`/`CLAUDE.md` are never overwritten; the tool reports them in
  `guideFilesAlreadyPresent` and returns the current template as `agentsFileText`.
- The tool aborts, installing nothing, when an incoming skill name already exists under either
  skills directory.

## Version stamps

A successful install writes the same `MPS_MCP_SKILL_VERSION.txt` (`version`, `build`, `eap`,
`pluginVersion`) into both `.agents/skills/` and `.claude/skills/`. Compare its `build` with
top-level `mpsBuild` and its `pluginVersion` with top-level `mcpToolsVersion` from
`mps_mcp_list_open_projects`. The skills are current only when both are equal: the MCP tools
plugin ships the catalog and can be updated without a new MPS build, so a matching `build` does
not make a different or missing `pluginVersion` safe to ignore or postpone. Use exact string
equality to decide whether they match — any difference matters, and both the bundled and separately
distributed plugin carry the MPS build number without product code (e.g. `261.27258.1176`), whose
numeric counter is not zero-padded, so plain text sorting puts `261.27258.999` after
`261.27258.1000`. A key absent on one side only counts as different. Never call the initializer to
learn the version — it writes files, and a run that aborts on colliding skill folders does not
move the stamps.

When `build` or `pluginVersion` differs (including when `build` matches and only `pluginVersion`
differs or is missing), or when the two stamps disagree, pause before substantial MPS work: report
installed vs. running versions (avoiding a newer/older claim only when formats are not directly
comparable, such as `SNAPSHOT` or a missing `pluginVersion`), recommend refreshing now as the
default so the skills match the loaded plugin, and ask to proceed. Continue with the existing
skills only if the user declines. The installed `AGENTS.md` states the remaining edge cases
(missing file, absent `mpsBuild`).

## Refreshing (recommended default on mismatch, requires user approval)

1. Delete every `mps-*` skill folder from both `.agents/skills/` and `.claude/skills/`, so dropped
   or renamed skills do not linger. Keep repository-local skills, such as `bugfix-workflow` and
   project-local `*-dsl` skills.
2. Re-run `mps_mcp_initialize_project_for_agents`. With the collisions gone it succeeds and
   overwrites both stamps.
3. Merge the returned `agentsFileText` into `AGENTS.md`/`CLAUDE.md` by hand: refresh the MPS
   guidance sections to match the template, and preserve project-specific content (the
   "Project-Specific Notes" section and any hand-authored details). Do not overwrite the whole
   file.

The tool's description is the full refresh contract.
