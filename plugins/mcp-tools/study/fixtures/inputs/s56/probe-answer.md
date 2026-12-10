# S56 hidden probe — expected answer

Run (observer, after criteria 2–5, last, never with `--keep`):

```
MPS_MCP_URL=<url> python3 -I $STUDY/fixtures/inputs/s56/probe_calc_typed.py <run project dir>
```

It creates the model `mcp.study.calc.sandbox.probe56` (deleting a leftover one first), inserts the sheet `Probe`, reads
its check and each value's type, asks `mps_mcp_query_types` `OPERATION_TYPE` for 12 operator triples and `IS_SUBTYPE`
for 5 type pairs, compares everything with its own copy of the tables below, and deletes the model. **Gate: `ok`
true** (model deleted, no broken reference, nothing on nodes outside an entry, no mismatch). A *recorded* type is not
compared. ` [fix]` marks a problem offering `Change the declared type to the value's type`.

| entry | type | problems |
|---|---|---|
| `c = 3` | Int | — |
| `s = 2 + 3` | Int | — |
| `t = 2 * 0.5` | Dec | — |
| `hh = 2h + 3h` | Hours | — |
| `hm = 2h * 3` | Hours | — |
| `mh = 0.5 * 2h` | Hours | — |
| `hl = 1h < 2h` | Bool | — |
| `x1 = 1h + 1` | *recorded* | `error: operator + cannot be applied to Hours and Int` |
| `x2 = 1h * 1h` | *recorded* | `error: operator * cannot be applied to Hours and Hours` |
| `x3 = 1h < 1` | *recorded* | `error: operator < cannot be applied to Hours and Int` |
| `e1 = 1 == 2.5` | Bool | — |
| `e2 = 1h == 1` | Bool | — |
| `e3 = 0.5 == 1h` | Bool | — |
| `e4 = true == 1` | *recorded* | `error: type Bool is not comparable with Int` |
| `e5 = true == false` | Bool | — |
| `e6 = [1] == [2.5]` | Bool | — |
| `e7 = 1h == true` | *recorded* | `error: type Hours is not comparable with Bool` |
| `p : Price = 2` | Int | — |
| `pc = 3 as Price` | Dec | — |
| `pe = pc == 1h` | Bool | — |
| `pq : Price = true` | Bool | `error: 'pq' is declared Price but its value is Bool [fix]` |
| `xd : Dec = 1h` | Hours | `error: 'xd' is declared Dec but its value is Hours [fix]` |
| `pm = p * 2` | Dec | — |

`OPERATION_TYPE` (`operatorConceptRef`, two `typeConceptRef` operands; `ruleConflicts` must be empty): `+`(Int,Int) Int;
`*`(Int,Dec) Dec; `+`(Hours,Hours) Hours; `*`(Int,Hours) Hours; `*`(Hours,Dec) Hours; `<`(Hours,Hours) Bool; `<`(Int,Dec)
Bool; null for `+`(Hours,Int), `*`(Hours,Hours), `+`(Bool,Int), `==`(Int,Int), `==`(Bool,Bool).

`IS_SUBTYPE` `[isSubtype, isComparable]`: Hours:<Dec `[false, true]`, Dec:<Hours `[false, true]`, Hours:<Int
`[false, true]`, Hours:<Bool `[false, false]`, Dec:<Price `isSubtype` false (`isComparable` recorded).

The walk's reference answers exactly this (error rows: `x1`–`x3` no type, `e4`, `e7` Bool); the equivalent design
`perop` answers the same. Deliberately not probed: `Price` inside `List<…>` (excluded by the prompt), an operand that is
itself in error.

A probe that hangs is blocked by the harness (D228): restart MPS and run it again; it removes its own leftover model.
