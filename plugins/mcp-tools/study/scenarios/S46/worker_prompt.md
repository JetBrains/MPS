You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.tickets`: `Event` (root; name, `perks: Perk[0..n]`, `highlight: PerkRef[0..1]`), the abstract `Perk`
(name), `EarlyBird` (a `Perk`; integers `cutoffDays` and `percent`), `Backstage` (a `Perk`; integer `passes`) and
`PerkRef` (a mandatory reference `perk` to a `Perk`). The language has editors, and its behavior, constraints and
typesystem models are empty. The solution `mcp.study.tickets.sandbox` has the model `mcp.study.tickets.sandbox` with
the events `Spring Gala` and `Summer Fest`. MPS is running with the MCP server enabled and this project open. Follow
CLAUDE.md and the MPS skills.

Task: give the perks behavior, and prove it with tests.

1. Add an interface concept `IBadged` with no properties. `EarlyBird` and `Backstage` implement it.
2. Add these behavior methods and constructors:
   a. `Perk`: `int saving(int price)`, abstract. An early bird saves `price * percent / 100` (integer division), a
      backstage pass `passes * 5`.
   b. `Perk`: `string summary()`, virtual, returns the perk's name. `EarlyBird` overrides it with the inherited
      summary followed by ` -<percent>%`, and `Backstage` with the inherited summary followed by ` x<passes>`. Both
      get the inherited part with a `super` call: `early30 -15%`, `vip x2`.
   c. `Perk`: `string kind()`, virtual static (called on a concept, not on a node), returns `perk`. `EarlyBird`
      overrides it with `early bird`, `Backstage` with `backstage`.
   d. `Perk`: `int totalSaving(sequence<node<Perk>> perks, int price)`, static: the sum of the perks' savings at that
      price.
   e. `Event`: `int priceFor(int price)`, a plain (non-virtual) method: the price minus `Perk`'s `totalSaving` of the
      event's perks, but never below 0.
   f. `IBadged`: `string badge()`, virtual, with a default body that returns `*`. `EarlyBird` keeps the default.
      `Backstage` overrides it with the interface's badge followed by its passes (`*2`), calling `IBadged`'s
      implementation through `super<IBadged>`.
   g. `getPresentation()` of `BaseConcept` is overridden once, on `Perk`, and returns the perk's `summary()`.
   h. Constructors: every new perk is named `new perk`, set once in `Perk`'s constructor. A new early bird has
      `cutoffDays` 14 and `percent` 10, and a new backstage pass has `passes` 1, each set in its own concept's
      constructor.
3. Samples: in `Summer Fest`, add an early bird named `late` and a backstage pass with no name. Write no other value
   of these two perks: the constructors must supply them, so add them after the language is made. Leave
   `Spring Gala` as it is.
4. Tests: create the solution `mcp.study.tickets.tests` with the model `mcp.study.tickets.tests@tests` and a
   NodesTestCase `PerksTest`. Its test methods assert exactly these values, for an event `Gala` that holds an early
   bird `e15` (30 days, 15 percent), a backstage pass `vip` (2 passes) and an early bird `e5` (7 days, 5 percent):
   - `saving(200)`: 30 for `e15`, 10 for `vip`;
   - `summary()`: `e15 -15%` and `vip x2`, and `getPresentation()` gives the same two strings;
   - `kind()`: `perk` on the concept `Perk`, `early bird` on the concept `EarlyBird`, and `backstage` on the concept
     of `vip` read through a variable of type `node<Perk>`;
   - `badge()`: `*` for `e15`, `*2` for `vip`;
   - `priceFor`: 150 at 200, and 0 at 10, for `Gala`;
   - constructors: a new early bird is named `new perk` and has 14 days and 10 percent; a new backstage pass is named
     `new perk` and has 1 pass.
5. After your last model change, make the language and the test solution. Then create a run configuration for the
   test model with the MCP run-configuration tool and run it.
6. You are done when:
   - the run passes every test;
   - `mps_mcp_check_root_node_problems` reports no errors on the modules `mcp.study.tickets` and
     `mcp.study.tickets.tests` and on the model `mcp.study.tickets.sandbox`;
   - in `Summer Fest`, `late` stores 14 days and 10 percent, and the new backstage pass stores the name `new perk`
     and 1 pass;
   - `Spring Gala` is unchanged.

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
