# `calc` fixture (S55)

**Status: built 2026-12-07** by the observer on MPS 261.25134 from sources, through MPS MCP only, by `build_calc.py`
(next to this file; it needs the `Logged` client of `~/MPSProjects/mcp-study/build/build_fixture.py`, so copy it into
`build/` to rerun). The calls of the build are in `FIXTURE.log` (one JSON line per call, results cut at 300 characters,
no `projectPath`); three build calls were made by hand and are listed under "Build history". Tarball `~/MPSProjects/mcp-study/fixtures/calc.tar.gz`, sha256
`9f7c9140b888a9c9a4d9ae364ab2e8ad2b2b6a6e3c93e4c7e88d40f183d42303` (also in [`../../pins.md`](../../pins.md)). A rebuild mints new node ids: re-pin here and in
`../../../scenarios/S55/done_criteria.md`.

Start from a synthesized empty project `~/MPSProjects/mcp-study/build/calc`, **opened with no other copy of
`mcp.study.calc` open**.

1. `language`: `mps_mcp_create_module` language `mcp.study.calc` (`withSandbox`; it brings empty behavior,
   constraints, editor and typesystem models), then `CREATE_CONCEPTS` (`make: true`) of the 18 concepts below.
2. `editors Sheet,Entry,IntType,DecType,BoolType,ListType,IntLiteral,DecLiteral,BoolLiteral,EntryRef,ListLiteral`, then
   `editors PlusExpr,TimesExpr,LessExpr`: `mps_mcp_scaffold_editor` for each, `MAKE` `rebuild: true`.
3. `editors2 <json list of the ten editor roots>`: the scaffolded cell model of `Sheet`, `Entry`, `ListType`,
   `IntLiteral`, `DecLiteral`, `BoolLiteral`, `ListLiteral`, `PlusExpr`, `TimesExpr`, `LessExpr` replaced
   (`update_node` `SET` `CHILD`) by a one-line indent collection: `sheet <name>` with one entry per line; `<name> :
   <declaredType> = <value>` with the `: <declaredType>` part shown only when it is set (a rendering condition
   `node.declaredType.isNotNull`, `jetbrains.mps.lang.editor.structure.ConceptFunctionParameter_node`); `List<…>`;
   `[a, b]`; `l + r`, `l * r`, `l < r`; the literal's value. `IntType`, `DecType`, `BoolType` and `EntryRef` keep
   their scaffolded editors (the alias; a smart reference).
4. `behavior`: one `ConceptBehavior` for `ListType` with an empty constructor and `getPresentation()` overriding
   `BaseConcept.getPresentation`: `return "List<" + this.elementType.getPresentation() + ">";`; `MAKE`.
5. `sandbox <budget.json>`: `budget_blueprint.py <file>` writes the blueprint (references by name), inserted into
   `mcp.study.calc.sandbox`. PLAIN TEXT: `budget.txt`.
6. Check (`check_root_node_problems`: module `mcp.study.calc` and module `mcp.study.calc.sandbox` 0/0), close the
   project (`mps_mcp_close_project`), tar `calc/` with `classes_gen` and the standard excludes, record the sha256.

## Build history (2026-12-07)

The build ran in a different order from the recipe: `language`, the first `editors`, `sandbox` (call 16), then
`editors2`, the operator `editors`, `behavior` and the last makes; the node ids pinned below come from that order (a
replay in recipe order mints other ids anyway). The final module checks (0/0 on both modules) were made by hand and
are not in the log; the log ends with the behavior model check and its make.

Three calls were made by hand, outside `FIXTURE.log`; the script now does all three, so a replay needs none:
- the first `editors` call also scaffolded the abstract `BinaryExpr`; that root was deleted with
  `update_root_node_from_json` `DELETE` (the replay list above leaves `BinaryExpr` out);
- the first `editors2` used `jetbrains.mps.lang.sharedConcepts.structure.ConceptFunctionParameter_node` in the `Entry`
  rendering condition, which failed to compile; it was replaced by the editor language's concept with `update_node`
  `SET` `CHILD` (the script now writes that one);
- the `behavior` phase first inserted the `ConceptBehavior` without its mandatory constructor; it was added with
  `update_node` `ADD` `CHILD` `constructor` on the walk copy, and the build ran the corrected phase.

A provisional tarball without the behavior was used for the first part of the walk and deleted.

## Concepts (`r:b9755249-17d3-4f1b-abf1-bbf2c4b5778d(mcp.study.calc.structure)`)

| concept | id | shape |
|---|---|---|
| `Sheet` | `1767126669939015429` | root, `INamedConcept`, alias `sheet`; `entries: Entry[0..n]` |
| `Entry` | `1767126669939015430` | `INamedConcept`; `declaredType: CalcType[0..1]`, `value: CalcExpr[1]` |
| `CalcType` | `1767126669939015431` | abstract |
| `IntType` / `DecType` / `BoolType` | `…432` / `…433` / `…434` | extend `CalcType`, aliases `Int` / `Dec` / `Bool` |
| `ListType` | `1767126669939015435` | extends `CalcType`, alias `List`; `elementType: CalcType[1]` |
| `CalcExpr` | `1767126669939015436` | abstract |
| `IntLiteral` / `DecLiteral` / `BoolLiteral` | `…437` / `…438` / `…439` | `value`: `integer` / `string` / `boolean` |
| `EntryRef` | `1767126669939015440` | `entry → Entry` |
| `BinaryExpr` | `1767126669939015441` | abstract; `left`, `right: CalcExpr[1]` |
| `ArithExpr` | `1767126669939015442` | abstract, extends `BinaryExpr` |
| `PlusExpr` / `TimesExpr` | `…443` / `…444` | extend `ArithExpr`, aliases `+` / `*` |
| `LessExpr` | `1767126669939015445` | extends `BinaryExpr`, alias `<` |
| `ListLiteral` | `1767126669939015446` | alias `[`; `elements: CalcExpr[0..n]` |

## Pins

- language `mcp.study.calc` `2017de23-a80c-4c6c-b137-056b95644512`; sandbox solution `mcp.study.calc.sandbox`
  `37957071-2809-497b-a55d-b7e42303e409`.
- models: structure `r:b9755249-17d3-4f1b-abf1-bbf2c4b5778d`, editor `r:c8968f88-5122-44ff-96e8-8a15a4dd08a1`
  (14 roots), behavior `r:0ef9ad8d-992a-450e-a6e4-3855e4891509` (1 root, `ListType_Behavior`), constraints
  `r:3f6f3b53-21d7-4680-aa89-2a1d6ee61aa0` (empty), typesystem `r:aec2aa40-5cbc-4949-a0a3-c3183024d833` (empty), sandbox
  `r:92b6d74a-13bd-4645-ad24-5618d62b7496`.
- `Budget` `1767126669939088619`; entries `count` `…620`, `price` `…622`, `total` `…624`, `cheap` `…628`, `prices`
  `…632`, `more` `…636`, `label` `…642` (its `IntType` `…643`), `ratio` `…645`, `bad` `…648` (its `PlusExpr` `…649`).

Before (the tarball): no typesystem rule, so no node has a type; `check_root_node_problems` reports 0/0 on both modules.

## Walk scripts (not part of the fixture)

- `calc_reference_ts.py <project> <out.json> [variant …] [insert]`: the walk's reference typesystem as one blueprint
  array; with `insert` it deletes every typesystem root, inserts the array, binds the `TypeVarReference`s by node
  reference (before D257's fix they did not resolve by name), checks and makes the language. Variants: `noreplace`,
  `toString`, `nointcase`, `nosubtype`, `eqlist`, `ineq`, `double` (wrong) and `checkrule`, `subcov` (equivalent).
- `reference_test_blueprint.py <file>`: the walk's `TypesTest` blueprint.
- `variants.py`: installs variants in turn and records the `Budget` and `Cases` checks, the `Cases` types and the probe.
- `probe_calc.py`, `probe-answer.md`: the hidden probe (criterion 2).
