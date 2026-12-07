# Inference Rules (`InferenceRule`)

`InferenceRule` binds a concept to a body that states equations/inequations over type variables.

## Key fields

- `applicableNode` — parameter like `classDecl:ClassDeclaration`; visible inside the body
- `overrides` — if true, rules of the node's superconcepts do not apply to it. Without it **every** rule applicable to a superconcept fires as well: a rule on an abstract `Statement` that reports `unreachable` still reports on a `ReturnStatement` that has its own rule, next to whatever that rule adds
- `body` — uses the operators in the next table

## Operator vocabulary

| Syntax | Meaning |
|---|---|
| `typeof(node) :==: expr` | Equation — `typeof(node)` must equal `expr` |
| `infer typeof(node) :<=: expr` | Upper bound (`CreateLessThanInequationStatement`, `checkOnly=false`): bounds a type variable while solving, and reports an error when it fails |
| `infer typeof(node) :>=: expr` | Lower bound; several of them on one variable give the join (least common supertype) |
| `check(typeof(node) :<=: expr)` | The same statement with `checkOnly=true`: tested only once both sides are concrete and, in normal checking, never bounds a variable; also reports an error |
| `:<<=:` / `:>>=:` | Strong (non-weak) inequation: subtyping rules marked weak are not used; violated, it reports `type <A> is not a strong subtype of <B>` (`references/join-coerce-strong.md`) |
| `typeof(a) :~: typeof(b)` | Comparable (`CreateComparableEquationStatement`; `:~~:` strong): holds when one type is a subtype of the other or a `ComparisonRule` returns true for the pair (`references/lattice-rules.md`); the default message is `type <A> is not comparable with <B>`, an `errorString` child replaces it |
| `info(...)` / `warning(...)` / `error(... -> { ... });` | Report messages attached to `node` |
| `typeof(x)` | Current type variable/term of `x` |
| `new node<T>() { ... }` | Construct a type-node (types are just nodes of "type" concepts) |
| `var elementType;` | Declare a free type variable (`TypeVarDeclaration`, a statement); refer to it with `TypeVarReference` |

An inequation has no "soft" form: `infer` and `check` both report a violation. The default message reads `type <sub> is not a subtype of <super>`, on the node of the left `typeof` term; the statement's `errorString` child replaces the text (it runs before solving, so a `typeof(x)` inside it can print a type variable's name such as `d3`; against a `join` it is normally lost, with the quick fixes, `references/join-coerce-strong.md`) and `nodeToCheck` the node, and its `helginsIntention` children attach quick fixes to that error (`references/quick-fixes.md`). A model node used as a type (`typeof(param) :==: param.type`) needs no copy. Rules can be partial — multiple rules collectively constrain a node, and a rule on an abstract concept applies to all its sub-concepts.

### A fit check that names the types (`when concrete` + `isSubtype`)

To report one error of your own wording when a value does not fit, test the concrete type instead of stating the inequation, so the engine's default message does not appear as well. An argument of a call must fit its parameter:

```
rule typeof_Arg {
  applicable for concept = Arg as arg
  do {
    when concrete (typeof(arg.value) as at) {
      if (!isSubtype(at :< arg.param.type)) {
        error "argument " + arg.param.name + " needs " + arg.param.type.getPresentation() + ", got " + at.getPresentation() -> arg.value;
      }
    }
  }
}
```

`isSubtype(a :< b)` (`IsSubtypeExpression`) runs the subtyping and replacement rules, as `mps_mcp_query_types` `IS_SUBTYPE` does. Messages and type rendering: `references/messages-and-helpers.md`; attaching a quick fix to that `error`: `references/quick-fixes.md`.

### Type variables and a quoted type with anti-quotations

```
var K;
var V;
foreach (node<Pair> p : map.pairs) {
  infer K :>=: typeof(p.key);
  infer V :>=: typeof(p.value);
}
typeof(map) :==: <MapType(key: %(K)%, value: %(V)%)>;
```

`{"a": 1, "b": 5%}` gets `Map<Text, Number>` when `Percent <: Number`: several lower bounds on one variable give their join. AST: each `TypeVarDeclaration` is a statement of the `StatementList`; each use is a `TypeVarReference` (`typeVarDeclaration` → the declaration); the quotation is a `Quotation` whose `quotedNode` is a `MapType` whose `key` and `value` children are placeholders of any concept that fits the role (an abstract one such as `ValueType` is fine), each carrying, in its `smodelAttribute` role, an `Antiquotation` whose `expression` is the `TypeVarReference`. Only declarations that come before the use, in the same or an enclosing statement list, are in scope.

## Worked examples

### Simple equality (StringLiteral → string type)

```
rule typeof_StringLiteral {
  applicable for concept = StringLiteral as nodeToCheck
  do {
    typeof(nodeToCheck) :==: <string>;
  }
}
```

### Propagating type (ParenthesizedExpression)

```
rule typeOf_ParenthesizedExpression {
  applicable for concept = ParenthesizedExpression as parExpr
  do {
    typeof(parExpr) :==: typeof(parExpr.expression);
  }
}
```

### Inequalities (TernaryOperator)

```
rule typeOf_TernaryOperator {
  applicable for concept = TernaryOperatorExpression as toe
  do {
    infer typeof(toe.condition) :<=: <boolean>;
    infer typeof(toe) :>=: typeof(toe.ifTrue);
    infer typeof(toe) :>=: typeof(toe.ifFalse);
  }
}
```

### Free type variable + quotations (ForEachStatement)

```
rule typeof_ForEachStatement {
  applicable for concept = ForEachStatement as forEachStatement
  do {
    node<ForEachVariable> variable = forEachStatement.variable;
    node<Expression> inputSequence = forEachStatement.inputSequence;
    if (inputSequence.isNotNull && variable.isNotNull) {
      var elementType;
      infer <join(sequence<%(elementType)%> | %(elementType)%[])> :>=: typeof(inputSequence);
      typeof(variable) :==: elementType;
    }
  }
}
```

`var elementType;` declares a free type variable. `join(A | B)` is a union type: a type is its subtype when it is a subtype of `A` or of `B`, so the input sequence above may be a sequence or an array of the element type. Its arguments must implement `IType`, and a failed check against it loses the statement's `errorString` and quick fixes (`references/join-coerce-strong.md`). `%(...)%` is an anti-quotation that splices the variable's current type into the quotation.

For body-level JSON AST shapes (equation/inequation/report statements, anti-quotation handling), see `references/json-blueprints.md`.
