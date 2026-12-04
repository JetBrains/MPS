# Property Antiquotation (`PropertyAntiquotation`, `$(...)$`)

Replaces a property value with the value of the expression. Attaches as a `PropertyAttribute`.

The expression's type depends on `stringValueMigrated` (`typeof_PropertyAntiquotation`):

- `true` (what the editor creates, and what to write in a blueprint): the property's data type — `string`, `int` for an `integer`, or the enumeration type (for example `$(this.color)$` on an enumeration property; all three kinds checked live); by the same rule `boolean`. `$(this.count)$` on an `integer` property type-checks as is.
- `false` or unset: always `string`. An `int` expression then fails with "type int is not a subtype of string"; set the flag instead of converting the value.

Why a blueprint needs the flag: the behavior constructor of `StringToTypedValueMigrationInfo` sets it, so the editor and `new node<>()` create it as `true`; a node built from a blueprint may not have it. The quotation generator also branches on the flag, so it decides the generated setter as well. Data types other than string, integer, boolean and enumerations (for example constrained strings) fall through to `string` in `datatypeBLType`.

A missing `propertyId` is reported by `mps_mcp_check_root_node_problems` ("propertyId is not set … see the `featureId` field").

## Key internal properties

- `propertyId` — encodes the target property using the persistent form `language-uuid/concept-id/property-id`. The editor fills it when you type `$` in a property cell. Through MCP, copy the property's `featureId` from `mps_mcp_get_concept_details`; do not assemble the triple by hand.
- `name_DebugInfo` — the property's name, for messages. Set it to the property's name; a wrong value is not reported (by the code; not run).
- `stringValueMigrated` — set it to `true`; it decides the expression type (above).

## Concept structure

```
PropertyAntiquotation  (extends PropertyAttribute, implements AbstractAntiquotation)
  ├── expression [cardinality 1]  Expression → the property's type (string if stringValueMigrated is false)
  ├── propertyId [property]       "lang-uuid/concept-id/prop-id" — set by the editor, or the featureId from mps_mcp_get_concept_details
  ├── name_DebugInfo [property]   human-readable name for debugging
  └── label [property]            optional
  attaches via: smodelAttribute role on any BaseConcept node
```

## JSON printout — annotating the `name` property of `LocalVariableDeclaration`

From `jetbrains.mps.lang.quotation.test.editorTest@tests` (test case `Test_CreatePropertyAntiquotation_Intention`):

```json
{
  "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
  "reference": "r:05c4fa32-3688-4db6-b828-4373b1de41d9(jetbrains.mps.lang.quotation.test.editorTest@tests)/7167051279291086509",
  "children": [
    {
      "role": "quotedNode",
      "nodes": [
        {
          "concept": "jetbrains.mps.baseLanguage.structure.LocalVariableDeclarationStatement",
          "children": [
            {
              "role": "localVariableDeclaration",
              "nodes": [
                {
                  "concept": "jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration",
                  "properties": [
                    { "name": "name", "value": "a" }
                  ],
                  "children": [
                    {
                      "role": "smodelAttribute",
                      "nodes": [
                        {
                          "concept": "jetbrains.mps.lang.quotation.structure.PropertyAntiquotation",
                          "reference": "r:05c4fa32-3688-4db6-b828-4373b1de41d9(...)/7233072556139076985",
                          "properties": [
                            { "name": "name_DebugInfo", "value": "name" },
                            { "name": "propertyId", "value": "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001" },
                            { "name": "stringValueMigrated", "value": "true" }
                          ],
                          "children": [
                            {
                              "role": "expression",
                              "nodes": [
                                { "concept": "jetbrains.mps.baseLanguage.structure.StringLiteral" }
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
