# Reference Antiquotation (`ReferenceAntiquotation`, `^(...)^`)

Replaces a reference's target node with the `SNode` returned by the expression. Attaches as a `LinkAttribute`.

## Key internal properties

- `linkId` — encodes the target reference using the same persistent format used for `propertyId`. The editor sets it when you type `^` in a reference cell. Through MCP, copy the reference link's `featureId` from `mps_mcp_get_concept_details`.
- `role_DebugInfo` — the link's name, for messages. Set it to the role name; a wrong value is not reported (by the code; not run).

The annotated node keeps the reference unset (the role shows as `<role>!required` in AGENTIC VIEW); that is expected, and the check does not report it. The expression must be a `node<>` of the link's target concept.

## Concept structure

```
ReferenceAntiquotation  (extends LinkAttribute, implements AbstractAntiquotation)
  ├── expression [cardinality 1]  Expression → SNode (the new reference target)
  ├── linkId [property]           "lang-uuid/concept-id/link-id" — set by the editor, or the featureId from mps_mcp_get_concept_details
  ├── role_DebugInfo [property]   human-readable link name
  └── label [property]            optional
  attaches via: smodelAttribute role on any BaseConcept node
```

## Real example — replacing a reference target in a migration script

(The blueprint gives `SLinkAccess.link` by bare name; in a new blueprint use the link's `sourceNode` ref, since names can collide.)

From `references.migration` (migration `MigrateReferences`):

**Projected editor view:**

```
node<NewComponentRef> newNode = <depends on ^(oldNode.target)^>;
```

This quotation creates a `NewComponentRef` node whose `target` reference is set at runtime to `oldNode.target`.

```json
{
  "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
  "children": [
    {
      "role": "quotedNode",
      "nodes": [
        {
          "concept": "NewComponentRef",
          "children": [
            {
              "role": "smodelAttribute",
              "nodes": [
                {
                  "concept": "jetbrains.mps.lang.quotation.structure.ReferenceAntiquotation",
                  "properties": [
                    { "name": "role_DebugInfo", "value": "target" },
                    { "name": "linkId", "value": "<language-uuid>/<concept-id>/<link-id>" }
                  ],
                  "children": [
                    {
                      "role": "expression",
                      "nodes": [
                        {
                          "concept": "jetbrains.mps.baseLanguage.structure.DotExpression",
                          "children": [
                            {
                              "role": "operand",
                              "nodes": [
                                {
                                  "concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
                                  "references": [{ "role": "variableDeclaration", "target": "oldNode" }]
                                }
                              ]
                            },
                            {
                              "role": "operation",
                              "nodes": [
                                {
                                  "concept": "jetbrains.mps.lang.smodel.structure.SLinkAccess",
                                  "references": [{ "role": "link", "target": "target" }]
                                }
                              ]
                            }
                          ]
                        }
                      ]
                    }
                  ]
                }
              ]
            }
          ]
        }
      ]
    }
  ]
}
```
