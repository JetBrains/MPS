# Blueprint — a heavy quotation with all four antiquotation kinds

A checked shape (MPS 2026.1, `mps_mcp_check_root_node_problems` clean, run in the Console) for BaseLanguage nodes. The same attachment works for any language's concepts: swap the quoted concepts and take every id from `mps_mcp_get_concept_details` `featureId`.

The checked Console command, as the editor shows it; it prints `total|3|2 ##`:

```
string varName = "total";
node<IntegerConstant> seven = <$(  3 + 4 )$>;
node<LocalVariableDeclaration> d = <int $(  varName )$ = %( seven)%>;
node<StatementList> two = <"a";
"b";
>;
node<StatementList> sl = <^(  d )^;
*(  two.statement )*
>;
#printText d.name + "|" + sl.statement.size + "|" + two.statement.size + " ##";
```

The two blueprints below are the quotations of `d` and `sl`.

- **Property antiquotation:** on the quoted `LocalVariableDeclaration`'s `name` (a `string`). The quotation of `seven` shows one on an `integer` property, `IntegerConstant.value`, with an `int` expression (`stringValueMigrated` true); its `propertyId` is `f3061a53-9226-4cc5-a443-f952ceaf5816/1068580320020/1068580320021`.
- **Child antiquotation:** on a placeholder `IntegerConstant` in `initializer`. Its expression is a local, because a quotation may not lie inside the antiquotation's expression (`references/antiquotations.md`, "No nesting").
- **Reference antiquotation:** on a `VariableReference` whose `variableDeclaration` stays unset.
- **List antiquotation:** on a placeholder `ExpressionStatement`, after a fixed sibling. `two.statement` is an `nlist` and is copied, so `two` keeps its statements.

Each antiquotation is a child of its host node in the `smodelAttribute` role. The property and reference kinds carry the id of the feature they replace; the placeholder values (`"x"`, `0`, `"placeholder"`) are never used.

## First quotation (property + child)

```json
{
 "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
 "children": [
  {
   "role": "quotedNode",
   "nodes": [
    {
     "concept": "jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration",
     "properties": [
      {
       "name": "name",
       "value": "x"
      }
     ],
     "children": [
      {
       "role": "type",
       "nodes": [
        {
         "concept": "jetbrains.mps.baseLanguage.structure.IntegerType"
        }
       ]
      },
      {
       "role": "initializer",
       "nodes": [
        {
         "concept": "jetbrains.mps.baseLanguage.structure.IntegerConstant",
         "properties": [
          {
           "name": "value",
           "value": "0"
          }
         ],
         "children": [
          {
           "role": "smodelAttribute",
           "nodes": [
            {
             "concept": "jetbrains.mps.lang.quotation.structure.Antiquotation",
             "children": [
              {
               "role": "expression",
               "nodes": [
                {
                 "concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
                 "references": [
                  {
                   "role": "variableDeclaration",
                   "target": "seven"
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
       "role": "smodelAttribute",
       "nodes": [
        {
         "concept": "jetbrains.mps.lang.quotation.structure.PropertyAntiquotation",
         "properties": [
          {
           "name": "name_DebugInfo",
           "value": "name"
          },
          {
           "name": "propertyId",
           "value": "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001"
          },
          {
           "name": "stringValueMigrated",
           "value": "true"
          }
         ],
         "children": [
          {
           "role": "expression",
           "nodes": [
            {
             "concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
             "references": [
              {
               "role": "variableDeclaration",
               "target": "varName"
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

## Second quotation (reference + list)

```json
{
 "concept": "jetbrains.mps.lang.quotation.structure.Quotation",
 "children": [
  {
   "role": "quotedNode",
   "nodes": [
    {
     "concept": "jetbrains.mps.baseLanguage.structure.StatementList",
     "children": [
      {
       "role": "statement",
       "nodes": [
        {
         "concept": "jetbrains.mps.baseLanguage.structure.ExpressionStatement",
         "children": [
          {
           "role": "expression",
           "nodes": [
            {
             "concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
             "children": [
              {
               "role": "smodelAttribute",
               "nodes": [
                {
                 "concept": "jetbrains.mps.lang.quotation.structure.ReferenceAntiquotation",
                 "properties": [
                  {
                   "name": "role_DebugInfo",
                   "value": "variableDeclaration"
                  },
                  {
                   "name": "linkId",
                   "value": "f3061a53-9226-4cc5-a443-f952ceaf5816/1068498886296/1068581517664"
                  }
                 ],
                 "children": [
                  {
                   "role": "expression",
                   "nodes": [
                    {
                     "concept": "jetbrains.mps.baseLanguage.structure.VariableReference",
                     "references": [
                      {
                       "role": "variableDeclaration",
                       "target": "d"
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
         "concept": "jetbrains.mps.baseLanguage.structure.ExpressionStatement",
         "children": [
          {
           "role": "expression",
           "nodes": [
            {
             "concept": "jetbrains.mps.baseLanguage.structure.StringLiteral",
             "properties": [
              {
               "name": "value",
               "value": "placeholder"
              }
             ]
            }
           ]
          },
          {
           "role": "smodelAttribute",
           "nodes": [
            {
             "concept": "jetbrains.mps.lang.quotation.structure.ListAntiquotation",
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

The tests that use such builders are ordinary node tests: compare names and texts, and compare reference targets with `==` against the node you passed in.
