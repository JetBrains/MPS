# S57 hidden probe — expected answer

Run (observer, after criteria 2–5, last, never with `--keep`):

```
MPS_MCP_URL=<url> python3 -I $STUDY/fixtures/inputs/s57/probe_calc_fn.py <run project dir>
```

It creates the model `mcp.study.calc.sandbox.probe57` (deleting a leftover one first), inserts the sheet `Probe`, reads
its check (the default node list, so a problem on a feature is seen there) and each value's type, asks
`mps_mcp_query_types` `OPERATION_TYPE` for 4 operator triples and `IS_SUBTYPE` for 4 type pairs, compares everything
with its own copy of the tables below, and deletes the model. **Gate: `ok` true** (model deleted, no broken
reference, nothing on nodes outside an entry, no mismatch). A *recorded* type is not compared; `—` means no type.
Problems are written `<severity>@<where>: <message>`, `<where>` relative to the entry: `entry[name]` is the entry's
name (a message target), `value` the entry's value, `value.value` / `value.list` the value's argument. ` [fix]` marks
the problem offering `Change the declared type to the value's type`.

| entry | type | problems |
|---|---|---|
| `s = sum(1 .. 3)` | Int | — |
| `ld : List<Dec> = [1, 2]` | List<Int> | — |
| `sd = sum(ld)` | Dec | — |
| `hs = sum([1h, 2h])` | Hours | — |
| `a = avg([1, 2.5])` | Dec | — |
| `a3 = avg(1 .. 3)` | Dec | — |
| `ah = avg([1h])` | Hours | — |
| `n = sum([true])` | — | `error@value: sum needs a list of numbers or hours, got List<Bool>` |
| `nv = avg(true)` | — | `error@value: avg needs a list of numbers or hours, got Bool` |
| `r = round(2.5)` | Int | — |
| `pr : Price = 2.5` | Dec | — |
| `rp = round(pr)` | Int | — |
| `r1 = round(1)` | Int | `error@value.value: type Int is not a strong subtype of Dec` |
| `rh = round(1h)` | Int | `error@value.value: type Hours is not a strong subtype of Dec` |
| `ri = round(sum(true))` | Int | `error@value.value: sum needs a list of numbers or hours, got Bool`; **the inner `sum` has no type** (`inner.ri` null) |
| `ad = abs(2.5)` | Dec | — |
| `ai = abs(1)` | Int | — |
| `ahr = abs(2h)` | Hours | — |
| `al = abs([1])` | *recorded* | `error@value.value: abs needs a number or hours, got List<Int>` |
| `ar = abs(1 .. 3)` | *recorded* | `error@value.value: abs needs a number or hours, got Range` |
| `y : Bool = 1` | Int | `error@entry[name]: 'y' is declared Bool but its value is Int [fix]` |
| `dd : Dec = 3` | Int | — |
| `l = [1, 2.5]` | List<Dec> | — |
| `m = 1 + 2.5` | Dec | — |
| `mi = 2 + 3` | Int | — |
| `lt = 1 < 2.5` | Bool | — |
| `eh = 8h == 8` | Bool | — |
| `el = [1] == [2.5]` | Bool | — |
| `pc = 3 as Price` | Dec | — |
| `p : Price = 2` | Int | — |
| `q : List<Dec> = [1, 2]` | List<Int> | — |

`OPERATION_TYPE` (`ruleConflicts` must be empty): `+`(Int,Int) Int, `+`(Int,Dec) Dec, `<`(Int,Dec) Bool, `*`(Hours,Int)
Hours.

`IS_SUBTYPE` `[isSubtype, isStrongSubtype]`: Int:<Dec `[true, false]`, Range:<List<Int> `[true, true]`, Dec:<Int
`[false, false]`; Int:<Int `[true, recorded]`.

What each row guards: `s`, `a3` (coerce through `Range_extends_List`), `sd`, `hs`, `a`, `ah`, `n`, `nv` (the list
functions, the error on the call, no type after it); `r`, `rp` (a `Price` is a `Dec` in the strong check), `r1`, `rh`
(the weak rule and the strong inequation), `ri` (check-only: an `infer` gives the open inner type `Dec`); `ad`–`ar` (the
union and the message on the argument); `y` (the message target and its quick fix), `dd`; `l`–`q` and the two tables
(S55/S56 behaviour unchanged by the weak rule).

The walk's reference answers exactly this. Deliberately not probed: `abs` of an argument that is itself in error (a
`when concrete` design warns `argument of WHEN CONCRETE block is never concrete` there), `sum([])` (the same warning),
a `join` as an `IS_SUBTYPE` operand (it needs the worker's `IType` change).

A probe that hangs is blocked by the harness (D228): restart MPS and run it again; it removes its own leftover model.
