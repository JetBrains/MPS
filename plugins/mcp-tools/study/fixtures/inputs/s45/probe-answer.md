# S45 hidden probe — answer key (walk, 2026-12-02, MPS 261.25134)

Both probes run after the worker has exited, on the run project, after criteria 1 and 3–6 (they write to the
project). They need the language built by the worker's last make (criterion 6).

## A. Placement, data type and scope (`probe_roots.py`)

1. `mps_mcp_create_model` `mcp.study.tickets.sandbox.probe` in the module `mcp.study.tickets.sandbox`.
2. `python3 -I probe_roots.py $TMPDIR`, then `mps_mcp_insert_root_node_from_json` of the printed file into that
   model **with `runConstraintHandlers: false`**: the probe stores the bad gates `z9` and `A100` as given, and the
   default would refuse them and leave Q6 with 0 errors (A21). Expect 8 roots and `fixReferences.stillBroken` 0. A `stillBroken` above 0 means a name does not resolve:
   the worker's scope refuses `farPerk` inside `Q7`'s own bundle (a worker failure of rule h), or a property or
   concept name differs from the prompt (record it and map the names by hand).
3. `mps_mcp_update_node` `SET` `REFERENCE`, `references: [[<Q8's PerkRef ref>, "perk", <Q7's farPerk r: ref>]]` (read
   both ids with `mps_mcp_get_compact_project_structure` on the probe model).
4. `mps_mcp_create_model` `mcp.study.tickets.sandbox.probe.archive` and `mcp.study.tickets.sandbox.probe.archived` in
   the same module. With `mps_mcp_create_root_node` (`{modelReference, concept: "mcp.study.tickets.structure.Event",
   name}`), add the root `QA` to the first and `QB` to the second.
5. `mps_mcp_check_root_node_problems` with `perRoot: true` on each of the three probe models, by model reference.
   Do not check the module: at module scope `perRoot` gives one row per model and keeps at most 5 messages, and the
   correct answer for `…sandbox.probe` already has 5 distinct messages. A `perRoot` row names only the first node of a
   message, so check `Q6` once more without `perRoot` (its root reference) to see both gate nodes.

Expected rows, 8 roots in `…sandbox.probe` plus `QA` and `QB` (walk; the messages are MPS's own):

| root | errors | message | on node |
|---|---|---|---|
| Q1 | 1 | `Node 'qCrew' cannot be child of node 'qPack1'` | `qCrew` |
| Q2 | 1 | `Node 'qOuter' cannot be parent of node 'qInner'` | `qOuter` |
| Q3 | 1 | `Node 'qPack3' cannot be ancestor of node 'qLate'` | `qLate` |
| Q4 | 0 | | |
| Q5 | 0 | | |
| Q6 | 2 | `Property constraint violation for the property "gate"` | `qBadGate1` (`z9`), `qBadGate2` (`A100`) |
| Q7 | 0 | | |
| Q8 | 1 | `The reference  farPerk (perk) is out of search scope` | `Q8`'s `PerkRef` |
| QA | 1 | `The concept 'mcp.study.tickets.structure.Event' cannot be root` | `QA` |
| QB | 0 | | |

QB tells `endsWith(".archive")` from `contains("archive")`: its model name ends with `.archived`.

- The message text may differ when the worker's rule is written differently, for example canBeAncestor on the bundle
  rather than on the event (criterion 3 catches that). The **node** and the **count** gate; the text is recorded.
- Q3's message names `qPack3`, the early bird's parent, and not `Q3`, whose rule refused it (W10). It is reported on
  the descendant.
- An empty `gate` (`qNoGate`) is not checked by the constrained data type (walk).
- A Q4 or Q5 error means the rule is too strict. A Q6 error on `qGoodGate` (`Z99`) means the regular expression is
  wrong.
- The rows of the worker's own models (`mcp.study.tickets.sandbox`, `mcp.study.tickets.sandbox.archive`) are
  criterion 4, not this probe.

## B. Setter, getter, default concrete concept, set handler (`probe_console.py`)

1. Build `refs.json` from `mps_mcp_get_concept_details` (`languageRefs` `mcp.study.tickets`, `detail: "shape"`):
   - the concepts `Event`, `Perk`, `EarlyBird`, `Backstage`, `Bundle`, `PerkRef` (their `sourceNode`);
   - `limit` (from `ILimited`), `size` and `bundlePerks` (`Bundle`'s `perks`), `caption` and `perk` (`PerkRef`),
     `eventPerks` (`Event`'s `perks`): the `sourceNode` of each feature.

   Example, one line: `{"Event": "r:…(mcp.study.tickets.structure)/4092175090843310413", …, "limit": "r:…/<id>", "perk":
   "r:…/4092175090843310425", "eventPerks": "r:…/4092175090843310418", "bundlePerks": "r:…/<id>"}`. The fixture's own
   declarations keep the ids of `../s26/FIXTURE.md`; `Bundle`, `limit`, `size`, `caption` and `bundlePerks` are the
   worker's.
2. `python3 -I probe_console.py refs.json $TMPDIR`, then `mps_mcp_insert_console_command_from_json` (the printed
   path), `mps_mcp_run_console_command`, and `mps_mcp_get_console_history` (`includeResponses: true`, `limit: 1`).

Expected response, exactly:

```
limit=0,5,0 size=0,3 default=true,true caption=alpha,omega,Star,omega target=true ##
```

- `limit=` is a backstage pass set to -3, then 5, and a bundle set to -1.
- `size=` is a new bundle, then the same bundle after three perks were added.
- `default=` is `add new()` without a concept into an event's and into a bundle's `perks`; `true` means the node is an
  `EarlyBird`.
- `caption=`:
  1. empty caption, set to `alpha`;
  2. the caption equals the old perk's name, set to `omega`;
  3. caption changed to `Star`, set to `alpha`;
  4. caption cleared, set to `omega`.
- `target=` is whether the reference points at the last perk set.

Walk discrimination: with `defaultConcreteConcept` removed, the line read `default=false,false`.

A command with no response entry did not compile; read the IDE log (`mps_mcp_read_ide_log`, `minLevel: "WARN"`). When
the refs are right, that is a worker failure: a feature is missing or has another type.
