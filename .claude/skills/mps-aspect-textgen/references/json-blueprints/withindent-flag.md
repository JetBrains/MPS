## `withIndent` flag on an append part

`withIndent` is a boolean property on `NodeAppendPart` and on `ConstantStringAppendPart`. With it set, the current indentation is written before the part, exactly as an `indent buffer ;` statement in front of the `append` would. It does not raise the depth, so the part is not printed a level deeper (use `with indent { … }` for that).

The flag is shown only in the Inspector, not in the editor and not in PLAIN TEXT. Read it from JSON or AGENTIC VIEW (`withIndent=true`), and set it by JSON or with the `SetWithIndent` intention.

`indent buffer ; append ${node.title} ;` written with the flag instead:

```json
{
  "concept": "jetbrains.mps.lang.textGen.structure.AppendOperation",
  "children": [
    { "role": "part", "nodes": [
      { "concept": "jetbrains.mps.lang.textGen.structure.NodeAppendPart",
        "properties": [{ "name": "withIndent", "value": "true" }],
        "children": [
          { "role": "value", "nodes": [
            { "concept": "jetbrains.mps.baseLanguage.structure.DotExpression",
              "children": [
                { "role": "operand", "nodes": [
                  { "concept": "jetbrains.mps.lang.textGen.structure.NodeParameter" }
                ]},
                { "role": "operation", "nodes": [
                  { "concept": "jetbrains.mps.lang.smodel.structure.SPropertyAccess",
                    "references": [
                      { "role": "property", "target": "<title-property-declaration-node-ref>" }
                    ]
                  }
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

BaseLanguage's `append visibility with indent node.visibility ;` (in `ClassConcept_TextGen`) looks similar but is **not** this flag: it is an `OperationCall` part calling the base-component operation `visibilityWithIndent`, whose body is `indent buffer ;` and then the visibility.
