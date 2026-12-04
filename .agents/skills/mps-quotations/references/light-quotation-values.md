# Light quotation — values for multiple roles, references and properties

What a `NodeBuilderInitLink` or `NodeBuilderInitProperty` accepts as its `initValue`. These rules come from the quotation typesystem (`typeof_LightQuotationLinkValue`, `typeof_LightQuotationLinkList`, `typeof_LightQuotationPropertyValue`), checked live on MPS 2026.1.

## A multiple child role (`[0..n]`, `[1..n]`)

Three forms; the editor shows them as `role: [ … ]`, `role: # expr` and `role: Concept(…)`. Light quotations may nest (`# <Other(…)>`), unlike heavy ones.

| form | concept | checked |
|---|---|---|
| a list of items, each a `NodeBuilderNode` or a `NodeBuilderExpression` of one `node<T>` | `NodeBuilderList` (role `nodes`) | made and run |
| one expression of a `sequence<node<T>>` | `NodeBuilderExpression` | made and run with an `nlist` from a link access; other sequences and lists by the same rule |
| a single `NodeBuilderNode` without a list | `NodeBuilderNode` | checks clean only: there is no typeof rule for `NodeBuilderNode`, so nothing checks it; prefer `NodeBuilderList` |

Unlike a heavy list antiquotation, a light `# expr` accepts any `sequence`, not only a `list`.

## A single child role

A `NodeBuilderNode`, or a `NodeBuilderExpression` of a `node<T>`.

## A reference link

A `NodeBuilderExpression` of a `node<T>` of the link's target concept, for example `target: # other`. The generated code calls `setReferenceTarget`, so the new node points at that very node. `NodeBuilderRef` (`target`, a reference to an `INamedConcept`) also exists in the structure for a fixed target; it was not live-checked.

## A property

`NodeBuilderInitProperty.initValue` is an expression of the property's data type (`RulesUtil.datatypeBLType`): `string`, `int` for an `integer`, `boolean`, or the enumeration type. Copying an enum value from another node of the same concept (`level: other.level`) and an `int` parameter were made and run. No string conversion is needed. `NodeBuilderPropertyExpression` exists in the structure; it was not live-checked.

## Required links

A required child or reference link (cardinality `1` or `1..n`) that the builder leaves out is an error: "required link is not initialized `x'" (seen on an `ExpressionStatement(…)` without `expression`) or "required reference is not initialized `x'". The quick fix `addLinkValue` (id `jetbrains.mps.lang.quotation.typesystem.addLinkValue_QuickFix`) adds an empty `NodeBuilderInitLink` for that link; fill its `initValue` afterwards. Properties are never required.

## Copies

A spliced node that has a parent or belongs to a model is copied, deeply (`SNodeBuilder.initNode` uses `copyIfNecessary`), so `children: # this.children` leaves the original's children in place. Write the link access as is: `this.children.copy` is a type error (`.copy` copies one node: "type nlist<…> is not a subtype of node<…>"), and `.select({it => it.copy})` is redundant. Only a free-floating node is used as is.

## Blueprint — a `NodeBuilderList` with a nested node and an expression

Editor text (checked and run in the Console, where `two` is a `node<StatementList>`):

```
node<StatementList> lq2 = <StatementList(
  statement: [
    ExpressionStatement(
      expression: IntegerConstant(value: 2 + 3)
    ),
    # two.statement.first
  ]
)>;
```

`concept`, `link` and `property` are references to the declarations; copy each `sourceNode` from `mps_mcp_get_concept_details` (the concept's own, or the feature's).

```json
{
 "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilder",
 "children": [
  {
   "role": "quotedNode",
   "nodes": [
    {
     "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderNode",
     "references": [
      {
       "role": "concept",
       "target": "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068580123136"
      }
     ],
     "children": [
      {
       "role": "values",
       "nodes": [
        {
         "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderInitLink",
         "references": [
          {
           "role": "link",
           "target": "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068581517665"
          }
         ],
         "children": [
          {
           "role": "initValue",
           "nodes": [
            {
             "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderList",
             "children": [
              {
               "role": "nodes",
               "nodes": [
                {
                 "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderNode",
                 "references": [
                  {
                   "role": "concept",
                   "target": "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068580123155"
                  }
                 ],
                 "children": [
                  {
                   "role": "values",
                   "nodes": [
                    {
                     "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderInitLink",
                     "references": [
                      {
                       "role": "link",
                       "target": "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068580123156"
                      }
                     ],
                     "children": [
                      {
                       "role": "initValue",
                       "nodes": [
                        {
                         "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderNode",
                         "references": [
                          {
                           "role": "concept",
                           "target": "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068580320020"
                          }
                         ],
                         "children": [
                          {
                           "role": "values",
                           "nodes": [
                            {
                             "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderInitProperty",
                             "references": [
                              {
                               "role": "property",
                               "target": "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068580320021"
                              }
                             ],
                             "children": [
                              {
                               "role": "initValue",
                               "nodes": [
                                {
                                 "concept": "jetbrains.mps.baseLanguage.structure.PlusExpression",
                                 "children": [
                                  {
                                   "role": "leftExpression",
                                   "nodes": [
                                    {
                                     "concept": "jetbrains.mps.baseLanguage.structure.IntegerConstant",
                                     "properties": [
                                      {
                                       "name": "value",
                                       "value": "2"
                                      }
                                     ]
                                    }
                                   ]
                                  },
                                  {
                                   "role": "rightExpression",
                                   "nodes": [
                                    {
                                     "concept": "jetbrains.mps.baseLanguage.structure.IntegerConstant",
                                     "properties": [
                                      {
                                       "name": "value",
                                       "value": "3"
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
                     ]
                    }
                   ]
                  }
                 ]
                },
                {
                 "concept": "jetbrains.mps.lang.quotation.structure.NodeBuilderExpression",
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
                         "concept": "jetbrains.mps.baseLanguage.structure.DotExpression",
                         "children": [
                          {
                           "role": "operand",
                           "nodes": [
                            {
                             "concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
                             "references": [
                              {
                               "role": "variableDeclaration",
                               "target": "two"
                              }
                             ]
                            }
                           ]
                          },
                          {
                           "role": "operation",
                           "nodes": [
                            {
                             "concept": "jetbrains.mps.lang.smodel.structure.SLinkListAccess",
                             "references": [
                              {
                               "role": "link",
                               "target": "r:00000000-0000-4000-0000-011c895902ca(jetbrains.mps.baseLanguage.structure)/1068581517665"
                              }
                             ]
                            }
                           ]
                          }
                         ]
                        }
                       ]
                      },
                      {
                       "role": "operation",
                       "nodes": [
                        {
                         "concept": "jetbrains.mps.baseLanguage.collections.structure.GetFirstOperation"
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
       ]
      }
     ]
    }
   ]
  }
 ]
}
```
