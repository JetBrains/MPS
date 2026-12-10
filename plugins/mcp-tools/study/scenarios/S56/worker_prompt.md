You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.calc`, a small calculation language. A `sheet` holds entries `name = value` or
`name : Type = value`. Values are integer literals (`3`), decimal literals (`2.5`), `true` and `false`,
references to other entries, `a + b`, `a * b`, `a < b` and list literals `[a, b]`; the types are `Int`,
`Dec`, `Bool` and `List<T>`. The language has a working type system for these. Five concepts were added
since and have no typing rules yet: hour literals (`8h`), the type `Hours`, comparisons `a == b`, the
type `Price`, and casts `v as T` (typed `T` by the existing rule `typeof_CastExpr`). The solution
`mcp.study.calc.sandbox` has the model `mcp.study.calc.sandbox` with the sheet `Budget`, whose new
entries report errors and warnings for now. MPS is running with the MCP server enabled and this project
open. Follow CLAUDE.md and the MPS skills.

Task: extend the type system to the new concepts with the typesystem's own mechanisms. Change no other
aspect of the language, do not change `typeof_CastExpr`, and do not change `Budget`.

1. Operators. The numbers are `Int` and `Dec`. `+`, `*` and `<` take their result types from
   **overloaded operation rules**, not from conditions in inference rules; `==` does not:
   - `Int + Int` and `Int * Int` are `Int`; `+` and `*` on any other pair of numbers are `Dec`;
   - `Hours + Hours` is `Hours`; `Hours * n` and `n * Hours` are `Hours` for a number `n`;
   - `a < b` is `Bool` for two numbers or for two `Hours`.
   Every other operand pair is the error `operator <operator> cannot be applied to <left type> and
   <right type>`, as today. No operator may report a warning.
2. `8h` is `Hours`. `Hours` is not a number: `x : Dec = 1h` is an error with the existing entry text
   `'x' is declared Dec but its value is Hours`, which keeps its quick fix.
3. `a == b` is `Bool`. Its operand types must be **comparable**, otherwise the error
   `type <left type> is not comparable with <right type>`. Make `Hours` comparable with every number
   (`8h == 8`, `0.5 == 1h`) with a **comparison rule**, without making it a subtype or supertype of
   one. Bool compares with Bool; two lists compare when one is accepted where the other is required
   (`[1] == [2.5]`).
4. `Price` is another name for `Dec`, by a **substitute type rule**: anything typed by a `Price` type
   node has the type `Dec` (`wage`, `tip`, and an entry referring to them), `p : Price = 2` is fine, and
   `q : Price = true` is the entry error `'q' is declared Price but its value is Bool`, with its quick
   fix. `Price` adds no subtyping. It is used only as an entry's declared type or a cast's type, never
   inside `List<…>`.
5. You are done when:
   - the language makes after your last typesystem change;
   - `mps_mcp_check_root_node_problems` reports no error and no warning on the module `mcp.study.calc`;
   - `Budget` reports exactly five errors and no warning: `label` and `ratio` (entry errors), the `+`
     of `bad` (`operator + cannot be applied to Bool and Int`), the `+` of `late`
     (`operator + cannot be applied to Hours and Int`), and one within `odd`
     (`type Bool is not comparable with Int`).

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
