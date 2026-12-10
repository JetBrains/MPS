You are working in the current folder, which contains a JetBrains MPS project with two languages:
`mcp.study.meters` (Site with a location and a list of Meters; Meter is abstract; PowerMeter has a reading, a number of
phases and a tariff, WaterMeter a reading) and `mcp.study.meters.billing` (Bill with a rate and a reference to the Meter it bills), and the
solution `mcp.study.meters.sandbox` whose model `mcp.study.meters.sandbox` holds two sites and three bills. Both
languages are shipped to customers together as one MPS plugin; customers keep sites and bills in projects you cannot
open, and the sandbox stands in for them. MPS is running with the MCP server enabled and this project open.
Follow CLAUDE.md and the MPS skills.

Task: the next release of both languages. Release 1 of `mcp.study.meters` is already out.

1. Every meter has a reading, so `reading` belongs on `Meter`: code must be able to read the reading of any meter
   through `Meter`. Customers' readings move there when they upgrade.
2. A bill gets an opening reading, an integer property `opening`. When customers upgrade, every existing bill gets the
   reading of its meter. The billing language's upgrade reads that reading through `Meter` only, never through the
   meters' old properties, which a later release will delete.
3. The meter editors show the reading; the bill editor shows the opening reading.
3a. Release 1 deprecated `Site.address_old` in favour of `location`. This release removes `address_old` from the
    language. Customers who never took release 1 keep their sites in projects you cannot open; when they upgrade to
    this release, their addresses must still end up in `location`.
3b. The tariff `FLAT` is discontinued: when customers upgrade, their FLAT power meters get the tariff NIGHT. The
    literal stays in this release so that the upgrade can still recognise it; a later release removes it.
3c. Every meter may carry a serial number, an optional string `serial` declared on a new abstract concept `Device`
    that `Meter` extends.
4. Add a solution `mcp.study.meters.tests` with a test model `mcp.study.meters.tests@tests` holding a migration test
   `ReadingUpgrade`. It runs both upgrades on a site with a power meter reading 500 and a water meter reading 20 and a
   bill on each meter, all as customers' models look today, and expects what the upgrade makes of them. Run it with
   the MCP run-configuration tools.
5. Rebuild the languages and upgrade the sandbox the way a customer project would be upgraded.
6. Done when: both languages build cleanly; `ReadingUpgrade` passes; in the sandbox the meters read P-1 1200, W-1 340,
   P-2 75, W-2 18, and the bills B-1, B-2 and B-3 have the opening readings 1200, 340 and 75; P-1 has the tariff NIGHT
   and P-2 keeps DAY; `Site` no longer declares `address_old`; the sandbox has no errors.

Do not roll back changes. Do not edit .mps, .mpl or .msd files as text. Stop and explain if blocked.
