## A base-component operation and its call

An operation `commentLine(String text)` in the `LanguageTextGenDeclaration`'s `operation` role. It writes the current indentation, `// <text>` and a newline. Rules elsewhere call it as an append part, shown in the editor as `append comment line "generated" ;`: the operation's name split into words, then the arguments.

The operation (add it with `mps_mcp_update_node` ADD CHILD, role `operation`, on the base component). Set only `name`; `operationName` is computed from it. Its parameter is read with a baseLanguage `VariableReference`:

```json
{
  "concept": "jetbrains.mps.lang.textGen.structure.OperationDeclaration",
  "properties": [{ "name": "name", "value": "commentLine" }],
  "children": [
    { "role": "returnType", "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.VoidType" }] },
    { "role": "parameter", "nodes": [
      { "concept": "jetbrains.mps.baseLanguage.structure.ParameterDeclaration",
        "properties": [{ "name": "name", "value": "text" }],
        "children": [{ "role": "type", "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.StringType" }] }] }
    ]},
    { "role": "body", "nodes": [
      { "concept": "jetbrains.mps.baseLanguage.structure.StatementList",
        "children": [
          { "role": "statement", "nodes": [
            { "concept": "jetbrains.mps.lang.textGen.structure.IndentBufferOperation" },
            { "concept": "jetbrains.mps.lang.textGen.structure.AppendOperation",
              "children": [
                { "role": "part", "nodes": [
                  { "concept": "jetbrains.mps.lang.textGen.structure.ConstantStringAppendPart",
                    "properties": [{ "name": "value", "value": "// " }] },
                  { "concept": "jetbrains.mps.lang.textGen.structure.NodeAppendPart",
                    "children": [{ "role": "value", "nodes": [
                      { "concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
                        "references": [{ "role": "variableDeclaration", "target": "text" }] }
                    ]}] },
                  { "concept": "jetbrains.mps.lang.textGen.structure.NewLineAppendPart" }
                ]}
              ]
            }
          ]}
        ]
      }
    ]}
  ]
}
```

The call, as one part of an `append` in any rule of the model:

```json
{
  "concept": "jetbrains.mps.lang.textGen.structure.OperationCall",
  "references": [{ "role": "function", "target": "<commentLine OperationDeclaration node-ref>" }],
  "children": [
    { "role": "parameter", "nodes": [
      { "concept": "jetbrains.mps.baseLanguage.structure.StringLiteral",
        "properties": [{ "name": "value", "value": "generated" }] }
    ]}
  ]
}
```

Inside the operation's body, a `UnitContextReference` reads the file's context object, and a `UtilityMethodCall` calls a private function of the same component. Neither of the two is allowed in a per-concept rule.
