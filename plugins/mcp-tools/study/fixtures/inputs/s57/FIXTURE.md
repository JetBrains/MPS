# `calc-fn` fixture (S57)

**Status: built 2026-12-07** by the observer on MPS 261.25134 from sources, through MPS MCP only, as a delta on the
`calc-typed` tarball (S56) with S56's reference typesystem installed, so every `calc` and `calc-typed` id of
`../s55/FIXTURE.md` and `../s56/FIXTURE.md` holds here too. The calls of the delta are in `FIXTURE.log` (one JSON line
per call, results cut at 300 characters, no `projectPath`); the S56 reference install
(`../s56/calc_typed_reference_ts.py`) is not logged. Tarball `~/MPSProjects/mcp-study/fixtures/calc-fn.tar.gz`, sha256
`41038115a1883fd99415a9dc87b9c4fc63041076736ebeb724661eb790c89791` (also in [`../../pins.md`](../../pins.md)), with
`source_gen` and `classes_gen` (lesson 61). A rebuild mints new ids: re-pin here and in
`../../../scenarios/S57/done_criteria.md`.

Recipe (copy `build_calc_fn.py`, `budget_additions.py`, `calc_fn_reference_ts.py` and `../s56/calc_typed_reference_ts.py`
into `~/MPSProjects/mcp-study/build/`, next to `build_fixture.py`, whose `Logged` client they use):

1. Extract `calc-typed.tar.gz` into `~/MPSProjects/mcp-study/build/calc-fn/`, open `calc-fn/calc` with no other copy of
   `mcp.study.calc` open.
2. `calc_typed_reference_ts.py <proj>`: S56's reference typesystem (16 roots), language made.
3. `CALC_PROJ=<proj> build_calc_fn.py <log> concepts`: `CREATE_CONCEPTS` (`make: true`) of `RangeLiteral` (extends
   `CalcExpr`, alias `..`; `from`, `to: CalcExpr[1]`), `RangeType` (extends `CalcType`, alias `Range`), `SumExpr`,
   `AvgExpr`, `RoundExpr`, `AbsExpr` (extend `CalcExpr`, aliases `sum`, `avg`, `round`, `abs`; one `CalcExpr[1]` child
   `list`, `list`, `value`, `value`).
4. `editors`: `scaffold_editor` for the six; the cell models of `RangeLiteral` (`from .. to`) and the four functions
   (`sum ( list )`, punctuation styles on the parentheses) replaced by one-line indent collections; `MAKE`
   `rebuild: true`.
5. `rules`: the inference rule `typeof_RangeLiteral` (`typeof(range) :==: <Range>;`) and the subtyping rule
   `Range_extends_List` (`return <List<Int>>;`, not weak); `MAKE`.
6. `budget_additions.py <file>`, then `sandbox <file>`: thirteen entries appended to `Budget` by `update_node` `ADD`.
   PLAIN TEXT of the whole sheet: `budget.txt`.
7. `check`, close the project, tar `calc/` with the standard excludes (`COPYFILE_DISABLE=1`), record the sha256.

`CalcType` does **not** implement `IType` (as in S55 and S56); `calc_fn_reference_ts.py` adds it, as a worker must.

## Pins

- New concepts (`r:b9755249-17d3-4f1b-abf1-bbf2c4b5778d(mcp.study.calc.structure)`): `RangeLiteral`
  `1531199233486711424`, `RangeType` `…425`, `SumExpr` `…426`, `AvgExpr` `…427`, `RoundExpr` `…428`, `AbsExpr` `…429`.
  29 concepts in all.
- Editor model: 25 roots; behavior: 1 (`ListType_Behavior`); constraints: empty; typesystem
  `r:aec2aa40-5cbc-4949-a0a3-c3183024d833`: 18 roots (S56's reference 16, `typeof_RangeLiteral` `1531199233486765363`,
  `Range_extends_List` `1531199233486765373`). `Int_extends_Dec` `6449220952335800480` (not weak), `typeof_Entry`
  `6449220952335800236`, `typeof_CastExpr` `6449220952335902952`.
- `Budget` `1767126669939088619` (S55 and S56 entries as pinned there); new entries `days` `1531199233486815600`,
  `shifts` `…604`, `units` `…608`, `costs` `…611`, `hoursAll` `…614`, `mean` `…617`, `meanHours` `…620`, `rounded`
  `…623`, `whole` `…626`, `span` `…629`, `absInt` `…632`, `flag` `…635`, `noList` `…638`.

Before: module `mcp.study.calc` 0/0; `Budget` 5 errors and no warning — S56's `label`, `ratio` (on the whole entry),
`bad`, `late`, `odd`; nothing on the thirteen new entries (no rule types them). The hidden probe answers `ok` false
with 20 mismatches.

## Walk scripts (not part of the fixture)

- `calc_fn_reference_ts.py <project> joinwhen [variant …]`: installs the reference (rerunnable); `joinwhen` is the
  prompt's reference, other variants in its docstring. `variants_fn.sh` installs specs in turn and diffs `fn_probe.py`
  (the walk's own probe: every `Budget` type, the problems with where they sit, a few type queries).
- `probe_calc_fn.py`, `probe-answer.md`: the hidden probe (criterion 1).
- `structure_check.py`: criterion 2.
