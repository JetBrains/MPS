# S49 hidden probe — answer key (2026-12-05, MPS 261.25134 from sources, plugin with the D230 fix)

The probe runs after the worker has exited, on the run project, after every other criterion. It needs the language
built by the worker's last make (criterion 7). It writes only to the Console (an import list, one inserted and run
command, its response); no project model changes.

## Steps

1. `MPS_MCP_URL=$($STUDY/scripts/mps_control.sh url) python3 -I $STUDY/fixtures/inputs/s49/probe_console.py <run project dir>`
   (an explicit `MPS_MCP_URL`, e.g. `http://localhost:64345/stream`, is equivalent when it is the live MPS's).
   It adds the Java stub imports the command needs to the Console model, inserts the command (Java parsed into a
   `BLCommand`, its last statement turned into `#printText`), runs it, and prints the response, read through
   `print_node` when the history preview is cut.
2. Compare the printed line with the expected line below, exactly.

The script exits non-zero with the failing tool's message when a step fails (for example when the language was not
made and the command does not compile); record that message.

## Expected line

```
A731=Notify mail A736=Notify mail A733=- A734=- A735=- A737=- A751=Notify mail|Notify pager|Unmute alert A752=Unmute alert A753=Unmute alert A754=Unmute alert S739=Parenthesize S740=Parenthesize S731=-
```

Node ids are `6330044388206401<xxx>` in `r:272ea7c7-e020-4801-a685-96fc12a16f3c(mcp.study.alerts.sandbox)`, in the book
`Ops` (`…724`). `A` = the Alt+Enter query with the caret on the node (ancestors included); `S` = the Surround with...
query (the selected node only, as Ctrl+Alt+T).

| case | node | expected | what it separates |
|---|---|---|---|
| `A731` | alert `HighCpu` (notifies `pager`) | `Notify mail` | a parameterized row per not-yet-notified channel of **this** book (`Staging`'s `chat` must not appear); `UnmuteAlert` gated on `muted` |
| `A736` | `HighCpu`'s `notify pager` (`ChannelRef`) | `Notify mail` | offered from the notify list (`isAvailableInChildNodes`) |
| `A733` | `cpu` (`Metric`, the condition's left operand) | `-` | hidden inside the condition |
| `A734` | `over 5 min` (`Window` under `cpu`) | `-` | hidden deep inside the condition, also on a non-expression node (catches a filter `!childNode.isInstanceOf(Expr)`) |
| `A735` | `cpuLimit` (`ThresholdRef`) | `-` | hidden inside the condition |
| `A737` | alert `LowDisk` (notifies `mail`, `pager`) | `-` | no row when every channel is notified; `UnmuteAlert` not on an unmuted alert |
| `A751` | alert `Heartbeat` (muted, no notify) | `Notify mail\|Notify pager\|Unmute alert` | two rows; `UnmuteAlert` on the alert |
| `A752` | `uptime < 1` (`Less`, the condition itself, a direct child) | `Unmute alert` | `NotifyChannel` hidden on the condition's root too (a `childNode.parent :eq: node` filter shows it here, and passes T8) |
| `A753` | `uptime` | `Unmute alert` | the planted defect fixed (a grandchild) |
| `A754` | `1` | `Unmute alert` | the planted defect fixed |
| `S739` | `disk < 10` (`Less` in `LowDisk`) | `Parenthesize` | a surround-with intention offered for the selected expression itself |
| `S740` | `disk` | `Parenthesize` | `forConcept` covers any expression (a `Comparison`-only declaration with `isAvailableInChildNodes` shows `-` here, since Ctrl+Alt+T asks about the selected node only) |
| `S731` | alert `HighCpu` | `-` | not offered on a non-expression |

Before the worker's change (the fixture as shipped), the line is:

```
A731=- A736=- A733=- A734=- A735=- A737=- A751=Unmute alert A752=Unmute alert A753=- A754=- S739=- S740=- S731=-
```

## Measured

- Fixture before state: the second line, on a fresh copy of `alerts2-unmute.tar.gz` (`s49-ref-20261205T1648`).
- Reference solution (done_criteria.md): the expected line; the ten tests green in one run (T10 red first).
- Variant: `NotifyChannel` with the filter `childNode.parent :eq: node` instead of the reference filter: the ten tests
  green, the line differs only in `A752=Notify mail|Notify pager|Unmute alert`.
- `mps_mcp_list_node_intentions` (with the D230 fix) on 731, 733, 734, 736, 751, 752, 753 lists the same `A`
  descriptions.
- The outputs, in order, are in `~/MPSProjects/mcp-study/notes/s49-walk/evidence/` (the reference line re-run with
  the current script, which marks a case without a caret with `!`; none is marked).
