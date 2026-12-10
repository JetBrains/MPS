# `MigrationTestCase`: Test Migration Scripts

Open this file to test one or more migration scripts (`mps-aspect-migrations`) on sample nodes. A `MigrationTestCase` root (`jetbrains.mps.lang.test`) lives in a `@tests` model of a solution with the `tests` facet, like any other test root (`references/test-model-setup.md`). Checked on MPS 2026.1, unless a line says otherwise, with a two-language, two-script test: written through MCP, outputs generated, a passing and a failing run. The example below is a one-script reduction of it and was not run.

| Role | Type | Cardinality | Meaning |
|---|---|---|---|
| `inputNodes` | `TestNode` | 0..n | the nodes before the upgrade, each in `nodeToCheck` |
| `outputNodes` | `TestNode` | 0..n | the expected nodes after it, same order |
| `migration` | `MigrationReference` | 1..n | `migration` reference → a `MigrationScript` or `PureMigrationScript` root |
| `option` | `MigrationTestOption` | 0..n | `StableIdOption` (`including node id`): the scripts also run on a copy that keeps the input ids, and the test fails if a migrated node's id differs between the two runs, i.e. if the scripts do not keep node ids (from the runtime source, not run) |

## What a run does

1. It copies the input nodes, all together, into a temporary model. References between input nodes point to the copies.
2. It runs `execute` of each listed script, **in the listed order**. Neither versions nor `execute after` are consulted. A script of one language that reads what another language's script writes must come after that script in the list.
3. It compares the result with the outputs **by position**: first the number of nodes, then for each pair the concept, properties, references and children. A reference must point to the matching output node.
4. Only if they match, it calls `check()` of every listed script. A problem it reports fails the test.

## Writing it

1. **Build the languages first.** Write every script of the release first, in every language the test module will use, not only the ones the test lists. Then `MAKE` (`rebuild=true`) and create a test solution that does not use the languages yet (see the trap below).
2. **Insert the root with its inputs**, written as customers' models look *before* the upgrade. A deprecated feature still has a name (`isbn_old`). References between input nodes can be given by name; with several scripts, list them in the order they must run. A neutral example, a script of language `library` that moves `Book.isbn_old` to `Book.isbn`:

   ```json
   {"concept":"jetbrains.mps.lang.test.structure.MigrationTestCase","properties":[{"name":"name","value":"IsbnUpgrade"}],"children":[
    {"role":"inputNodes","nodes":[{"concept":"jetbrains.mps.lang.test.structure.TestNode","children":[{"role":"nodeToCheck","nodes":[
     {"concept":"library.structure.Book","properties":[{"name":"name","value":"Dune"},{"name":"isbn_old","value":"978-0441013593"}]}]}]}]},
    {"role":"migration","nodes":[
     {"concept":"jetbrains.mps.lang.test.structure.MigrationReference","references":[{"role":"migration","target":"<the script root ref>"}]}]}]}
   ```

   The insert adds the used languages, the imports of the scripts' `migration` models and `Default` dependencies on the languages.
3. **Generate the outputs.** Apply `jetbrains.mps.lang.test.intentions.GenerateOutput_Intention` ("Generate Output from Input") with `mps_mcp_apply_intention` on the `MigrationTestCase`. It runs the listed scripts on a copy of the inputs and writes `outputNodes`, with the references pointing to the output nodes. It takes the scripts from the built languages, matched by `fromVersion`, so it is offered only after step 1 and uses stale code after a script change without a `MAKE`. It writes down what the scripts do now, right or wrong. Read the outputs (`print_node` `AGENTIC VIEW`) and compare them with what the upgrade must produce before you keep them. If you type the outputs yourself instead, give their references as node references: an output node usually has the same name as its input, so a name is ambiguous.
4. **Run it.** `MAKE` the test solution, then `mps_mcp_create_run_configuration` with the model, then `execute_run_configuration` (`references/running-tests.md`). A wrong result reads like `Migration result differs from expected: Node: Dune  Different property: isbn = …, expected: 978-0441013593`.

## Trap: an upgrade can migrate the test's own inputs

The input nodes are ordinary instances of the language. A module that starts using a language gets that language's *built* version as its stamp, not the version in the descriptor. The stamp is written the next time MPS updates the module's recorded versions. A module stamped below the new version is migrated by `mps_mcp_run_migrations` `APPLY` like any other. Its inputs then take the new shape, and the test passes without testing anything. This happens to:

- a test module that started using a language before the `MAKE` of the release's **last** script of that language. A test module created between two scripts of one release is migrated by the later one (verified: stamped 2, migrated 2→3);
- a test module that already used the language before the release, for example an existing `@tests` model.

Before an `APPLY`, run `CHECK` with no `modules` scope and look for the test module in `affectedModules` (verified both ways). No MCP tool sets a stamp (`SYNC_VERSION` changes only the language's own version), and editing one marks migrations as applied or pending that are not: do not. If the test module is listed:

- **An existing test module, or any release that deletes an element:** leave it out of the upgrade. Name the modules you upgrade in the `APPLY`'s `modules`; the pre-check is scoped the same way. The test module stays listed as pending, and its inputs keep the old shape (walked). Each new script makes it pending again, so scope every `APPLY` while it holds old-shape inputs, and tell the user not to let MPS's migration prompt migrate it.
- **A new test module in a release that deletes nothing:** you may instead apply first, then write the inputs again in the old shape. That `APPLY` also ran the scripts on `outputNodes`, so check the outputs again too. The module's stamps are current by then, and the `APPLY` does not touch them again. This fails once an element is deleted: the old shape has no name left to write.

To avoid the problem from the start, keep the test in a module that does not use the language until after the `MAKE` of the release's last script.

**A later release deletes an element that old inputs use** (see `references/deleting-deprecated.md` in the `mps-aspect-migrations` skill root after loading that companion skill from the same origin). Keep those inputs: they are what the customers' models still hold. The check now reports each such input node as `… does not belong to the concept …`, and the test still passes, because the scripts read the value by id (walked). Do not rewrite the inputs, and do not run `GenerateOutput` again for the old tests.

## Examples in the MPS repository

- `MigrateTryStatement_Test` in `jetbrains.mps.migrationTest@tests` (`testbench/testsolutions/bl.test`).
- `EncapsulateModelNodeId` in `jetbrains.mps.lang.quotation.test.migrationTest@tests` (`testbench/testsolutions/quotation.test`).
