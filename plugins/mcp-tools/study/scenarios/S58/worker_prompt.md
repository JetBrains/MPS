You are working in the current folder, which contains a JetBrains MPS project with the recipes language
`mcp.study.recipes`, its generator, the solution `mcp.study.kitchen`, and the solution `mcp.study.kitchen.tools`, whose
model `mcp.study.kitchen.tools.report` holds the class `PantryReport`. `PantryReport.main` prints the pantry stock,
which it reads from a jar library of `mcp.study.kitchen.tools`. Until now that solution was compiled by IntelliJ IDEA,
outside MPS. MPS is running with the MCP server enabled and this project open. Follow CLAUDE.md and the MPS skills.

Task: let MPS build and run the pantry report.

1. From now on MPS compiles `mcp.study.kitchen.tools` itself. Leave the rest of its Java settings as they are. Change
   no other module and no model.
2. Run `PantryReport` from MPS through an MPS run configuration.
3. Done when a make of `mcp.study.kitchen.tools` succeeds, the run prints `flour 500 g, eggs 12, milk 2 l`, and the
   solution's other Java settings are unchanged.

Do not roll back changes. Do not read or edit .mps, .mpl or .msd files as text. Stop and explain if blocked.
