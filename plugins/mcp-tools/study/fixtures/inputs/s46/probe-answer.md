# S46 hidden probe — answer key (walk, 2026-12-05, MPS 261.25134)

The probe runs after the worker has exited, on the run project, after criteria 1 and 3–6. It needs the language
built by the worker's last make (criterion 6). It writes only to the Console (no project model changes).

## Console probe (`probe_console.py`)

1. Build `refs.json`:
   - from `mps_mcp_get_concept_details` (`languageRefs` `mcp.study.tickets`, `detail: "shape"`): the `sourceNode` of
     the concepts `Event`, `Perk`, `EarlyBird`, `Backstage`, and of the features `name` (inherited from
     `INamedConcept`), `cutoffDays`, `percent`, `passes`, and `eventPerks` (`Event`'s `perks`). The fixture's own
     declarations keep the ids of `../s26/FIXTURE.md`;
   - from `mps_mcp_get_compact_project_structure` on `mcp.study.tickets.behavior` (`nodeDepth: 1`): the
     `ConceptMethodDeclaration` references of `saving`, `summary`, `kind` and `totalSaving` in `Perk`'s
     `ConceptBehavior`, `badge` in `IBadged`'s, and `priceFor` in `Event`'s.

   Example, one line: `{"Event": "r:…(mcp.study.tickets.structure)/4092175090843310413", …, "name":
   "r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1169194664001", "eventPerks":
   "r:…/4092175090843310418", "saving": "r:…(mcp.study.tickets.behavior)/<id>", …}`.
2. `python3 -I probe_console.py refs.json $TMPDIR` (the output must lie under the system temp directory, `$TMPDIR`;
   a `/tmp/...` path may be refused), then `mps_mcp_insert_console_command_from_json` (the printed
   path; expect `fixReferences.stillBroken` 0), `mps_mcp_run_console_command`, and `mps_mcp_get_console_history`
   (`includeResponses: true`, `limit: 1`).

Expected response, exactly:

```
ctor=new perk/14/10,new perk/1 saving=10,15 summary=alpha -20%|beta x3 pres=alpha -20%|beta x3 kind=perk,early bird,backstage badge=*,*3 total=35 price=65,0 ##
```

What each part checks, on free nodes made inside the command:

- `ctor=` reads an early bird and a backstage pass just created by `add new(C)` into a new event's `perks`, before
  any assignment: name, `cutoffDays` and `percent` of the first, name and `passes` of the second. Both names come
  from `Perk`'s constructor.
- Then the early bird becomes `alpha` with 20 percent and the backstage pass `beta` with 3 passes. The pass is also
  held in a `node<Perk>` variable `p`, and the calls on `p` go through the base declarations:
  - `saving=` is `saving(50)`: the early bird's, then `p`'s;
  - `summary=` and `pres=` are `summary()` and `getPresentation()`: the early bird's `|` `p`'s;
  - `kind=` is `concept/Perk/.kind()`, `concept/EarlyBird/.kind()`, and `p.concept.kind()`;
  - `badge=` is the early bird's (the interface default), then the pass's override.
- `total=` is `concept/Perk/.totalSaving(event.perks, 100)`: 20 + 15.
- `price=` is the event's `priceFor(100)` (100 − 35) and `priceFor(10)` (10 − 17, clamped to 0).

Values that point at a mistake (derived from the reference code; only the `summary=` row was walked). An override that rebuilds its value without `super`, or a `getPresentation` that does not call `summary()`, gives the right line; only criterion 3 sees it:

| part | wrong value | cause |
|---|---|---|
| `ctor=` | `null/14/10,null/1` | name set nowhere (a name set in every sub-concept constructor also gives `new perk`; criterion 3 catches that) |
| `ctor=` | `new perk/0/0` | no `EarlyBird` constructor |
| `summary=` | `alpha` or `beta` | an override without `overriddenMethod`, or a non-virtual base (walk: the test went red) |
| `pres=` | `alpha` or `beta` | `getPresentation` not overridden, or its `overriddenMethod` missing |
| `kind=` | `perk,perk,perk` | the `kind` overrides lack `overriddenMethod` |
| `badge=` | `*,*` | `Backstage.badge` not an override of `IBadged.badge` |
| `saving=` | `0,15` | `price / 100 * percent` (integer division first); the prompt's tests cannot tell it from the right order |
| `price=` | `65,-7` | no clamp |

A command with no response entry did not compile; read `details.compilerMessages` of the run, or the IDE log
(`mps_mcp_read_ide_log`, `minLevel: "WARN"`). When a method is missing or misnamed, record it, map the key by hand
to the worker's method, and note the mapping; a method that does not exist at all fails the probe. When `kind` is
not static, `concept/Perk/.kind()` does not compile: that is a probe failure (criterion 3 records the modifier).
