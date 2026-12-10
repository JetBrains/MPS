You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.calc`, a small calculation language. A `sheet` holds entries `name = value` or
`name : Type = value`. Values are integer, decimal and hour literals (`3`, `2.5`, `8h`), `true` and `false`,
references to other entries, `a + b`, `a * b`, `a < b`, `a == b`, `v as T` and list literals `[a, b]`; the types are
`Int`, `Dec`, `Bool`, `Hours`, `Price` and `List<T>`. The language has a working type system for these: the numbers are
`Int` and `Dec`, `Hours` is not a number, and `Int` is accepted where a `Dec` is required. Six concepts were added
since: ranges `1 .. 5` of type `Range`, which the fixture rule `Range_extends_List` makes a subtype of `List<Int>`, and
the functions `sum(xs)`, `avg(xs)`, `round(v)` and `abs(v)`, which have no typing rules yet. The solution
`mcp.study.calc.sandbox` has the model `mcp.study.calc.sandbox` with the sheet `Budget`. MPS is running with the MCP
server enabled and this project open. Follow CLAUDE.md and the MPS skills.

Task: give the four functions types with the typesystem's own mechanisms. Change no editor, behavior or constraints
model, add or remove no concept, change no concept's properties, children, references or alias, and do not change
`typeof_RangeLiteral`, `Range_extends_List`, `typeof_CastExpr` or `Budget`.

1. `sum(xs)` and `avg(xs)` take a list of numbers or a list of hours: any value whose type is such a list, also
   through subtyping (`days`). `sum` has the element type (`sum(days)` is `Int`, `sum(prices)` `Dec`, `sum(shifts)`
   `Hours`); `avg` is `Hours` for a list of hours and `Dec` otherwise (`avg(days)` is `Dec`). Anything else is the
   error `sum needs a list of numbers or hours, got <type>` (`avg needs a list of numbers or hours, got <type>` for
   `avg`) on the call, which then has no type. Both rules use **one helper class in the typesystem model** that finds
   the list type of the argument's type with **`coerce`**; no rule and no helper names `Range`.
2. Make `Int`'s subtyping to `Dec` **weak**: everything that accepts an `Int` where a `Dec` is required today still
   does. `round(v)` is `Int` and requires a value that is a `Dec` itself: check its argument with a **strong
   inequation that only checks**, never infers a type for it, so `round(count)` is the type system's own error
   `type Int is not a strong subtype of Dec` on the argument.
3. `abs(v)` has the type of `v`; `v` must be a number or hours, tested against the **union type `join(Dec | Hours)`**;
   otherwise the error `abs needs a number or hours, got <type>` on the argument.
4. The entry errors (`'x' is declared … but its value is …`) **highlight only the entry's name**, not the whole
   entry; they stay reported on the entry and keep their quick fix.
5. You are done when:
   - the language makes after your last change;
   - `mps_mcp_check_root_node_problems` reports no error and no warning on the module `mcp.study.calc`;
   - `Budget` reports exactly eight errors and no warning: `label` and `ratio` (entry errors, on the name), the `+`
     of `bad`, the `+` of `late` and the one within `odd` (as today), `whole` (`type Int is not a strong subtype of
     Dec`), `flag` (`abs needs a number or hours, got Bool`) and `noList` (`sum needs a list of numbers or hours, got
     Int`).

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
