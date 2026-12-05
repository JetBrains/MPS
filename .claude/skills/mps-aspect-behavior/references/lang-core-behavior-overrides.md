# Validated Node Refs for Common `lang.core.behavior` Overrides

> Verified via Kaja's `CommentLine_Behavior` and `BaseConcept_Behavior`. These are the `overriddenMethod` targets to set when implementing the corresponding methods; every concept extends `BaseConcept`, and the others apply to concepts that implement the declaring interface.

| Method | `overriddenMethod` target ref |
|---|---|
| `getPresentation` (declared on `BaseConcept`, virtual, returns `string`) | `r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/1213877396640` |
| `getTextualRepresentation` (declared on `INamedConcept`) | `r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/281208147581426571` |
| `isTODOComment` (declared on `IGenericComment`) | `r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/281208147563576489` |
| `getScope` (declared on `ScopeProvider`) | `r:00000000-0000-4000-0000-011c89590282(jetbrains.mps.lang.core.behavior)/5811245382203252452` |

Override one of them once, on the highest concept that needs it: an override on an abstract super-concept serves all its sub-concepts, and its body may call the node's own virtual methods (`this.label()`), which dispatch to the sub-concept's overrides. A call `node.getPresentation()` points its `baseMethodDeclaration` at the `BaseConcept` declaration above, not at the override.

`IGenericComment` interface node ref (used as `superConcept` in `SuperNodeExpression` for `super<IGenericComment>.isTODOComment()` calls):

`r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/4541150518818674073`
