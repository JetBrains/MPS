You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.flows` (Flow with an owner and steps Approve, Notify, Wait, Comment; Escalation roots
that reference a Flow; StepNote, a note an author attaches to a step), its generator, and the
solution `mcp.study.flowsdemo` with the model `mcp.study.flowsdemo.flows` (flows Release and
Hotfix with notes on three steps, two escalations). The generator turns every Flow into a class
`<Name>Flow` in `mcp.study.flows.out` whose `run(trail)` adds one line per step. MPS is running
with the MCP server enabled and this project open. Follow CLAUDE.md and the MPS skills.

Task: two changes to the existing generator. Read it before changing it. Use no mapping scripts.

1. Step notes are for authors only, but generation copies them into the models it generates.
   Make the generator drop them, in its mapping configuration `main`, without changing the
   language's concepts or the existing notes.
2. Flows in models whose name ends in `.audited` must be audited. Add a model
   `mcp.study.flowsdemo.payroll.audited` to `mcp.study.flowsdemo` with a flow `Payroll` (owner `hr`;
   Approve `cfo` with the note `monthly`, then Notify `mail`/`Paid`). The class of every flow in such
   a model gets a method `public String auditTag()` that returns `"audit:<owner>"`. Put this in a new
   mapping configuration `audit` of the generator that as a whole applies only to such models; flows
   in other models generate as before.
3. Rebuild the language and make the solution.
4. Done when: the make succeeds and the Java compiles; `PayrollFlow.auditTag()` returns `"audit:hr"`;
   `ReleaseFlow.java` and `HotfixFlow.java` are unchanged; a make that keeps transient models finds
   notes only in its copy of the input model, in none of the models generated from it; and
   `mps_mcp_check_root_node_problems` reports no errors or unresolved references on the generator's
   template model.

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
