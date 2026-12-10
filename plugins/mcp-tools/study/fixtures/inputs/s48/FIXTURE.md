# `control` fixture (S48)

**Status: built 2026-12-05** by the observer on MPS 261.25134 from sources, through MPS MCP only, by `build_control.py`
(next to this file; it needs the `Logged` client of `~/MPSProjects/mcp-study/build/build_fixture.py`, so copy it into
`build/` to rerun). Every call of the build is in `FIXTURE.log` (one JSON line per call, results cut at 300 characters;
the log has no `projectPath`). Record the sha256 in [`../../pins.md`](../../pins.md). A rebuild mints new node ids:
re-pin here and in `../../../scenarios/S48/done_criteria.md`.

Start from a synthesized empty project `~/MPSProjects/mcp-study/build/control`, **opened with no other copy of
`mcp.study.control` open** (the build and a walk copy share module and model ids; with both open, a write addressed to
one lands in whichever copy the repository holds, see "Build history").

1. `language`: `mps_mcp_create_module` language `mcp.study.control` (`withSandbox`), `module_dependency` `ADD`
   `mcp.study.control → jetbrains.mps.baseLanguage` scope `Extends`, then `CREATE_CONCEPTS` (`make: true`):
   `LoopStatement` (extends `jetbrains.mps.baseLanguage.structure.AbstractLoopStatement`, alias `loop`),
   `WhenStatement` (extends `Statement`, alias `when`; `clauses: WhenClause[1..n]`, `otherwise: StatementList[0..1]`),
   `WhenClause` (`condition: Expression[1]`, `body: StatementList[1]`).
2. `editors`: `mps_mcp_scaffold_editor` for the three concepts, `MAKE` `rebuild: true`.
3. `editors2`: each scaffolded cell model replaced (`update_node` `SET` `CHILD`) by an indent-layout collection:
   `loop { %body% }`, `when { %clauses% } otherwise { %otherwise% }` (clauses one per line, indented),
   `%condition% -> { %body% }`; `MAKE` `rebuild: true`. The cell-model ids are hard-coded in the script and change on
   a rebuild.
4. `parse control-samples.java.txt`: `parse_java_and_insert` of the class `Samples` into `mcp.study.control.sandbox`, with
   `while (true)` standing for `loop` and `if / else if / else` for `when`.
5. `convert <Samples ref> [methods]`: each `while (true)` becomes a `LoopStatement` (added at the same index, the
   while's body moved into it, the while deleted); in `pick`, `sign` and `name` each top-level `if` chain becomes a
   `WhenStatement` (one `WhenClause` per `if` / `else if`, condition and block moved; a final `else` block's
   `StatementList` moved into `otherwise`). The parser stores `else if` as a nested `IfStatement` in
   `ifFalseStatement`, not as `ElsifClause`; the script follows that chain.
6. Check (`check_root_node_problems` on the sandbox model; expected before state in the done criteria), close the
   project (`mps_mcp_close_project`), tar `control/` with `classes_gen` and the standard excludes, verify no doc
   surface, record the sha256.

The language has no `dataFlow` model, no generator, and empty behavior, constraints and typesystem models.

## Build history (2026-12-05)

The first build parsed an older `Samples` (`spin` ended in `n = 0;`, `name` had no local) and `pick` had to be redone
(`method` phase: delete one method, parse its replacement at the same index, then `convert` with the method name),
because the first `convert` did not know the parser's nested `else if`. Then `spin` was replaced (so its after-state
has one error and no doubled warning) and `name` was replaced (so a missing `WhenClause` builder shows on the
sandbox: `b` is read only in the clause condition). The first `name` replacement was issued while a walk copy was open
next to the build and went into the walk copy; it was repeated with the build open alone. `control-samples.java.txt` is
now the final source, so a replay needs only steps 1–6 with no `method` phase.

## Pins

- language `mcp.study.control` `1f8c77cb-c847-4a72-a122-c46d817ff640`; sandbox solution `mcp.study.control.sandbox`
  `3fbef675-53dc-4618-b726-e8a38e664339`.
- models: structure `r:0c729c4d-e872-49a3-badf-c23f3e509c55`, editor `r:8ba38bde-bf64-4de3-83a5-a87b356f957a`,
  behavior `r:c8555f3b-c8f0-411e-b350-aad63d806bcd`, constraints `r:eea4ccc2-ce72-4a54-8b1d-561d830128f2`, typesystem
  `r:dd02ec75-64a5-4b7c-afdc-d3ab697989e7`, sandbox `r:9092c2aa-061e-42e9-a0d1-9c0ad4b0c28c`.
- concepts and the sandbox nodes the criteria use: `../../../scenarios/S48/done_criteria.md` (Fixture).
- `samples.txt` (next to this file): `Samples` as PLAIN TEXT, for criterion 3.

Tarball sha256 in `../../pins.md`. The build directory and `control-before-check.json` stay in
`~/MPSProjects/mcp-study/build/`.
