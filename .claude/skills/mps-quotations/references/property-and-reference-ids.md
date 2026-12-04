# Encoded `propertyId` and `linkId`

Both `PropertyAntiquotation.propertyId` and `ReferenceAntiquotation.linkId` use the same persistent encoding:

```
<language-uuid>/<concept-id>/<property-or-link-id>
```

Example (the `name` property of `LocalVariableDeclaration`):

```
ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001
```

The concept id is that of the concept that **declares** the feature. `name` is declared by `INamedConcept` in `jetbrains.mps.lang.core`, so every named concept shares the id above.

## Where the id comes from

- **In the editor:** typing `$` in a property cell or `^` in a reference cell fills the id.
- **Through MCP (headless):** call `mps_mcp_get_concept_details` (`detail: "shape"`) on the quoted concept and copy the `featureId` of the property or reference link verbatim. It is already the encoded triple, the declaring concept included.
- The intentions `CreatePropertyAntiquotation` and `CreateReferenceAntiquotation` are not offered by `mps_mcp_list_node_intentions`: they need a selected editor cell. `CreateAntiquotation` and `CreateListAntiquotation` are offered, but they create kinds without ids and also act on the editor's selected cell; prefer a blueprint.

Do not assemble the triple by hand: the language UUID changes if the language is recreated, and an inherited feature carries its declaring concept's id, not the quoted concept's.

## How a wrong id shows up

`mps_mcp_check_root_node_problems` decodes the ids:

- a missing id: "propertyId is not set; it must be the encoded <langUUID>/<conceptId>/<featureId> id of the target property (see the `featureId` field from mps_mcp_get_concept_details)", plus the lang.core message "Property attribute should have property id" (for a reference: "Link attribute should have link id");
- a blank, malformed or non-resolving id is flagged as well (per the tool's description; only the missing case was run);
- a valid id of a feature the host concept does not have: "Property Attribute is attached to not existing property: <id>(<name>)" or "Reference Attribute is attached to not existing reference link: …".

The insert tools do not validate the value, so check after every write.

## Companion debug properties

- `name_DebugInfo` (PropertyAntiquotation) — human-readable property name.
- `role_DebugInfo` (ReferenceAntiquotation) — human-readable link name.
- `stringValueMigrated` (PropertyAntiquotation) — set it to `true`; it decides the expression's type (`references/antiquotation-property.md`).

The runtime and the check take the name from the id. Set `name_DebugInfo` / `role_DebugInfo` to the feature's name so that messages read well; a wrong value is not reported (by the code; not run).
