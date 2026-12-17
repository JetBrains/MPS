# Working on JetBrains MPS

Use the [architecture index](.agents/architecture/README.md) to trace a symptom or YouTrack subsystem to its definition, runtime, integration and tests. Consult the [domain vocabulary](.agents/architecture/ontology.md) for unfamiliar terms and relationships.

## Choose the right environment

- Use IntelliJ IDEA MCP for Java/Kotlin, JVM project files, diagnostics, builds and tests. Plain file tools are fine for documentation, non-MPS configuration and inspecting generated output. When investigating IntelliJ Platform behavior, [check whether IDEA MCP can access the platform sources](.agents/tools.md#jetbrains-intellij-idea) in a separate IDEA project.
- For any MPS work, load [mps-mcp-workflow](.agents/skills/mps-mcp-workflow/SKILL.md) and keep the full MPS MCP catalog available. **Never parse or edit serialized MPS files (`.mps`, `.mpl` or other MPS XML) as text, and never read them to learn their current content.** You may read their diffs (`git diff`, `git show`, `git log -p`) to see what changed, mostly in reviews but also in merges or when tracing history. Confirm what a diff means through MPS MCP before acting on it. This exception takes precedence over the general warning in `mps-mcp-workflow`. A skill or agent definition may still forbid diffs for its workflow or role. Use MPS MCP for models, languages, generators and module metadata. This checkout is [exempt from the skill freshness check](.agents/tools.md#jetbrains-mps-mps_mcp_). Never run `mps_mcp_initialize_project_for_agents` here.
- Pass the owning project's absolute `projectPath` on every IDEA and MPS call whose tool schema offers it, including the first. Never use a parent directory as the project root. If unknown, try the working directory and use the open projects listed on rejection. When no schema offers it, the session supplies its project (as in JetBrains Air): omit it, unless a tool result names another open project or the user targets one; then pass that path anyway. With `execute_tool`, pass it next to `command`, never inside it. Ask if the target is ambiguous.
- For changes that span both environments, inspect both sides before editing and validate both afterwards. Fix the owning definition and regenerate affected output.

## Repository rules

These rules apply to every task, even outside a skill. Follow the relevant sections as you work. When a skill disagrees with this file or with a guidance file under `.agents/` (outside `.agents/skills/` and `.agents/plans/`), these files take precedence unless they name the skill as the authority.

- [Tools and permissions](.agents/tools.md) covers IDE access, YouTrack (including [issue closure](.agents/tools.md#issue-closure)), GitHub and TeamCity.
- [Editing and review](.agents/workflow.md) covers scope, [implementation plans](.agents/workflow.md#implementation-plans), conflicts and reviews.
- [Conventions](.agents/conventions.md) covers APIs, generated sources and communication.
- Read the [dependency guidelines](.agents/architecture/dependencies.md) before adding, removing or changing any dependency, including its scope, export or optional status, and when reviewing such a change.
- [Quality gates](.agents/quality-gates.md) defines local checks and how to run them.
- [Git](.agents/git.md) covers branches, commits, merges and publishing.

## Request changes to agent guidance

Report any inconsistent, missing, misleading, confusing, incomplete or needlessly repeated instructions you encounter in `AGENTS.md`, `CLAUDE.md`, project skills, files under `.agents/` and `.claude/` or other project agent resources. Edit these resources only when the user explicitly asks you to do so.

- Continue the task and report the defect at the end, unless the defect blocks the task. If it blocks the task, report it immediately.
- For a trivial defect, such as a broken link or a typo, offer to fix it directly instead of filing an issue. Fix it only after the user agrees.
- When two guidance files disagree, ask the user which one to follow.

1. Tell the user what you found, how it affects the task and what you suggest changing. Ask for explicit approval to file a new YouTrack issue. Approval to file does not authorize editing the guidance.
2. If approved, draft the issue. Cite the relevant files and sections or identify where guidance is missing. Give a concrete example, explain the expected and observed outcomes, and suggest specific wording, additions or removals. Describe how to verify that the change resolves the problem.
3. Follow the [YouTrack rules](.agents/tools.md#youtrack) to create the issue in `MPS`. Set `Subsystem` to `Agent Infrastructure` and `Affected versions` to the MPS version of the current checkout. Use [build.txt](build.txt) to identify the release line (for example, `261` means `2026.1`). If the branch is `master` or was created from it, follow the [branching rules](.agents/git.md#branching) instead, because `build.txt` there can lag behind.
4. Verify the saved fields and share the issue link with the user.
