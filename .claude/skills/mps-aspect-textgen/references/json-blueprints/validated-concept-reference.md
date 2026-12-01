## Validated concept reference (TextGen concepts, roles and properties)

**Root:**
- `ConceptTextGenDeclaration` — `c:b83431fe-5c8f-40bc-8a36-65e25f4dd253/1233670071145`
  - Reference `conceptDeclaration` → `ConceptDeclaration` (cardinality 1)
  - Children: `extension` (`ExtensionDeclaration`), `encoding` (`EncodingDeclarationBase`), `filename` (`FilenameFunction`), `filePath` (`FilePathSpec`), `layout` (`TextUnitLayout`), `contextObjects` (`UnitContextObject`, abstract; use `InstancePerUnitContextObject`), `textGenBlock` (`GenerateTextDeclaration`)

**Body wrappers (each holds a `body` child = `StatementList`):**
- `jetbrains.mps.lang.textGen.structure.GenerateTextDeclaration` — the main textgen body
- `jetbrains.mps.lang.textGen.structure.ExtensionDeclaration` — returns string

**Statements / parts:**
- `AppendOperation` — children `part` (1..n, ordered); reference `textArea` (optional `LayoutPart`: write the parts to that layout area)
- `ConstantStringAppendPart` — properties `value`, `withIndent` (boolean)
- `NodeAppendPart` — property `withIndent` (boolean: emit the current indentation before the part, like `indent buffer`; no depth change); child `value` (any Expression; common: `DotExpression`, `StaticMethodCall`, `SPropertyAccess`)
- `CollectionAppendPart` — properties `withSeparator` (boolean) and `separator` (string); child `list` (Expression yielding list<node<>>)
- `OperationCall` — an append part; reference `function` → `OperationDeclaration`, children `parameter` (Expression)
- `NewLineAppendPart` — no children
- `IndentBufferOperation` — no children; emits the current area's indentation
- `WithIndentOperation` — child `list` (`StatementList`)
- `IncreaseDepthOperation` — no children; unconditional `depth++` of the current text area
- `DecreaseDepthOperation` — no children; unconditional `depth--` of the current text area
- `IndentPart` — append part, alias `indent`; emits the current indentation
- `BinaryWriteOperation` — child `data` (Expression of type `byte[]`); alias `write`; exclusive with text appends in the same rule
- `FoundErrorOperation` — optional child `message` (Expression); aborts generation of the current file
- `NodeParameter` — the implicit `node` variable; no properties or children

**Language-level / file-level:**
- `LanguageTextGenDeclaration` — the base text gen component; children `contextObjects` (`UnitContextDeclaration`), `operation` (`OperationDeclaration`, public), `function` (`UtilityMethodDeclaration`, private to this component and those extending it); reference `baseTextGen` (extends); one per textgen model; conventionally named `<LanguageName>TextGen`
- `OperationDeclaration` — property `name` (`operationName` is computed from it: the camelCase name as lower-case words, which the editor shows at each call); children `returnType` (`VoidType`), `parameter`, `body`
- `UtilityMethodDeclaration` — property `name`; children `returnType`, `parameter`, `body`; called with `UtilityMethodCall` (reference `function`, children `parameter`), an Expression
- `UnitContextDeclaration` — property `name`; children `type` (Type) and `instance` (`ClassConceptUnitContext` with reference `classifier`); the class's constructor takes no argument, or one node-typed (`node<…>`/`SNode`) argument that receives the root
- `InstancePerUnitContextObject` — the concrete child of `ConceptTextGenDeclaration.contextObjects` (declared type `UnitContextObject` is abstract); reference `context` → the `UnitContextDeclaration`; no name of its own; one instance per output file
- `UnitContextReference` — reference `context`; the context object as an expression, legal only inside a `LanguageTextGenDeclaration`
- A parameter of an operation or utility function is read with baseLanguage `VariableReference` (`variableDeclaration` → the `ParameterDeclaration`); there is no baseLanguage `ParameterReference`
- `TextUnitLayout` — only on a rootable concept's declaration; composes the output file from named regions, each with its own indentation depth; child `parts` (1..n `LayoutPart`, property `name`) declares the areas (e.g. `HEADER`, `IMPORTS`, `SEPARATOR`, `BODY`); reference `active` names the initial area; areas have no separator
