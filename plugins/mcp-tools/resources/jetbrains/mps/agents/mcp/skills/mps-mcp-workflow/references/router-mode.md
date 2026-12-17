# Calling MPS tools through `execute_tool` (router mode)

Some MCP sessions list `execute_tool` and no `mps_mcp_*` tool other than `mps_mcp_list_tools`. The IDE's MCP server then runs in router mode: it hides the individual tools and dispatches them through `execute_tool`. The MPS tools are available. Call `mps_mcp_list_tools` first: it is listed directly, or call it as `execute_tool(command="mps_mcp_list_tools")`. It says how this session reaches the MPS tools, lists them and gives each tool's parameters. Do not ask the user to start MPS, do not call `enable_mcp` to look for another MPS server, and do not fall back to reading `.mps` files. If the session lists neither `mps_mcp_*` tools nor `execute_tool`, a host filtered the tools: restore the whole IDE server (Junie: `enable_mcp` on `jetbrains_air_ide`) or ask the user.

## When this applies

- **JetBrains Air in MPS.** Air connects the agent to the MPS that hosts the session through a server named `jetbrains_air_ide`. Use the `execute_tool` of that server. Your client can show it with a prefix, for example `mcp__jetbrains_air_ide__execute_tool`, or without any prefix. An `execute_tool` of another server, for example of an IntelliJ IDEA instance, reaches a different IDE and does not know the MPS tools.
- **Any other client** connected to the MPS MCP server while its tool settings make the MPS tools router-only.

An IntelliJ IDEA or other non-MPS IDE also offers an `execute_tool`, which knows no MPS tool. Use the `execute_tool` of the server that lists `mps_mcp_list_tools`. If no server lists it, call `mps_mcp_list_open_projects` through the router first: a `Tool 'mps_mcp_list_open_projects' not found` answer means that this router does not reach MPS, while a working answer from a router without `mps_mcp_list_tools` means an older MPS plugin.

When the session lists the other `mps_mcp_*` tools directly, call them directly and ignore this file.

## Call syntax

`execute_tool` takes `command`: the tool name, followed by one `--<parameter> <value>` pair per argument. Its only other argument is `projectPath` (see "Project selection").

```text
execute_tool(command="mps_mcp_list_open_projects")
execute_tool(command="mps_mcp_print_node --nodeReference 'r:0d7f9b2a-5c1e-4c0b-9a57-1f2e3d4c5b6a(my.model)/4611686018427387905' --format 'AGENTIC VIEW' --nodeDepth 2")
```

- The tool name is the plain name, such as `mps_mcp_print_node`, without a client prefix.
- Every parameter is a flag followed by exactly one value. A flag without a value is an error, also for a boolean: write `--deep true`.
- The router converts each value by the type in the tool's schema:
  - Boolean: write exactly `true` or `false`. Any other text becomes `false` without an error.
  - Number: write a plain number.
  - Array, such as `properties` of `mps_mcp_update_node`: the router parses the JSON itself and rejects text that is not a JSON array.
  - Any other parameter, including the JSON parameters of MPS tools such as `parameters` or `childJson`: the router passes the text, and the MPS tool reads the JSON from it.
- Omit an optional parameter instead of passing an empty value.

## Quoting

The router splits `command` at white space, as a shell does, and supports double and single quotes. Use these rules:

1. Put a value that contains white space, quotes or JSON in single quotes: `--format 'AGENTIC VIEW'`.
2. Put JSON in single quotes. Double quotes and backslash escapes inside it stay as they are: `--parameters '{"conceptRef":"jetbrains.mps.baseLanguage.structure.ClassConcept","detail":"count"}'`.
3. Write a single quote inside a single-quoted value as `\'`: `--properties '[["r:…/123","name","Bob\'s rule"]]'`.
4. Do not escape anything else. The router drops a backslash only when the quote character that encloses the value follows it, so `\"` inside a single-quoted value stays as it is.
5. Do not end a single-quoted value with a backslash: the backslash escapes the closing quote. Write such a value, for example a Windows folder, without the trailing backslash.

For a large blueprint, write the JSON to a file under `$TMPDIR` and pass the absolute path, where the tool accepts a file path (for example `childJson` of `mps_mcp_update_node`). A path also avoids most quoting problems.

## Project selection

The platform resolves the target project from the arguments of `execute_tool`, not from `command`.

- If the schema of `execute_tool` lists `projectPath`, pass the open MPS project's base directory there on every call, next to `command`: `execute_tool(command="mps_mcp_list_open_projects", projectPath="/path/to/project")`. Use a path at or inside the project, never an ancestor such as the repository root. If you do not know it yet, pass the session's working directory; a rejection lists the open projects, so take the path from it and reuse it for the session.
- If the schema does not list `projectPath`, the session supplies a default project, for example the one JetBrains Air started it for. Pass nothing, unless a tool result names another open project or the user targets one; then pass that path as `projectPath` next to `command` anyway: the platform of an MCP session reads it there even when the schema does not list it.
- Never put `--projectPath` inside `command`. The platform does not apply it there, and the MPS tools reject a value that differs from the one next to `command`.

## Finding the parameters

`execute_tool` shows no schema of the tools it dispatches. Get the parameter names from these sources, in this order:

1. `mps_mcp_list_tools`: without arguments it lists every MPS tool this session reaches, with a one-line summary; with `--tool <name>` it gives that tool's parameters (type, required flag, description) and its full description. Ask only for the tools you call.
2. `references/mcp-tools-index.md`, which lists every tool with its operations and main parameters. Use it when `mps_mcp_list_tools` is not found (an MPS plugin older than this catalog).
3. The error of a call with a wrong or missing parameter. An MPS tool names the parameter, suggests the nearest accepted name and lists the accepted ones. Correct the call once from that message; do not guess again.

The operation-specific keys inside JSON parameters such as `parameters` are the same as for a direct call. The skills that document them apply unchanged.

## Results and errors

- A successful call returns the MPS tool's result unchanged: the usual JSON envelope with `ok`, `data`, `warnings` and `error`.
- `Tool '<name>' not found` has three causes. The name is wrong: check the spelling against the tool list (sources 1 and 2 above). The router belongs to an IDE without MPS: see "When this applies". The user disabled the tool in the IDE settings: if the name is right and other MPS tools work, tell the user that the tool is disabled.
- `Invalid argument format`, `Parameter '<name>' requires a value` and `Parameter '<name>' expects a JSON array` come from the router itself. Fix the quoting, the flag syntax or the JSON.
- `Unknown parameter in '<tool>': 'command'` means that the installed MCP tools plugin is older than the router support of the MPS tools. Tell the user to update MPS or the Projectional Agent Toolkit plugin.

## Worked examples

Each block is the text of `command`, as the tool receives it. Your client encodes it as a JSON string: it writes each double quote as `\"` and each backslash as `\\`, so a `\'` of the command becomes `\\'` in the encoded call. That encoding is not part of the command.

Count the class declarations in one model:

```text
mps_mcp_query_nodes --operation FIND_INSTANCES --parameters '{"conceptRef":"jetbrains.mps.baseLanguage.structure.ClassConcept","scope":"models","models":"my.model","detail":"count"}'
```

Set two properties in one call:

```text
mps_mcp_update_node --operation SET --kind PROPERTY --properties '[["r:…/123","name","Salary"],["r:…/456","name","Bonus"]]'
```

Check a root after an edit:

```text
mps_mcp_check_root_node_problems --nodeReference 'r:…/123'
```
