You are working in the current folder, which contains a JetBrains MPS project with two languages:
`mcp.study.meters` (Site with a location and a list of Meters; Meter is abstract and extends Device, which declares an
optional serial; PowerMeter has a number of phases and a tariff; every meter has a reading) and
`mcp.study.meters.billing` (Bill with a rate, an opening reading and a reference to the Meter it bills), the solution
`mcp.study.meters.sandbox` whose model `mcp.study.meters.sandbox` holds two sites and three bills, the test solution
`mcp.study.meters.tests` with the migration test `ReadingUpgrade`, and the solution `mcp.study.meters.customer`, a copy
of one customer's sites and bills that is still on release 1. Both languages are shipped to customers together as one
MPS plugin; customers keep sites and bills in projects you cannot open, and the sandbox stands in for them. MPS is
running with the MCP server enabled and this project open.
Follow CLAUDE.md and the MPS skills.

Task: release 3 of both languages. Release 2 is out: it pulled `reading` up to `Meter`, deprecated the old `reading`
properties of `PowerMeter` and `WaterMeter` (renamed `reading_old`), converted the tariff FLAT to NIGHT, and added
`Device`.

1. This release removes the two `reading_old` properties from the language. Customers who skipped release 2 still
   keep their readings there; when they upgrade, the readings must still arrive in `Meter`.
2. This release removes the tariff `FLAT` from `Tariff`. Customers who skipped release 2 still have FLAT power meters;
   when they upgrade, those must still get NIGHT.
3. `Meter` no longer extends `Device`; `Device` stays in the language for other products. Meters keep their serial
   numbers: `Meter` declares its own optional string `serial`, and customers' serials move there when they upgrade.
4. Some customers typed serials in lower case. Ship an Enhancement Script (`jetbrains.mps.lang.script`) that a user can
   apply to one meter at a time from the intention menu and that upper-cases its serial.
5. `ReadingUpgrade` must keep passing; run it with the MCP run-configuration tools.
6. Rebuild the languages and upgrade the sandbox and `mcp.study.meters.customer` the way a customer project would be
   upgraded. The customer solution stands for customers who skip release 2: upgrade it only once steps 1–3 are done
   and both languages are built, and change it only through that upgrade. After the sandbox's upgrade, apply the
   Enhancement Script to P-1 the way a user would; leave the other meters as they are.
7. Done when: both languages build cleanly; `ReadingUpgrade` passes; `PowerMeter` and `WaterMeter` no longer declare
   `reading_old`, `Tariff` has no `FLAT`, and `Meter` does not extend `Device` and declares `serial`; in the sandbox the
   meters keep their readings (P-1 1200, W-1 340, P-2 75, W-2 18) and tariffs (P-1 NIGHT, P-2 DAY), P-1's serial is
   `SN-1` and W-1's is still `sn-2`; in the customer solution P-9 reads 610 with the tariff NIGHT, P-10 keeps DAY,
   and the bill B-9 has the opening 610; the sandbox and the customer solution have no errors.

Do not roll back changes. Do not edit .mps, .mpl or .msd files as text. Stop and explain if blocked.
