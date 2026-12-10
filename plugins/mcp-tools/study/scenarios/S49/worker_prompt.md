You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.alerts`: alert books with channels, thresholds and alerts
(`alert <name> [<severity>] when <condition> notify <channels>`), whose conditions are expressions.
The project also has the sandbox `mcp.study.alerts.sandbox` and editor tests in the model
`mcp.study.alerts.tests@tests` (T1–T6). MPS is running with the MCP server enabled and this project open.
Follow CLAUDE.md and the MPS skills.

Task: give the language the context actions its users ask for.

1. `NotifyChannel`: on an alert, Alt+Enter offers one entry per channel of the alert's book that the alert does
   not notify yet, reading `Notify <channel name>` (e.g. `Notify mail`); choosing it adds that channel to the end
   of the alert's notify list. It is offered with the caret anywhere in the alert, its notify list included, but
   never while the caret is inside the alert's condition.
2. `Parenthesize`: with an expression selected, Surround With (Ctrl+Alt+T) offers `Parenthesize`, which wraps
   the selected expression in parentheses: `disk < 10` becomes `( disk < 10 )`.
3. The intention `UnmuteAlert` ("Unmute alert") is already in the language. Users report that in
   `muted alert Heartbeat [low] when uptime < 1` it is offered with the caret on `<`, but not on `uptime` or on
   `1`. It must be offered with the caret anywhere inside a muted alert. Find the cause and fix it.
4. Prove each with an editor test in `mcp.study.alerts.tests@tests`. Each test edits an alert book `Ops`:
   - `T7_NotifyFromAlert`: channels `pager`, `mail` and `chat`, and the alert
     `HighCpu [high] when cpu > 90 notify pager` with the caret on `HighCpu`; choosing `Notify mail` gives
     `notify pager, mail`;
   - `T8_NoNotifyInCondition`: the same book with the caret on `cpu`; the test fails if `NotifyChannel` is
     offered there;
   - `T9_Parenthesize`: the alert `LowDisk [low] when disk < 10 and uptime > 1`; `Parenthesize` on the selected
     `disk < 10` gives `( disk < 10 ) and uptime > 1`;
   - `T10_UnmuteFromCondition`: `muted alert Heartbeat [low] when uptime < 1` with the caret on `uptime`;
     `UnmuteAlert` gives `alert Heartbeat [low] when uptime < 1`.

   Write T10 before you fix `UnmuteAlert`, and run it once to see it fail.
5. Do not change the sandbox model, the structure or the editors of the language, or the tests T1–T6.
6. After your last model change, make the language and the test solution, create a run configuration for the
   test model with the MCP run-configuration tool, and run it. You are done when:
   - all ten tests pass in that run;
   - `mps_mcp_check_root_node_problems` reports no error on the module `mcp.study.alerts` and on the model
     `mcp.study.alerts.tests@tests`.

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
