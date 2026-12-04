## `append $list{node.content} ;` — list dispatch

`CollectionAppendPart` whose `list` is an `SLinkListAccess` (the multi-child containment role). There is no separator child: for a separator, add the properties `withSeparator` `"true"` and `separator` (the text, e.g. `", "`) to the `CollectionAppendPart`. Without them, the elements are not separated:

```json
{
  "concept": "jetbrains.mps.lang.textGen.structure.AppendOperation",
  "children": [
    { "role": "part", "nodes": [
      { "concept": "jetbrains.mps.lang.textGen.structure.CollectionAppendPart",
        "children": [
          { "role": "list", "nodes": [
            { "concept": "jetbrains.mps.baseLanguage.structure.DotExpression",
              "children": [
                { "role": "operand", "nodes": [
                  { "concept": "jetbrains.mps.lang.textGen.structure.NodeParameter" }
                ]},
                { "role": "operation", "nodes": [
                  { "concept": "jetbrains.mps.lang.smodel.structure.SLinkListAccess",
                    "references": [
                      { "role": "link", "target": "<content-link-declaration-node-ref>" }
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
