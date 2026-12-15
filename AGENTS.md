# Working on JetBrains MPS

Use the [architecture index](.agents/architecture/README.md) to trace a symptom or YouTrack subsystem to its definition, runtime, integration and tests. Consult the [domain vocabulary](.agents/architecture/ontology.md) for unfamiliar terms and relationships.

## Choose the right environment

- Use IntelliJ IDEA MCP for Java/Kotlin, JVM project files, diagnostics, builds and tests. Plain file tools are fine for documentation, non-MPS configuration and inspecting generated output.
- For any MPS work, load [mps-mcp-workflow](.agents/skills/mps-mcp-workflow/SKILL.md) and keep the full MPS MCP catalog available. **Never read, parse or edit serialized MPS files (`.mps`, `.mpl` or other MPS XML) as text.** Use MPS MCP for models, languages, generators and module metadata. This checkout is [exempt from the skill freshness check](.agents/tools.md#jetbrains-mps-mps_mcp_). Never run `mps_mcp_initialize_project_for_agents` here.
- Pass the owning project's absolute `projectPath` on every IDEA and MPS call, including the first. Never use a parent directory as the project root. If unknown, try the working directory and use the open projects listed on rejection. Ask if the target is ambiguous.
- For changes that span both environments, inspect both sides before editing and validate both afterwards. Fix the owning definition and regenerate affected output.

## Repository rules

These rules apply to every task, even outside a skill. Follow the relevant sections as you work.

- [Tools and permissions](.agents/tools.md) covers IDE access, YouTrack (including [issue closure](.agents/tools.md#issue-closure)), GitHub and TeamCity.
- [Editing and review](.agents/workflow.md) covers scope, conflicts and reviews. Prefer saving explicit plans in [agents/plans/](agents/plans/) and ask the user how to handle each completed plan.
- [Conventions](.agents/conventions.md) covers APIs, generated sources and communication.
- [Quality gates](.agents/quality-gates.md) defines local checks and how to run them.
- [Git](.agents/git.md) covers branches, commits, merges and publishing.
