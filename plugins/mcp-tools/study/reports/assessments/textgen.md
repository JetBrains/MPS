# TextGen: coverage gap G1, scenario S41, skill corrections (2026-11-30)

## Why

Coverage gap G1 (`../../instructions/defects-archive.md`, "Closed coverage gaps") recorded that no study cell forced
`mps-aspect-textgen`. S41 is that cell: a greenfield gateway DSL with no generator, whose TextGen writes one nginx-style
`.conf` file per site. The two output files are compared byte for byte with an answer key
(`../../fixtures/inputs/s41/`). Workers see `shop.conf`; `docs.conf` is hidden.

## Design and walk

- The design went through three review rounds. The last one settled.
- The observer then built the reference solution through MCP in about 30 MPS calls. Both files matched the
  expected text on the first make.
- The walk also live-checked the skill against the MPS sources and the official page
  (`https://www.jetbrains.com/help/mps/2026.1/textgen.html`). Five claims were wrong:

| defect | what the skill said | what MPS does |
|---|---|---|
| D164 | dispatch is concept-exact; give a sub-concept its own, even empty, rule | appended nodes fall back along the superconcept chain, and an empty block hides the inherited rule; only file units are matched by exact root concept |
| D165 | the depth counter is per output file | each text area has its own depth, and `append to AREA` makes the area current only for its own parts |
| D166 | a context object is per generation and readable from any rule | there is one per text unit, readable only inside the base component; it is attached by an `InstancePerUnitContextObject`; the constructor takes a node or no argument |
| D167 | the `withIndent` flag raises the depth for its part | it only emits the current indentation, like `indent buffer` |
| D168 | utility functions are reusable across rules | they are private to the base component; operations are public and are append parts that return nothing |

Fixed in the blueprint catalog and both copies. A reviewer subagent settled the fix in two rounds; it found
14 problems first, including answer leakage and a misread BaseLanguage example. The catalog gained
`json-blueprints/operation-and-call.md`, which was live-checked.

## Rehearsals (`~/MPSProjects/mcp-study/runs-s41`, MPS 261.25134 from sources, effort medium, same skills catalog)

| run | verdict | tool calls (MPS) | makes per module | notes |
|---|---|---|---|---|
| S41-opus-1 | PASS | 62 (47) | 1 | pool answer handed back through an `int[]`; upstream block written in the rule body |
| S41-sonnet-1 | PASS | 71 (45) | 1 | upstream block written by a nested operation inside `append to UPSTREAMS` |
| S41-opus-2 | PASS | 62 (42) | 1 | result object; compared with `cmp` |
| S41-sonnet-2 | PASS | 59 (35) | 2 | first solution make: TextGen exception, reported as `success:true` (D170); the worker fixed it from the details |

Rehearsal 2 ran on the final prompt (sha256 `2bc2a60b…`). In all four runs:
- no worker read MPS sources (lesson 47);
- every worker printed `SecretHeader` through `Header`'s inherited rule;
- every worker indented the area block correctly.

D164–D168 were archived on 2026-12-01.

## What the rehearsals changed

- **Criteria.**
  - The Upstream-area and Base-component gates were stricter than the prompt (lesson 48), and were aligned with it.
  - Criterion 3's observer replay could not work (D169, lesson 55). It became a read-only check: output mtimes
    against the MAKE windows, a scan for hand writes, and the call-log order.
  - A "successful MAKE" is now defined as `success:true` with no `ERROR` detail.
- **Prompt.** Step 4 now reads "after your last model change". This is the only prompt change, and rehearsal 2 used it.
- **Skill.** A failure row and `SKILL.md` step 6: read MAKE `details`, because a missing context attachment shows only
  there and in the file's error text.
- **Harness.** Export `RUNS` on every launch line (lesson 55).

## Open

- **D169:** a MAKE does not regenerate deleted outputs. Repro still to do; does Java output behave the same?
- **D170:** a MAKE answers `success:true` when TextGen threw.

S41 is frozen as a regression and cost cell for `mps-aspect-textgen`. It is not a model discriminator: both models
passed both times.
