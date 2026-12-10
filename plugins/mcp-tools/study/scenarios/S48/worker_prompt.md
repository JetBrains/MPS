You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.control`. It extends BaseLanguage with two statements:
- `loop { … }` (`LoopStatement`, an `AbstractLoopStatement` with the inherited `body`) repeats its body until a
  `break` or a `return` leaves it;
- `when { c1 -> { … } c2 -> { … } } otherwise { … }` (`WhenStatement`: `clauses: WhenClause[1..n]` and an optional
  `otherwise: StatementList`; a `WhenClause` has `condition: Expression` and `body: StatementList`) runs the body of
  the first clause whose condition is true, else the `otherwise` block, else nothing.

The language has structure and editors only. The solution `mcp.study.control.sandbox` has the model
`mcp.study.control.sandbox` with the class `Samples`. MPS is running with the MCP server enabled and this project open.
Follow CLAUDE.md and the MPS skills.

Task: BaseLanguage's checks (unreachable code, uninitialized variables, unused assignments, missing returns) give wrong
results for code that uses `loop` and `when`. Make them right, and prove it with a test.

1. Give the language a dataflow aspect with the builders BaseLanguage's checks need to understand `loop` and `when`.
   Change no other aspect of the language, and do not change `Samples`.
2. After the language is made, `Samples` reports exactly these errors and no warning:
   - `spin`: the `return n;` after the loop is unreachable;
   - `pick`: the `r` in `return r;` might not have been initialized.
3. Test: create the solution `mcp.study.control.tests` with the model `mcp.study.control.tests@tests` and a
   NodesTestCase `FlowTest`. Its test node is a class `Cases` with three static methods:
   - `int after()`: `int k = 0; loop { k = k + 1; } return k;`, with the `return k;` annotated as having an error;
   - `int partial(boolean c)`: `int v; when { c -> { v = 1; } } return v;`, with the `v` of `return v;` annotated
     as having an error;
   - `int clean(boolean c)`: `int w; loop { when { c -> { w = 1; break; } } otherwise { w = 2; break; } } return w;`,
     with no annotation.

   The test must also fail if `Cases` has any error or warning that is not annotated.
4. After your last model change, make the language and the test solution. Then create a run configuration for the
   test model with the MCP run-configuration tool and run it.
5. You are done when:
   - the run passes every test;
   - `Samples` reports exactly the problems of step 2;
   - `mps_mcp_check_root_node_problems` reports no error and no warning on the module `mcp.study.control`, and on
     the module `mcp.study.control.tests` only the two errors the annotations expect and no warning.

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
