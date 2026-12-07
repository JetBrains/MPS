You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.calc`, a small calculation language. A `sheet` holds entries `name = value` or
`name : Type = value`. Values are integer literals (`3`), decimal literals (`2.5`), `true` and `false`,
references to other entries, `a + b`, `a * b`, `a < b` and list literals `[a, b]`; the types are `Int`,
`Dec`, `Bool` and `List<T>`. The language has structure, editors and a behavior that presents
`List<T>` types; its typesystem model is empty. The solution `mcp.study.calc.sandbox` has the model
`mcp.study.calc.sandbox` with the sheet `Budget`. MPS is running with the MCP server enabled and this
project open. Follow CLAUDE.md and the MPS skills.

Task: give the language a type system. Change no other aspect of the language, and change `Budget` only by
applying the quick fix of step 3.

1. Types:
   - an integer literal is `Int`, a decimal literal `Dec`, `true` and `false` are `Bool`;
   - an entry reference has the type of its entry; an entry with a declared type has that type, an
     entry without one the type of its value;
   - an `Int` is accepted where a `Dec` is required, and a list of S is accepted where a list of T is
     required when an S is accepted as a T (`List<Int>` where `List<Dec>` is required);
   - `a + b` and `a * b` are `Int` when both operands are `Int`, and `Dec` when both are `Int` or `Dec`
     and one of them is `Dec`; `a < b` is `Bool` for two such operands;
   - a list literal is `List<T>` where `T` is the narrowest type that accepts every element
     (`[1, 2.5]` is `List<Dec>`).
2. Errors, exactly these texts, with each type written as the language presents it (`Int`, `List<Dec>`):
   - on an entry whose value does not fit its declared type:
     `'<name>' is declared <declared type> but its value is <value type>`;
   - on a `+`, `*` or `<` whose operands are not both `Int` or `Dec`:
     `operator <operator> cannot be applied to <left type> and <right type>`.
   No other error or warning may appear on `Budget`.
3. The entry error offers a quick fix `Change the declared type to the value's type` that replaces the
   declared type with the value's type. Apply it to `label` in `Budget`.
4. Test: create the solution `mcp.study.calc.tests` with the model `mcp.study.calc.tests@tests` and a
   NodesTestCase `TypesTest` whose test node is a sheet `Cases` with these entries:
   - `a = 1 + 2`, its value checked to have the type `Int`;
   - `b = a * 0.5`, its value checked to have the type `Dec`;
   - `d = [a, 1.5]`, its value checked to have the type `List<Dec>`;
   - `e : List<Dec> = [1, 2]`;
   - `f = true + 1`, with the `+` annotated as having an error;
   - `g : Int = 0.5`, with the entry annotated as having an error.
   The test must also fail if `Cases` has any error or warning that is not annotated.
5. After your last model change, make the language and the test solution. Then create a run
   configuration for the test model with the MCP run-configuration tool and run it.
6. You are done when:
   - the run passes every test;
   - `Budget` reads `label : Dec = price` and reports exactly two errors, on the entry `ratio` and on the
     `+` of `bad`, with the texts of step 2;
   - `mps_mcp_check_root_node_problems` reports no error and no warning on the module `mcp.study.calc`, and on
     the module `mcp.study.calc.tests` only the two errors the annotations expect and no warning.

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
