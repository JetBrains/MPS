# S48 hidden probe — answer key (walk 4, 2026-12-05, MPS 261.25134)

The probe runs after the worker has exited, on the run project, after every other criterion. It needs the language
built by the worker's last make (criterion 6). It writes only to the Console input (the command is inserted, never
run); no project model changes.

## Steps (`probe_console.py`)

1. `python3 -I probe_console.py blueprint $TMPDIR` (the output must lie under the system temp directory) prints the
   path of `s48-probe-console.json`.
2. `mps_mcp_insert_console_command_from_json` with that path. Expect `fixReferences.stillBroken` 0 and a `BLCommand`
   reference in `data.reference`.
3. `mps_mcp_print_node` of that reference, `format: "AGENTIC VIEW"`, `nodeDepth: 1`: the line `body: StatementList #<id>`
   names the command's body. Its reference is the command's model part plus `/<id>`.
4. `mps_mcp_query_dataflow` `PRINT_PROGRAM` with `parameters: {"nodeReference": "<body reference>"}` and, at the top
   level of the call, `maxInlineBytes: 10`, so `data` is a temp-file path. Through `$STUDY/scripts/mcp_call.py` the
   file is already read back into `data`: save that `data` object to a JSON file under `$TMPDIR` instead.
5. `python3 -I probe_console.py reduce <the file>` (the temp file, the saved envelope, or the saved `data`) prints
   one line.

Expected line, exactly:

```
unreachable=u2,x2 uninit=x3 unused=x2#1,x6#1
```

The command holds six cases, each inside `if (c) { … }` with `boolean c = true;` (BaseLanguage's `if` builder does
not fold constants, so every case is reachable and an endless loop in one case cannot hide the next):

| case | code | what the expected line says |
|---|---|---|
| P1 | `int i1 = 0; int found; loop { when { i1 > 3 -> { found = i1; break; } } otherwise { i1 = i1 + 1; } } int u1 = found;` | `found` initialized (only exit is the `break` after the write); nothing unreachable |
| P2 | `int x2; loop { x2 = 1; } int u2 = x2;` | `u2` and its read of `x2` unreachable; `x2 = 1` never read (`x2#1`) |
| P3 | `int x3; when { c -> { x3 = 1; } !c -> { x3 = 2; } } int u3 = x3;` | `x3` may be uninitialized (no `otherwise`) |
| P4 | `int x4 = 0; when { c -> { x4 = 1; } !c -> { } } otherwise { x4 = 3; } int u4 = x4;` | `x4 = 0` is read on the path through the empty clause, so no `x4#…` |
| P5 | `int x5 = 0; int s5 = 0; loop { s5 = s5 + x5; x5 = x5 + 1; if (s5 > 10) { break; } } int u5 = s5;` | the increments are read on the next iteration, so no `x5#…` |
| P6 | `int x6 = 0; loop { x6 = 6; break; } int u6 = x6;` | the initializer is overwritten (`x6#1`); the loop-back is unreachable but may be, so `loop` is not listed |

The sinks `u1`…`u6` are never read and are left out of `unused`. No clause condition is a compile-time constant, so a
builder that folds constant conditions with `ConditionUtil.getConditionConstant`, as BaseLanguage's loops do, gets the
same line.

## Wrong builders (walk 4, one at a time, re-run after the P4 change with the same lines)

| variant | line | cause |
|---|---|---|
| V1 | `unreachable=- uninit=found,x3 unused=i1#2,x5#2,x6#1` | no loop-back jump in the `loop` builder |
| V2 | `unreachable=loop,u2,x2 uninit=x3 unused=x2#1,x6#1` | loop-back jump not wrapped in `EmitMayBeUnreachable` |
| V3 | `unreachable=- uninit=found,x2,x3 unused=-` | an exit edge (`ifjump after node`) in the `loop` builder |
| V4 | `unreachable=WhenClause,u2,x2 uninit=x3 unused=x2#1,x6#1` | the jump at a clause's end not wrapped in `EmitMayBeUnreachable` |
| V5 | `unreachable=u2,x2 uninit=x3 unused=x2#1,x4#1,x4#2,x6#1` | no jump past the `when` at a clause's end (falls into the next clause) |
| V6 | the expected line | `code for node.otherwise` without a null guard: equivalent, not a mistake |
| V7 | `unreachable==,StatementList,c,i1,integer constant,u2,x2 uninit=- unused=x2#1,x4#1,x6#1` | no `ifjump` past a clause body |
| V8 | `unreachable=found,u1,u2,x2 uninit=x3 unused=x2#1,x4#1,x6#1` | no `WhenClause` builder (the clauses emit nothing) |

A builder that throws shows as `builderFailure` in the `PRINT_PROGRAM` result and `reduce` fails on the missing
`instructions`: record the failure and its `builder`. A worker who emitted the clauses from the `WhenStatement`
builder with labels gets the expected line when the program is right; presentations of unreachable sources then come
from its own instructions.
