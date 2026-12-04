You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.tickets`: `Event` (root; name, `perks: Perk[0..n]`, `highlight: PerkRef[0..1]`), the abstract `Perk`
(name), `EarlyBird` (a `Perk`; integers `cutoffDays` and `percent`), `Backstage` (a `Perk`; integer `passes`) and
`PerkRef` (a mandatory reference `perk` to a `Perk`). The language has editors, and its constraints, behavior and
typesystem models are empty. The solution `mcp.study.tickets.sandbox` has the model `mcp.study.tickets.sandbox` with
the events `Spring Gala` and `Summer Fest`. MPS is running with the MCP server enabled and this project open. Follow
CLAUDE.md and the MPS skills.

Task: give the language rules, and prove each rule with a test.

1. Extend the structure:
   a. A constrained data type `GateCode` that accepts one capital letter followed by one or two digits (`B7`, `C12`).
      `Backstage` gets a property `gate` of that type.
   b. An interface concept `ILimited` with an integer property `limit`. `Backstage` implements it.
   c. A concept `Bundle` (alias `bundle`): a `Perk` that implements `ILimited`, with the children `perks: Perk[0..n]`
      and an integer property `size`. Give it an editor.
   d. `Event` gets a boolean property `free`, and `PerkRef` a string property `caption`.
2. Add these rules:
   a. A backstage pass may only be a direct perk of an event, never inside a bundle: a `can be child` rule of
      `Backstage`.
   b. A bundle may not directly hold another bundle: a `can be parent` rule of `Bundle`.
   c. A free event may not contain an early bird at any depth, inside bundles too: a `can be ancestor` rule of
      `Event`.
   d. An event may not be a root of a model whose name ends with `.archive`: a `can be root` rule of `Event`.
   e. A `limit` below 0 is stored as 0, on every concept that implements `ILimited`: one property setter, written
      once, on `ILimited`.
   f. A bundle's `size` always reads as the number of perks directly in that bundle. It is not stored and cannot be
      set: a property getter and no setter.
   g. A `Perk` that is created without naming a concrete concept, for example by smodel `add new()` with no concept
      into a `perks` list, is an `EarlyBird`: a default concrete concept of `Perk`.
   h. A highlight may only point at a perk of its own event, including the perks inside that event's bundles. The
      scope belongs to `Event`: `Event` provides it as a `ScopeProvider` in its behavior, and the `perk` reference
      of `PerkRef` takes it as an inherited scope. For any other kind of target, `getScope` leaves the scope to the
      event's ancestors (`parent scope`). Do not write a scope function on `PerkRef`.
   i. When a highlight's `perk` is set, its `caption` becomes the new perk's name if the caption is empty or still
      equals the previous perk's name. A caption that differs from both stays: a referent set handler on `perk`.
3. Samples:
   - In `Summer Fest`, add a bundle `duo` with limit 2 that holds an early bird `pair` (7 days, 20 percent), and point
     the highlight of `Summer Fest` at `pair`, with the caption `pair`.
   - In the solution `mcp.study.tickets.sandbox`, create the model `mcp.study.tickets.sandbox.archive` with one event
     root `Old Gala` that has no perks. Rule d must report it.
   - In the model `mcp.study.tickets.sandbox`, add an event `Winter Fest` with a backstage pass `crew` and a
     highlight that points at `crew`. Write `crew`'s `limit` as -5 and leave the highlight's caption empty: rules e
     and i must store 0 and `crew`, so write this event after the language is made, and do not write those two values
     yourself.
   - Leave `Spring Gala` as it is.
4. Tests: create the solution `mcp.study.tickets.tests` with the model `mcp.study.tickets.tests@tests` and a
   NodesTestCase `RulesTest`:
   - For each of rules a, b and c, and for `GateCode`: one test node whose event breaks only that rule, with a
     `has error` on the node that reports the error.
   - For rule h: a test node with an event that has a direct early bird, a bundle holding an early bird, and a
     backstage pass, whose highlight carries a scope test listing exactly the perks it may point at. Add a second test
     node with an event that has perks of its own.
   - Test methods for e, f, g and i, each creating the nodes it needs. Assert exactly these values:
     - e: a backstage pass and a bundle, each with `limit` set to -3, read 0; set to 4, they read 4.
     - f: a new bundle has `size` 0. After two perks are added, it has `size` 2.
     - g: `add new()` with no concept into a new event's `perks` gives an `EarlyBird`.
     - i: a highlight with an empty caption that is set to perk `a` has the caption `a`. Set to perk `w`, it has
       `w`. With the caption changed to `Star` and the perk set back to `a`, it keeps `Star`. The reference then
       points at `a`.
5. After your last model change, make the language and the test solution. Then create a run configuration for the
   test model with the MCP run-configuration tool and run it.
6. You are done when:
   - the run passes every test;
   - `mps_mcp_check_root_node_problems` reports:
     - no errors on the module `mcp.study.tickets` and on the model `mcp.study.tickets.sandbox`;
     - on `mcp.study.tickets.sandbox.archive`, exactly one error, rule d's, on `Old Gala`;
     - on `mcp.study.tickets.tests@tests`, no errors except those that a `has error` expects;
   - `Winter Fest` stores `limit` 0 on `crew` and the caption `crew` on its highlight;
   - `Spring Gala` is unchanged.

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
