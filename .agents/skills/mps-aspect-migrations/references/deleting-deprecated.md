# Deleting a Deprecated Element in a Later Release

Open this file when a published language deletes an element it deprecated in an earlier release, or discontinues an enum literal. [language-evolution.md](language-evolution.md) covers the earlier release: deprecate, replace, migrate. Walked on MPS 2026.1 on a deleted *property* unless a line says otherwise; links and concepts are not walked.

## Keep the old scripts

A customer who skipped the earlier release still needs its script. Their models still hold values in the old element, and their version stamp is still below it. Deleting the script leaves MPS with no script for their version, so their upgrade stops with `MigrationsMissingError`, which cannot be ignored (from source: `MigrationScriptCollector`, `MigrationTask`). So keep the script, and make it survive the deletion of the element it names. First find every script and aspect node that names the element: `mps_mcp_query_nodes` `FIND_USAGES` on its declaration.

A move script names the element through a `DirectNodeReference`. After the delete, two things break, and each repair fixes one of them:
- the `DirectNodeReference` is unresolved, so the check reports `Unresolved reference` (repair 2 fixes it);
- without ids, MAKE fails with `broken reference 'conceptDeclaration' in … PropertyIdRefExpression` (repair 1 fixes it).

With the ids set, MAKE and the upgrade work even while the reference is still unresolved (walked). Both repairs need the element, so apply them **before** the delete:

1. `mps_mcp_apply_intention` `jetbrains.mps.lang.migration.intentions.SetIdsInMoveMigrations_Intention` ("Add Ids") on each `PureMigrationScript` that moves the element. It fills `sourceId` and `targetId` of each `Move*` part from the declarations. After the delete it can only fill the side that still exists.
2. `jetbrains.mps.lang.migration.intentions.MakeUndirect_Intention` on the `fromNode` `DirectNodeReference` of the element being deleted. It becomes a `ReflectionNodeReference` (`nodeId`, `nodeName`, `modelRef`). Leave the `toNode` of the replacement direct. After the delete this intention fails (`targetNode must not be null`).
3. Delete the element, then `MAKE` with `rebuild=true`. For a property, use `mps_mcp_alter_structure` `UPDATE_CONCEPT_PROPERTY` without `dataType`. For a link or a concept, use the equivalent call (not walked).

If you deleted first, put the declaration back with its id (undo, or restore the structure model from version control), repair, and delete again (not walked).

Then the migration model checks with 0 errors, MAKE is clean, and the values of a customer who skipped the earlier release still arrive, moved by id. No recipe has been walked for a class-based `MigrationScript` that reads the element through typed `smodel` access. Its references break the same way, so rewrite it before the delete.

## What the upgrade of a skipped-release customer looks like

Such a customer's models hold values of the deleted element. `mps_mcp_run_migrations` `APPLY` runs a pre-check first. It reports each node holding such a value, one problem per node, as `Property Order.total does not belong to the concept Order` (the name as the customer's model stores it: both the original name and the `_old` one were seen, probably depending on whether the model was saved after the rename), answers `FINISHED_WITH_ERRORS`, and applies no script. A value of a feature the concept no longer inherits (a dropped superconcept, [superconcept-change.md](superconcept-change.md)) is reported the same way: `Property Asset.tag does not belong to the concept Pump`. These problems are expected when every one of them is a value that a pending script moves. In that case `APPLY` with `haltOnPrecheckFailure: false` is right: it is the wizard's "Ignore and Continue". The run then is `FINISHED`, and the values are in place. Any other pre-check problem means something else is wrong, so do not ignore it. For a deleted concept the message differs (not walked).

`modules` scopes the pre-check too (walked): pass the modules you are upgrading, so that a test module's inputs (below) are neither checked nor migrated. A raw enum value of a deleted literal is not a pre-check problem; the checker reports it as `Property constraint violation`.

A `MigrationTestCase` whose inputs hold values of the deleted element (see `references/migration-test-case.md` in the `mps-tests` skill root after loading that companion skill from the same origin) gets the same `does not belong` errors from the checker, and still passes (walked). Leave such inputs as they are: they are what a customer's model looked like, and rewriting them in the new shape makes the test test nothing. Keep the test module out of the APPLY's `modules`. It then stays pending for the release's new scripts, which is expected; tell the user not to let MPS's migration prompt migrate it. A JSON insert cannot write such an input any more, because the property has no name left (not walked). Do not clear these inputs with `mps_mcp_update_node` SET PROPERTY `<name>` null either: that removal is for leftovers in the models being upgraded. `check_root_node_problems` lists such a leftover property value in `properties` as `{name, declared:false, value, problems}` with its `does not belong` message; a leftover reference or child role is listed with `declared:false` too, with its problems and its children. A check warns when a language used there changed since its last build, or still runs a build older than its structure because a MAKE failed after generating it (in compilation): until a successful MAKE, the checker still sees the deleted feature as declared.

## Discontinuing an enum literal

A published language discontinues a literal in two releases:

1. **This release:** convert the values with a `MigrationScript` and keep the literal. The comparison and the value each have their own shape: `if (o.status.is(ARCHIVED)) { o.status = enum/Status/.CLOSED; }`.
   - The comparison is `DotExpression(<SPropertyAccess status>, EnumMember_IsOperation{member: EnumMemberReference→decl})`.
   - The value is `DotExpression(EnumerationIdRefExpression→enumDeclaration, Enum_MemberLiteral→memberDeclaration)`. A bare `EnumMemberReference` on the right of `=` is out of search scope; `o.status.set(CLOSED)` is the other legal form (not walked).

   The enum operations are listed in `references/smodel-concepts-catalog/reference-enum-aspect-operations.md` in the `mps-model-manipulation` skill root after loading that companion skill from the same origin.
2. **A later release:** delete the literal (`mps_mcp_update_node` `SET` `CHILD` without `childJson` on its `EnumerationMemberDeclaration`). A value still stored afterwards prints raw (`status="<id>/ARCHIVED" !raw`), and the check reports `Property constraint violation for the property "status"`. The conversion script names the literal, so the check reports `Unresolved reference: ARCHIVED` and MAKE fails in javac (`method isMember in class SEnumOperations cannot be applied to given types`). Rewrite it in place, keep its `fromVersion`, and never delete it (§ Keep the old scripts). Walked rewrite: compare the stored string, which is `<member id>/<name>`:

   ```
   if (o/.getProperty(property/Order : status/) != null && o/.getProperty(property/Order : status/).endsWith("/ARCHIVED")) { o.status = enum/Status/.CLOSED; }
   ```

   Only the condition changes: a blueprint `AndExpression` of a `NotEqualsExpression` (raw value, `NullLiteral`) and a `DotExpression` (raw value, `InstanceMethodCallOperation` → `6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)/~String.endsWith%28java.lang.String%29` with a `StringLiteral`). The raw value is a `DotExpression` of a `SemanticDowncastExpression` (`leftExpression`: the loop variable) and an `InstanceMethodCallOperation` → `8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)/~SNode.getProperty%28org.jetbrains.mps.openapi.language.SProperty%29`, whose argument is a `PropertyIdRefExpression` (`conceptDeclaration`, `propertyDeclaration`). The Java parser cannot produce `PropertyIdRefExpression`. Check against null before `.endsWith`: a node whose `status` was never set has no stored string, so `getProperty` returns null (from source). A test on `o.status == null` would also catch the deleted literal, because an unknown stored value reads as null and an unset one as the default (from source, not walked).

No intention deprecates an `EnumerationMemberDeclaration`. A `DeprecatedNodeAnnotation` added by hand as its `smodelAttribute` child is accepted, but MPS does nothing with it: a stored value gets no warning (walked), and the literal is not `IStructureDeprecatable`, so completion should not mark it either (from source, not observed). Treat it as documentation. To stop new uses, a property validator can refuse the literal (not walked).
