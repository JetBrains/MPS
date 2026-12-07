# `calc-typed` fixture (S56)

**Status: built 2026-12-07** by the observer on MPS 261.25134 from sources, through MPS MCP only, as a delta on the
`calc` tarball (S55), so every `calc` id of `../s55/FIXTURE.md` holds here too. The calls of the delta are in
`FIXTURE.log` (one JSON line per call, results cut at 300 characters, no `projectPath`); the S55 reference install is
`../s55/calc_reference_ts.py … insert` (its calls are not logged). Tarball
`~/MPSProjects/mcp-study/fixtures/calc-typed.tar.gz`, sha256
`0e767aea0f19cb6f13f34eb63223f0934d196c50f3c2bd469fedb3e5ef961a68` (also in [`../../pins.md`](../../pins.md)), with
`source_gen` and `classes_gen` (a tarball without `source_gen` opens with no built runtime). A rebuild mints new ids:
re-pin here and in `../../../scenarios/S56/done_criteria.md`.

Recipe (copy `build_calc_typed.py`, `budget_additions.py`, `../s55/calc_reference_ts.py` into
`~/MPSProjects/mcp-study/build/`, next to `build_fixture.py`, whose `Logged` client they use):

1. Extract `calc.tar.gz` into `~/MPSProjects/mcp-study/build/calc-typed/`, open `calc-typed/calc` with no other copy of
   `mcp.study.calc` open.
2. `calc_reference_ts.py <proj> <out.json> insert`: S55's reference typesystem (11 roots), language made.
3. `build_calc_typed.py <log> concepts`: `CREATE_CONCEPTS` (`make: true`) of `HoursLiteral` (extends `CalcExpr`,
   `value: integer`), `HoursType` (extends `CalcType`, alias `Hours`), `EqExpr` (extends `BinaryExpr`, alias `==`),
   `PriceType` (extends `CalcType`, alias `Price`), `CastExpr` (extends `CalcExpr`, alias `as`; `value: CalcExpr[1]`,
   `type: CalcType[1]`).
4. `editors`: `scaffold_editor` for the five; the cell models of `HoursLiteral` (`<value>h`), `EqExpr` (`l == r`) and
   `CastExpr` (`v as T`) replaced by one-line indent collections; `MAKE` `rebuild: true`.
5. `castrule`: the inference rule `typeof_CastExpr` (`typeof(cast) :==: cast.type;`); `MAKE`.
6. `budget_additions.py <file>`, then `sandbox <file>`: eight entries appended to `Budget` by `update_node` `ADD`.
   PLAIN TEXT: `budget.txt`.
7. `check`, close the project, tar `calc/` with the standard excludes (`COPYFILE_DISABLE=1`), record the sha256.

## Pins

- New concepts (`r:b9755249-17d3-4f1b-abf1-bbf2c4b5778d(mcp.study.calc.structure)`): `HoursLiteral`
  `6449220952335856436`, `HoursType` `…437`, `EqExpr` `…438`, `PriceType` `…439`, `CastExpr` `…440`. 23 concepts in all.
- Editor model: 19 roots; behavior: 1 (`ListType_Behavior`); constraints: empty; typesystem: 12 roots (S55's 11 and
  `typeof_CastExpr`).
- `Budget` `1767126669939088619` (S55 entries as in `../s55/FIXTURE.md`); new entries `shift` `6449220952335967148`,
  `week` `…150`, `fullDay` `…154`, `wage` `…158`, `pay` `…161`, `tip` `…165`, `late` `…169`, `odd` `…173`.

Before: module `mcp.study.calc` 0/0; `Budget` 5 errors and 2 warnings: `'label' is declared Int but its value is
Dec`, `'ratio' is declared Int but its value is Dec`, `operator + cannot be applied to Bool and Int` (`bad`), `'wage' is
declared Price but its value is Dec`, `operator * cannot be applied to Price and Int` (`pay`), and
`argument of WHEN CONCRETE block is never concrete` warnings from the Hours entries.

## Walk scripts (not part of the fixture)

- `calc_typed_reference_ts.py <project> [variant …]`: installs the reference (rerunnable); variants in its docstring.
- `probe_calc_typed.py`, `probe-answer.md`: the hidden probe (criterion 1).
- `structure_check.py`: criterion 2.
