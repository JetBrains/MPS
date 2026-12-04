# Layout Areas, Context Objects, Attributes

Everything in the per-concept body is enough for a single-stream textgen. Large-file languages (Java, Kotlin, C) also need: multiple output regions composed into one file (header / imports / body), per-file shared state (e.g. the imports set), deep attribute handling, and a shared toolbox of operations reused across several concept rules. The facilities below cover all of this.

## Text layout areas (`TextUnitLayout`)

A single output file can be composed of several named regions. The file-generating concept declares them in its `layout` child (a `TextUnitLayout`), and any `append` statement can be retargeted to a specific area. This lets a deeply-nested rule (e.g. a method call) add an import line to the header area even though its own rule runs while traversing the body.

The layout of `ClassConcept_TextGen` in baseLanguage, as the editor shows it:

```
Initial text area BODY
HEADER
  << ... >>
IMPORTS
  << ... >>
SEPARATOR
  << ... >>
BODY
  << ... >>
```

Authoring notes:
- A layout is declared only on the declaration of a **file-generating (rootable) concept**. Each area is a `LayoutPart` (property `name`, optional `nested` `LayoutPart` children) in the layout's `parts` child (1..n). The layout's `active` reference names the **initial area**, where `append ...` writes by default.
- `append to AREA { ... }` (the `AppendOperation` `textArea` reference) writes that append's parts to the named area, then switches back to the area that was current before. The reference may point at a `LayoutPart` of the root's layout from any rule or operation of the model; BaseLanguage's `appendImport` writes to `IMPORTS` from the base component.
- **Each area has its own indentation depth**, starting at 0. A `with indent` around `append to AREA` raises the *current* area's depth, not `AREA`'s. See "Depth and text areas" in `references/indentation-model.md`.
- A `LayoutPart` has no separator property: whatever is appended to an area must emit its own newlines.
- Final file content is the concatenation of areas in declaration order: `HEADER`, `IMPORTS`, `SEPARATOR`, `BODY` is the `ClassConcept` pattern (the `SEPARATOR` area holds the blank line between the imports and the class). Areas are joined only when the file is written, so an area declared earlier can still receive text from a rule that runs later.
- MPS adds nothing to the text: no trailing newline and no separator between areas. A file that should end with a newline must append its own final `\n`.

Skeleton for a `TextUnitLayout` with two areas, `BODY` initial (the `active` reference must name a `LayoutPart` of the same layout, so insert the parts first and set it afterwards, or point it at the inserted node's reference):

```json
{
  "concept": "jetbrains.mps.lang.textGen.structure.TextUnitLayout",
  "references": [
    { "role": "active", "target": "<ref of the BODY LayoutPart>" }
  ],
  "children": [
    { "role": "parts", "nodes": [
      { "concept": "jetbrains.mps.lang.textGen.structure.LayoutPart",
        "properties": [{ "name": "name", "value": "IMPORTS" }] },
      { "concept": "jetbrains.mps.lang.textGen.structure.LayoutPart",
        "properties": [{ "name": "name", "value": "BODY" }] }
    ]}
  ]
}
```

## Context objects (`UnitContextDeclaration` / `UnitContextObject`)

A *context object* is one object **per output file** (text unit), shared by every rule that runs while that file is printed. The next file gets a fresh instance: the generated `createTextUnitN` attaches a new one to each unit. Canonical use: an imports set that nested rules add to and that is emitted into the `IMPORTS` layout area.

Three pieces, in three places:

1. **Declaration**, in the **base text gen component** (`LanguageTextGenDeclaration`, role `contextObjects`): a `UnitContextDeclaration` with a `name` (e.g. `ctx`), a `type` (e.g. a `ClassifierType` of your class) and an `instance` saying how to create it. `ClassConceptUnitContext` with a `classifier` reference calls that class's constructor. The constructor takes no argument, or one argument of a node type (`node<>`, `node<MyRoot>`) or `SNode`, which receives the root being printed. Without such a constructor the generated code calls the no-argument one. The class is an ordinary BaseLanguage class, usually a root of the textGen model, like baseLanguage's `ClassifierUnitContext`.
2. **Attachment**, on the **file-generating root's** `ConceptTextGenDeclaration` (role `contextObjects`): an `InstancePerUnitContextObject` whose `context` references the declaration. The role's declared type `UnitContextObject` is abstract. The attachment has no name of its own. It is **required**: without it the base-component code still resolves and checks clean, but at run time the object is `null` (`RegularTextUnit.getContextObject`), so the first call on it throws. The make then still answers `success:true`, with `ERROR` details "TextGen threw an exception for model …" and "Failed to generate text for <file>", and the file holds `Errors while generating text outcome (Failed), please check log file for exceptions` instead of its text.
3. **Use**, only **inside the base component**: a `UnitContextReference` (`context` → the declaration) is the object as an expression, e.g. `ctx.addImport(fqName)`. It is legal only under a `LanguageTextGenDeclaration` (`UnitContextReference_Constraints`). In a per-concept rule it is rejected ("cannot be child of") and the name does not even resolve. So a per-concept rule calls a base-component **operation** (an `OperationCall` append part), and the operation, or a private utility function it calls, reads the object and appends.

Verbatim from baseLanguage `ClassConcept_TextGen` (the attachment):

```
context objects :
  BaseLanguageTextGen.ctx : ClassifierUnitContext
```

`BaseLanguageTextGen` is the base component that owns the `UnitContextDeclaration` `ctx`, and `ClassifierUnitContext` is its type. The code that reads `ctx` (`getClassName`, `appendImport`) lives in `BaseLanguageTextGen`, not in the per-concept rules. The official page's "reference context objects from code as a regular variable" holds only for code inside the base component.

Skeleton of the three pieces (the class `ImportSet` is a root of the textGen model; `<…>` are node refs):

```json
{ "concept": "jetbrains.mps.lang.textGen.structure.UnitContextDeclaration",
  "properties": [{ "name": "name", "value": "imports" }],
  "children": [
    { "role": "type", "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.ClassifierType",
        "references": [{ "role": "classifier", "target": "<ImportSet class>" }] }]},
    { "role": "instance", "nodes": [{ "concept": "jetbrains.mps.lang.textGen.structure.ClassConceptUnitContext",
        "references": [{ "role": "classifier", "target": "<ImportSet class>" }] }]}
  ]}
```

```json
{ "concept": "jetbrains.mps.lang.textGen.structure.InstancePerUnitContextObject",
  "references": [{ "role": "context", "target": "imports" }] }
```

```json
{ "concept": "jetbrains.mps.lang.textGen.structure.UnitContextReference",
  "references": [{ "role": "context", "target": "imports" }] }
```

The first goes into the base component's `contextObjects`, the second into the root declaration's `contextObjects`, and the third is the `operand` of a `DotExpression` inside an operation or utility function body.

The language's make may print a generator warning for a context declaration, "references across templates for different roots are not allowed: use mapping labels", naming `contextObjectInstance_<name>`. It is harmless: the make succeeds and the object works. Do not restructure the text gen to get rid of it.

## Attributes

Attributes are annotation-like child nodes that decorate a target node with extra information. During textgen, attributes of the node being serialised are processed **in reverse containment order**: for `A2(A1(N))`, textgen runs `A2`'s rule first, then `A1`'s, then `N`'s. Each attribute's textgen body is a normal `ConceptTextGenDeclaration` for the *attribute* concept; it references the decorated target with:

```
${attributed node}
```

…which is a NodeAppendPart whose value dispatches back to the target node's own textgen (or the next inner attribute, if any). Attributes whose concept has no textgen are skipped silently. Typical use: comment/annotation wrappers, conditional guards emitted around the target.

Note: the older `$ref{node.reference<target>}` syntax is **deprecated**. Use a `NodeAppendPart` over a resolved node (or over `.name` when you really want the plain name), not the `$ref{}` primitive.
