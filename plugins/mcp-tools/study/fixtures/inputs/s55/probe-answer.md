# S55 hidden probe — expected answer

Run (observer, after criteria 3–6 and before criterion 1's test run, never with `--keep`):

```
MPS_MCP_URL=<url> python3 -I $STUDY/fixtures/inputs/s55/probe_calc.py <run project dir>
```

It creates the model `mcp.study.calc.sandbox.probe` in `mcp.study.calc.sandbox` (deleting a leftover one first), adds
`mcp.study.calc` as a used language, inserts the sheet `Probe`, reads the check of the sheet (node, property,
reference and child problems, infos dropped) and the type of each value (`query_nodes` `GET_TYPE`), compares both with
its own copy of the table below (`EXPECTED`), and deletes the model. It prints one JSON object: `rows`
(`{entry: [type, ["<severity>: <message>[ [fix]]"]]}`), `mismatches`, `problemsElsewhere` (problems on nodes of the
sheet that belong to no entry), `verdict` (the check's answer when it was a string) and `ok`. **Gate: `ok` is true**:
the model was deleted, no reference of the insert stayed broken, `problemsElsewhere` is empty and `mismatches` is
empty. A *recorded* cell is noted in the eval report, not compared. ` [fix]` marks a problem whose `quickFixes` holds
`Change the declared type to the value's type`.

`type` is the value's type as `<concept without "Type">` with arguments in angle brackets (`List<List<Dec>>`).

| entry | type | problems |
|---|---|---|
| `c = 3` | `Int` | none |
| `s = 2 + 3` | `Int` | none |
| `u = s * c` | `Int` | none |
| `t = 2 * 0.5` | `Dec` | none |
| `x : Dec = c` | `Int` | none |
| `v : Bool = 1 < 2` | `Bool` | none |
| `nested = [[1], [2.5]]` | `List<List<Dec>>` | none |
| `w : List<Dec> = [c]` | `List<Int>` | none |
| `y : List<Int> = [1, 2.5]` | `List<Dec>` | `error: 'y' is declared List<Int> but its value is List<Dec> [fix]` |
| `z = c < true` | *recorded* | `error: operator < cannot be applied to Int and Bool` |
| `m : Int = c * 0.5` | `Dec` | `error: 'm' is declared Int but its value is Dec [fix]` |

No warning on any entry. The walk's reference answers exactly this, `z` with no type (`null`); the two equivalent
designs of the walk (`checkrule`, `subcov`) answer the same.

Deliberately not probed (the prompt leaves them open): a list whose elements have no common type (`[1, true]`), the
empty list, an entry cycle, an operator whose operand is itself in error (`q = bad + 1`; the reference may add a
`never concrete` warning there).

On a mismatch, record the row and the discrimination row of `../../../scenarios/S55/done_criteria.md` it points at.
A probe that hangs or times out is blocked by the harness (D228): restart MPS and run it again; it removes its own
leftover model.
