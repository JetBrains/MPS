package jetbrains.mps.agents.mcp.tools.common

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.languages.StructureDeclarations

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSyntaxException
import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.mcpserver.reportToolActivity
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.extensions.PluginId
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowManager
import jetbrains.mps.findUsages.InstanceLookup
import jetbrains.mps.findUsages.NodeUsageLookup
import jetbrains.mps.ide.project.ProjectHelper
import jetbrains.mps.lang.smodel.generator.smodelAdapter.SModelOperations
import jetbrains.mps.newTypesystem.TypesUtil
import jetbrains.mps.nodeEditor.cells.EditorCell_Property
import jetbrains.mps.nodeEditor.cells.PropertyAccessor
import jetbrains.mps.nodeEditor.cells.SPropertyAccessor
import jetbrains.mps.nodeEditor.selection.EditorCellLabelSelection
import jetbrains.mps.openapi.editor.EditorComponent
import jetbrains.mps.openapi.editor.cells.EditorCell
import jetbrains.mps.openapi.editor.cells.EditorCell_Label
import jetbrains.mps.openapi.editor.message.SimpleEditorMessage
import jetbrains.mps.openapi.editor.selection.Selection
import jetbrains.mps.openapi.editor.selection.SingularSelection
import jetbrains.mps.project.AbstractModule
import jetbrains.mps.project.DevKit
import jetbrains.mps.project.EditableFilteringScope
import jetbrains.mps.project.MPSProject
import jetbrains.mps.resolve.ResolverComponent
import jetbrains.mps.scope.ErrorScope
import jetbrains.mps.scope.Scope
import jetbrains.mps.scope.VisibleDepsSearchScope
import jetbrains.mps.smodel.BaseScope
import jetbrains.mps.smodel.ConceptDescendantsCache
import jetbrains.mps.smodel.Language
import jetbrains.mps.smodel.ModuleRepositoryFacade
import jetbrains.mps.smodel.SModelInternal
import jetbrains.mps.smodel.SReference as SRefImpl
import jetbrains.mps.smodel.SNodeAccessUtilImpl
import jetbrains.mps.smodel.SNodeUtil
import jetbrains.mps.smodel.StaticReference
import jetbrains.mps.smodel.action.NodeFactoryManager
import jetbrains.mps.smodel.adapter.ids.MetaIdHelper
import jetbrains.mps.smodel.adapter.ids.SConceptId
import jetbrains.mps.smodel.adapter.ids.SContainmentLinkId
import jetbrains.mps.smodel.adapter.ids.SPropertyId
import jetbrains.mps.smodel.adapter.ids.SReferenceLinkId
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import jetbrains.mps.smodel.adapter.structure.types.InvalidDataType
import jetbrains.mps.smodel.adapter.structure.types.SConstrainedStringDatatypeAdapter
import jetbrains.mps.smodel.adapter.structure.types.SPrimitiveTypes
import jetbrains.mps.smodel.constraints.ModelConstraints
import jetbrains.mps.smodel.language.ConceptRegistry
import jetbrains.mps.smodel.language.ConceptRegistryUtil
import jetbrains.mps.smodel.runtime.illegal.IllegalConceptDescriptor
import jetbrains.mps.smodel.runtime.impl.CheckingNodeContextImpl
import jetbrains.mps.util.Pair as MpsPair
import jetbrains.mps.util.SNodeOperations
import kotlinx.coroutines.currentCoroutineContext
import org.jetbrains.mps.openapi.language.SAbstractConcept
import org.jetbrains.mps.openapi.language.SConcept
import org.jetbrains.mps.openapi.language.SConceptFeature
import org.jetbrains.mps.openapi.language.SContainmentLink
import org.jetbrains.mps.openapi.language.SDataType
import org.jetbrains.mps.openapi.language.SEnumeration
import org.jetbrains.mps.openapi.language.SInterfaceConcept
import org.jetbrains.mps.openapi.language.SLanguage
import org.jetbrains.mps.openapi.language.SNamedElement
import org.jetbrains.mps.openapi.language.SProperty
import org.jetbrains.mps.openapi.language.SReferenceLink
import org.jetbrains.mps.openapi.language.SType
import org.jetbrains.mps.openapi.model.EditableSModel
import org.jetbrains.mps.openapi.model.ResolveInfo
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SModelReference
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.model.SNodeAccessUtil
import org.jetbrains.mps.openapi.model.SReference
import org.jetbrains.mps.openapi.model.SNodeReference
import org.jetbrains.mps.openapi.module.FindUsagesFacade
import org.jetbrains.mps.openapi.module.SModule
import org.jetbrains.mps.openapi.module.SModuleReference
import org.jetbrains.mps.openapi.module.SRepository
import org.jetbrains.mps.openapi.module.SearchScope
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.jetbrains.mps.openapi.util.ProgressMonitor
import java.util.Random
import java.util.concurrent.atomic.AtomicBoolean

/** The consequence clause of a [LanguageReadiness.notBuilt] refusal, per kind of writer. */
internal const val BLUEPRINT_NOT_BUILT = "the blueprint cannot be validated or written until the language is built"
internal const val NODE_EDIT_NOT_BUILT = "the node cannot be edited until the language is built"
internal const val TYPE_OPERAND_NOT_BUILT = "the type cannot be rebuilt or computed until the language is built"

abstract class AbstractNodeOps : AbstractOps() {

    private val nodeOpsLogger = Logger.getInstance(AbstractNodeOps::class.java)

    // Snapshot of a single reference pending application during the stage-then-apply phase of
    // updateNodeFromBlueprint. Lifted to a class-level type so the data-class machinery is
    // generated once at load time rather than per invocation.
    private data class StagedReference(
        val link: SReferenceLink,
        val targetRefStr: String,
        val errorPath: String,
        val xmlReferencePath: String,
        val xmlReferenceIndex: Int
    )

    /**
     * A blueprint property write whose setter ([SNodeAccessUtil.setPropertyValue]) is deferred
     * until the node is attached to its parent/model and [performFixReferences] has resolved
     * references, so setters reading `node.parent`, siblings, `isRoot()`, or references see the
     * live tree.
     *
     * [stagedRawValue] is stored raw while the blueprint is applied, so nested child factories and
     * by-name reference resolution see the new value (a root rewrite that renames the root resolves
     * a reference to the root by its new name). Before any setter runs, every recorded property is
     * restored to [previousRawValue] (when nothing else has overwritten the slot), so each setter
     * sees the pre-write state and leaves no stray raw value behind if it delegates to another
     * property.
     */
    data class RecordedPropertyWrite(
        val ownerNode: SNode,
        val property: SProperty,
        val value: String?,
        val previousRawValue: String?,
        val stagedRawValue: String?,
    )

    /**
     * A blueprint reference write whose referent set handler (the link's reference constraints
     * `validate` and `onReferenceSet`, run by [applyReferenceTargetWithHandler]) is deferred until
     * the node is attached to its parent/model and [performFixReferences] has resolved any by-name
     * targets. [previousTarget] is what the link held before the blueprint wrote it (the root's old
     * target on a rewrite, a node factory's target on a new node); [previousTargetNode] is that
     * target resolved, so an unchanged link can skip the handler.
     */
    data class RecordedReferenceWrite(
        val ownerNode: SNode,
        val link: SReferenceLink,
        val previousTarget: ResolveInfo? = null,
        val cleared: Boolean = false,
        val previousTargetNode: SNode? = null,
    )

    /** Collects deferred property and reference constraint-handler writes across a blueprint operation. */
    class DeferredConstraintWrites {
        val properties: MutableList<RecordedPropertyWrite> = mutableListOf()
        val references: MutableList<RecordedReferenceWrite> = mutableListOf()

        /** The (node, containment role) pairs the blueprint fills with at least one child. */
        val blueprintRoles: MutableSet<Pair<SNode, SContainmentLink>> = LinkedHashSet()

        /** Properties a root rewrite keeps as they were because the blueprint omits them (`name`). */
        val keptRawProperties: MutableList<Triple<SNode, SProperty, String?>> = mutableListOf()

        fun linkKeys(): Set<Pair<SNode, SReferenceLink>> = references.mapTo(HashSet()) { it.ownerNode to it.link }
    }

    protected fun recordPropertyWrite(
        deferred: DeferredConstraintWrites?,
        ownerNode: SNode,
        property: SProperty,
        value: String?,
        previousRawValue: String?,
        stagedRawValue: String?,
    ) {
        if (deferred == null) return
        val existingIdx = deferred.properties.indexOfFirst { it.ownerNode == ownerNode && it.property == property }
        if (existingIdx >= 0) {
            val existing = deferred.properties[existingIdx]
            deferred.properties[existingIdx] = existing.copy(value = value, stagedRawValue = stagedRawValue)
            return
        }
        deferred.properties += RecordedPropertyWrite(
            ownerNode = ownerNode,
            property = property,
            value = value,
            previousRawValue = previousRawValue,
            stagedRawValue = stagedRawValue,
        )
    }

    protected fun recordReferenceWrite(
        deferred: DeferredConstraintWrites?,
        ownerNode: SNode,
        link: SReferenceLink,
        previous: PreviousTarget? = null,
        cleared: Boolean = false,
    ) {
        if (deferred == null) return
        if (deferred.references.any { it.ownerNode == ownerNode && it.link == link }) return
        deferred.references += RecordedReferenceWrite(
            ownerNode, link,
            previousTarget = previous?.target,
            cleared = cleared,
            previousTargetNode = previous?.node,
        )
    }

    /**
     * What a link held before a blueprint wrote it, read eagerly: an [SReference] reads through to
     * its node, so it would show the new target once the blueprint has written the link.
     */
    protected class PreviousTarget(val target: ResolveInfo, val node: SNode?)

    private fun previousTargetOf(node: SNode, link: SReferenceLink): PreviousTarget? =
        node.getReference(link)?.let { PreviousTarget(it.describeTarget(), SNodeOperations.getTargetNodeSilently(it)) }

    /**
     * The children of each blueprint-filled role in [roles] whose node is attached, taken just before
     * the referent set handlers run; see [restoreBlueprintChildren]. Roles the blueprint leaves out
     * (including ones a node factory filled) are not taken, so a handler may change them.
     */
    private fun snapshotBlueprintChildren(roles: Collection<Pair<SNode, SContainmentLink>>): List<Triple<SNode, SContainmentLink, List<SNode>>> =
        roles.filter { (node, _) -> node.model != null }.map { (node, role) -> Triple(node, role, node.getChildren(role).toList()) }

    /**
     * Puts back each role of [snapshot] that a referent set handler changed: the children the
     * handler added are removed and the blueprint's children re-attached in their order (a removed
     * child is only detached, so references into it resolve again once it is back). All changed
     * roles are emptied before any is refilled, so a child the handler moved between two of them
     * is not lost. A blueprint child the handler moved under another parent is left there.
     *
     * A restored role is warned only when the handler's children differ from the blueprint's
     * ([childrenDifference]), so a blueprint that spells out what the handler writes (an override's
     * signature, D214) is restored silently. [stagedTargets] are the blueprint's link targets, which
     * phase 1 has taken off the nodes for the time being.
     */
    private fun restoreBlueprintChildren(
        snapshot: List<Triple<SNode, SContainmentLink, List<SNode>>>,
        stagedTargets: Map<Pair<SNode, SReferenceLink>, SnapshottedReferenceWrite>,
        warnings: MutableList<String>?,
    ) {
        val changed = snapshot.filter { (node, role, blueprintChildren) ->
            node.model != null && node.getChildren(role).toList() != blueprintChildren
        }
        val differences = changed.associate { (node, role, blueprintChildren) ->
            (node to role) to childrenDifference(node.getChildren(role).toList(), blueprintChildren, stagedTargets)
        }
        for ((node, role, _) in changed) {
            node.getChildren(role).toList().forEach { node.removeChild(it) }
        }
        for ((node, role, blueprintChildren) in changed) {
            val moved = blueprintChildren.filter { it.parent != null }
            blueprintChildren.filter { it.parent == null }.forEach { node.addChild(role, it) }
            val difference = differences[node to role]
            if (difference == null && moved.isEmpty()) continue
            warnings?.add(
                "A referent set handler changed the '${role.name}' children of ${node.concept.name} " +
                    "'${node.name ?: node.nodeId}', which the blueprint sets; kept the blueprint's children" +
                    (if (difference == null) "" else " ($difference)") +
                    (if (moved.isEmpty()) "" else " (${moved.size} of them had been moved elsewhere and stay there)") +
                    " (pass runConstraintHandlers=false to skip referent set handlers)"
            )
        }
    }

    /** [key] of [unresolvedTargetKey] as a reader sees it: ` 'text'`, ` <pointer>`, or both. */
    private fun unresolvedTargetText(key: Any?): String {
        val parts = (key as? List<*>)?.drop(1)?.filterNotNull() ?: return ""
        return parts.joinToString("") { if (it is String) " '$it'" else " ($it)" }
    }

    /**
     * What an unresolved [reference] points at, as a comparable value. A dynamic (by-name) reference
     * is its name alone; a static one is its target pointer together with its resolve-info text, so
     * two references to different missing nodes differ even when their text is the same. Neither
     * [SReference.describeTarget] (a dynamic reference's `ResolveInfo` is private) nor [ResolveInfo]
     * has an `equals` to compare by.
     */
    private fun unresolvedTargetKey(reference: SReference?): Any? = when (reference) {
        null -> null
        is jetbrains.mps.smodel.DynamicReference -> listOf("dynamic", reference.resolveInfo)
        else -> listOf("static", reference.targetNodeReference, (reference as? jetbrains.mps.smodel.SReference)?.resolveInfo)
    }

    /** Raw values compared as their data type reads them, so an unset boolean equals an explicit `false`. */
    private fun samePropertyValue(property: SProperty, a: String?, b: String?): Boolean {
        if (a == b) return true
        if (property.type is InvalidDataType) return false
        return runCatching { property.type.fromString(a) == property.type.fromString(b) }.getOrDefault(false)
    }

    /**
     * Null when [handlerChildren] equal [blueprintChildren] structurally: the same concepts,
     * property values ([samePropertyValue]), reference targets (a target inside the compared subtrees by position) and
     * children, recursively, node ids aside. Otherwise the first difference, in words. A blueprint
     * link is read from [stagedTargets] when the blueprint recorded it.
     */
    private fun childrenDifference(
        handlerChildren: List<SNode>,
        blueprintChildren: List<SNode>,
        stagedTargets: Map<Pair<SNode, SReferenceLink>, SnapshottedReferenceWrite>,
    ): String? {
        val counterpart = HashMap<SNode, SNode>()
        val pairs = ArrayList<Pair<SNode, SNode>>()
        fun label(node: SNode) = node.concept.name + (node.name?.let { " '$it'" } ?: "")
        fun shape(handler: List<SNode>, blueprint: List<SNode>, where: String): String? {
            if (handler.size != blueprint.size) {
                return "the handler wrote ${handler.size} ${if (where.isEmpty()) "" else "$where "}children, the blueprint has ${blueprint.size}"
            }
            for ((h, b) in handler.zip(blueprint)) {
                if (h.concept != b.concept) return "the handler wrote ${label(h)} where the blueprint has ${label(b)}"
                val properties = (h.properties + b.properties).toSet()
                properties.firstOrNull { !samePropertyValue(it, h.getProperty(it), b.getProperty(it)) }?.let {
                    return "${b.concept.name}.${it.name}: the handler wrote '${h.getProperty(it) ?: "unset"}', the blueprint has '${b.getProperty(it) ?: "unset"}'"
                }
                counterpart[h] = b
                pairs += h to b
                val roles = (h.children.mapNotNull { it.containmentLink } + b.children.mapNotNull { it.containmentLink }).toSet()
                for (role in roles) {
                    shape(h.getChildren(role).toList(), b.getChildren(role).toList(), "'${role.name}' of ${label(b)}")?.let { return it }
                }
            }
            return null
        }
        shape(handlerChildren, blueprintChildren, "")?.let { return it }
        for ((h, b) in pairs) {
            val links = (h.references.map { it.link } + b.references.map { it.link } + stagedTargets.keys.filter { it.first == b }.map { it.second }).toSet()
            for (link in links) {
                val handlerTarget = h.getReference(link)?.let { SNodeOperations.getTargetNodeSilently(it) }
                val staged = stagedTargets[b to link]
                val blueprintTarget = if (staged != null) staged.resolvedTarget else b.getReference(link)?.let { SNodeOperations.getTargetNodeSilently(it) }
                val handlerSet = h.getReference(link) != null
                val blueprintSet = if (staged != null) !staged.write.cleared && staged.stagedRawTarget != null else b.getReference(link) != null
                val handlerKey = unresolvedTargetKey(h.getReference(link))
                val blueprintKey = if (staged != null) staged.stagedRawKey else unresolvedTargetKey(b.getReference(link))
                val same = when {
                    !handlerSet && !blueprintSet -> true
                    !handlerSet || !blueprintSet -> false
                    // Both unresolved: the same stored target text counts as the same reference.
                    handlerTarget == null && blueprintTarget == null -> handlerKey == blueprintKey
                    handlerTarget == null || blueprintTarget == null -> false
                    else -> (counterpart[handlerTarget] ?: handlerTarget) == blueprintTarget
                }
                if (!same) {
                    fun describe(set: Boolean, target: SNode?, key: Any?) =
                        if (!set) "unset" else target?.let { label(it) } ?: "an unresolved target${unresolvedTargetText(key)}"
                    return "${b.concept.name}.${link.name}: the handler points it to ${describe(handlerSet, handlerTarget, handlerKey)}, " +
                        "the blueprint to ${describe(blueprintSet, blueprintTarget, blueprintKey)}"
                }
            }
        }
        return null
    }

    private data class SnapshottedReferenceWrite(
        val write: RecordedReferenceWrite,
        val resolvedTarget: SNode?,
        val stagedRawTarget: ResolveInfo?,
        /** [unresolvedTargetKey] of the staged reference, which not every [ResolveInfo] exposes. */
        val stagedRawKey: Any? = null,
    )

    /**
     * Runs the deferred constraint handlers of a blueprint write once its subtree is attached and
     * [performFixReferences] has resolved references. The blueprint is the authority for what it
     * spells out; handlers fill in what it leaves out, as they would for a user who first picks a
     * reference in the editor and then types the remaining values:
     *
     * 1. Every recorded link is snapshotted and restored to its previous target (unset on a new
     *    node, the old target on a rewrite, or a node factory's target).
     * 2. Property clears (`null` writes: an omitted stored property on a rewrite, an explicit unset)
     *    run through their setters.
     * 3. The referent set handlers run, with the blueprint's new property values visible (raw).
     *    A link whose target did not change skips its handler.
     * 4. A child role the blueprint fills that a handler changed is put back to the blueprint's
     *    children (`ConceptMethodDeclaration.overriddenMethod` replaces the parameters, which the
     *    method body refers to), with a warning when the handler's children differ structurally.
     * 5. The blueprint's property values are checked like editor input and written through their
     *    setters, so a value the blueprint sets wins over what a handler wrote there.
     *
     * The handlers run even when phase 2 throws (only an `Error` can, since `SNodeAccessUtil`
     * catches a setter's `Exception`). An `Exception` from `validate`, `onReferenceSet` or a
     * validator is caught and reported per link or property, but a cancellation or `Error` thrown
     * from one stops the remaining phases. Setter mismatches, rejected values, unresolved targets,
     * handler exceptions, restored children, and `validate`/`keepsReference` rejections are appended
     * to [warnings].
     *
     * Returns the (node, link) pairs whose resolved target `validate`/`keepsReference` rejected, so
     * callers can take them out of the [performFixReferences] counts (see [discountRejectedReferences]).
     */
    protected fun invokeDeferredConstraintHandlers(
        deferred: DeferredConstraintWrites,
        warnings: MutableList<String>? = null,
    ): List<Pair<SNode, SReferenceLink>> {
        val snapshottedRefs = snapshotAndRestoreReferences(deferred.references)
        val attachedWrites = deferred.properties.filter { it.ownerNode.model != null }
        val (clears, values) = attachedWrites.partition { it.value == null }
        val clearFailure = runCatching { invokePropertySetters(clears, warnings) }.exceptionOrNull()
        val children = snapshotBlueprintChildren(deferred.blueprintRoles)
        val handled = invokeSnapshottedReferentHandlers(snapshottedRefs, warnings)
        clearFailure?.let { throw it }
        restoreBlueprintChildren(children, snapshottedRefs.associateBy { it.write.ownerNode to it.write.link }, warnings)
        // Links inside blueprint children that a handler had detached (their owner was out of the
        // model when their turn came) run now that phase 4 has put those children back.
        val late = invokeSnapshottedReferentHandlers(handled.detached, warnings, storeRawIfDetached = true)
        invokePropertySetters(values, warnings, validateFirst = true)
        restoreKeptProperties(deferred.keptRawProperties, warnings)
        return handled.rejected + late.rejected
    }

    private fun restoreKeptProperties(kept: List<Triple<SNode, SProperty, String?>>, warnings: MutableList<String>?) {
        for ((node, property, raw) in kept) {
            if (node.model == null) continue
            val now = node.getProperty(property)
            if (now == raw) continue
            node.setProperty(property, raw)
            warnings?.add(
                "A constraint handler or setter changed '${node.concept.name}.${property.name}' to '$now'; the blueprint omits it, " +
                    (raw?.let { "so the current value '$it' was kept" } ?: "so it was left unset") + " (set it in the blueprint to change it)"
            )
        }
    }

    private fun snapshotAndRestoreReferences(
        writes: List<RecordedReferenceWrite>,
    ): List<SnapshottedReferenceWrite> {
        val snapshots = ArrayList<SnapshottedReferenceWrite>(writes.size)
        for (write in writes) {
            val owner = write.ownerNode
            if (owner.model == null) continue
            val currentRef = owner.getReference(write.link)
            snapshots += SnapshottedReferenceWrite(
                write = write,
                // Silently: a target that never resolves is reported in `warnings`, not in idea.log.
                resolvedTarget = if (write.cleared) null else currentRef?.let { SNodeOperations.getTargetNodeSilently(it) },
                stagedRawTarget = if (write.cleared) null else currentRef?.describeTarget(),
                stagedRawKey = if (write.cleared) null else unresolvedTargetKey(currentRef),
            )
            restoreReference(owner, write.link, write.previousTarget)
        }
        return snapshots
    }

    /**
     * Restores each of [writes] to its pre-write raw value first (where the staged value is still in
     * place), then runs each setter in order, so every setter sees the pre-write state of all
     * properties of the batch, as consecutive smodel assignments would.
     */
    private fun invokePropertySetters(
        writes: List<RecordedPropertyWrite>,
        warnings: MutableList<String>? = null,
        validateFirst: Boolean = false,
    ) {
        val attached = writes.filter { it.ownerNode.model != null }
        // With [validateFirst], every value is checked while the whole blueprint state is in place, so
        // a validator that reads a sibling property sees the blueprint's value, not the restored one.
        val problems = if (validateFirst) {
            attached.associateWith { w -> w.value?.let { propertyValueProblem(w.ownerNode, w.property, parsePropertyValue(w.property, it), it) } }
        } else {
            emptyMap()
        }
        for (write in attached) {
            if (write.ownerNode.getProperty(write.property) == write.stagedRawValue) {
                write.ownerNode.setProperty(write.property, write.previousRawValue)
            }
        }
        for (write in attached) {
            val problem = problems[write]
            if (problem != null) {
                warnings?.add(problem + keptPropertySuffix(write.ownerNode, write.property))
                continue
            }
            setProperty(
                write.ownerNode, write.property, write.value,
                runConstraintHandlers = true, warnings = warnings, skipValidation = validateFirst,
            )
        }
    }

    /**
     * Re-applies each snapshotted blueprint reference through its reference constraints descriptor
     * so `validate` and `onReferenceSet` run with the attached node and the true prior target
     * (restored by [snapshotAndRestoreReferences]). A link whose resolved target equals its previous
     * one is re-stored without the handler: nothing changed for it. Skips detached nodes;
     * unresolved targets are routed through [applyUnresolvedReferenceWithHandler]. Returns the links
     * whose resolved target was rejected.
     */
    private class HandledReferences(
        val rejected: List<Pair<SNode, SReferenceLink>>,
        val detached: List<SnapshottedReferenceWrite>,
    )

    private fun invokeSnapshottedReferentHandlers(
        snapshots: List<SnapshottedReferenceWrite>,
        warnings: MutableList<String>? = null,
        storeRawIfDetached: Boolean = false,
    ): HandledReferences {
        val rejected = mutableListOf<Pair<SNode, SReferenceLink>>()
        val detached = mutableListOf<SnapshottedReferenceWrite>()
        for (snapshot in snapshots) {
            val owner = snapshot.write.ownerNode
            val link = snapshot.write.link
            if (owner.model == null) {
                // A handler detached the owner (a blueprint child it replaced). Its link is retried
                // after the children are restored; if the owner stays out of the model, the
                // blueprint's target is stored as is, so the node keeps it if it is put back later.
                if (storeRawIfDetached) {
                    if (!snapshot.write.cleared) restoreReference(owner, link, snapshot.stagedRawTarget)
                } else {
                    detached += snapshot
                }
                continue
            }
            val unchanged = snapshot.resolvedTarget != null && snapshot.resolvedTarget == snapshot.write.previousTargetNode
            val accepted = when {
                unchanged -> {
                    restoreReference(owner, link, snapshot.stagedRawTarget)
                    true
                }
                snapshot.write.cleared -> applyReferenceTargetWithHandler(owner, link, null, warnings)
                snapshot.resolvedTarget != null -> applyReferenceTargetWithHandler(owner, link, snapshot.resolvedTarget, warnings)
                else -> applyUnresolvedReferenceWithHandler(owner, link, snapshot.stagedRawTarget, warnings)
            }
            if (!accepted && snapshot.resolvedTarget != null) rejected += owner to link
            if (accepted && snapshot.resolvedTarget != null) addDependenciesForLinkTarget(owner, link)
        }
        return HandledReferences(rejected, detached)
    }

    /**
     * [performFixReferences] over [node]'s subtree, then the [deferredWrites] constraint handlers
     * (when given), with the rejected links taken out of the counts. For a single-subtree write.
     * [explicitTargets] are the pins of the blueprint write, see [performFixReferences].
     */
    protected fun performFixReferencesAndDeferredHandlers(
        mpsProject: MPSProject,
        node: SNode,
        deferredWrites: DeferredConstraintWrites?,
        warnings: MutableList<String>?,
        explicitTargets: Set<Pair<SNode, SReferenceLink>> = emptySet(),
    ): FixReferencesResult {
        if (deferredWrites == null) return performFixReferences(mpsProject, node, explicitTargets = explicitTargets)
        val outcomes = HashMap<Pair<SNode, SReferenceLink>, FixReferenceOutcome>()
        val fixResult = performFixReferences(mpsProject, node, outcomes, deferredWrites.linkKeys(), explicitTargets)
        val rejected = invokeDeferredConstraintHandlers(deferredWrites, warnings)
        return discountRejectedReferences(fixResult, rejected, outcomes)
    }

    /**
     * Takes the links that `validate`/`keepsReference` rejected after [performFixReferences] counted
     * them as fixed or repointed out of [result], and says so in its message, so `fixReferences`
     * does not report a target that was never stored. [outcomes] is the map [performFixReferences]
     * filled for the same subtree.
     */
    protected fun discountRejectedReferences(
        result: FixReferencesResult,
        rejected: Collection<Pair<SNode, SReferenceLink>>,
        outcomes: Map<Pair<SNode, SReferenceLink>, FixReferenceOutcome>,
    ): FixReferencesResult {
        var fixed = result.fixed
        var repointed = result.repointed
        var discounted = 0
        for (key in rejected) {
            when (outcomes[key]) {
                FixReferenceOutcome.FIXED -> { fixed--; discounted++ }
                FixReferenceOutcome.REPOINTED -> { repointed--; discounted++ }
                null -> Unit
            }
        }
        if (discounted == 0) return result
        return result.copy(
            fixed = fixed,
            repointed = repointed,
            message = result.message + "; $discounted resolved reference(s) then rejected by validate/keepsReference and not stored (see warnings)",
        )
    }

    /**
     * Points [link] of [node] at [target] and stores the text Save All would write for it
     * (`IResolveInfo.resolveInfo`, else `name`, see `ResolveInfoUpdater`); the
     * `setReference(link, SNodeReference)` overload stores none (MPS-40267).
     * When [runConstraintHandlers] is true, runs the link's reference constraints descriptor
     * through [applyReferenceTargetWithHandler]. Returns false when `validate`/`keepsReference`
     * rejected the target (the previous target is kept and a warning is in [warnings]).
     */
    protected fun setResolvedReference(
        node: SNode,
        link: SReferenceLink,
        target: SNode,
        runConstraintHandlers: Boolean = false,
        warnings: MutableList<String>? = null,
    ): Boolean {
        if (runConstraintHandlers) {
            return applyReferenceTargetWithHandler(node, link, target, warnings)
        }
        setResolvedReferenceRaw(node, link, target)
        return true
    }

    private fun setResolvedReferenceRaw(node: SNode, link: SReferenceLink, target: SNode) {
        val text = resolveInfoOf(target)
        // Same-model targets get a local pointer, as the SNodeReference overload gives them.
        val sameModel = node.model != null && node.model?.reference == target.model?.reference
        node.setReference(link, if (sameModel) ResolveInfo.of(target.nodeId, text) else ResolveInfo.of(target.reference, text))
    }

    private fun setOrDropReferenceRaw(node: SNode, link: SReferenceLink, target: SNode?) {
        if (target != null) setResolvedReferenceRaw(node, link, target) else node.dropReference(link)
    }

    /**
     * Applies [target] (or clears [link] when null) through the link's
     * [jetbrains.mps.smodel.runtime.ReferenceConstraintsDescriptor], in the order
     * `SNodeAccessUtilImpl.setReferenceTargetImpl` uses: `validate` (`keepsReference`) **once**, the
     * reference write, then `onReferenceSet`. The write is done here rather than through
     * [SNodeAccessUtil.setReferenceTarget] because that would call `validate` a second time
     * (breaking a non-idempotent `keepsReference`) and would not store the `resolveInfo` text.
     * [ReferentSetHandlerGuard] holds the platform's reentrancy guard for (node, link) meanwhile,
     * so a handler that re-sets its own link gets a plain write, as in the editor.
     *
     * When `validate` returns false or throws, keeps the previous target, skips `onReferenceSet`,
     * warns, and returns false. When `onReferenceSet` throws, the new target stays stored (as in
     * the editor, where the set happens before the handler), a warning says the handler did not
     * finish, and the call returns true, so the remaining writes of the same tool call still run.
     */
    private fun applyReferenceTargetWithHandler(
        node: SNode,
        link: SReferenceLink,
        target: SNode?,
        warnings: MutableList<String>?,
    ): Boolean {
        val descriptor = ConceptRegistryUtil.getConstraintsDescriptor(node.concept).getReference(link)
        if (descriptor == null) {
            setOrDropReferenceRaw(node, link, target)
            return true
        }
        return ReferentSetHandlerGuard.withGuard(
            node, link,
            onReentry = {
                setOrDropReferenceRaw(node, link, target)
                true
            },
        ) {
            val oldRef = node.getReference(link)
            val oldTarget = oldRef?.let { SNodeOperations.getTargetNodeSilently(it) }
            val oldDesc = describePreviousReference(oldRef, oldTarget)
            val feature = "'${node.concept.name}.${link.name}'"
            val actionDesc = if (target != null) "setting $feature to '${target.name ?: target.nodeId}'" else "clearing $feature"
            val directHint = if (target != null) "write" else "clear"
            val keptPrevious = "kept previous target ($oldDesc) and skipped onReferenceSet " +
                "(pass runConstraintHandlers=false to $directHint the reference directly)"
            // null: validate threw.
            val verdict: Boolean? = try {
                descriptor.validate(node, oldTarget, target)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                warnings?.add("Referent constraint validate/keepsReference threw ${describeHandlerException(e)} while $actionDesc; $keptPrevious")
                null
            }
            if (verdict == false) {
                warnings?.add("Referent constraint validate/keepsReference rejected $actionDesc; $keptPrevious")
            }
            if (verdict != true) return@withGuard false
            setOrDropReferenceRaw(node, link, target)
            try {
                descriptor.onReferenceSet(node, oldTarget, target)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                warnings?.add(
                    "Referent set handler onReferenceSet threw ${describeHandlerException(e)} after $actionDesc; " +
                        "the reference was stored, but other changes the handler makes may be missing"
                )
            }
            if (node.model != null) node.getReference(link)?.let { refreshResolveInfo(it) }
            true
        }
    }

    /**
     * Whether [link] is deprecated: by its language runtime's concept presentation (no structure
     * model needed; registered on the link's owner, as `ClassConcept.staticMethod` is), else by the
     * `@Deprecated` annotation of its declaration, for a language not regenerated since. An editor
     * migrated off such a role no longer has a cell for it, so children stored there are invisible
     * in the editor, while checks, tests and the generator still see them (D274).
     */
    protected fun isDeprecatedContainmentLink(link: SContainmentLink, repository: SRepository?): Boolean {
        if (!link.isValid) return false
        val presentation = ConceptRegistry.getInstance().getConceptProperties(link.owner)
        if (presentation?.isDeprecated(link) == true) return true
        // A deployed (read-only) language is generated from its declaration, so its runtime says it all;
        // only an editable one may have a deprecation that is not regenerated yet.
        if (presentation != null && repository != null && languageModuleOf(repository, link.owner.language)?.isReadOnly != false) return false
        return getDeprecationInfo(link.sourceNode?.resolve(repository)).startsWith("true")
    }

    /**
     * The links of [concept] a child of the deprecated [link] belongs in instead: not deprecated,
     * not generic (owned by or targeting BaseConcept), accepting [link]'s target concept, those of
     * the same cardinality first (`member` for `ClassConcept.staticMethod`).
     */
    private fun replacementLinks(concept: SAbstractConcept, link: SContainmentLink, repository: SRepository?): List<SContainmentLink> {
        val fitting = concept.containmentLinks.filter {
            it != link && it.owner != SNodeUtil.concept_BaseConcept && it.targetConcept != SNodeUtil.concept_BaseConcept &&
                link.targetConcept.isSubConceptOf(it.targetConcept) && !isDeprecatedContainmentLink(it, repository)
        }
        return fitting.filter { it.isMultiple == link.isMultiple }.ifEmpty { fitting }
    }

    /** " Use 'a' instead, which accepts T." for [replacementLinks], or "". */
    private fun useInsteadClause(concept: SAbstractConcept, link: SContainmentLink, repository: SRepository?): String {
        val replacements = replacementLinks(concept, link, repository)
        if (replacements.isEmpty()) return ""
        val verb = if (replacements.size == 1) "accepts" else "accept"
        return " Use ${replacements.joinToString(" or ") { "'${it.name}'" }} instead, which $verb ${link.targetConcept.name}."
    }

    /**
     * The warning for a write into the deprecated [link] of [concept] (stored, or with [dryRun] to
     * be stored), naming its replacement; null when [link] is not deprecated.
     */
    protected fun deprecatedChildRoleWarning(
        concept: SAbstractConcept,
        link: SContainmentLink,
        repository: SRepository?,
        dryRun: Boolean = false,
    ): String? {
        if (!isDeprecatedContainmentLink(link, repository)) return null
        val reason = getDeprecationInfo(link.sourceNode?.resolve(repository)).removePrefix("true").removePrefix(": ")
        return "Child role '${concept.name}.${link.name}' is deprecated${if (reason.isNotEmpty()) " ($reason)" else ""}; " +
            "the node${if (dryRun) " would be" else " is"} stored there, but MPS's editor may not show that role, " +
            "while checks and the generator still see it." + useInsteadClause(concept, link, repository)
    }

    /** Adds [deprecatedChildRoleWarning] to [warnings] once per call. */
    private fun addDeprecatedChildRoleWarning(
        warnings: MutableList<String>?,
        concept: SAbstractConcept,
        link: SContainmentLink,
        repository: SRepository?,
        dryRun: Boolean,
    ) {
        if (warnings == null) return
        val warning = deprecatedChildRoleWarning(concept, link, repository, dryRun) ?: return
        if (warning !in warnings) warnings += warning
    }

    /**
     * One line per node of [roots]' subtrees that holds children in a deprecated containment link,
     * up to [limit] lines plus a count of the rest, for `check_root_node_problems`: the MPS checkers
     * do not report such children, and the editor may not show them (D274).
     */
    protected fun deprecatedRoleContentWarnings(roots: Iterable<SNode>, repository: SRepository?, limit: Int = 5): List<String> {
        val deprecated = HashMap<SContainmentLink, Boolean>()
        val found = ArrayList<String>()
        var more = 0
        for (root in roots) {
            for (node in org.jetbrains.mps.openapi.model.SNodeUtil.getDescendants(root)) {
                val byLink = node.children.groupingBy { it.containmentLink }.eachCount()
                for ((link, count) in byLink) {
                    if (link == null || !deprecated.getOrPut(link) { isDeprecatedContainmentLink(link, repository) }) continue
                    if (found.size >= limit) { more++; continue }
                    found += "Node '${node.name ?: node.presentation}' (${PersistenceFacade.getInstance().asString(node.reference)}) " +
                        "holds $count child${if (count == 1) "" else "ren"} in the deprecated role '${node.concept.name}.${link.name}', " +
                        "which MPS's editor may not show." + useInsteadClause(node.concept, link, repository)
                }
            }
        }
        if (more > 0) found += "$more more deprecated-role holdings not listed"
        return found
    }

    /**
     * One warning per editable language used in [roots]' subtrees whose built runtime the checkers
     * cannot be trusted with, for `check_root_node_problems`: the checkers judge nodes by the built
     * runtime, so a feature deleted from the structure is still declared there and its stored values
     * are not reported (D275). Either the structure changed since its last build (a MAKE not run yet,
     * or one that failed in generation), or a stored feature's declaration is gone although the
     * structure counts as built: a MAKE that generated the structure but failed later (javac) left the
     * previous runtime loaded (D294).
     */
    protected fun staleLanguageWarnings(roots: Iterable<SNode>, mpsProject: MPSProject): List<String> {
        val repository = mpsProject.repository
        val nodes = roots.flatMap { org.jetbrains.mps.openapi.model.SNodeUtil.getDescendants(it) }
        val editableModule = HashMap<SLanguage, Boolean>()
        fun isEditable(language: SLanguage) = editableModule.getOrPut(language) {
            languageModuleOf(repository, language)?.isReadOnly == false
        }
        val warnings = ArrayList<String>()
        val staleLanguages = HashSet<SLanguage>()
        for (language in nodes.mapTo(LinkedHashSet()) { it.concept.language }) {
            if (!isEditable(language)) continue
            val module = languageModuleOf(repository, language) ?: continue
            val stale = LanguageReadiness.ofLanguage(module, mpsProject) as? ConceptReadiness.NotBuilt.Stale ?: continue
            staleLanguages += language
            warnings += "Language '${stale.languageName}' changed since its last build: this check judges nodes by its built runtime, " +
                "so a feature added to or deleted from its structure since is not reported (e.g. the stored values of a deleted property). " +
                "Run mps_mcp_alter_nodes MAKE on the language, then check again."
        }
        // Stored features the runtime declares but whose declaration node no longer resolves.
        val declaredByConcept = HashMap<SAbstractConcept, Set<SConceptFeature>>()
        val goneLanguage = HashMap<SConceptFeature, SLanguage?>()
        val deletedByLanguage = LinkedHashMap<SLanguage, MutableMap<String, Int>>()
        for (node in nodes) {
            val concept = node.concept
            if (!concept.isValid) continue
            val declared = declaredByConcept.getOrPut(concept) {
                HashSet<SConceptFeature>().apply { addAll(concept.properties); addAll(concept.referenceLinks); addAll(concept.containmentLinks) }
            }
            val stored = node.properties.asSequence<SConceptFeature>() + node.references.asSequence().map { it.link } +
                node.children.asSequence().mapNotNull { it.containmentLink }
            for (feature in stored) {
                if (feature !in declared) continue
                val language = goneLanguage.getOrPut(feature) {
                    feature.owner.language.takeIf {
                        it !in staleLanguages && isEditable(it) && feature.sourceNode?.resolve(repository) == null
                    }
                } ?: continue
                deletedByLanguage.getOrPut(language) { LinkedHashMap() }.merge("${feature.owner.name}.${feature.name}", 1, Int::plus)
            }
        }
        for ((language, features) in deletedByLanguage) {
            val listed = features.entries.joinToString { (feature, count) -> "$feature (stored on $count node${if (count == 1) "" else "s"})" }
            val one = features.size == 1
            warnings += "Language '${language.qualifiedName}' is loaded from a build older than its structure: $listed " +
                "${if (one) "no longer exists" else "no longer exist"} in its structure but ${if (one) "is" else "are"} still declared by the loaded runtime, " +
                "so ${if (one) "its" else "their"} stored values are not flagged as undeclared (no MAKE of the language since, " +
                "or one that failed after generating the structure, e.g. in compilation). " +
                "Run mps_mcp_alter_nodes MAKE on the language (fixing its build errors first), then check again."
        }
        return warnings
    }

    private fun describeHandlerException(e: Exception): String =
        e.javaClass.simpleName + (e.message?.let { " ('$it')" } ?: "")

    /**
     * Handles a blueprint reference whose staged target never resolved under
     * `runConstraintHandlers=true`. `onReferenceSet` never runs: it has no target node to be given,
     * and telling it `newReferentNode = null` would make a handler that treats null as a clear act
     * on a link that is not cleared. If the link was previously unset, stores the unresolved
     * pointer and warns. Otherwise asks `validate(node, oldTarget, null)`, as for clearing the
     * previous target: on rejection (or an exception) keeps the previous reference, warns, and
     * returns false; on acceptance stores the unresolved pointer and warns.
     */
    private fun applyUnresolvedReferenceWithHandler(
        node: SNode,
        link: SReferenceLink,
        stagedRawTarget: ResolveInfo?,
        warnings: MutableList<String>?,
    ): Boolean {
        val feature = "'${node.concept.name}.${link.name}'"
        val oldRef = node.getReference(link)
        if (oldRef == null) {
            restoreReference(node, link, stagedRawTarget)
            warnings?.add("Reference $feature did not resolve; stored it unresolved" + linkListAccessHint(node, link))
            return true
        }
        val oldTarget = SNodeOperations.getTargetNodeSilently(oldRef)
        val oldDesc = describePreviousReference(oldRef, oldTarget)
        val descriptor = ConceptRegistryUtil.getConstraintsDescriptor(node.concept).getReference(link)
        if (descriptor != null) {
            val accepted = try {
                descriptor.validate(node, oldTarget, null)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                warnings?.add(
                    "Referent constraint validate/keepsReference threw ${describeHandlerException(e)} while replacing $feature " +
                        "with an unresolved target; kept previous target ($oldDesc) and skipped onReferenceSet " +
                        "(pass runConstraintHandlers=false to write the reference directly)"
                )
                return false
            }
            if (!accepted) {
                warnings?.add(
                    "Referent constraint validate/keepsReference rejected replacing $feature " +
                        "with unresolved target; kept previous target ($oldDesc) and skipped onReferenceSet " +
                        "(pass runConstraintHandlers=false to write the reference directly)"
                )
                return false
            }
        }
        restoreReference(node, link, stagedRawTarget)
        warnings?.add(
            "Reference $feature did not resolve; stored the unresolved reference in place of the previous target ($oldDesc) " +
                "and skipped onReferenceSet, which has no target node to be given" + linkListAccessHint(node, link)
        )
        return true
    }

    /**
     * For an unresolved `SLinkAccess.link` (`node.link`), a pointer to `SLinkListAccess`: a by-name
     * target that names a link of cardinality 0..n or 1..n is not in `SLinkAccess`'s scope, which
     * offers single links only. Empty for any other link.
     */
    private fun linkListAccessHint(node: SNode, link: SReferenceLink): String =
        if (link.name == "link" && node.concept.name == "SLinkAccess" && node.concept.language.qualifiedName == "jetbrains.mps.lang.smodel") {
            " (SLinkAccess reads a single link; a link of cardinality 0..n or 1..n is read with " +
                "jetbrains.mps.lang.smodel.structure.SLinkListAccess)"
        } else {
            ""
        }

    private fun describePreviousReference(oldRef: SReference?, oldTarget: SNode?): String =
        oldTarget?.let { "'${it.name ?: it.nodeId}'" }
            ?: oldRef?.let { "unresolved reference" }
            ?: "none"

    /**
     * Holds `SNodeAccessUtilImpl`'s referent-set-handler reentrancy guard for one (node, link) while
     * [applyReferenceTargetWithHandler] runs `validate`, the write and `onReferenceSet`. A handler
     * that calls `SLinkOperations.setTarget` on its own link then gets a plain write, as it does in
     * the editor, instead of a second `validate` and `onReferenceSet`.
     *
     * The guard is private platform state (`ourSetReferentEventHandlersInProgress`), reached by
     * reflection because mcp-tools also ships as a standalone plugin for platform builds that have
     * no public entry point for it. When the field cannot be reached, [withGuard] runs the body without
     * the guard, and a handler that re-sets its own link runs once more.
     */
    private object ReferentSetHandlerGuard {
        private val inProgress: ThreadLocal<MutableSet<MpsPair<SNode, SReferenceLink>>>? by lazy {
            runCatching {
                val instanceField = SNodeAccessUtil::class.java.getDeclaredField("myInstance").apply { isAccessible = true }
                val instance = instanceField.get(null) as? SNodeAccessUtilImpl ?: return@runCatching null
                val guardField = SNodeAccessUtilImpl::class.java
                    .getDeclaredField("ourSetReferentEventHandlersInProgress").apply { isAccessible = true }
                @Suppress("UNCHECKED_CAST")
                guardField.get(instance) as ThreadLocal<MutableSet<MpsPair<SNode, SReferenceLink>>>
            }.getOrNull()
        }

        fun <T> withGuard(node: SNode, link: SReferenceLink, onReentry: () -> T, body: () -> T): T {
            val held = inProgress?.get() ?: return body()
            val key = MpsPair(node, link)
            if (key in held) return onReentry()
            held.add(key)
            try {
                return body()
            } finally {
                held.remove(key)
            }
        }
    }

    /** [setResolvedReference] for a pointer; one that does not resolve is stored as is, without text. */
    protected fun setResolvedReference(node: SNode, link: SReferenceLink, target: SNodeReference, repository: SRepository) {
        val resolved = target.resolve(repository)
        if (resolved != null) setResolvedReference(node, link, resolved) else node.setReference(link, target)
    }

    /** Refreshes the stored text of [reference] when its target resolves; see [setResolvedReference]. */
    private fun refreshResolveInfo(reference: SReference) {
        val staticRef = reference as? StaticReference ?: return
        val target = SNodeOperations.getTargetNodeSilently(staticRef) ?: return
        staticRef.resolveInfo = resolveInfoOf(target)
    }

    // What ResolveInfoUpdater stores on save (the deprecated jetbrains.mps.util.SNodeOperations.getResolveInfo).
    // SNodeAccessUtil applies constraint getters: a LinkDeclaration's resolveInfo is its role.
    private fun resolveInfoOf(target: SNode): String? {
        val resolveInfo = if (target.concept.isSubConceptOf(IRESOLVE_INFO_CONCEPT)) SNodeAccessUtil.getPropertyValue(target, IRESOLVE_INFO_PROPERTY) as? String else null
        return resolveInfo ?: SNodeAccessUtil.getPropertyValue(target, SNodeUtil.property_INamedConcept_name) as? String
    }

    private fun restoreReference(node: SNode, link: SReferenceLink, target: ResolveInfo?) {
        if (target == null) {
            node.dropReference(link)
        }
        else {
            node.setReference(link, target)
        }
    }

    /**
     * The writer gate of one tool call (D112): classifies each concept once, refuses one its runtime
     * cannot serve, and tells a stale runtime from an authoring error when a feature lookup misses.
     */
    protected inner class ConceptGate(
        private val mpsProject: MPSProject,
        /**
         * The languages the call's blueprints imported into their target model (on a dry run: would
         * have imported), in first-import order. The import is the editor's paste-with-required-imports,
         * made visible: the response lists it ([addedUsedLanguagesDetails]) rather than doing it silently.
         * A caller that creates the gate inside a helper passes its own set to read it afterwards.
         */
        val addedLanguages: MutableSet<SLanguage> = LinkedHashSet()
    ) {
        private val declarations = HashMap<SAbstractConcept, SNode?>()
        private val verdicts = HashMap<SAbstractConcept, ConceptReadiness>()
        private val madeImports = ArrayList<Pair<SModelInternal, SLanguage>>()

        /** Records that a blueprint needs [language] in [model]; [made] when the import really happened (not a dry run). */
        fun recordImport(model: SModelInternal, language: SLanguage, made: Boolean) {
            addedLanguages.add(language)
            if (made) madeImports.add(model to language)
        }

        /**
         * Removes the imports this call made, for a write that failed: a command does not roll back,
         * and a refused or failed blueprint must leave the model's used languages as they were —
         * otherwise the import would be a silent side effect no response reports (D130).
         */
        fun undoImports() {
            for ((model, language) in madeImports.asReversed()) {
                runCatching { if (model.importedLanguageIds().contains(language)) model.deleteLanguageId(language) }
                    .onFailure { logger.warn("Could not undo the import of '${language.qualifiedName}' into ${(model as? SModel)?.name ?: model}", it) }
            }
            madeImports.clear()
            addedLanguages.clear()
        }

        private fun declarationOf(concept: SAbstractConcept): SNode? {
            if (concept in declarations) return declarations[concept]
            val declaration = concept.sourceNode?.resolve(mpsProject.repository)
                ?: if (concept.isValid) null else resolveConceptNodePreferringProject(mpsProject, PersistenceFacade.getInstance().asString(concept))
            declarations[concept] = declaration
            return declaration
        }

        /** Throws [McpLanguageNotBuiltException] when [concept]'s language has no runtime or its runtime does not know it. */
        fun require(concept: SAbstractConcept, subject: String, consequence: String = BLUEPRINT_NOT_BUILT) {
            val readiness = verdicts.getOrPut(concept) { LanguageReadiness.ofIgnoringStaleness(concept, declarationOf(concept), mpsProject) }
            if (readiness is ConceptReadiness.NotBuilt) throw LanguageReadiness.notBuilt(subject, readiness, consequence)
        }

        /**
         * For a [kind] lookup of [name] that missed on a concept [require] passed: the stale-runtime refusal
         * when the structure model declares the feature, null when it does not (an authoring error).
         */
        internal fun staleFeature(
            concept: SAbstractConcept,
            kind: StructureDeclarations.FeatureKind,
            name: String,
            path: String,
            consequence: String = BLUEPRINT_NOT_BUILT
        ): McpLanguageNotBuiltException? {
            val declaration = declarationOf(concept) ?: return null
            StructureDeclarations.declaredFeature(declaration, kind, name) ?: return null
            val structureModel = declaration.model ?: return null
            val stale = LanguageReadiness.of(concept, declaration, mpsProject) as? ConceptReadiness.NotBuilt.Stale
                ?: (structureModel.module as? Language).let { module ->
                    ConceptReadiness.NotBuilt.Stale(
                        module?.moduleName ?: concept.language.qualifiedName, module, structureModel,
                        LanguageReadiness.foreignBuildProjectPath(module, mpsProject),
                    )
                }
            val what = when (kind) {
                StructureDeclarations.FeatureKind.PROPERTY -> "Property"
                StructureDeclarations.FeatureKind.CHILD -> "Child role"
                StructureDeclarations.FeatureKind.REFERENCE -> "Reference role"
            }
            return LanguageReadiness.notBuilt(
                "$what '$name' at $path is declared on concept '${structureQualifiedName(concept)}' in the structure model but missing from its built runtime",
                stale, consequence
            )
        }
    }

    protected fun readNodeJsonOrFile(jsonOrPath: String?, dryRun: Boolean = false): String? {
        return readJsonOrFile(jsonOrPath, dryRun)?.let { unwrapNodeJsonEnvelope(it) }
    }

    private fun unwrapNodeJsonEnvelope(json: String): String {
        val trimmed = json.trimStart()
        if (!trimmed.startsWith("{") || !trimmed.contains("\"ok\"")) return json
        val obj = try {
            JsonParser.parseString(json).takeIf { it.isJsonObject }?.asJsonObject ?: return json
        } catch (e: JsonSyntaxException) {
            return json
        }
        if (!obj.has("ok")) return json

        val ok = try {
            obj.get("ok").asBoolean
        } catch (e: IllegalStateException) {
            return json
        } catch (e: UnsupportedOperationException) {
            return json
        }
        if (!ok) {
            val error = obj.get("error")?.takeIf { it.isJsonPrimitive }?.asString ?: "unknown error"
            throw McpInvalidRequestException("MCP response envelope contains an error instead of node JSON data: $error")
        }

        val data = obj.get("data") ?: return json
        if (!data.isJsonObject && !data.isJsonArray) {
            throw McpInvalidRequestException("MCP response envelope data is not a node JSON blueprint object or array")
        }
        return data.toString()
    }

    private fun JsonObject.requireArray(field: String, path: String): JsonArray? {
        val element = get(field) ?: return null
        if (!element.isJsonArray) {
            throw McpInvalidRequestException(blueprintArrayShapeMessage(this, field, path))
        }
        return element.asJsonArray
    }

    /**
     * The rejection for a blueprint field that is not an array. Workers write `properties` / `references` /
     * `children` as maps (`{"text": "…"}`, `{"uses": [ … ]}`) or drop the `[ ]` around a single entry, so the
     * message tells the two apart, shows the caller's own map rewritten into the array form, and reports every
     * such field of [owner] at once. `nodes` given as an object is a single node that still belongs in an array.
     */
    private fun blueprintArrayShapeMessage(owner: JsonObject, field: String, path: String): String {
        if (field == "nodes") {
            val element = owner.get(field)
            return if (element.isJsonObject) {
                "'nodes' at $path must be a JSON array, but got an object: a single node still goes in an array, \"nodes\":[{…}]."
            } else {
                "'nodes' at $path must be a JSON array of node blueprints, but got ${jsonKind(element)}."
            }
        }
        val fields = BLUEPRINT_LIST_FIELDS.keys.filter { other ->
            other == field || owner.get(other)?.let { !it.isJsonArray } == true
        }
        // Shrink the echo until the message fits; the shape sentence alone is what matters most.
        for (maxEntries in intArrayOf(5, 3, 1, 0)) {
            val message = fields.joinToString(" ") { describeNonArrayField(it, owner.get(it), path, maxEntries) } +
                " " + BLUEPRINT_SHAPE_SENTENCE
            if (message.length <= SHAPE_MESSAGE_BUDGET || maxEntries == 0) return message
        }
        error("unreachable")
    }

    private fun describeNonArrayField(field: String, element: JsonElement, path: String, maxEntries: Int): String {
        val entryShape = BLUEPRINT_LIST_FIELDS.getValue(field)
        if (!element.isJsonObject) {
            return "'$field' at $path must be an array of $entryShape objects, but got ${jsonKind(element)}."
        }
        val obj = element.asJsonObject
        if (isSingleBlueprintEntry(field, obj)) {
            return "'$field' at $path must be a JSON array; this object is a single entry with the [ ] missing: " +
                "write \"$field\":[{…}]."
        }
        val entries = obj.entrySet().toList()
        val rendered = entries.take(maxEntries).map { (key, value) ->
            val k = echoKey(key)
            when (field) {
                "properties" -> "{\"name\":$k,\"value\":${echoValue(value)}}"
                "references" -> "{\"role\":$k,\"target\":${echoValue(value)}}"
                else -> "{\"role\":$k,\"nodes\":[…]}"
            }
        } + if (entries.size > maxEntries) listOf("…") else emptyList()
        return "'$field' at $path must be an array of $entryShape objects, not a map. " +
            "Write it as \"$field\":[${rendered.joinToString(",")}]."
    }

    /**
     * True when [obj] has the keys of one [field] entry and no key a real entry cannot carry. The key sets are
     * what `print_node` emits plus the reader's alternatives (`targetReference`, the `declared:false` marker). A
     * property entry needs `value` too: a lone `{"name": X}` is a map that sets `name`.
     */
    private fun isSingleBlueprintEntry(field: String, obj: JsonObject): Boolean {
        val keys = obj.keySet()
        return when (field) {
            "properties" -> keys.containsAll(listOf("name", "value")) && PROPERTY_ENTRY_KEYS.containsAll(keys)
            "references" -> "role" in keys && ("target" in keys || "targetReference" in keys) &&
                REFERENCE_ENTRY_KEYS.containsAll(keys)
            "children" -> keys.containsAll(listOf("role", "nodes")) && CHILDREN_ENTRY_KEYS.containsAll(keys)
            else -> false
        }
    }

    /**
     * A primitive in full, as the JSON string the reader accepts (`10` → `"10"`). The message says "Write it as",
     * so a value is never cut inside its quotes: a pasted truncation would be stored with `ok:true`. A huge
     * primitive, and any non-primitive value, becomes a bare `…`, which fails to parse if pasted.
     */
    private fun echoValue(value: JsonElement): String = when {
        value.isJsonNull -> "null"
        value.isJsonPrimitive && value.asString.length <= ECHO_VALUE_FULL_MAX -> JsonPrimitive(value.asString).toString()
        else -> "…"
    }

    /** A key cut to a hint; a pasted truncated name fails loudly as an unknown feature. */
    private fun echoKey(s: String): String =
        JsonPrimitive(if (s.length > ECHO_KEY_MAX) s.take(ECHO_KEY_MAX) + "…" else s).toString()

    private fun jsonKind(element: JsonElement?): String = when {
        element == null || element.isJsonNull -> "null"
        element.isJsonObject -> "an object"
        element.isJsonPrimitive && element.asJsonPrimitive.isString -> "a string"
        element.isJsonPrimitive && element.asJsonPrimitive.isNumber -> "a number"
        element.isJsonPrimitive && element.asJsonPrimitive.isBoolean -> "a boolean"
        else -> element.javaClass.simpleName
    }

    /**
     * Builds a detached [SNode] tree from a JSON blueprint, for a node without a parent: a root or a
     * console command. The caller attaches the result. The tree is built top-down ([fillChildren]), so a
     * nested child's factory sees its parent chain up to the result, which is not yet in the model — the
     * same as the editor's New Root. A caller attaching the result under a live node uses [createNode]
     * and [fillChildren] instead, so the nested factories also see the live ancestors.
     *
     * [readinessProject] classifies the blueprint's concepts ([ConceptGate]); it defaults to [mpsProject]
     * and is given alone by a caller that resolves concepts repository-wide. Without either the gate is skipped.
     */
    fun instantiateNode(
        jsonObject: JsonObject,
        model: SModel,
        dryRun: Boolean = false,
        jsonPath: String = "$",
        warnings: MutableList<String>? = null,
        mpsProject: MPSProject? = null,
        readinessProject: MPSProject? = mpsProject
    ): SNode = instantiateNode(jsonObject, model, dryRun, jsonPath, warnings, mpsProject, readinessProject?.let { ConceptGate(it) })

    /** [instantiateNode] with a caller-held [gate], so a batch classifies each concept once. */
    protected fun instantiateNode(
        jsonObject: JsonObject,
        model: SModel,
        dryRun: Boolean,
        jsonPath: String,
        warnings: MutableList<String>?,
        mpsProject: MPSProject?,
        gate: ConceptGate?,
        requireRootable: Boolean = false,
        deferredWrites: DeferredConstraintWrites? = null,
        explicitTargets: MutableSet<Pair<SNode, SReferenceLink>>? = null,
    ): SNode {
        val newNode = createNode(
            jsonObject, model, dryRun, jsonPath, warnings, mpsProject, gate,
            enclosingNode = null, link = null, index = -1, requireRootable = requireRootable,
            deferredWrites = deferredWrites, explicitTargets = explicitTargets,
        )
        fillChildren(
            newNode, jsonObject, model, dryRun, jsonPath, warnings, mpsProject, gate,
            deferredWrites = deferredWrites, explicitTargets = explicitTargets,
        )
        return newNode
    }

    /**
     * Creates the blueprint's top node — concept, node factory, `name`, properties and references —
     * without its children, which [fillChildren] adds.
     *
     * [enclosingNode] is the node the result will become a child of. It is handed to the concept's node
     * factories, several of which need it — `jetbrains.mps.lang.behavior`'s `ConceptMethod` factory reads
     * the enclosing `ConceptBehavior` to decide `isAbstract` / `isVirtual`, and
     * `jetbrains.mps.lang.structure`'s `SetStructureIds` scans the enclosing concept declaration so a
     * generated `propertyId` / `linkId` / `memberId` cannot collide with a sibling's.
     *
     * [link] and [index] are the role and the position the result takes under [enclosingNode], handed to
     * the factories as given. Always pass the index explicitly: `setupNode`'s own fallback counts the
     * role's current children, which is the wrong slot for a replacement or a single-cardinality role.
     * A node without a parent passes `null` and `-1`, as the editor's New Root does.
     */
    private fun createNode(
        jsonObject: JsonObject,
        model: SModel,
        dryRun: Boolean,
        jsonPath: String,
        warnings: MutableList<String>?,
        mpsProject: MPSProject?,
        gate: ConceptGate?,
        enclosingNode: SNode?,
        link: SContainmentLink?,
        index: Int,
        requireRootable: Boolean = false,
        deferredWrites: DeferredConstraintWrites? = null,
        explicitTargets: MutableSet<Pair<SNode, SReferenceLink>>? = null,
    ): SNode {
        val conceptName = jsonObject.optionalBlueprintString("concept", jsonPath)
        val conceptRef = jsonObject.optionalBlueprintString("conceptReference", jsonPath)
        
        if (conceptName.isNullOrBlank() && conceptRef.isNullOrBlank()) {
            throw McpInvalidRequestException("Missing 'concept' or 'conceptReference' property in JSON at path '$jsonPath'")
        }
        val displayConcept = conceptName?.takeIf { it.isNotBlank() } ?: conceptRef?.takeIf { it.isNotBlank() }
        rejectUnloadedConceptRecord(jsonObject, jsonPath, displayConcept)

        // Try conceptReference first (c:... form), fall back to concept name if it fails or is absent.
        // Name-based resolution is more reliable because agents tend to get names right
        // but occasionally produce slightly incorrect concept reference IDs.
        val repository = mpsProject?.repository ?: model.repository
        val resolve = { ref: String ->
            if (mpsProject != null) resolveConceptPreferringProject(mpsProject, ref) else resolveConcept(model.repository, ref)
        }
        val rawByRef = if (!conceptRef.isNullOrBlank() && !isUnqualifiedConceptName(conceptRef)) resolve(conceptRef) else null
        val byRef = rawByRef as? SConcept
        var resolvedFromShortName = false
        var shortNameWarning: String? = null
        val rawByName: SAbstractConcept? = if (byRef != null || conceptName.isNullOrBlank()) {
            null
        } else if (isUnqualifiedConceptName(conceptName)) {
            when (val resolved = resolveShortConceptInScope(
                repository = repository,
                model = model,
                simpleName = conceptName,
                extraLanguages = gate?.addedLanguages.orEmpty(),
                pathSuffix = " at $jsonPath",
            ) { candidate ->
                isConcreteConcept(candidate, repository) && when {
                    link != null -> candidate.isSubConceptOf(link.targetConcept)
                    enclosingNode == null && requireRootable -> isRootable(candidate, repository)
                    else -> true
                }
            }) {
                is ShortConceptResolution.Resolved -> {
                    resolvedFromShortName = true
                    shortNameWarning = resolved.warning
                    resolved.concept
                }
                is ShortConceptResolution.NotFoundInScope -> null
                is ShortConceptResolution.Ambiguous -> {
                    val fqns = resolved.candidates.map { structureQualifiedName(it) }
                    throw McpInvalidRequestException(
                        "Ambiguous short concept name '$conceptName' at $jsonPath: matches ${fqns.size} in-scope concepts (${fqns.joinToString(", ")}). Use a fully qualified concept name.",
                        mapOf("candidates" to fqns)
                    )
                }
                is ShortConceptResolution.NoneAssignable -> {
                    val fqns = resolved.candidates.map { structureQualifiedName(it) }
                    val requirement = when {
                        link != null -> "a concrete subconcept of '${link.targetConcept.name}' for role '${link.name}'"
                        enclosingNode == null && requireRootable -> "a concrete rootable concept"
                        else -> "a concrete concept"
                    }
                    throw McpInvalidRequestException(
                        "Short concept name '$conceptName' at $jsonPath matches ${fqns.size} in-scope concepts (${fqns.joinToString(", ")}), none of which is $requirement. Use a fully qualified concept name.",
                        mapOf("candidates" to fqns)
                    )
                }
            }
        } else {
            resolve(conceptName)
        }
        val byName = rawByName as? SConcept
        if (!conceptRef.isNullOrBlank() && byRef == null && byName != null) {
            warnings?.add(
                "conceptReference '$conceptRef' at $jsonPath does not resolve to a loaded concrete concept and was ignored; " +
                    "the node was created from concept '$conceptName'"
            )
        }
        val sConcept = byRef ?: byName ?: run {
            // An interface concept resolves but no node can have it; saying "not found" would send the
            // caller looking for a concept it already named (D116).
            val (interfaceKey, interfaceValue) = when {
                rawByRef is SInterfaceConcept -> "conceptReference" to conceptRef
                rawByName is SInterfaceConcept -> "concept" to conceptName
                else -> null to null
            }
            if (interfaceKey != null) {
                throw McpInvalidRequestException(
                    "Concept '$interfaceValue' at $jsonPath ($interfaceKey) is an interface concept; a node needs a concrete concept"
                )
            }
            val hint = conceptHint(repository, mpsProject, conceptName, conceptRef)
            val isUnqualifiedMiss = !conceptName.isNullOrBlank() && isUnqualifiedConceptName(conceptName)
            throw McpNotFoundException(
                when {
                    conceptName.isNullOrBlank() -> "Concept reference '$conceptRef' not found at $jsonPath"
                    isUnqualifiedMiss && conceptRef.isNullOrBlank() ->
                        "Concept '$conceptName' not found in languages used by model '${model.name.value}' at $jsonPath " +
                            "(use a fully qualified concept name to auto-import a language)"
                    isUnqualifiedMiss ->
                        "Concept '$conceptName' with reference '$conceptRef' not found in languages used by model '${model.name.value}' at $jsonPath"
                    conceptRef.isNullOrBlank() -> "Concept '$conceptName' not found at $jsonPath"
                    else -> "Concept '$conceptName' with reference '$conceptRef' not found at $jsonPath"
                } + hint.messageSuffix,
                hint.details
            )
        }
        if (shortNameWarning != null) {
            warnings?.add(shortNameWarning)
        }

        // Import the language that owns the concept's id, never the concept's own adapter: a parsed
        // reference can carry a fabricated language id. Checked before the dry-run guard so a dry run
        // reports the same failure.
        val language = languageForId(repository, MetaIdHelper.getLanguage(sConcept.language))
            ?: throw McpNotFoundException("Language of concept '${sConcept.name}' at $jsonPath is not a loaded language: ${sConcept.language}")
        // Before the import, so a refused write leaves the model untouched; a dry run refuses alike.
        gate?.require(sConcept, "Concept '${structureQualifiedName(sConcept)}' at $jsonPath")
        if (!resolvedFromShortName && model is SModelInternal && !model.importedLanguageIds().contains(language)) {
            gate?.recordImport(model, language, made = !dryRun)
            if (!dryRun) model.addLanguage(language)
        }

        // Node factories (the language's "actions" aspect) must see the target model and the enclosing
        // node. Several of them set up state that cannot be derived from the concept alone:
        // `jetbrains.mps.lang.behavior`'s ConceptMethod factory walks up to the enclosing
        // ConceptBehavior to decide isAbstract/isVirtual, `jetbrains.mps.lang.structure`'s
        // SetStructureIds scans the model (or the enclosing concept declaration) so a generated
        // conceptId/propertyId/linkId cannot collide, and lightweight-DSL concepts such as
        // `MigrationScript` run a whole initializer off the model (fromVersion, the language-version
        // bump, model imports, a module dependency). Passing nulls here made those factories silently
        // no-op — every smodel helper on the path is null-tolerant, and the one real NPE is swallowed
        // by the DSL descriptor's own `catch (Exception e) { e.printStackTrace(); }` — so the caller
        // got an ordinary success envelope with a half-built node.
        //
        // Deliberately NOT SNodeFactoryOperations.createNewNode / NodeFactoryManager.createNode: those
        // also run createNodeStructure, which auto-fills every mandatory containment role with a default
        // concrete child. A blueprint is authoritative about the roles it names and the roles it omits are
        // the caller's to fill later, so we run setupNode alone and keep mandatory roles empty — the same
        // observable shape as before this call passed a model at all.
        //
        // A dry run withholds the model: factory side effects land on the model and module, not on the
        // detached node, and nothing rolls them back.
        val newNode = SModelOperations.createNewNode(if (dryRun) null else model, null, sConcept)
        if (!dryRun) {
            // A throwing factory must not turn an otherwise valid insert into a failure: it is not the
            // blueprint that is wrong. Report it and keep the node we have. Cancellation is not a
            // factory failure and must propagate.
            //
            // Note this only catches a factory that actually throws. A factory that swallows its own
            // exception is still invisible here — notably every `AutoInitDSLClass` initializer, which
            // runs through `DSLDescriptor.initializeInstance`'s own catch and only reaches idea.log.
            try {
                NodeFactoryManager.setupNode(newNode.concept, newNode, null, index, enclosingNode, link, model)
            } catch (t: Throwable) {
                rethrowIfCancellation(t)
                val detail = t.message ?: t.javaClass.name
                warnings?.add(
                    "node factory for concept '${sConcept.name}' at $jsonPath failed: $detail — " +
                        "the node was created but may be missing factory-initialized properties, " +
                        "children or references"
                )
                nodeOpsLogger.warn("node factory failed for concept '${sConcept.name}' at $jsonPath", t)
            }
        }

        // Properties
        val properties = jsonObject.requireArray("properties", jsonPath)
        val topLevelName = jsonObject.optionalBlueprintString("name", jsonPath)
        val printedPresentation = jsonObject.optionalBlueprintString("presentation", jsonPath)
        val parsedProperties = properties?.mapIndexed { propIndex, propElement ->
            val propPath = "$jsonPath.properties[$propIndex]"
            val propObject = propElement.asBlueprintObject(propPath)
            val propName = propObject.optionalBlueprintString("name", propPath)
            Triple(propPath, propObject, propName)
        }
        val hasStoredNameInProperties = parsedProperties?.any { (_, _, propName) -> propName == "name" } == true
        val isUneditedPresentationFallback = topLevelName != null &&
            !hasStoredNameInProperties &&
            printedPresentation != null &&
            topLevelName == printedPresentation
        // Constraint handlers are deferred (and run) only on a real write that collects them.
        val deferred = deferredWrites?.takeUnless { dryRun }
        val name = if (isUneditedPresentationFallback) null else topLevelName
        if (name != null && !hasStoredNameInProperties) {
            val nameProperty = SNodeUtil.property_INamedConcept_name
            if (sConcept.properties.contains(nameProperty)) {
                if (deferred != null) {
                    val priorRaw = newNode.getProperty(nameProperty)
                    val stagedRaw = setPropertyRaw(newNode, nameProperty, name)
                    recordPropertyWrite(deferred, newNode, nameProperty, name, previousRawValue = priorRaw, stagedRawValue = stagedRaw)
                } else {
                    setProperty(newNode, nameProperty, name)
                }
            }
        }

        if (parsedProperties != null) {
            for ((propPath, propObject, propName) in parsedProperties) {
                if (propName == null) continue
                val propValue = propObject.optionalBlueprintPropertyValue("value", propPath)
                val sProperty = sConcept.properties.find { it.name == propName }
                if (sProperty == null) {
                    gate?.staleFeature(sConcept, StructureDeclarations.FeatureKind.PROPERTY, propName, propPath)?.let { throw it }
                    if (isMarkedUndeclared(propObject)) {
                        warnings?.add(undeclaredPropertyWarning(propPath, propName, sConcept, stored = false))
                        continue
                    }
                    throw McpInvalidRequestException(
                        "Unknown property '$propName' at $propPath: " +
                                "concept '${sConcept.name}' has no such property" + knownPropertiesSuffix(sConcept)
                    )
                }
                if (isUnsetDefaultProperty(propObject, sProperty, propValue)) {
                    if (deferred != null) {
                        val priorRaw = newNode.getProperty(sProperty)
                        if (priorRaw != null) {
                            newNode.setProperty(sProperty, null)
                            recordPropertyWrite(deferred, newNode, sProperty, null, previousRawValue = priorRaw, stagedRawValue = null)
                        }
                    } else {
                        newNode.setProperty(sProperty, null)
                    }
                    continue
                }
                if (deferred != null) {
                    val priorRaw = newNode.getProperty(sProperty)
                    val stagedRaw = setPropertyRaw(newNode, sProperty, propValue)
                    recordPropertyWrite(deferred, newNode, sProperty, propValue, previousRawValue = priorRaw, stagedRawValue = stagedRaw)
                } else {
                    setProperty(newNode, sProperty, propValue)
                }
            }
        }

        // References BEFORE children, deliberately: [fillChildren] runs after this and hands each
        // child's node factory this node as its `enclosingNode`, and some factories read the
        // enclosing node's references — `jetbrains.mps.lang.behavior`'s ConceptMethod factory
        // follows `ConceptBehavior.concept` to decide isAbstract/isVirtual. Applying children first
        // left those references unset, so a one-call blueprint silently produced a different node
        // than the same content split across two calls: the same class of silent divergence this
        // method was fixed for.
        //
        // The trade-off, accepted: a reference given as a *name* is resolved against the role's
        // scope, and a scope that draws on this node's own children can no longer see them. That
        // direction fails loudly (an unresolved reference, reported in `warnings` and by
        // check_root_node_problems) rather than silently, which is the better failure.
        val references = jsonObject.requireArray("references", jsonPath)
        if (references != null) {
            references.forEachIndexed { index, refElement ->
                val refPath = "$jsonPath.references[$index]"
                val refObject = refElement.asBlueprintObject(refPath)
                val roleName = refObject.optionalBlueprintString("role", refPath) ?: return@forEachIndexed
                val targetRefStr = refObject.optionalBlueprintString("targetReference", refPath)
                    ?: refObject.optionalBlueprintString("target", refPath)
                val link = sConcept.referenceLinks.find { it.name == roleName }
                    ?: throw gate?.staleFeature(sConcept, StructureDeclarations.FeatureKind.REFERENCE, roleName, refPath)
                        ?: if (isMarkedUndeclared(refObject)) {
                        undeclaredRoleRejection("Reference role", roleName, refPath, sConcept, "stored reference")
                    } else McpInvalidRequestException(
                        "Unknown reference role '$roleName' at $refPath: " +
                                "concept '${sConcept.name}' has no such reference link" + knownReferenceRolesSuffix(sConcept)
                    )
                if (!targetRefStr.isNullOrEmpty()) {
                    val factoryTarget = if (deferred != null) previousTargetOf(newNode, link) else null
                    applyReferenceUpdate(
                        ownerNode = newNode,
                        link = link,
                        targetRefStr = targetRefStr,
                        model = model,
                        repository = model.repository,
                        parentConceptName = sConcept.name,
                        roleName = roleName,
                        errorPath = refPath,
                        xmlReferencePath = jsonPath,
                        xmlReferenceIndex = index,
                        dryRun = dryRun,
                        assignResolvedReferenceOnDryRun = true,
                        mpsProject = mpsProject,
                        deferDependencies = deferred != null,
                        explicitTargets = explicitTargets,
                    ).warning?.let { warnings?.add(it) }
                    if (deferred != null) {
                        // The node's factory may already have set this link; validate and
                        // onReferenceSet get that target as the previous one, and a rejection keeps it.
                        recordReferenceWrite(deferred, newNode, link, previous = factoryTarget)
                    }
                }
            }
        }

        return newNode
    }

    private fun isUnsetDefaultProperty(propObject: JsonObject, sProperty: SProperty, propValue: String?): Boolean {
        if (propObject.get("isDefault")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean != true) {
            return false
        }
        if (sProperty.type == SPrimitiveTypes.BOOLEAN) {
            return propValue == "false"
        }
        val defaultLiteral = defaultEnumLiteralName(sProperty)
        return defaultLiteral != null && propValue == defaultLiteral
    }

    /**
     * Adds the blueprint's `children` under [node], top-down: each child is created, attached, and only
     * then filled, so a factory at any depth sees its parent chain up to [node], and beyond it when the
     * caller attached [node] first — as in the editor, where a new node's enclosing node is always
     * attached. `jetbrains.mps.lang.editor`'s CellModel_Property factory, for one, walks up to a
     * CellModel_RefCell to set `readOnly` (MPS-40226).
     *
     * A factory may still change an ancestor after the ancestor's blueprint values were applied: the
     * blueprint wins over a node's own constructor and factories only.
     */
    private fun fillChildren(
        node: SNode,
        jsonObject: JsonObject,
        model: SModel,
        dryRun: Boolean,
        jsonPath: String,
        warnings: MutableList<String>?,
        mpsProject: MPSProject?,
        gate: ConceptGate?,
        deferredWrites: DeferredConstraintWrites? = null,
        explicitTargets: MutableSet<Pair<SNode, SReferenceLink>>? = null,
    ) {
        val sConcept = node.concept
        val children = jsonObject.requireArray("children", jsonPath) ?: return
        // Roles whose factory-produced content has already been dropped, see below.
        val clearedRoles = mutableSetOf<String>()
        children.forEachIndexed { roleIndex, childRoleElement ->
            val rolePath = "$jsonPath.children[$roleIndex]"
            val childRoleObject = childRoleElement.asBlueprintObject(rolePath)
            val roleName = childRoleObject.optionalBlueprintString("role", rolePath) ?: return@forEachIndexed
            val childNodes = childRoleObject.requireArray("nodes", rolePath) ?: return@forEachIndexed
            val link = sConcept.containmentLinks.find { it.name == roleName }
                ?: throw gate?.staleFeature(sConcept, StructureDeclarations.FeatureKind.CHILD, roleName, rolePath)
                    ?: if (isMarkedUndeclared(childRoleObject)) {
                    undeclaredRoleRejection("Child role", roleName, rolePath, sConcept, "stored children")
                } else McpInvalidRequestException(
                    "Unknown child role '$roleName' at $rolePath: " +
                            "concept '${sConcept.name}' has no such containment link" + knownChildRolesSuffix(sConcept)
                )
            // The blueprint is authoritative for the roles it names: drop whatever the node factory
            // put in this role so the two don't accumulate. Roles the blueprint does NOT name keep
            // their factory content — that is how `MigrationScript` keeps the `superclass` the
            // migration factory wires to its design-time-only classifier.
            // Guarded so a blueprint listing the same role twice doesn't wipe the children its own
            // earlier entry just added. Done before the role's first child is created, so the index
            // handed to that child's factory does not count the children about to be dropped.
            if (clearedRoles.add(roleName)) {
                node.getChildren(link).toList().forEach { it.delete() }
            }
            if (!dryRun && childNodes.size() > 0) deferredWrites?.blueprintRoles?.add(node to link)
            if (childNodes.size() > 0) addDeprecatedChildRoleWarning(warnings, sConcept, link, model.repository, dryRun)
            childNodes.forEachIndexed { nodeIndex, nodeElement ->
                val childPath = "$rolePath.nodes[$nodeIndex]"
                val childObject = nodeElement.asBlueprintObject(childPath)
                val childNode = createNode(
                    childObject, model, dryRun, childPath, warnings, mpsProject, gate,
                    enclosingNode = node, link = link, index = node.getChildren(link).count(),
                    deferredWrites = deferredWrites, explicitTargets = explicitTargets,
                )
                if (!childNode.concept.isSubConceptOf(link.targetConcept)) {
                    throw childAssignabilityFailure(childPath, childNode.concept, link, sConcept, model)
                }
                node.addChild(link, childNode)
                fillChildren(
                    childNode, childObject, model, dryRun, childPath, warnings, mpsProject, gate,
                    deferredWrites = deferredWrites, explicitTargets = explicitTargets,
                )
            }
        }
    }

    /** Runs [block]; when it throws, [gate]'s imports are undone before the throwable propagates. */
    private inline fun undoImportsOnFailure(gate: ConceptGate, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            gate.undoImports()
            throw t
        }
    }

    /**
     * [fillChildren] for the blueprint's top node [newNode], which the caller has attached unless this is
     * a dry run. A failure deletes [newNode] again, because a command does not roll back, and returns the
     * error envelope; success returns `null`.
     */
    private fun fillChildrenOrDelete(
        newNode: SNode,
        jsonObject: JsonObject,
        model: SModel,
        dryRun: Boolean,
        warnings: MutableList<String>,
        mpsProject: MPSProject,
        gate: ConceptGate,
        errorPrefix: String,
        deferredWrites: DeferredConstraintWrites? = null,
        explicitTargets: MutableSet<Pair<SNode, SReferenceLink>>? = null,
    ): String? {
        try {
            fillChildren(
                newNode, jsonObject, model, dryRun, "$", warnings, mpsProject, gate,
                deferredWrites = deferredWrites, explicitTargets = explicitTargets,
            )
            return null
        } catch (t: Throwable) {
            if (!dryRun) runCatching { newNode.delete() }.exceptionOrNull()?.let(t::addSuppressed)
            gate.undoImports()
            if (t !is Exception) throw t
            return instantiationFailed(errorPrefix, t, warnings)
        }
    }

    private fun failIfXMLReferenceIsUsed(targetRefStr: String, jsonPath: String, index: Int) {
        // Detect MPS XML short IDs (e.g. "23xMseU$JuM", "37ibr6CxHv8") — these are the compact
        // base-encoded form used inside .mps XML files and are NOT valid MCP node references.
        // Using them silently produces a null/dangling reference; fail loudly instead.
        //
        // Distinguishing them from plain identifiers (which the API legitimately accepts for
        // name-based auto-resolution) requires more than a generic [0-9A-Za-z$_]{8,20} match —
        // identifiers like "walkToWall" or "MyClassName" trip that filter. Real XML short IDs
        // additionally either start with a digit (illegal as the first char of a JVM identifier)
        // or contain '$' (technically legal but virtually never used in user-named things).
        if (looksLikeMpsXmlShortId(targetRefStr)) {
            throw McpInvalidReferenceException(
                "Invalid node reference at $jsonPath.references[$index]: " +
                        "'$targetRefStr' looks like an MPS XML short ID (from a .mps file). " +
                        "These cannot be used as target references — they are an internal encoding " +
                        "that differs from the persistent references used by the MCP API. " +
                        "Use the persistent reference from mps_mcp_print_node output instead " +
                        "(e.g. 'r:<modelId>/<nodeId>'). " +
                        "If the input is actually a legitimate name that happens to match this " +
                        "heuristic (8–20 chars containing '${'$'}' or leading digit, e.g. '_my_var${'$'}'), " +
                        "qualify it with a model prefix (e.g. 'my.model.NodeName') — names " +
                        "containing '.' bypass the check."
            )
        }
    }

    private fun looksLikeMpsXmlShortId(s: String): Boolean {
        if (s.length !in 8..20) return false
        if (s.contains('.') || s.startsWith("r:") || s.startsWith("i:")) return false
        if (!s.matches(Regex("[0-9A-Za-z\$_]+"))) return false
        // Containing '$' or starting with a digit are both illegal/extremely rare in plain
        // JVM identifiers but normal for MPS-encoded short IDs. Require at least one of these
        // to avoid false-positives on plain camelCase / PascalCase names.
        return s.contains('$') || s.first().isDigit()
    }

    /**
     * [needsScopeResolution] is true when the target is not yet bound to the node it should be: a
     * plain name stored as a dynamic reference, a persistent pointer that names no node, or a
     * dotted name that `resolveNodeReference` matched to a root by its whole name anywhere in the
     * repository. In that last case the stored text equals the input, and the role's scope gets to
     * re-resolve it, as `SET REFERENCE` promises for plain names. The referent set handler runs only
     * after that scope pass, on whatever the link then points at: the in-scope target, or the
     * repository-wide match when the scope cannot resolve the name (which the scope pass leaves in
     * place, as before this option existed). For a resolved target, `needsScopeResolution == false` is
     * exactly what [applyReferenceUpdate] records in its `explicitTargets` (the pins [performFixReferences]
     * leaves out of the scope pass).
     */
    private data class ReferenceApplyOutcome(val warning: String? = null, val needsScopeResolution: Boolean = true)

    private fun applyReferenceUpdate(
        ownerNode: SNode,
        link: SReferenceLink,
        targetRefStr: String,
        model: SModel,
        repository: SRepository,
        parentConceptName: String,
        roleName: String,
        errorPath: String,
        xmlReferencePath: String,
        xmlReferenceIndex: Int,
        dryRun: Boolean,
        assignResolvedReferenceOnDryRun: Boolean = false,
        validateXmlReference: Boolean = true,
        persistentReferencesOnly: Boolean = true,
        mpsProject: MPSProject? = null,
        runConstraintHandlers: Boolean = false,
        warnings: MutableList<String>? = null,
        deferDependencies: Boolean = false,
        explicitTargets: MutableSet<Pair<SNode, SReferenceLink>>? = null,
    ): ReferenceApplyOutcome {
        if (validateXmlReference) {
            failIfXMLReferenceIsUsed(targetRefStr, xmlReferencePath, xmlReferenceIndex)
        }
        val targetRef = if (persistentReferencesOnly) {
            resolveReferenceTarget(mpsProject, repository, targetRefStr, errorPath)
        } else {
            if (mpsProject != null) resolveNodeReferencePreferringProject(mpsProject, targetRefStr) else resolveNodeReference(repository, targetRefStr)
        }
        val targetNode = targetRef?.resolve(repository)
        if (targetNode != null) {
            validateReferenceTarget(targetNode, link, parentConceptName, roleName, errorPath)
            val matchedByName = resolveInfoOf(targetNode) == targetRefStr
            val runHandler = !dryRun && runConstraintHandlers && !matchedByName
            var accepted = true
            if (!dryRun || assignResolvedReferenceOnDryRun) {
                accepted = setResolvedReference(ownerNode, link, targetNode, runConstraintHandlers = runHandler, warnings = warnings)
            }
            // An explicit target (r:/i: or Model.Root) is bound as given: the scope pass of
            // performFixReferences must not re-resolve it by name (D249). A later write of the same
            // link in the blueprint replaces the pin.
            val key = ownerNode to link
            if (!dryRun && !matchedByName && !runHandler) explicitTargets?.add(key) else explicitTargets?.remove(key)
            when {
                dryRun || deferDependencies -> Unit
                // The handler may have pointed the link elsewhere; a rejected target adds nothing.
                runHandler -> if (accepted) addDependenciesForLinkTarget(ownerNode, link)
                // A repository-wide match the handler has not seen yet: the caller adds them after it.
                runConstraintHandlers && matchedByName -> Unit
                else -> ensureReferenceDependencies(model, targetRef, targetNode)
            }
            return ReferenceApplyOutcome(needsScopeResolution = matchedByName)
        }
        explicitTargets?.remove(ownerNode to link)
        if (targetRef != null) {
            if (!dryRun || assignResolvedReferenceOnDryRun) {
                ownerNode.setReference(link, targetRef)
            }
            // A persistent ref that parses but names no node: the write stores a pointer to nothing.
            if (dryRun) return ReferenceApplyOutcome(warning = dryRunReferenceWarning(errorPath, targetRefStr))
        } else if (!dryRun) {
            ownerNode.setReference(link, ResolveInfo.of(targetRefStr))
        } else {
            return ReferenceApplyOutcome(warning = dryRunReferenceWarning(errorPath, targetRefStr))
        }
        return ReferenceApplyOutcome()
    }

    // A dry run resolves only persistent targets (see resolveReferenceTarget). A plain name is never
    // looked up, so it is listed whether or not it exists; the write stores it as a dynamic reference
    // that the fix-references pass resolves in the role's scope. The per-reference line stays short;
    // withDryRunReferenceRule adds the explanation once per response (D81).
    private fun dryRunReferenceWarning(errorPath: String, targetRefStr: String): String = when {
        targetRefStr.startsWith("r:") || targetRefStr.startsWith("i:") ->
            "Dry run at $errorPath: target '$targetRefStr' names no node; the write will leave it broken."
        targetRefStr.contains(".") ->
            "Dry run at $errorPath: target '$targetRefStr' matches no Model.Root and no root of that name; " +
                "it will very likely stay broken. Use an r:/i: reference, or Model.Root with the model's long name."
        else -> "Dry run at $errorPath: target '$targetRefStr'$NAME_NOT_LOOKED_UP"
    }

    /**
     * Appends the dry-run reference rule once when [warnings] holds at least one plain-name warning,
     * so a blueprint with many name targets does not repeat the explanation per reference.
     */
    protected fun withDryRunReferenceRule(warnings: List<String>): List<String> =
        if (warnings.any { it.endsWith(NAME_NOT_LOOKED_UP) }) warnings + DRY_RUN_REFERENCE_RULE else warnings

    /**
     * A detached stand-in for [root] as a rewrite would leave it, so a dry run's validators see the
     * blueprint's state rather than the live root's: the kept `name` when the blueprint omits it,
     * the staged property values (raw), the staged children (detached dry-run trees, now under the
     * stand-in) and the staged references whose targets resolved. A by-name target is not looked
     * up on a dry run, so it is missing here. The stand-in has no model, like an inserted root
     * before it is attached.
     */
    private fun dryRunPreviewRoot(
        root: SNode,
        originalRawName: String?,
        stagedProperties: List<Pair<SProperty, String?>>,
        stagedChildren: List<Pair<SContainmentLink, SNode>>,
        stagedTargets: List<Pair<SReferenceLink, SNode>>,
    ): SNode {
        val preview = SModelOperations.createNewNode(null, null, root.concept)
        val nameProperty = SNodeUtil.property_INamedConcept_name
        if (stagedProperties.none { it.first == nameProperty } && root.concept.properties.contains(nameProperty)) {
            preview.setProperty(nameProperty, originalRawName)
        }
        stagedProperties.forEach { (property, value) -> setPropertyRaw(preview, property, value) }
        stagedChildren.forEach { (link, child) -> preview.addChild(link, child) }
        stagedTargets.forEach { (link, target) -> preview.setReferenceTarget(link, target) }
        return preview
    }

    /**
     * The property values of the detached dry-run [trees] (and the [rootValues] a root rewrite would
     * write, checked on its preview root, whose own other properties are not checked) that the real write under `runConstraintHandlers=true` would refuse:
     * the data type and validator checks of [propertyValueProblem], with the whole blueprint in place.
     * Setters and referent set handlers are not simulated. Each refusal is added to [warnings],
     * followed once by [DRY_RUN_PROPERTY_RULE] (D215).
     */
    protected fun addDryRunPropertyProblems(
        trees: List<SNode>,
        warnings: MutableList<String>,
        rootValues: List<Triple<SNode, SProperty, String?>> = emptyList(),
    ) {
        val values = rootValues.filter { it.third != null } + trees.flatMap { tree ->
            org.jetbrains.mps.openapi.model.SNodeUtil.getDescendants(tree).flatMap { node ->
                node.properties.map { Triple(node, it, node.getProperty(it)) }
            }
        }
        val problems = values.mapNotNull { (node, property, text) ->
            if (text == null || property.type is InvalidDataType) return@mapNotNull null
            propertyValueProblem(node, property, parsePropertyValue(property, text), text, dryRun = true)
        }
        if (problems.isEmpty()) return
        problems.forEach { warnings += "$it; the write would not store it (pass runConstraintHandlers=false to store it as given)" }
        warnings += DRY_RUN_PROPERTY_RULE
    }

    private fun resolveReferenceTarget(mpsProject: MPSProject?, repository: SRepository, targetRefStr: String, errorPath: String): SNodeReference? {
        failIfFeatureIdIsUsed(targetRefStr, errorPath)
        failIfNodeIdIsAName(repository, targetRefStr, errorPath)
        val isPersistentRef = targetRefStr.startsWith("r:") || targetRefStr.startsWith("i:") || targetRefStr.contains(".")
        if (!isPersistentRef) return null
        if (mpsProject == null) return resolveNodeReference(repository, targetRefStr)

        resolveNodeReference(mpsProject, targetRefStr)?.let { return it }
        return resolveNodeReference(repository, targetRefStr)
    }

    /**
     * Rejects a `featureId` from `mps_mcp_get_concept_details` (`<languageUUID>/<conceptId>/<featureId>`)
     * given as a reference target. It is no node reference, so it used to be stored as a dynamic reference
     * that never resolves (a dry run did not even warn). Rejected rather than resolved, like an XML short
     * id, so the caller learns the declaration's `sourceNode` is what a reference takes.
     */
    private fun failIfFeatureIdIsUsed(targetRefStr: String, errorPath: String) {
        val match = FEATURE_ID_SHAPE.matchEntire(targetRefStr) ?: return
        val prefix = "Invalid node reference at $errorPath: '$targetRefStr' is a featureId (the encoded " +
            "<languageUUID>/<conceptId>/<featureId> triple from mps_mcp_get_concept_details), not a node reference."
        val generic = McpInvalidReferenceException(
            "$prefix Pass the feature declaration's `sourceNode` from mps_mcp_get_concept_details instead."
        )
        val (languageId, conceptNumber, featureNumber) = match.destructured
        val featureId = featureNumber.toLongOrNull()
        if (featureId == null || conceptNumber.toLongOrNull() == null) throw generic
        val conceptId = SConceptId.deserialize("$languageId/$conceptNumber")
        // An unbuilt (hollow) language has no descriptor; IllegalConceptDescriptor would log on every lookup.
        val concept = ConceptRegistry.getInstance().getConceptDescriptor(conceptId)
            .takeUnless { it is IllegalConceptDescriptor } ?: throw generic
        val (kind, name, sourceNode) = concept.getPropertyDescriptor(SPropertyId(conceptId, featureId))
            ?.let { Triple("property", it.name, it.sourceNode) }
            ?: concept.getLinkDescriptor(SContainmentLinkId(conceptId, featureId))
                ?.let { Triple("child role", it.name, it.sourceNode) }
            ?: concept.getRefDescriptor(SReferenceLinkId(conceptId, featureId))
                ?.let { Triple("reference role", it.name, it.sourceNode) }
            ?: throw generic
        val conceptName = concept.conceptFqName.substringAfterLast('.')
        val declaration = sourceNode?.let { "'${PersistenceFacade.getInstance().asString(it)}'" }
            ?: "its `sourceNode` from mps_mcp_get_concept_details"
        throw McpInvalidReferenceException(
            "$prefix It identifies the $kind '$name' of concept '$conceptName'; a reference to that declaration " +
                "takes its `sourceNode`: set the target to $declaration."
        )
    }

    /**
     * Rejects a model reference followed by a node **name** where the node id goes
     * (`r:<uuid>(<model>)/SumExpr`). No node id parses from a name, so the target used to be stored
     * as a dynamic reference that never resolves, under `ok:true` (D271). The refusal names the
     * root of that name in that model when there is one.
     */
    private fun failIfNodeIdIsAName(repository: SRepository, targetRefStr: String, errorPath: String) {
        // A nameless `r:<uuid>/SumExpr` is checked in its completed form.
        val completed = completeNamelessModelReference(repository, targetRefStr)?.text ?: targetRefStr.trim()
        val match = MODEL_REFERENCE_WITH_NODE_PART.matchEntire(completed) ?: return
        val (modelText, nodePart) = match.destructured
        // Only an identifier: no node id has that shape (a regular id is numeric, a foreign one starts
        // with `~`, a stub one with `^`, a typed one holds `:`), and no escaping is involved.
        if (!IDENTIFIER.matches(nodePart)) return
        val facade = PersistenceFacade.getInstance()
        val model = try {
            withoutInvalidModule(facade.createModelReference(modelText)).resolve(repository)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
        val roots = model?.rootNodes?.filter { it.name == nodePart }.orEmpty()
        val advice = when {
            roots.size == 1 -> " The root '$nodePart' of model '${model!!.name.value}' is '${facade.asString(roots.single().reference)}': set the target to that reference."
            roots.size > 1 -> " Model '${model!!.name.value}' has ${roots.size} roots named '$nodePart': " +
                roots.joinToString(", ") { "'${facade.asString(it.reference)}'" } + "."
            model != null -> " Model '${model.name.value}' has no root named '$nodePart'; give the node's own reference, or the bare name '$nodePart' to resolve it in the role's scope."
            else -> ""
        }
        throw McpInvalidReferenceException(
            "Invalid node reference at $errorPath: '$targetRefStr' has '$nodePart' where the node id goes; " +
                "a node reference ends in the node id (r:<uuid>(<model>)/<numeric id>), not a name.$advice"
        )
    }

    private fun validateReferenceTarget(
        targetNode: SNode,
        link: SReferenceLink,
        parentConceptName: String,
        roleName: String,
        errorPath: String
    ) {
        if (!targetNode.concept.isSubConceptOf(link.targetConcept)) {
            throw assignabilityFailure(errorPath, targetNode.concept, link.targetConcept, parentConceptName, roleName) {
                AssignabilityHints.referenceTargetHint(targetNode, link)
            }
        }
    }

    protected fun childAssignabilityFailure(
        jsonPath: String,
        actual: SAbstractConcept,
        link: SContainmentLink,
        parentConcept: SAbstractConcept,
        model: SModel
    ): AssignabilityException =
        assignabilityFailure(jsonPath, actual, link.targetConcept, parentConcept.name, link.name) {
            AssignabilityHints.wrapperHint(actual, link, parentConcept, model)
        }

    /**
     * The one way to build an [AssignabilityException]. [hint] is best-effort: it reads every deployed
     * language's runtime descriptors, and a failure there must not replace the assignability error.
     */
    private fun assignabilityFailure(
        jsonPath: String,
        actual: SAbstractConcept,
        expected: SAbstractConcept,
        parentConceptName: String,
        role: String,
        hint: () -> AssignabilityHint?
    ): AssignabilityException {
        val computedHint = try {
            hint()
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            nodeOpsLogger.warn("Failed to compute the assignability hint at $jsonPath", e)
            null
        }
        return AssignabilityException(jsonPath, actual.name, listOf(expected.name), parentConceptName, role, computedHint)
    }

    /**
     * The `INVALID_REQUEST` envelope for a blueprint that failed to instantiate. Keeps the exception's
     * `details` (an assignability hint's candidates), which a bare `e.message` rewrap would drop.
     */
    protected fun instantiationFailed(prefix: String, e: Exception, warnings: List<String> = emptyList()): String {
        rethrowIfCancellation(e)
        return errJson(
            "$prefix: ${e.message}",
            if (e is McpLanguageNotBuiltException) McpErrorCode.LANGUAGE_NOT_BUILT else McpErrorCode.INVALID_REQUEST,
            (e as? McpUserException)?.errorDetails.orEmpty(),
            warnings
        )
    }

    /** [ensureReferenceDependencies] for whatever [link] of [node] points at now, if it resolves. */
    private fun addDependenciesForLinkTarget(node: SNode, link: SReferenceLink) {
        val model = node.model ?: return
        val target = node.getReference(link)?.let { SNodeOperations.getTargetNodeSilently(it) } ?: return
        ensureReferenceDependencies(model, target.reference, target)
    }

    /**
     * True when [model] already sees [targetModelRef] without a new import: the model itself, a
     * direct import, or an accessory model of a used language, which the IDE does not import either
     * (`ModelDependencyUpdate` counts accessory models as imported; see [accessoryModelsOfUsedLanguages]).
     */
    private fun isVisibleWithoutImport(
        model: SModel,
        targetModelRef: SModelReference,
        implicitImports: Lazy<Set<SModelReference>> = implicitImportsOf(model),
    ): Boolean {
        if (model.reference == targetModelRef) return true
        if ((model as? SModelInternal)?.modelImports?.contains(targetModelRef) == true) return true
        return targetModelRef in implicitImports.value
    }

    /** The models [model] sees through its used languages (their accessory models), computed on first use. */
    private fun implicitImportsOf(model: SModel): Lazy<Set<SModelReference>> = lazy { accessoryModelsOfUsedLanguages(model) }

    private fun ensureReferenceDependencies(model: SModel, targetRef: SNodeReference, targetNode: SNode) {
        val targetModelRef = targetRef.modelReference ?: return
        val editableModel = model as? SModelInternal ?: return
        if (isVisibleWithoutImport(model, targetModelRef)) return
        editableModel.addModelImport(targetModelRef)

        val targetModule = targetNode.model?.module ?: return
        val currentModule = model.module ?: return
        if (targetModule != currentModule) {
            (currentModule as? AbstractModule)?.addDependency(targetModule.moduleReference, false)
        }
    }

    /**
     * True when a blueprint entry carries `"declared": false`: `print_node` marks a stored feature
     * that the node's concept does not declare this way (D89). The readers only consult the flag
     * when the feature name is not found among the concept's declared features, so an entry whose
     * role exists again (the language was built since the printout) is applied normally.
     */
    private fun isMarkedUndeclared(entry: JsonObject): Boolean {
        val flag = entry.get("declared")
        return flag != null && flag.isJsonPrimitive && flag.asJsonPrimitive.isBoolean && !flag.asBoolean
    }

    /** The warning for a skipped `declared:false` property; [stored] is true on the update path. */
    private fun undeclaredPropertyWarning(path: String, propName: String, concept: SAbstractConcept, stored: Boolean): String =
        "$path: property '$propName' is marked declared:false and concept '${concept.name}' does not declare it; " +
            if (stored) "its stored value was left as it is (mps_mcp_update_node SET PROPERTY '$propName' null removes it)" else "it was not applied"

    /**
     * The rejection for a `declared:false` child role or reference. Skipping it would hide that a
     * full-root update deletes every stored child and reference before re-applying the blueprint.
     */
    private fun undeclaredRoleRejection(
        kind: String,
        roleName: String,
        path: String,
        concept: SAbstractConcept,
        storedWhat: String
    ): McpInvalidRequestException = McpInvalidRequestException(
        "$kind '$roleName' at $path is marked declared:false: concept '${concept.name}' does not declare it " +
            "(its language runtime lacks the role, or the role was removed). Remove the entry from the blueprint " +
            "(mps_mcp_update_root_node_from_json then deletes the $storedWhat of that role), or run " +
            "mps_mcp_alter_nodes MAKE with rebuild=true on the language module and print the node again."
    )

    /**
     * A printout record of a node whose concept is not loaded (`conceptLoaded:false`) cannot be
     * recreated: its properties would all be skipped and its roles rejected, so the node would come
     * back empty (D89). The alternative to rebuilding depends on where the record sits: a nested node can
     * be left out of the blueprint, but the top node of a request is the request itself, and the root
     * that [rewritesRoot] rewrites cannot be removed from its own blueprint.
     */
    private fun rejectUnloadedConceptRecord(
        jsonObject: JsonObject,
        jsonPath: String,
        conceptName: String?,
        rewritesRoot: Boolean = false
    ) {
        val flag = jsonObject.get("conceptLoaded") ?: return
        if (!flag.isJsonPrimitive || !flag.asJsonPrimitive.isBoolean || flag.asBoolean) return
        val alternative = when {
            rewritesRoot -> "or, if the root is no longer wanted, delete it with mps_mcp_update_root_node_from_json operation DELETE."
            jsonPath == "$" -> "or leave this node out of the request."
            else -> "or remove the node from the blueprint (mps_mcp_update_root_node_from_json then deletes the stored node)."
        }
        throw McpInvalidRequestException(
            "Node at $jsonPath is marked conceptLoaded:false: concept '$conceptName' was not loaded when this node was printed " +
                "(its language was not loaded or no longer declared it), so the node cannot be written from this printout. " +
                "Run mps_mcp_alter_nodes MAKE with rebuild=true on the language module and print the node again, $alternative " +
                LanguageReadiness.MAKE_CHANGES_NO_MODEL_NOTE
        )
    }

    /**
     * A type as the type tools answer it: `{concept, conceptReference, presentation, hasTypeVariables?, blueprint}`.
     * A computed type is usually a free-floating copy whose `null/<id>` reference would not resolve, and a
     * root's type or a stored type operand may be a stored node; so no reference is offered at all and every
     * node record's `reference` is stripped from the blueprint.
     */
    protected fun typeJsonObject(type: SNode, mpsProject: MPSProject): JsonObject {
        val result = JsonObject()
        result.addProperty("concept", type.concept.name)
        result.addProperty("conceptReference", PersistenceFacade.getInstance().asString(type.concept))
        result.addProperty("presentation", type.presentation)
        if (TypesUtil.hasVariablesInside(type)) result.addProperty("hasTypeVariables", true)
        val blueprint = nodeHierarchyJsonObject(type, deep = true, currentProject = mpsProject)
        stripNodeReferences(blueprint)
        result.add("blueprint", blueprint)
        return result
    }

    /** Reference links keep their `targetReference`; only node records and child summaries write `reference`. */
    private fun stripNodeReferences(element: JsonElement) {
        when {
            element.isJsonObject -> {
                val obj = element.asJsonObject
                obj.remove("reference")
                obj.entrySet().forEach { stripNodeReferences(it.value) }
            }
            element.isJsonArray -> element.asJsonArray.forEach(::stripNodeReferences)
        }
    }

    /**
     * Builds a free-floating type node from [blueprint] (the `blueprint` of a type the type tools printed), for
     * use as a type operand. Unlike [instantiateNode] it needs no model and degrades nothing silently: every
     * reference must be a persistent `targetReference` that resolves, and anything that cannot be rebuilt
     * exactly is an `INVALID_REQUEST` naming [jsonPath]. What the printer adds beyond the stored node is not
     * stored back, because the engine matches types on stored values: the top-level `name` (a presentation
     * fallback; a real name is also in `properties`) and `isDefault:true` enum entries.
     */
    protected fun typeOperandNode(
        blueprint: JsonObject,
        mpsProject: MPSProject,
        jsonPath: String,
        gate: ConceptGate = ConceptGate(mpsProject)
    ): SNode {
        val conceptName = blueprint.optionalBlueprintString("concept", jsonPath)
        val conceptRef = blueprint.optionalBlueprintString("conceptReference", jsonPath)
        if (conceptName.isNullOrBlank() && conceptRef.isNullOrBlank()) {
            throw McpInvalidRequestException("Missing 'concept' or 'conceptReference' at $jsonPath")
        }
        val displayConcept = conceptName?.takeIf { it.isNotBlank() } ?: conceptRef?.takeIf { it.isNotBlank() }
        if (blueprint.get("conceptLoaded")?.let { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean && !it.asBoolean } == true) {
            throw McpInvalidRequestException(
                "Node at $jsonPath is marked conceptLoaded:false: concept '$displayConcept' was not loaded when the " +
                    "type was printed, so the type cannot be rebuilt from this printout. Rebuild the language and read the type again"
            )
        }
        val repository = mpsProject.repository
        val byRef = if (!conceptRef.isNullOrBlank() && !isUnqualifiedConceptName(conceptRef)) {
            resolveConceptPreferringProject(mpsProject, conceptRef) as? SConcept
        } else {
            null
        }
        val concept = byRef ?: when {
            conceptName.isNullOrBlank() -> null
            isUnqualifiedConceptName(conceptName) ->
                resolveShortConceptInRepository(repository, conceptName, jsonPath, requireConcrete = true) as? SConcept
            else -> resolveConceptPreferringProject(mpsProject, conceptName) as? SConcept
        } ?: run {
            val hint = conceptHint(repository, mpsProject, conceptName, conceptRef, concreteRequired = true)
            throw McpInvalidRequestException(
                "Concept '$displayConcept' at $jsonPath is not a loaded concrete concept" + hint.messageSuffix,
                hint.details
            )
        }
        // Before isAbstract: a concept the runtime does not know reads as abstract.
        gate.require(concept, "Concept '${structureQualifiedName(concept)}' at $jsonPath", TYPE_OPERAND_NOT_BUILT)
        if (concept.isAbstract) {
            throw McpInvalidRequestException("Concept '${concept.name}' at $jsonPath is abstract; a type operand needs a concrete concept")
        }
        val node = SModelOperations.createNewNode(null, null, concept)

        blueprint.requireArray("properties", jsonPath)?.forEachIndexed { index, element ->
            val path = "$jsonPath.properties[$index]"
            val entry = element.asBlueprintObject(path)
            val propName = entry.optionalBlueprintString("name", path)
                ?: throw McpInvalidRequestException("Missing 'name' at $path")
            val property = concept.properties.find { it.name == propName }
                ?: throw if (isMarkedUndeclared(entry)) undeclaredTypeFeature("Property", propName, path, concept)
                else McpInvalidRequestException("Unknown property '$propName' at $path: concept '${concept.name}' has no such property" + knownPropertiesSuffix(concept))
            val propValue = entry.optionalBlueprintPropertyValue("value", path)
            if (isUnsetDefaultProperty(entry, property, propValue)) {
                node.setProperty(property, null)
                return@forEachIndexed
            }
            setProperty(node, property, propValue)
        }

        blueprint.requireArray("references", jsonPath)?.forEachIndexed { index, element ->
            val path = "$jsonPath.references[$index]"
            val entry = element.asBlueprintObject(path)
            val roleName = entry.optionalBlueprintString("role", path)
                ?: throw McpInvalidRequestException("Missing 'role' at $path")
            val link = concept.referenceLinks.find { it.name == roleName }
                ?: throw if (isMarkedUndeclared(entry)) undeclaredTypeFeature("Reference role", roleName, path, concept)
                else McpInvalidRequestException("Unknown reference role '$roleName' at $path: concept '${concept.name}' has no such reference link" + knownReferenceRolesSuffix(concept))
            if (entry.get("target")?.isJsonNull == true) {
                throw McpInvalidRequestException(
                    "Reference '$roleName' at $path has target null: it was unresolved when printed, so the type cannot be rebuilt from it"
                )
            }
            val targetRefStr = entry.optionalBlueprintString("targetReference", path)
                ?: throw McpInvalidRequestException(
                    "Reference '$roleName' at $path needs a persistent 'targetReference'; a type operand does not resolve a target by name"
                )
            if (targetRefStr.startsWith("null/")) {
                throw McpInvalidRequestException(
                    "Reference '$roleName' at $path points into a free-floating node ('$targetRefStr'), usually the type itself; " +
                        "such a type cannot be rebuilt from its blueprint. Pass the node it was read from as nodeReference instead"
                )
            }
            failIfXMLReferenceIsUsed(targetRefStr, jsonPath, index)
            val repository = mpsProject.repository
            val targetRef = resolveReferenceTarget(mpsProject, repository, targetRefStr, path)
                ?: throw McpInvalidRequestException(
                    "Reference '$roleName' at $path: '$targetRefStr' is not a persistent node reference (r:… or i:…)"
                )
            val target = targetRef.resolve(repository)
                ?: throw McpInvalidRequestException("Reference '$roleName' at $path: target '$targetRefStr' does not resolve to a node")
            validateReferenceTarget(target, link, concept.name, roleName, path)
            setResolvedReference(node, link, target)
        }

        val clearedRoles = mutableSetOf<SContainmentLink>()
        blueprint.requireArray("children", jsonPath)?.forEachIndexed { roleIndex, element ->
            val rolePath = "$jsonPath.children[$roleIndex]"
            val entry = element.asBlueprintObject(rolePath)
            val roleName = entry.optionalBlueprintString("role", rolePath)
                ?: throw McpInvalidRequestException("Missing 'role' at $rolePath")
            val link = concept.containmentLinks.find { it.name == roleName }
                ?: throw if (isMarkedUndeclared(entry)) undeclaredTypeFeature("Child role", roleName, rolePath, concept)
                else McpInvalidRequestException("Unknown child role '$roleName' at $rolePath: concept '${concept.name}' has no such containment link" + knownChildRolesSuffix(concept))
            // A role printed as summaries (a depth-limited print_node) does not carry the child trees.
            if (!entry.has("nodes")) {
                throw McpInvalidRequestException(
                    "Child role '$roleName' at $rolePath has no 'nodes' array (it was printed as summaries); pass the type's full blueprint"
                )
            }
            // The blueprint replaces what a behavior constructor put in the role, as fillChildren does.
            if (clearedRoles.add(link)) node.getChildren(link).toList().forEach { it.delete() }
            entry.requireArray("nodes", rolePath)?.forEachIndexed { nodeIndex, childElement ->
                val childPath = "$rolePath.nodes[$nodeIndex]"
                val child = typeOperandNode(childElement.asBlueprintObject(childPath), mpsProject, childPath, gate)
                if (!child.concept.isSubConceptOf(link.targetConcept)) {
                    throw McpInvalidRequestException(
                        "Child at $childPath is a '${child.concept.name}', which role '$roleName' of '${concept.name}' does not accept " +
                            "(it takes '${link.targetConcept.name}')"
                    )
                }
                if (!link.isMultiple && node.getChildren(link).iterator().hasNext()) {
                    throw McpInvalidRequestException("Role '$roleName' of '${concept.name}' at $rolePath holds one child; the blueprint gives more")
                }
                node.addChild(link, child)
            }
        }
        // A blueprint that leaves a mandatory link empty (a ClassifierType without `classifier`) would answer
        // for a different type than the caller meant.
        val missing = concept.referenceLinks.filter { !it.isOptional && node.getReference(it) == null }.map { it.name } +
            concept.containmentLinks.filter { !it.isOptional && !node.getChildren(it).iterator().hasNext() }.map { it.name }
        if (missing.isNotEmpty()) {
            throw McpInvalidRequestException(
                "The '${concept.name}' at $jsonPath leaves mandatory ${missing.joinToString(", ") { "'$it'" }} empty; " +
                    "pass the type's full blueprint as a type tool printed it"
            )
        }
        return node
    }

    private fun JsonElement.asBlueprintObject(path: String): JsonObject =
        takeIf { it.isJsonObject }?.asJsonObject ?: throw McpInvalidRequestException("$path must be a JSON object, got ${jsonKind(this)}")

    private fun JsonObject.optionalBlueprintString(field: String, path: String): String? {
        val element = get(field)?.takeUnless { it.isJsonNull } ?: return null
        if (!element.isJsonPrimitive || !element.asJsonPrimitive.isString) {
            throw McpInvalidRequestException("'$field' at $path must be a string, got ${jsonKind(element)}")
        }
        return element.asString
    }

    /** Property values still accept JSON primitives (numbers/booleans) coerced to their MPS string form. */
    private fun JsonObject.optionalBlueprintPropertyValue(field: String, path: String): String? {
        val element = get(field)?.takeUnless { it.isJsonNull } ?: return null
        if (!element.isJsonPrimitive) throw McpInvalidRequestException("'$field' at $path must be a string, got ${jsonKind(element)}")
        return element.asString
    }

    private fun undeclaredTypeFeature(kind: String, name: String, path: String, concept: SAbstractConcept) =
        McpInvalidRequestException(
            "$kind '$name' at $path is marked declared:false: concept '${concept.name}' does not declare it, " +
                "so the type cannot be rebuilt from this printout. Rebuild the language and read the type again"
        )

    fun updateNodeFromBlueprint(
        node: SNode,
        jsonObject: JsonObject,
        dryRun: Boolean = false,
        jsonPath: String = "$",
        warnings: MutableList<String>? = null,
        mpsProject: MPSProject? = null,
        addedLanguages: MutableSet<SLanguage>? = null,
        deferredWrites: DeferredConstraintWrites? = null,
        checkPropertiesOnDryRun: Boolean = false,
        explicitTargets: MutableSet<Pair<SNode, SReferenceLink>>? = null,
    ) {
        val model = node.model ?: throw IllegalArgumentException("Node must be in a model")
        val sConcept = node.concept
        // Read before children are staged, so a nested child factory's rename is not what is kept.
        val originalRawName = node.getProperty(SNodeUtil.property_INamedConcept_name)
        rejectUnloadedConceptRecord(jsonObject, jsonPath, sConcept.name, rewritesRoot = true)
        val gate = mpsProject?.let { ConceptGate(it, addedLanguages ?: LinkedHashSet()) }
        gate?.require(sConcept, "Concept '${structureQualifiedName(sConcept)}' of the root being rewritten")

        // Stage-then-apply: validate everything (instantiate new children, resolve references)
        // BEFORE deleting the existing children/references. If any step throws, the staged
        // children are deleted again and the node keeps its original children instead of being
        // emptied with no rollback.

        // Stage properties (including `name`): this tool is a full-root rewrite, so every
        // property in the blueprint — name included — is applied to match it. The apply phase
        // below skips nulling `name` only to avoid a transient nameless state, not to ignore a
        // rename; the staged value (if the blueprint supplied one) overwrites it afterward.
        val stagedProperties = mutableListOf<Pair<SProperty, String?>>()
        val properties = jsonObject.requireArray("properties", jsonPath)
        if (properties != null) {
            properties.forEachIndexed { propIndex, propElement ->
                val propPath = "$jsonPath.properties[$propIndex]"
                val propObject = propElement.asBlueprintObject(propPath)
                val propName = propObject.optionalBlueprintString("name", propPath) ?: return@forEachIndexed
                val propValue = propObject.optionalBlueprintPropertyValue("value", propPath)
                val sProperty = sConcept.properties.find { it.name == propName }
                    ?: run {
                        gate?.staleFeature(sConcept, StructureDeclarations.FeatureKind.PROPERTY, propName, propPath)?.let { throw it }
                        if (isMarkedUndeclared(propObject)) {
                            warnings?.add(undeclaredPropertyWarning(propPath, propName, sConcept, stored = true))
                            return@forEachIndexed
                        }
                        throw McpInvalidRequestException(
                            "Unknown property '$propName' at $propPath: " +
                                    "concept '${sConcept.name}' has no such property" + knownPropertiesSuffix(sConcept)
                        )
                    }
                if (isUnsetDefaultProperty(propObject, sProperty, propValue)) {
                    return@forEachIndexed
                }
                stagedProperties += sProperty to propValue
            }
        }

        // Stage children top-down and attached (MPS-40226): each staged child is created, appended
        // to the target, and only then filled, so the factories of its nested children see the live
        // ancestors. The original children stay attached until step 2 of the apply phase deletes
        // them, so during staging a factory sees the old siblings plus the staged ones appended after
        // them, and the index it gets (the child's position in the new list) is not its momentary
        // position. A dry run never attaches to the live node: it builds each staged child detached,
        // where no factory runs to notice. Anything that throws here, in the reference staging or in
        // apply step 1 (unknown concept, malformed nested blueprint, assignability mismatch, a
        // throwing property setter) deletes every child the staging added, so the target keeps
        // exactly its original children: a command does not roll back.
        val originalChildren = node.children.toList()
        val stagedChildren = mutableListOf<Pair<SContainmentLink, SNode>>()
        val stagedReferences = mutableListOf<StagedReference>()
        // Resolved targets of the staged references, for the dry run's preview root.
        val stagedTargets = mutableListOf<Pair<SReferenceLink, SNode>>()
        try {
            val children = jsonObject.requireArray("children", jsonPath)
            if (children != null) {
                children.forEachIndexed { roleIndex, childRoleElement ->
                    val rolePath = "$jsonPath.children[$roleIndex]"
                    val childRoleObject = childRoleElement.asBlueprintObject(rolePath)
                    val roleName = childRoleObject.optionalBlueprintString("role", rolePath) ?: return@forEachIndexed
                    val childNodes = childRoleObject.requireArray("nodes", rolePath) ?: return@forEachIndexed
                    val link = sConcept.containmentLinks.find { it.name == roleName }
                        ?: throw gate?.staleFeature(sConcept, StructureDeclarations.FeatureKind.CHILD, roleName, rolePath)
                            ?: if (isMarkedUndeclared(childRoleObject)) {
                            undeclaredRoleRejection("Child role", roleName, rolePath, sConcept, "stored children")
                        } else McpInvalidRequestException(
                            "Unknown child role '$roleName' at $rolePath: " +
                                    "concept '${sConcept.name}' has no such containment link" + knownChildRolesSuffix(sConcept)
                        )
                    childNodes.forEachIndexed { nodeIndex, nodeElement ->
                        val childPath = "$rolePath.nodes[$nodeIndex]"
                        val childObject = nodeElement.asBlueprintObject(childPath)
                        val childNode = createNode(
                            childObject, model, dryRun, childPath, warnings, mpsProject, gate,
                            enclosingNode = node, link = link, index = stagedChildren.count { it.first == link },
                            deferredWrites = deferredWrites, explicitTargets = explicitTargets,
                        )
                        if (!childNode.concept.isSubConceptOf(link.targetConcept)) {
                            throw childAssignabilityFailure(childPath, childNode.concept, link, sConcept, model)
                        }
                        if (!dryRun) node.addChild(link, childNode)
                        if (nodeIndex == 0) addDeprecatedChildRoleWarning(warnings, sConcept, link, model.repository, dryRun)
                        stagedChildren += link to childNode
                        deferredWrites?.blueprintRoles?.add(node to link)
                        fillChildren(
                            childNode, childObject, model, dryRun, childPath, warnings, mpsProject, gate,
                            deferredWrites = deferredWrites, explicitTargets = explicitTargets,
                        )
                    }
                }
            }

            // Stage references: pre-validate (XML-short-id rejection, target resolution,
            // assignability) without writing. Application uses applyReferenceUpdate in Phase 2.
            val references = jsonObject.requireArray("references", jsonPath)
            if (references != null) {
                references.forEachIndexed { index, refElement ->
                    val refPath = "$jsonPath.references[$index]"
                    val refObject = refElement.asBlueprintObject(refPath)
                    val roleName = refObject.optionalBlueprintString("role", refPath) ?: return@forEachIndexed
                    val targetRefStr = refObject.optionalBlueprintString("targetReference", refPath)
                        ?: refObject.optionalBlueprintString("target", refPath)
                    val link = sConcept.referenceLinks.find { it.name == roleName }
                        ?: throw gate?.staleFeature(sConcept, StructureDeclarations.FeatureKind.REFERENCE, roleName, refPath)
                            ?: if (isMarkedUndeclared(refObject)) {
                            undeclaredRoleRejection("Reference role", roleName, refPath, sConcept, "stored reference")
                        } else McpInvalidRequestException(
                            "Unknown reference role '$roleName' at $refPath: " +
                                    "concept '${sConcept.name}' has no such reference link" + knownReferenceRolesSuffix(sConcept)
                        )
                    if (targetRefStr.isNullOrEmpty()) return@forEachIndexed

                    failIfXMLReferenceIsUsed(targetRefStr, jsonPath, index)
                    val targetRef = resolveReferenceTarget(mpsProject, model.repository, targetRefStr, refPath)
                    val targetNode = targetRef?.resolve(model.repository)
                    if (targetNode != null) {
                        validateReferenceTarget(targetNode, link, sConcept.name, roleName, refPath)
                        stagedTargets += link to targetNode
                    } else if (dryRun) {
                        warnings?.add(dryRunReferenceWarning(refPath, targetRefStr))
                    }

                    stagedReferences += StagedReference(
                        link = link,
                        targetRefStr = targetRefStr,
                        errorPath = refPath,
                        xmlReferencePath = jsonPath,
                        xmlReferenceIndex = index
                    )
                }
            }

            if (dryRun) {
                if (checkPropertiesOnDryRun && warnings != null) {
                    val preview = dryRunPreviewRoot(node, originalRawName, stagedProperties, stagedChildren, stagedTargets)
                    // The children's trees, now under the preview; the root itself is checked through
                    // rootValues only, so a staged value is checked once and a kept `name` not at all.
                    addDryRunPropertyProblems(
                        stagedChildren.map { it.second }, warnings,
                        rootValues = stagedProperties.map { (property, value) -> Triple(preview, property, value) },
                    )
                }
                return
            }

            // All staging succeeded; apply destructively.
            //
            // NOTE: The apply phase itself is not transactional within itself — the three
            // steps below (properties, children, references) are sequenced operations on
            // the live node. A throw in step 1 still removes the staged children (see the
            // catch below) but keeps its property writes; a throw in a later step leaves
            // the node in a partially-updated state with no rollback.
            //
            // The validate/stage phase above significantly reduces this risk by catching
            // most semantic errors (concept assignability, reference resolution, role
            // cardinality, XML schema, etc.) before any mutation begins. Apply-phase
            // failures are therefore expected only for low-level platform errors
            // (storage I/O, SModel listener exceptions, concurrent modification, etc.).
            //
            // Callers that need stronger guarantees should wrap this in an outer
            // transactional unit (e.g. a command + manual snapshot/restore).

            // 1. Properties: clear existing values, then re-apply the staged ones (which now include
            // `name`). `name` is not nulled in the clear step to avoid a transient nameless state;
            // the staged value (if the blueprint supplied one) overwrites it in the next line.
            if (deferredWrites != null) {
                // Write the same raw values as the default path below, so by-name reference
                // resolution sees the new values (a renamed root resolves a reference to itself by
                // its new name), and record each write: invokeDeferredConstraintHandlers restores
                // the prior values before any setter runs, so setters still see the root's true
                // prior state, and omitted stored properties clear through their setters. Omitted
                // clears are recorded before staged writes so a setter that populates a companion
                // property (e.g. ClassConcept.isStatic -> nonStatic) is not wiped afterward; root
                // writes are prepended ahead of child writes so child setters see the updated root.
                if (stagedProperties.none { it.first == SNodeUtil.property_INamedConcept_name } && sConcept.properties.contains(SNodeUtil.property_INamedConcept_name)) {
                    // "Omit `name` to keep the current one": a child's referent set handler must not rename the root.
                    deferredWrites.keptRawProperties += Triple(node, SNodeUtil.property_INamedConcept_name, originalRawName)
                }
                val rootPropertyWrites = DeferredConstraintWrites()
                val stagedPropertySet = stagedProperties.mapTo(HashSet()) { it.first }
                for (prop in sConcept.properties) {
                    if (prop != SNodeUtil.property_INamedConcept_name && prop !in stagedPropertySet && node.hasProperty(prop)) {
                        val priorRaw = node.getProperty(prop)
                        node.setProperty(prop, null)
                        recordPropertyWrite(rootPropertyWrites, node, prop, value = null, previousRawValue = priorRaw, stagedRawValue = null)
                    }
                }
                for ((property, value) in stagedProperties) {
                    val priorRaw = node.getProperty(property)
                    val stagedRaw = setPropertyRaw(node, property, value)
                    recordPropertyWrite(rootPropertyWrites, node, property, value = value, previousRawValue = priorRaw, stagedRawValue = stagedRaw)
                }
                deferredWrites.properties.addAll(0, rootPropertyWrites.properties)
            } else {
                sConcept.properties.forEach {
                    if (it != SNodeUtil.property_INamedConcept_name) {
                        node.setProperty(it, null)
                    }
                }
                stagedProperties.forEach { (property, value) ->
                    setProperty(node, property, value)
                }
            }
        } catch (t: Throwable) {
            if (!dryRun) rollBackStagedChildren(node, originalChildren, t)
            gate?.undoImports()
            throw t
        }

        // 2. Children: exactly the staged ones, already attached after the originals. Deleting
        // everything else also drops a sibling that a staged child's factory appended to the target.
        val keep = stagedChildren.mapTo(HashSet()) { it.second }
        node.children.filterNot { it in keep }.forEach { it.delete() }

        // 3. References: drop originals, apply staged.
        //
        // SNode.dropReference(SReferenceLink) removes by link, not by SReference identity.
        // For multi-cardinality roles (0..n / 1..n), a single role can hold several references
        // sharing the same link; the platform's dropReference call removes one matching
        // reference per invocation. Iterating `node.references.toList()` produces one entry per
        // existing reference, so calling dropReference(it.link) once per entry empties the
        // role one-at-a-time. The end state is no references on the node, which is what the
        // apply phase needs before re-staging.
        val existingRefs = node.references.toList()
        val oldRootTargets = if (deferredWrites != null) {
            existingRefs.associate { it.link to PreviousTarget(it.describeTarget(), SNodeOperations.getTargetNodeSilently(it)) }
        } else {
            emptyMap()
        }
        existingRefs.forEach { node.dropReference(it.link) }
        val stagedLinks = LinkedHashSet<SReferenceLink>()
        stagedReferences.forEach { staged ->
            stagedLinks += staged.link
            applyReferenceUpdate(
                ownerNode = node,
                link = staged.link,
                targetRefStr = staged.targetRefStr,
                model = model,
                repository = model.repository,
                parentConceptName = sConcept.name,
                roleName = staged.link.name,
                errorPath = staged.errorPath,
                xmlReferencePath = staged.xmlReferencePath,
                xmlReferenceIndex = staged.xmlReferenceIndex,
                dryRun = false,
                validateXmlReference = false,
                mpsProject = mpsProject,
                deferDependencies = deferredWrites != null,
                explicitTargets = explicitTargets,
            )
            recordReferenceWrite(deferredWrites, node, staged.link, previous = oldRootTargets[staged.link])
        }
        if (deferredWrites != null) {
            for ((oldLink, oldTarget) in oldRootTargets) {
                if (oldLink !in stagedLinks) {
                    recordReferenceWrite(deferredWrites, node, oldLink, previous = oldTarget, cleared = true)
                }
            }
        }
    }

    /**
     * The rollback of a failed [updateNodeFromBlueprint]: deletes every child of [node] that is not one of
     * [originalChildren], that is the staged children and anything their factories appended. A failing
     * delete is added to [cause] instead of masking it, and the remaining deletes still run.
     */
    private fun rollBackStagedChildren(node: SNode, originalChildren: List<SNode>, cause: Throwable) {
        val original = originalChildren.toHashSet()
        node.children.filterNot { it in original }.forEach { child ->
            runCatching { child.delete() }.exceptionOrNull()?.let(cause::addSuppressed)
        }
    }

    protected suspend fun update_node_child(
        mpsProject: MPSProject,
        nodeReference: String?,
        childRole: String?,
        childJson: String?,
        childToReplaceOrDeleteRef: String?,
        position: Int? = null,
        dryRun: Boolean = false,
        responseDetail: String? = null,
        runConstraintHandlers: Boolean = true,
    ): String {
        currentCoroutineContext().reportToolActivity("Updating MPS node child")
        return executeShortCommandOnEdt(mpsProject) {
            when {
                childToReplaceOrDeleteRef != null && childJson != null ->
                    replaceNodeChild(mpsProject, childToReplaceOrDeleteRef, childJson, dryRun, runConstraintHandlers)
                childToReplaceOrDeleteRef != null ->
                    deleteNodeChild(mpsProject, childToReplaceOrDeleteRef, dryRun)
                nodeReference != null && childRole != null && childJson != null ->
                    addNodeChild(mpsProject, nodeReference, childRole, childJson, position, dryRun, responseDetail, runConstraintHandlers)
                else ->
                    errJson("Invalid parameters for child update", McpErrorCode.INVALID_REQUEST)
            }
        }
    }

    private fun replaceNodeChild(
        mpsProject: MPSProject,
        childRef: String,
        childJson: String,
        dryRun: Boolean,
        runConstraintHandlers: Boolean = true,
    ): String {
        val (childNode, model, console) = when (val r = resolveEditableNodeAllowingConsole(mpsProject, childRef, { "Child node '$it' not found" })) {
            is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
            is ConsoleAwareResolution.Err -> return r.errJson
        }
        val parent = childNode.parent ?: return errJson("Node '$childRef' has no parent (it might be a root node)", McpErrorCode.INVALID_REQUEST)
        val role = childNode.containmentLink ?: return errJson("Node has no containment link", McpErrorCode.INVALID_REQUEST)

        val jsonObject = try {
            parseJson(childJson)
        } catch (e: Exception) {
            return invalidJson(e.message)
        }
        val nodeWarnings = mutableListOf<String>()
        deprecatedChildRoleWarning(parent.concept, role, model.repository, dryRun)?.let(nodeWarnings::add)
        val errorPrefix = "Failed to instantiate new child node from JSON"
        val gate = ConceptGate(mpsProject)
        gate.require(parent.concept, "Concept '${structureQualifiedName(parent.concept)}' of parent node '${PersistenceFacade.getInstance().asString(parent.reference)}'", NODE_EDIT_NOT_BUILT)
        val deferredWrites = if (runConstraintHandlers && !dryRun) DeferredConstraintWrites() else null
        val explicitTargets = HashSet<Pair<SNode, SReferenceLink>>()
        val newChild = try {
            // The replaced child's slot, which the editor derives from a sampleNode. The replaced child
            // is not passed as the sampleNode: setupNode would copy its subtree into the factories, and
            // the blueprint is authoritative.
            createNode(
                jsonObject, model, dryRun, "$", nodeWarnings, mpsProject, gate,
                enclosingNode = parent, link = role, index = parent.getChildren(role).indexOf(childNode),
                deferredWrites = deferredWrites, explicitTargets = explicitTargets,
            )
        } catch (e: Exception) {
            gate.undoImports()
            return instantiationFailed(errorPrefix, e, nodeWarnings)
        }

        if (!newChild.concept.isSubConceptOf(role.targetConcept)) {
            gate.undoImports()
            throw childAssignabilityFailure("$", newChild.concept, role, parent.concept, model)
        }

        // Attach, fill, and only then delete the replaced child, as in addNodeChild.
        if (!dryRun) undoImportsOnFailure(gate) { parent.insertChildBefore(role, newChild, childNode) }
        fillChildrenOrDelete(
            newChild, jsonObject, model, dryRun, nodeWarnings, mpsProject, gate, errorPrefix,
            deferredWrites = deferredWrites, explicitTargets = explicitTargets,
        )?.let { return it }

        if (dryRun) {
            if (runConstraintHandlers) addDryRunPropertyProblems(listOf(newChild), nodeWarnings)
            return okJson(jsonObject {
                addProperty("dryRun", true)
                addProperty("message", "Dry run successful for node replacement")
            }, warnings = withDryRunReferenceRule(nodeWarnings), details = addedUsedLanguagesDetails(gate.addedLanguages, mpsProject))
        }

        childNode.delete()
        val fixResult = performFixReferencesAndDeferredHandlers(mpsProject, newChild, deferredWrites, nodeWarnings, explicitTargets)
        val warn = persistOrRefreshConsole(model, console)
        return okJson(
            withFixReferencesInfo(nodeInfoJsonObject(parent, mpsProject), fixResult),
            warnings = nodeWarnings + listOfNotNull(warn),
            details = addedUsedLanguagesDetails(gate.addedLanguages, mpsProject)
        )
    }

    // Deletion: no fix-references step — removing a child doesn't relocate
    // any references, so the response intentionally omits `data.fixReferences`.
    private fun deleteNodeChild(mpsProject: MPSProject, childRef: String, dryRun: Boolean): String {
        val (childNode, model, console) = when (val r = resolveEditableNodeAllowingConsole(mpsProject, childRef, { "Child node '$it' not found" })) {
            is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
            is ConsoleAwareResolution.Err -> return r.errJson
        }
        val parent = childNode.parent ?: return errJson("Node '$childRef' has no parent (it might be a root node)", McpErrorCode.INVALID_REQUEST)
        if (childNode.containmentLink == null) return errJson("Node has no containment link", McpErrorCode.INVALID_REQUEST)

        if (dryRun) {
            return okJson(jsonObject {
                addProperty("dryRun", true)
                addProperty("message", "Dry run successful for node deletion")
            })
        }

        childNode.delete()
        val warn = persistOrRefreshConsole(model, console)
        return okJson(nodeInfoJsonObject(parent, mpsProject), warnings = listOfNotNull(warn))
    }

    /** Result of [resolveInsertIndex]: where a new child should be placed in a containment role. */
    protected sealed class InsertIndex {
        /** Insert before the existing child at this in-range index (`0 <= index < count`). */
        data class At(val index: Int) : InsertIndex()

        /** Append at the end of the role. */
        object Append : InsertIndex()

        /** The requested position is invalid; [message] is ready to hand to `errJson`. */
        data class Invalid(val message: String) : InsertIndex()
    }

    /**
     * Where a new child lands in a **multiple-cardinality** containment role, given the caller's
     * requested 0-based [requested] position and the role's current child [count]. Centralizes the
     * append/clamp/reject rule shared by the insert paths — `mps_mcp_update_node` ADD CHILD
     * ([addNodeChild]), `mps_mcp_parse_java_and_insert`, and MOVE_NODE_TO_PARENT: `null`/`-1`
     * append; a value `>= count` clamps to an append (not rejected); a value `< -1` is meaningless
     * as an index and is rejected. NOT used by MOVE_CHILD, which repositions a node already in the
     * role and so clamps to `count - 1` with its own message.
     */
    protected fun resolveInsertIndex(roleName: String, requested: Int?, count: Int): InsertIndex = when {
        requested == null || requested == -1 -> InsertIndex.Append
        requested < -1 -> InsertIndex.Invalid(
            "position $requested is invalid for role '$roleName'; use -1 or omit " +
                "position to append, or supply a value >= 0"
        )
        requested >= count -> InsertIndex.Append
        else -> InsertIndex.At(requested)
    }

    /**
     * The rejection of [position] for the single-cardinality role [roleName], or null when it is one of
     * the two sentinels such a role accepts: -1 (or null) and 0. Shared by `mps_mcp_update_node` ADD
     * CHILD ([addNodeChild]) and MOVE_NODE_TO_PARENT.
     */
    protected fun singleRolePositionError(roleName: String, position: Int?): String? =
        if (position == null || position == -1 || position == 0) null
        else "position $position not applicable to single-cardinality role '$roleName' (only -1 or 0 are allowed)"

    private fun addNodeChild(
        mpsProject: MPSProject,
        nodeReference: String,
        childRole: String,
        childJson: String,
        position: Int?,
        dryRun: Boolean,
        responseDetail: String? = null,
        runConstraintHandlers: Boolean = true,
    ): String {
        val summarize = when (val r = resolveResponseDetail(responseDetail, 1)) {
            is ResponseDetailResolution.Ok -> r.summary
            is ResponseDetailResolution.Err -> return r.errJson
        }
        val (parent, model, console) = when (val r = resolveEditableNodeAllowingConsole(mpsProject, nodeReference, { "Parent node '$it' not found" })) {
            is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
            is ConsoleAwareResolution.Err -> return r.errJson
        }
        val gate = ConceptGate(mpsProject)
        gate.require(parent.concept, "Concept '${structureQualifiedName(parent.concept)}' of parent node '$nodeReference'", NODE_EDIT_NOT_BUILT)
        val role = parent.concept.containmentLinks.find { it.name == childRole }
            ?: gate.staleFeature(parent.concept, StructureDeclarations.FeatureKind.CHILD, childRole, "parameter childRole", NODE_EDIT_NOT_BUILT)?.let { throw it }
            ?: return errJson("Child role '$childRole' not found in concept '${parent.concept.name}'" + knownChildRolesSuffix(parent.concept), McpErrorCode.NOT_FOUND)

        // Snapshot existing children only for multi-cardinality roles; for 0..1 / 1 the
        // count and order are irrelevant — the role either replaces or rejects.
        val existingChildrenInRole: List<SNode> =
            if (role.isMultiple) parent.getChildren(role).toList() else emptyList()

        // Validate `position` up front — and, for multi-cardinality roles, resolve where the child
        // lands — so we never partially mutate the model. Single-cardinality roles ignore the index
        // (they replace the lone occupant below) and accept only the -1/0 sentinels.
        val insertIndex: InsertIndex = if (role.isMultiple) {
            when (val ix = resolveInsertIndex(childRole, position, existingChildrenInRole.size)) {
                is InsertIndex.Invalid -> return errJson(ix.message, McpErrorCode.INVALID_REQUEST)
                else -> ix
            }
        } else {
            singleRolePositionError(childRole, position)?.let { return errJson(it, McpErrorCode.INVALID_REQUEST) }
            InsertIndex.Append
        }

        val jsonObject = try {
            parseJson(childJson)
        } catch (e: Exception) {
            return invalidJson(e.message)
        }
        val nodeWarnings = mutableListOf<String>()
        deprecatedChildRoleWarning(parent.concept, role, model.repository, dryRun)?.let(nodeWarnings::add)
        val errorPrefix = "Failed to instantiate child node from JSON"
        // The slot the child takes, for its node factory: a single-cardinality role has only slot 0.
        val index = when {
            insertIndex is InsertIndex.At -> insertIndex.index
            role.isMultiple -> existingChildrenInRole.size
            else -> 0
        }
        val deferredWrites = if (runConstraintHandlers && !dryRun) DeferredConstraintWrites() else null
        val explicitTargets = HashSet<Pair<SNode, SReferenceLink>>()
        val newChild = try {
            createNode(
                jsonObject, model, dryRun, "$", nodeWarnings, mpsProject, gate,
                enclosingNode = parent, link = role, index = index,
                deferredWrites = deferredWrites, explicitTargets = explicitTargets,
            )
        } catch (e: Exception) {
            gate.undoImports()
            return instantiationFailed(errorPrefix, e, nodeWarnings)
        }

        // Check before attaching: MPS commands do not roll back.
        if (!newChild.concept.isSubConceptOf(role.targetConcept)) {
            gate.undoImports()
            throw childAssignabilityFailure("$", newChild.concept, role, parent.concept, model)
        }

        // Attach, then fill (MPS-40226): the factories of the blueprint's nested children must see the
        // live ancestors, as in the editor. The cost is that the subtree's writes fire model events;
        // blueprints are small. A dry run never attaches to a live node: it builds the subtree
        // detached, where no factory runs to notice.
        //
        // A single-cardinality role briefly holds the new child next to its old occupant (SNode does
        // not enforce cardinality), and the occupant is deleted only after the fill succeeded, so a
        // failing blueprint leaves it in place. Meanwhile the new child's factory runs with the
        // occupant still attached, and a nested factory reading the role sees two children; both are
        // harmless.
        val replacedOccupants = if (role.isMultiple || dryRun) emptyList() else parent.getChildren(role).toList()
        if (!dryRun) undoImportsOnFailure(gate) {
            when (insertIndex) {
                is InsertIndex.At -> {
                    // index is in [0, existingChildrenInRole.size); the snapshot was taken before any mutation.
                    parent.insertChildBefore(role, newChild, existingChildrenInRole[insertIndex.index])
                }
                // Append covers every multi-cardinality append/clamp case and all single-cardinality
                // inserts (Invalid was already returned above).
                else -> parent.addChild(role, newChild)
            }
        }
        fillChildrenOrDelete(
            newChild, jsonObject, model, dryRun, nodeWarnings, mpsProject, gate, errorPrefix,
            deferredWrites = deferredWrites, explicitTargets = explicitTargets,
        )?.let { return it }

        if (dryRun) {
            if (runConstraintHandlers) addDryRunPropertyProblems(listOf(newChild), nodeWarnings)
            return okJson(jsonObject {
                addProperty("dryRun", true)
                addProperty("message", "Dry run successful for node addition")
            }, warnings = withDryRunReferenceRule(nodeWarnings), details = addedUsedLanguagesDetails(gate.addedLanguages, mpsProject))
        }

        replacedOccupants.forEach { it.delete() }
        val fixResult = performFixReferencesAndDeferredHandlers(mpsProject, newChild, deferredWrites, nodeWarnings, explicitTargets)
        val warn = persistOrRefreshConsole(model, console)
        if (summarize) {
            return okJson(jsonObject {
                addProperty("added", 1)
                add("nodes", JsonArray().apply { add(createdNodeSummaryJsonObject(newChild)) })
                add("fixReferences", aggregateFixReferencesJsonObject(listOf(fixResult)))
            }, warnings = nodeWarnings + listOfNotNull(warn), details = addedUsedLanguagesDetails(gate.addedLanguages, mpsProject))
        }
        // Report the new child's actual index so a caller that overshot `position` (now clamped
        // to an append) can see where it landed.
        return okJson(
            withFixReferencesInfo(nodeInfoJsonObjectWithIndex(newChild, mpsProject), fixResult),
            warnings = nodeWarnings + listOfNotNull(warn),
            details = addedUsedLanguagesDetails(gate.addedLanguages, mpsProject)
        )
    }

    protected suspend fun update_node_reference(
        mpsProject: MPSProject,
        nodeReference: String,
        referenceRole: String,
        targetNodeRefStr: String?,
        runConstraintHandlers: Boolean = true,
    ): String {
        currentCoroutineContext().reportToolActivity("Updating MPS node reference '$referenceRole'")
        return executeShortCommandOnEdt(mpsProject) {
            val (node, model, console) = when (val r = resolveEditableNodeAllowingConsole(mpsProject, nodeReference)) {
                is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
                is ConsoleAwareResolution.Err -> return@executeShortCommandOnEdt r.errJson
            }

            val gate = ConceptGate(mpsProject)
            gate.require(node.concept, "Concept '${structureQualifiedName(node.concept)}' of node '$nodeReference'", NODE_EDIT_NOT_BUILT)
            val sReferenceLink = node.concept.referenceLinks.find { it.name == referenceRole }
                ?: gate.staleFeature(node.concept, StructureDeclarations.FeatureKind.REFERENCE, referenceRole, "parameter referenceRole", NODE_EDIT_NOT_BUILT)?.let { throw it }
                ?: return@executeShortCommandOnEdt errJson("Reference link '$referenceRole' not found in concept '${node.concept.name}'" + knownReferenceRolesSuffix(node.concept), McpErrorCode.NOT_FOUND)

            var fixResult: FixReferencesResult? = null
            val warnings = mutableListOf<String>()
            if (targetNodeRefStr != null) {
                val previousReference = node.getReference(sReferenceLink)?.describeTarget()
                val outcome = applyReferenceUpdate(
                    ownerNode = node,
                    link = sReferenceLink,
                    targetRefStr = targetNodeRefStr,
                    model = model,
                    repository = mpsProject.repository,
                    parentConceptName = node.concept.name,
                    roleName = referenceRole,
                    errorPath = "targetNodeReference",
                    xmlReferencePath = "$",
                    xmlReferenceIndex = 0,
                    dryRun = false,
                    validateXmlReference = false,
                    // Keep this true so a bare plain name is NOT routed through the global
                    // first-match root lookup (resolveNodeReference), which ignores the reference
                    // role's search scope and could bind an out-of-scope or ambiguous root.
                    // Persistent r:/i: refs and the explicit Model.Root form still resolve directly
                    // via resolveReferenceTarget; a bare name returns null there and is stored as a
                    // dynamic reference, then resolved within scope by the pass below (parity with
                    // the blueprint-insert path, which also uses the default true).
                    persistentReferencesOnly = true,
                    mpsProject = mpsProject,
                    runConstraintHandlers = runConstraintHandlers,
                    warnings = warnings,
                )
                // A bare plain name is stored by applyReferenceUpdate as a dynamic reference, and a
                // dotted name that matched a root by its whole name is stored raw (see
                // ReferenceApplyOutcome.needsScopeResolution). Resolve just this role through its
                // scope so an in-scope name is materialized, while unrelated references on this
                // node/subtree are left untouched. If resolution still fails, restore the previous
                // value and fail loudly.
                if (outcome.needsScopeResolution) {
                    fixResult = performFixReference(mpsProject, node, sReferenceLink, addDependencies = !runConstraintHandlers)
                    val resolvedTarget = node.getReference(sReferenceLink)?.let { SNodeOperations.getTargetNodeSilently(it) }
                    if (resolvedTarget == null) {
                        // Compute the diagnostic while the unresolved (dynamic) reference is still
                        // attached — its search scope is needed to tell "no such name" from
                        // "ambiguous name" — then restore the previous value and fail.
                        val detail = describeByNameResolutionFailure(node, sReferenceLink, targetNodeRefStr, referenceRole)
                        restoreReference(node, sReferenceLink, previousReference)
                        persistOrRefreshConsole(model, console)
                        return@executeShortCommandOnEdt errJson(detail, McpErrorCode.NOT_FOUND)
                    }
                    if (runConstraintHandlers) {
                        restoreReference(node, sReferenceLink, previousReference)
                        val accepted = setResolvedReference(node, sReferenceLink, resolvedTarget, runConstraintHandlers = true, warnings = warnings)
                        if (accepted) addDependenciesForLinkTarget(node, sReferenceLink)
                        if (!accepted) {
                            // Nothing was stored, so fixReferences must not report the scope pass's result.
                            fixResult = FixReferencesResult(
                                fixed = 0, repointed = 0, stillBroken = 0,
                                message = "Reference resolved to '${resolvedTarget.name ?: resolvedTarget.nodeId}' in scope, " +
                                    "but validate/keepsReference rejected it; the previous target was kept (see warnings)",
                            )
                        }
                    }
                }
            } else {
                // Deletion
                if (runConstraintHandlers) {
                    applyReferenceTargetWithHandler(node, sReferenceLink, null, warnings)
                } else {
                    node.dropReference(sReferenceLink)
                }
            }

            val warn = persistOrRefreshConsole(model, console)
            val info = if (fixResult != null) {
                withFixReferencesInfo(nodeInfoJsonObject(node, mpsProject), fixResult)
            } else {
                nodeInfoJsonObject(node, mpsProject)
            }
            okJson(info, warnings = warnings + listOfNotNull(warn))
        }
    }

    /**
     * Builds the NOT_FOUND error detail for a SET-REFERENCE-by-name that failed scope resolution.
     * The platform's [jetbrains.mps.scope.Scope.resolve] collapses two distinct failures into a
     * single null return: a name that matches NO in-scope node, and a name that matches MORE THAN
     * ONE (it refuses to guess between equally-named candidates). The ambiguous case is common with
     * the model-wide default scope used by references that declare no custom search scope — e.g. two
     * same-named nodes in different roots of the same model — and the old generic "did not resolve
     * to a node in scope" wording hid it, so a caller read an ambiguous name as "not found" and never
     * learned to disambiguate with a persistent reference.
     *
     * Re-enumerates the role's search scope (best-effort: any failure falls back to the generic
     * wording) and counts candidates whose reference text equals [name]. Runs only on the
     * already-failed path, so the extra scope walk never costs anything on the success path.
     */
    private fun describeByNameResolutionFailure(node: SNode, link: SReferenceLink, name: String, role: String): String {
        val generic = "Reference target '$name' for role '$role' did not resolve to a node in scope. " +
                "Pass a persistent node reference (r:...) or a name that is unique within the role's search scope."
        val matches = try {
            val reference = node.getReference(link) ?: return generic
            val scope = ModelConstraints.getScope(reference)
            if (scope is ErrorScope) return generic
            exactNameMatches(scope, node, name, limit = 6)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            return generic
        }
        if (matches.size < 2) {
            return "Reference target '$name' for role '$role' did not resolve: no node named '$name' was found in the " +
                    "role's search scope. Pass a persistent node reference (r:...) or a name that exists and is unique " +
                    "within the role's search scope."
        }
        val shown = matches.take(5).joinToString(", ") { PersistenceFacade.getInstance().asString(it.reference) }
        val count = if (matches.size > 5) "at least ${matches.size}" else matches.size.toString()
        return "Reference target '$name' for role '$role' is ambiguous: $count nodes named '$name' are in the role's " +
                "search scope ($shown). By-name resolution requires a unique match — pass a persistent node reference " +
                "(r:...) to disambiguate."
    }

    /** `getAvailableElements` matches by prefix; this keeps the candidates whose reference text is exactly [name]. */
    private fun exactNameMatches(scope: Scope, context: SNode, name: String, limit: Int): List<SNode> {
        val found = ArrayList<SNode>()
        for (candidate in scope.getAvailableElements(name)) {
            if (scope.getReferenceText(context, candidate) == name) {
                found.add(candidate)
                if (found.size >= limit) break
            }
        }
        return found
    }

    /**
     * Binds a reference [ResolverComponent.resolveScopesOnly] left unresolved when exactly one in-scope candidate
     * carries its text: some scopes never answer `resolve` (lang.typesystem's `TypeVarScope` returns null for every name).
     */
    private fun resolveUniqueByAvailableElements(refs: List<Pair<SNode, SReferenceLink>>) {
        for ((source, link) in refs) {
            try {
                val ref = source.getReference(link) ?: continue
                if (SNodeOperations.getTargetNodeSilently(ref) != null) continue
                val text = (ref as? SRefImpl)?.resolveInfo?.takeIf { it.isNotEmpty() } ?: continue
                val scope = ModelConstraints.getScope(ref)
                if (scope is ErrorScope) continue
                exactNameMatches(scope, source, text, limit = 2).singleOrNull()?.let { source.setReferenceTarget(link, it) }
            } catch (e: Exception) {
                rethrowIfCancellation(e)
            }
        }
    }

    /** [addDependencies] false leaves imports to the caller, which adds them once a referent set handler accepts the target. */
    private fun performFixReference(mpsProject: MPSProject, node: SNode, link: SReferenceLink, addDependencies: Boolean = true): FixReferencesResult {
        val reference = node.getReference(link)
            ?: return FixReferencesResult(fixed = 0, repointed = 0, stillBroken = 0, message = "No reference found")
        // Silently, here and below: an unresolved target is reported in the envelope, not in idea.log.
        val targetBefore = SNodeOperations.getTargetNodeSilently(reference)

        refreshResolveInfo(reference)

        val resolver = mpsProject.getComponent(ResolverComponent::class.java)
        resolver?.resolveScopesOnly(reference, mpsProject.repository)
        resolveUniqueByAvailableElements(listOf(node to link))

        val targetAfter = node.getReference(link)?.let { SNodeOperations.getTargetNodeSilently(it) }
        val sourceModel = node.model
        if (addDependencies && sourceModel is SModelInternal && targetAfter != null) {
            ensureReferenceDependencies(sourceModel, targetAfter.reference, targetAfter)
        }

        val fixed = if (targetBefore == null && targetAfter != null) 1 else 0
        val repointed = if (targetBefore != null && targetAfter != null && targetAfter != targetBefore) 1 else 0
        val stillBroken = if (targetBefore == null && targetAfter == null) 1 else 0
        val message = when {
            fixed == 0 && repointed == 0 && stillBroken == 0 -> "Reference is already correctly resolved"
            fixed == 0 && repointed == 0 -> "1 broken reference could not be resolved"
            repointed > 0 -> "1 reference repointed to correct target"
            else -> "1 broken reference resolved"
        }
        return FixReferencesResult(fixed = fixed, repointed = repointed, stillBroken = stillBroken, message = message)
    }

    /**
     * Resolution of the `responseDetail` parameter shared by the node-creating tools: either the
     * decision (summary or the full per-node envelopes) or a ready error envelope for an
     * unrecognized literal. Validated before any mutation so a typo costs nothing.
     *
     * With no explicit value, a call that creates [SUMMARY_RESPONSE_THRESHOLD] or more top-level
     * nodes answers with the summary — a 40-root bulk insert used to answer with 33 KB of node
     * envelopes, `conceptDoc` repeated per root (study hotspot 5) — and a smaller one keeps the
     * full envelopes. The count is the number of *top-level* nodes created (array elements), which
     * is what drives the response size; a deep single-node blueprint stays on the full path.
     */
    protected sealed class ResponseDetailResolution {
        data class Ok(val summary: Boolean) : ResponseDetailResolution()
        data class Err(val errJson: String) : ResponseDetailResolution()
    }

    protected fun resolveResponseDetail(requested: String?, topLevelNodeCount: Int): ResponseDetailResolution {
        val normalized = requested?.trim()?.lowercase()
        return when {
            normalized.isNullOrEmpty() -> ResponseDetailResolution.Ok(topLevelNodeCount >= SUMMARY_RESPONSE_THRESHOLD)
            normalized == "summary" -> ResponseDetailResolution.Ok(true)
            normalized == "full" -> ResponseDetailResolution.Ok(false)
            else -> ResponseDetailResolution.Err(
                errJson(
                    "Invalid responseDetail '$requested'. Allowed values: summary, full",
                    McpErrorCode.INVALID_REQUEST,
                )
            )
        }
    }

    /** `{name, reference, concept}` — the summary entry for one newly created node. */
    protected fun createdNodeSummaryJsonObject(n: SNode): JsonObject = jsonObject {
        addProperty("name", n.name ?: n.presentation)
        addProperty("reference", PersistenceFacade.getInstance().asString(n.reference))
        addProperty("concept", n.concept.name)
    }

    /**
     * Aggregate `fixReferences` counters for a summary response: dropping the per-node envelopes
     * must not drop the one fact a bulk insert has to report — whether any reference is still broken.
     */
    protected fun aggregateFixReferencesJsonObject(results: List<FixReferencesResult>): JsonObject = jsonObject {
        addProperty("fixed", results.sumOf { it.fixed })
        addProperty("repointed", results.sumOf { it.repointed })
        addProperty("stillBroken", results.sumOf { it.stillBroken })
    }

    /**
     * Outcome of [performFixReferences]. `fixed` counts references that were null before and now
     * resolve to a target; `repointed` counts references that were resolved before and now point
     * elsewhere; `stillBroken` counts references that were null before and remain unresolved.
     */
    protected data class FixReferencesResult(
        val fixed: Int,
        val repointed: Int,
        val stillBroken: Int,
        val message: String,
    )

    /** How [performFixReferences] counted one reference; see [discountRejectedReferences]. */
    protected enum class FixReferenceOutcome { FIXED, REPOINTED }

    /**
     * Resolves every reference in the subtree of [node] within its scope and counts what changed,
     * except the resolved [explicitTargets] (a target the write was given as `r:`/`i:` or `Model.Root`),
     * which keep their target and get only the model import and module dependency (below, or from the
     * handler pass for [deferredLinks]).
     * When [outcomes] is given, it receives the (node, link) of each reference counted as fixed or
     * repointed, for [discountRejectedReferences]. Imports are not added for [deferredLinks]: their
     * referent set handlers have not run yet, and [invokeDeferredConstraintHandlers] adds them for
     * each accepted target.
     */
    protected fun performFixReferences(
        mpsProject: MPSProject,
        node: SNode,
        outcomes: MutableMap<Pair<SNode, SReferenceLink>, FixReferenceOutcome>? = null,
        deferredLinks: Set<Pair<SNode, SReferenceLink>> = emptySet(),
        explicitTargets: Set<Pair<SNode, SReferenceLink>> = emptySet(),
    ): FixReferencesResult {
        val repo = mpsProject.repository
        val allRefs = mutableListOf<SReference>()
        val srcNodes = mutableListOf<SNode>()
        val refLinks = mutableListOf<SReferenceLink>()
        val targetsBefore = mutableListOf<SNode?>()
        val queue = ArrayDeque<SNode>()
        queue.add(node)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (ref in current.references) {
                allRefs.add(ref)
                srcNodes.add(current)
                refLinks.add(ref.link)
                // Silently, here and below: an unresolved target is counted in stillBroken, not logged.
                targetsBefore.add(SNodeOperations.getTargetNodeSilently(ref))
            }
            for (child in current.children) queue.add(child)
        }

        if (allRefs.isEmpty()) {
            return FixReferencesResult(fixed = 0, repointed = 0, stillBroken = 0, message = "No references found")
        }

        // ScopeResolver keys off the stored text: a null one cannot resolve and a stale one (the
        // target was renamed) could repoint the reference to whatever now carries the old name.
        for (ref in allRefs) refreshResolveInfo(ref)

        // Scope-based re-resolution of every reference but the explicit targets the write bound as
        // given (D249): ScopeResolver re-resolves by name and overwrites the target, so a target in a
        // model the source model does not import yet (out of the role's scope until the import below)
        // would be "repointed" to whatever in-scope node carries the same name.
        val resolver = mpsProject.getComponent(ResolverComponent::class.java)
        val toResolve = if (explicitTargets.isEmpty()) allRefs else allRefs.filterIndexed { i, _ ->
            targetsBefore[i] == null || (srcNodes[i] to refLinks[i]) !in explicitTargets
        }
        resolver?.resolveScopesOnly(toResolve, repo)
        resolveUniqueByAvailableElements(toResolve.map { it.sourceNode to it.link })

        // Auto-add model imports and module dependencies for newly-resolved references
        val sourceModel = node.model
        if (sourceModel is SModelInternal) {
            // Computed once, on first need: adding imports does not change the used languages.
            val implicitImports = implicitImportsOf(sourceModel)
            for (i in allRefs.indices) {
                if (srcNodes[i] to refLinks[i] in deferredLinks) continue
                val targetAfter = srcNodes[i].getReference(refLinks[i])?.let { SNodeOperations.getTargetNodeSilently(it) } ?: continue
                val targetModelRef = targetAfter.model?.reference ?: continue
                if (!isVisibleWithoutImport(sourceModel, targetModelRef, implicitImports)) {
                    sourceModel.addModelImport(targetModelRef)
                    val targetModule = targetAfter.model?.module
                    val currentModule = sourceModel.module
                    if (targetModule != null && currentModule != null && targetModule != currentModule) {
                        (currentModule as? AbstractModule)?.addDependency(targetModule.moduleReference, false)
                    }
                }
            }
        }

        // Compare before/after per reference to count what changed
        var fixed = 0       // was null → now resolved
        var repointed = 0   // was resolved but wrong → now different target
        var stillBroken = 0 // was null → still null
        for (i in allRefs.indices) {
            val targetAfter = srcNodes[i].getReference(refLinks[i])?.let { SNodeOperations.getTargetNodeSilently(it) }
            val targetBefore = targetsBefore[i]
            when {
                targetBefore == null && targetAfter != null -> {
                    fixed++
                    outcomes?.put(srcNodes[i] to refLinks[i], FixReferenceOutcome.FIXED)
                }
                targetBefore == null && targetAfter == null -> stillBroken++
                targetBefore != null && targetAfter != null && targetAfter != targetBefore -> {
                    repointed++
                    outcomes?.put(srcNodes[i] to refLinks[i], FixReferenceOutcome.REPOINTED)
                }
            }
        }

        val message = when {
            fixed == 0 && repointed == 0 && stillBroken == 0 -> "All references are already correctly resolved"
            fixed == 0 && repointed == 0 -> "$stillBroken broken reference(s) could not be resolved"
            else -> buildString {
                if (fixed > 0) append("$fixed broken reference(s) resolved")
                if (repointed > 0) { if (fixed > 0) append(", "); append("$repointed reference(s) repointed to correct target") }
                if (stillBroken > 0) append("; $stillBroken remain broken")
            }
        }

        return FixReferencesResult(fixed = fixed, repointed = repointed, stillBroken = stillBroken, message = message)
    }

    /**
     * Returns the given node-info object enriched with a `fixReferences` sub-object describing
     * the outcome of [performFixReferences]. Callers receive the counts (fixed / repointed /
     * stillBroken) and the human-readable message instead of the result being silently dropped.
     */
    protected fun withFixReferencesInfo(nodeInfo: JsonObject, fixResult: FixReferencesResult): JsonObject {
        val fixInfo = JsonObject()
        fixInfo.addProperty("fixed", fixResult.fixed)
        fixInfo.addProperty("repointed", fixResult.repointed)
        fixInfo.addProperty("stillBroken", fixResult.stillBroken)
        fixInfo.addProperty("message", fixResult.message)
        nodeInfo.add("fixReferences", fixInfo)
        return nodeInfo
    }

    private fun resolveEnumLiteral(type: SEnumeration, propertyValue: String) =
        type.getLiteral(propertyValue) ?: type.literals.find { it.presentation == propertyValue }

    /**
     * Stores [propertyValue] directly in raw node storage without invoking [SNodeAccessUtil] or any
     * constraints property setter, returning the exact raw string stored. For [SEnumeration]
     * properties, serializes literal names/presentations so child factories observe the literal.
     */
    private fun setPropertyRaw(node: SNode, sProperty: SProperty, propertyValue: String?): String? {
        val type = sProperty.type
        val raw = if (type is SEnumeration && propertyValue != null) {
            resolveEnumLiteral(type, propertyValue)?.let { type.toString(it) } ?: propertyValue
        } else {
            propertyValue
        }
        node.setProperty(sProperty, raw)
        return raw
    }

    /**
     * Writes [propertyValue] to [sProperty] of [node].
     *
     * Without [runConstraintHandlers], an enum literal (by name or presentation) goes through
     * [SNodeAccessUtil] and any other value is stored raw.
     *
     * With [runConstraintHandlers], the value is first checked the way the editor checks a typed
     * value (see [propertyValueProblem]), unless [skipValidation] says the caller already did. A
     * value that fails, including one that does not parse as the data type, is not written: the
     * previous value stays and a warning goes to [warnings]. A passing value goes through the
     * constraint setter. `null` (a deletion) is validated only with [validateDeletion], as the
     * editor validates an emptied cell; blueprint clears are not. A property whose data type is not
     * loaded (the language is not built) cannot be checked or parsed, so it is stored raw with a
     * warning.
     */
    protected fun setProperty(
        node: SNode,
        sProperty: SProperty,
        propertyValue: String?,
        runConstraintHandlers: Boolean = false,
        warnings: MutableList<String>? = null,
        skipValidation: Boolean = false,
        validateDeletion: Boolean = false,
    ) {
        val type = sProperty.type
        if (!runConstraintHandlers) {
            val literal = if (type is SEnumeration && propertyValue != null) resolveEnumLiteral(type, propertyValue) else null
            if (literal != null) SNodeAccessUtil.setPropertyValue(node, sProperty, literal) else node.setProperty(sProperty, propertyValue)
            return
        }
        if (type is InvalidDataType) {
            node.setProperty(sProperty, propertyValue)
            warnings?.add(
                "Property '${node.concept.name}.${sProperty.name}' has a data type that is not loaded (is its language built?); " +
                    "stored '${propertyValue ?: "null"}' as given, without its validator or setter"
            )
            return
        }
        val value = parsePropertyValue(sProperty, propertyValue)
        if (!skipValidation && (propertyValue != null || validateDeletion)) {
            propertyValueProblem(node, sProperty, value, propertyValue)?.let {
                warnings?.add(it + keptPropertySuffix(node, sProperty))
                return
            }
        }
        SNodeAccessUtil.setPropertyValue(node, sProperty, value)
        warnIfPropertyValueDiffers(node, sProperty, value, warnings)
    }

    /** [propertyValue] as the value [SNodeAccessUtil] takes: an enum literal by name or presentation, else the data type's parse. */
    private fun parsePropertyValue(sProperty: SProperty, propertyValue: String?): Any? {
        val type = sProperty.type
        return if (type is SEnumeration && propertyValue != null) {
            resolveEnumLiteral(type, propertyValue) ?: type.fromString(propertyValue)
        } else {
            type.fromString(propertyValue)
        }
    }

    private fun keptPropertySuffix(node: SNode, sProperty: SProperty): String =
        (node.getProperty(sProperty)?.let { "; kept the previous value '$it'" } ?: "; left it unset") +
            "; pass runConstraintHandlers=false to store it as given"

    /**
     * Why the editor would refuse [value] for [sProperty] of [node], or null when it accepts it. The
     * same two checks as `ConstraintsChildAndPropFacade.checkPropertyValue` (which the editor's
     * `PropertyAccessor` and `check_root_node_problems` use): the data type's `isInstanceOf`, then
     * the property constraint's `validateValue`, which gets `""` for a deletion of a property whose
     * type accepts the empty string, as there. That facade is not called directly because its
     * context class lives in a module mcp-tools does not depend on.
     */
    private fun propertyValueProblem(node: SNode, sProperty: SProperty, value: Any?, text: String?, dryRun: Boolean = false): String? {
        val type = sProperty.type
        // An unloaded data type cannot judge any value; setProperty stores it raw with a warning.
        if (type is InvalidDataType) return null
        val feature = "'${node.concept.name}.${sProperty.name}'"
        val shown = text?.let { "'$it'" } ?: "null"
        if (value === SType.NOT_A_VALUE || !type.isInstanceOf(value)) {
            val allowed = (type as? SEnumeration)?.literals?.joinToString(", ", prefix = " (literals: ", postfix = ")") { literal ->
                val name = literal.name ?: literal.presentation
                if (literal.presentation != null && literal.presentation != name) "$name (\"${literal.presentation}\")" else "$name"
            } ?: ""
            return "Property $feature value $shown is not a valid ${describeDataType(type)}$allowed"
        }
        val descriptor = ConceptRegistryUtil.getConstraintsDescriptor(node.concept).getProperty(sProperty) ?: return null
        val checked = if (value == null && type.isInstanceOf("")) "" else value
        val accepted = try {
            descriptor.validateValue(node, checked, CheckingNodeContextImpl())
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            if (dryRun) return "Property $feature value $shown could not be checked on the dry run's detached node: its validator threw ${describeHandlerException(e)}"
            return "Property $feature validator threw ${describeHandlerException(e)} for value $shown"
        }
        return if (accepted) null else "Property $feature value $shown was rejected by its constraint validator"
    }

    /**
     * [type] as a reader names it: a constrained string type as its declaration name plus its pattern
     * (`GateCode (pattern [A-Z][0-9]{1,2})`), an enumeration by name, a primitive type as its
     * `toString` (`string`, `integer`, `boolean`). The adapters' own `toString` is `Object`'s (D212).
     */
    private fun describeDataType(type: SDataType): String = when (type) {
        is SConstrainedStringDatatypeAdapter -> {
            val name = type.name ?: "constrained string"
            type.pattern?.pattern()?.let { "$name (pattern $it)" } ?: name
        }
        is SNamedElement -> type.name ?: type.toString()
        else -> type.toString()
    }

    private fun warnIfPropertyValueDiffers(
        node: SNode,
        sProperty: SProperty,
        expectedValue: Any?,
        warnings: MutableList<String>?,
    ) {
        if (warnings == null) return
        val actualValue = SNodeAccessUtil.getPropertyValue(node, sProperty)
        if (actualValue == expectedValue) return
        // A derived getter (`$` + name) reads differently from what is stored: when the stored value
        // is the one given, the setter did not change it, and the read-back is the getter's own value.
        val storedValue = sProperty.type.fromString(node.getProperty(sProperty))
        if (storedValue == expectedValue) return
        warnings.add(
            "Property '${node.concept.name}.${sProperty.name}' reads as '${formatPropertyValue(actualValue)}' " +
                "after running its constraint setter with '${formatPropertyValue(expectedValue)}' " +
                "(the setter may have normalized, ignored, or thrown an exception — check idea.log if unexpected)"
        )
    }

    private fun formatPropertyValue(value: Any?): String = when (value) {
        null -> "null"
        is org.jetbrains.mps.openapi.language.SEnumerationLiteral -> value.name ?: value.presentation
        else -> value.toString()
    }

    protected sealed class SearchScopeResolution {
        /**
         * [rootFilter] is non-null only for scope "roots": a SearchScope can narrow the search
         * no further than the roots' containing models, so callers must additionally drop
         * candidate nodes whose containing root is not in this set.
         */
        data class Ok(val scope: SearchScope, val rootFilter: Set<SNodeReference>? = null) : SearchScopeResolution()
        data class Err(val errJson: String) : SearchScopeResolution()
    }

    /**
     * Builds the SearchScope corresponding to the 'scope' parameter shared by FIND_USAGES,
     * FIND_INSTANCES and root-node-by-name search. Supported values: "all", "editable",
     * "models" (requires "models"), "modules" (requires "modules"), "roots" (requires "roots"
     * node references — non-root references widen to their containing root). The "models"/
     * "modules"/"roots" parameters each accept either a JSON array of references or a single bare
     * reference string (see [scopeRefStrings]). Returns the scope (plus the root filter for scope
     * "roots") or an error result. An unknown value is rejected with the accepted list
     * ([unsupportedScopeMessage]); [advertisedScopes] only shapes that text, for a caller that
     * does not expose every scope (the root-name search has no "roots").
     *
     * The default "all"/"editable" scopes are rooted at [mpsProject], not at the shared global
     * module repository. Explicit "models"/"modules"/"roots" scopes may name elements from other
     * open MPS projects; those elements are queried read-only, matching normal MPS cross-project
     * dependency/reference semantics.
     */
    protected fun buildSearchScope(
        mpsProject: MPSProject,
        scopeParam: String,
        params: JsonObject,
        advertisedScopes: List<String> = SEARCH_SCOPE_VALUES,
    ): SearchScopeResolution {
        val repo = mpsProject.repository
        return when (scopeParam) {
            // Project-confined, NOT instance-global (see KDoc): root the default scopes at the
            // project the projectPath selected, never the shared global module repository.
            "all" -> {
                // Project's own modules (+ owned generators) plus their VISIBLE dependency closure:
                // used languages, read-only library/Modules-Pool entries, devkit-exported solutions,
                // accessory models, and imported modules from other open projects.
                // Hoisted into a local: each property read runs its own read action and rebuilds
                // the list, so reuse the single result for both constructor arguments.
                val projectModules = mpsProject.projectModulesWithGenerators
                SearchScopeResolution.Ok(
                    VisibleDepsSearchScope(
                        repo,
                        projectModules,
                        projectModules.flatMap { it.usedLanguages }
                    )
                )
            }
            // Project's own editable modules only (mpsProject.scope == ProjectScope).
            "editable" -> SearchScopeResolution.Ok(EditableFilteringScope(mpsProject.scope))
            "models" -> {
                val modelRefStrings = when (val r = scopeRefStrings(params, "models")) {
                    is RefStrings.Ok -> r.references
                    is RefStrings.Err -> return SearchScopeResolution.Err(r.errJson)
                }
                val modelRefs = mutableSetOf<SModelReference>()
                for (refStr in modelRefStrings) {
                    val model = resolveModelPreferringProject(mpsProject, refStr)
                    if (model == null) {
                        return SearchScopeResolution.Err(
                            errJson(
                                "Parameter 'models' contains an unresolved model reference: '$refStr'",
                                McpErrorCode.INVALID_REQUEST,
                            )
                        )
                    }
                    modelRefs.add(model.reference)
                }
                SearchScopeResolution.Ok(filteredScope(repo, allowedModels = modelRefs, allowedModules = null))
            }
            "modules" -> {
                val moduleRefStrings = when (val r = scopeRefStrings(params, "modules")) {
                    is RefStrings.Ok -> r.references
                    is RefStrings.Err -> return SearchScopeResolution.Err(r.errJson)
                }
                val moduleRefs = mutableSetOf<SModuleReference>()
                for (refStr in moduleRefStrings) {
                    val module = resolveModulePreferringProject(mpsProject, refStr)
                    if (module == null) {
                        return SearchScopeResolution.Err(
                            errJson(
                                "Parameter 'modules' contains an unresolved module reference: '$refStr'",
                                McpErrorCode.INVALID_REQUEST,
                            )
                        )
                    }
                    moduleRefs.add(module.moduleReference)
                }
                SearchScopeResolution.Ok(filteredScope(repo, allowedModels = null, allowedModules = moduleRefs))
            }
            "roots" -> {
                val element = params.get("roots")
                if (element == null || element.isJsonNull) {
                    return SearchScopeResolution.Err(
                        errJson(
                            "Parameter 'roots' is missing for scope 'roots'. Scope 'roots' searches within the subtrees of the specified roots. If you intended to match only root nodes across the repository, use parameter 'rootsOnly': true with scope 'editable' or 'all'.",
                            McpErrorCode.INVALID_REQUEST,
                        )
                    )
                }
                val rootRefStrings = when (val r = refStrings(element, "roots")) {
                    is RefStrings.Ok -> r.references
                    is RefStrings.Err -> return SearchScopeResolution.Err(r.errJson)
                }
                val rootRefs = mutableSetOf<SNodeReference>()
                val modelRefs = mutableSetOf<SModelReference>()
                for (refStr in rootRefStrings) {
                    val node = try {
                        resolveNodeReferencePreferringProject(mpsProject, refStr)?.resolve(repo)
                    }
                    catch (e: McpInvalidReferenceException) {
                        return SearchScopeResolution.Err(
                            errJson(
                                "Parameter 'roots' contains an invalid root reference '$refStr': ${e.message}",
                                McpErrorCode.INVALID_REQUEST,
                            )
                        )
                    }
                    if (node == null) {
                        return SearchScopeResolution.Err(
                            errJson(
                                "Parameter 'roots' contains an unresolved root reference: '$refStr'",
                                McpErrorCode.INVALID_REQUEST,
                            )
                        )
                    }
                    rootRefs.add(node.containingRoot.reference)
                    node.model?.reference?.let { modelRefs.add(it) }
                }
                SearchScopeResolution.Ok(filteredScope(repo, allowedModels = modelRefs, allowedModules = null), rootRefs)
            }
            else -> SearchScopeResolution.Err(
                errJson(unsupportedScopeMessage(scopeParam, advertisedScopes), McpErrorCode.INVALID_REQUEST)
            )
        }
    }

    /** Outcome of validating a `parameters` key that names one reference or an array of them. */
    private sealed interface RefStrings {
        data class Ok(val references: List<String>) : RefStrings
        data class Err(val errJson: String) : RefStrings
    }

    /**
     * Validates an explicit search-scope selector without throwing from the surrounding read action.
     * A single bare string remains supported for compatibility with [MPSRootNodeMcpToolset];
     * arrays must be nonempty and every element must be a nonblank JSON string.
     */
    private fun scopeRefStrings(params: JsonObject, name: String): RefStrings {
        val element = params.get(name)
        if (element == null || element.isJsonNull) {
            return RefStrings.Err(
                errJson("Parameter '$name' is missing for scope '$name'", McpErrorCode.INVALID_REQUEST)
            )
        }
        return refStrings(element, name)
    }

    /**
     * The shape check shared by the scope selectors and FIND_INSTANCES' `conceptRefs`: one nonblank
     * string, or a nonempty array of nonblank strings. [element] must already be known present and
     * non-null, so the "missing" wording stays with the caller that knows what absence means there.
     */
    private fun refStrings(element: JsonElement, name: String): RefStrings {
        if (element.isJsonPrimitive) {
            if (!element.asJsonPrimitive.isString || element.asString.isBlank()) {
                return invalidRefStrings(name)
            }
            return RefStrings.Ok(listOf(element.asString))
        }

        if (!element.isJsonArray) {
            return invalidRefStrings(name)
        }

        val values = element.asJsonArray
        if (values.size() == 0) {
            return RefStrings.Err(
                errJson(
                    "Parameter '$name' must be a nonempty array of nonblank strings",
                    McpErrorCode.INVALID_REQUEST,
                )
            )
        }

        val references = ArrayList<String>(values.size())
        for ((index, value) in values.withIndex()) {
            if (!value.isJsonPrimitive || !value.asJsonPrimitive.isString || value.asString.isBlank()) {
                return RefStrings.Err(
                    errJson(
                        "Parameter '$name[$index]' must be a nonblank string",
                        McpErrorCode.INVALID_REQUEST,
                    )
                )
            }
            references.add(value.asString)
        }
        return RefStrings.Ok(references)
    }

    private fun invalidRefStrings(name: String): RefStrings.Err =
        RefStrings.Err(
            errJson(
                "Parameter '$name' must be a nonblank string or a nonempty array of nonblank strings",
                McpErrorCode.INVALID_REQUEST,
            )
        )

    /**
     * Builds a [BaseScope] restricted to either an explicit set of model references or
     * an explicit set of module references. Exactly one of [allowedModels] / [allowedModules]
     * must be non-null. The 'other' axis is derived: explicit-models contributes its containing
     * modules; explicit-modules contributes all its models.
     */
    protected fun filteredScope(
        repo: SRepository,
        allowedModels: Set<SModelReference>?,
        allowedModules: Set<SModuleReference>?,
    ): BaseScope {
        require((allowedModels == null) != (allowedModules == null)) {
            "exactly one of allowedModels / allowedModules must be non-null"
        }
        // For the explicit-models case the module allow-set is derived from the models' owning
        // modules, so resolve(SModuleReference) cannot leak modules outside the filter: an
        // unrestricted module resolve would let a models-scoped search accept references
        // targeting modules outside the filter set.
        val effectiveModules = allowedModules
            ?: allowedModels!!.mapNotNull { it.resolve(repo)?.module?.moduleReference }.toSet()
        return object : BaseScope() {
            override fun getModules(): Iterable<SModule> =
                effectiveModules.mapNotNull { it.resolve(repo) }

            override fun getModels(): Iterable<SModel> =
                allowedModels?.mapNotNull { it.resolve(repo) }
                    ?: getModules().flatMap { it.models }

            override fun resolve(reference: SModelReference): SModel? =
                if (allowedModels == null || reference in allowedModels) reference.resolve(repo) else null

            override fun resolve(reference: SModuleReference): SModule? =
                if (reference in effectiveModules) reference.resolve(repo) else null
        }
    }

    /**
     * Runs the find-usages facade over [searchScope] and, when the index produced **zero raw
     * candidates**, falls back to a direct model walk over the scope's models. The gate watches
     * raw facade callbacks, not what [collector] kept: the fallback compensates for missing
     * index coverage (e.g. freshly created models), not for caller-side filter misses —
     * triggering on a filtered-empty result would walk the whole scope only to re-apply the
     * same filter. [collector] may be invoked concurrently; synchronize shared state inside it
     * (the gate itself is an atomic for the same reason — a plain local would have no
     * happens-before edge with pooled-thread callbacks and could read a stale zero).
     */
    protected fun findUsagesWithFallback(
        searchScope: SearchScope,
        targets: Set<SNode>,
        monitor: ProgressMonitor,
        collector: (SReference) -> Unit
    ) {
        val sawAny = AtomicBoolean(false)
        val counting: (SReference) -> Unit = { sawAny.set(true); collector(it) }
        FindUsagesFacade.getInstance().findUsages(searchScope, targets, { counting(it) }, monitor)
        if (!sawAny.get() && !monitor.isCanceled) {
            val lookup = NodeUsageLookup(targets) { counting(it) }
            for (m in searchScope.models) {
                if (monitor.isCanceled) break
                lookup.collectUsages(m, monitor)
            }
        }
    }

    /**
     * [findUsagesWithFallback]'s instance-search counterpart: facade first, direct
     * [InstanceLookup] walk for the concepts the index produced no raw candidate for.
     *
     * The gate is **per concept**, not per call. The facade's index coverage is per model, so in a
     * request that batches several concepts one indexed concept must not suppress the fallback for
     * an unindexed one: a batched query has to answer each concept exactly as a single-concept
     * query would. For a single concept this is the previous all-or-nothing gate. Attribution
     * happens on the raw facade callback, before any caller-side filter, for the reason the
     * previous gate used raw callbacks: the fallback compensates for missing index coverage, not
     * for caller-side filter misses.
     *
     * The fallback walk answers the same question the facade does: [InstanceLookup] asks
     * `FastNodeFinder` with `includeInherited=false`, so for a non-exact query the uncovered
     * concepts are expanded with their descendants first, exactly as `InstancesSearchType` expands
     * its query set. Without that expansion a non-exact query served by the fallback silently
     * drops every subconcept instance — e.g. counting `AbstractConceptDeclaration` over a model
     * whose index entry lags a just-saved write yields only the `ConceptDeclaration` nodes the
     * requested `ConceptDeclaration` concept also pulls in, never the `InterfaceConceptDeclaration`
     * ones. The collector must still apply its own per-concept predicate to whatever arrives, as
     * [opFindInstances] does.
     *
     * [collector] may be invoked concurrently; synchronize shared state inside it.
     */
    protected fun findInstancesWithFallback(
        searchScope: SearchScope,
        concepts: Set<SAbstractConcept>,
        exact: Boolean,
        monitor: ProgressMonitor,
        collector: (SNode) -> Unit
    ) {
        // Synchronized rather than atomic for the same reason the previous gate was an atomic:
        // pooled-thread callbacks need a happens-before edge with the post-facade read below.
        val unseen = concepts.toMutableSet()
        val counting: (SNode) -> Unit = { node ->
            synchronized(unseen) {
                if (unseen.isNotEmpty()) {
                    unseen.removeAll { conceptMatches(node, it, exact) }
                }
            }
            collector(node)
        }
        FindUsagesFacade.getInstance().findInstances(searchScope, concepts, exact, { counting(it) }, monitor)
        val uncovered = synchronized(unseen) { unseen.toSet() }
        if (uncovered.isNotEmpty() && !monitor.isCanceled) {
            val lookupConcepts =
                if (exact) uncovered
                else uncovered.flatMapTo(LinkedHashSet()) { ConceptDescendantsCache.getInstance().getDescendants(it) }
            val lookup = InstanceLookup(lookupConcepts) { collector(it) }
            for (m in searchScope.models) {
                if (monitor.isCanceled) break
                lookup.collectInstances(m, monitor)
            }
        }
    }

    /**
     * The "is an instance of" predicate FIND_INSTANCES attributes a node by: identity under
     * [exact], assignability otherwise (which crosses implemented interfaces, so an interface
     * concept matches its implementors). Kept in one place because it decides both which concepts
     * the index is considered to cover ([findInstancesWithFallback]) and which requested concept a
     * counted node belongs to ([opFindInstances]) — the two must not drift apart.
     */
    private fun conceptMatches(node: SNode, concept: SAbstractConcept, exact: Boolean): Boolean =
        if (exact) node.concept == concept else node.concept.isSubConceptOf(concept)

    /**
     * FIND_INSTANCES — finds nodes that are instances of one or more concepts. The canonical home
     * is mps_mcp_query_nodes; mps_mcp_query_structure keeps dispatching here (unadvertised) so
     * pre-move skill copies installed in other projects continue to work.
     *
     * `conceptRefs` batches several concepts into one scan (study remedy M1: the measured chain was
     * one call per concept, three of which overflowed into temp files purely because every node was
     * serialized to be counted). `detail:"count"` answers with one row per requested concept and
     * builds no node records at all.
     */
    protected suspend fun opFindInstances(
        mpsProject: MPSProject,
        params: JsonObject,
        maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES
    ): String {
        val conceptRefs = when (val r = requestedConceptRefs(params)) {
            is RefStrings.Ok -> r.references
            is RefStrings.Err -> return r.errJson
        }
        val detailParam = params.paramString("detail")
        val countOnly = when (detailParam?.trim()?.lowercase() ?: DETAIL_NODES) {
            DETAIL_NODES -> false
            DETAIL_COUNT -> true
            else -> return errJson(
                "Invalid detail '$detailParam'. Allowed values: $DETAIL_NODES, $DETAIL_COUNT",
                McpErrorCode.INVALID_REQUEST,
            )
        }
        val scopeParam = params.paramString("scope") ?: "editable"
        val exact = params.paramBoolean("exact", default = false)
        val sampleOnly = params.paramBoolean("sampleOnly", default = false)
        val rootsOnly = params.paramBoolean("rootsOnly", default = false)
        if (countOnly && sampleOnly) {
            return errJson(
                "detail '$DETAIL_COUNT' and sampleOnly:true ask for opposite things — how many " +
                    "instances there are, versus one example node. Drop 'sampleOnly' to count, or " +
                    "drop 'detail' to get the sample.",
                McpErrorCode.INVALID_REQUEST,
            )
        }
        // takeIf: agents commonly pass explicit nulls for optional params; Gson surfaces
        // "propertyFilter": null as JsonNull, which must mean "no filter", not INVALID_REQUEST.
        val propertyFilter = params.get("propertyFilter")?.takeIf { !it.isJsonNull }
        var filterName: String? = null
        var filterValue: String? = null
        if (propertyFilter != null) {
            val obj = if (propertyFilter.isJsonObject) propertyFilter.asJsonObject else null
            filterName = obj?.get("name")?.takeIf { it.isJsonPrimitive }?.asString
            filterValue = obj?.get("value")?.takeIf { it.isJsonPrimitive }?.asString
            if (filterName == null || filterValue == null) {
                return errJson(
                    "Parameter 'propertyFilter' must be an object {\"name\": \"<propertyName>\", \"value\": \"<expectedValue>\"}",
                    McpErrorCode.INVALID_REQUEST,
                )
            }
        }
        val monitor = coroutineProgressMonitor()
        return executeBackgroundRead(mpsProject) {
            // One entry per requested reference, in input order: a `detail:"count"` row set mirrors
            // the request, so a repeated reference keeps its own row. An unresolvable reference
            // rejects the whole query rather than silently dropping a row, matching the
            // all-or-nothing policy of the explicit scope selectors.
            val requested = ArrayList<SAbstractConcept>(conceptRefs.size)
            for (ref in conceptRefs) {
                requested.add(
                    resolveConceptPreferringProject(mpsProject, ref) ?: run {
                        // D115/D125: name the closest concepts, and why a named `c:` reference whose id
                        // and name disagree was refused. FIND_INSTANCES accepts interface concepts.
                        val hint = conceptHint(mpsProject.repository, mpsProject, concept = null, conceptReference = ref, includeInterfaces = true)
                        return@executeBackgroundRead errJson("Concept '$ref' not found" + hint.messageSuffix, McpErrorCode.NOT_FOUND, hint.details)
                    }
                )
            }
            val (searchScope, rootFilter) = when (val r = buildSearchScope(mpsProject, scopeParam, params)) {
                is SearchScopeResolution.Ok -> r.scope to r.rootFilter
                is SearchScopeResolution.Err -> return@executeBackgroundRead r.errJson
            }

            val results = mutableSetOf<SNode>()
            val counts = IntArray(requested.size)
            var sample: SNode? = null
            var count = 0
            val random = Random()
            val collectAccepted: (SNode) -> Unit = { node ->
                synchronized(results) {
                    if (sampleOnly) {
                        // Reservoir sampling: every accepted node becomes the sample with
                        // probability 1/count without materializing the full result set.
                        count++
                        if (count == 1 || random.nextInt(count) == 0) {
                            sample = node
                        }
                    } else if (results.add(node) && countOnly) {
                        // Tally on first sight only. Both the facade and the fallback walk can
                        // report one node once per concept it matches (the facade expands a
                        // non-exact query with the concepts' descendants, the fallback loops
                        // over the requested set), so the dedup set is what keeps a count from
                        // counting the same node twice. Rows overlap by construction: with
                        // exact:false an instance of a subconcept counts for every requested
                        // superconcept too, so the rows do not sum to a node total.
                        for (i in requested.indices) {
                            if (conceptMatches(node, requested[i], exact)) counts[i]++
                        }
                    }
                }
            }
            if (rootFilter != null) {
                // The specified roots are already in memory. An index query of their containing
                // models can miss a just-created subtree when other hits of a wide concept skip
                // the FastNodeFinder fallback, then rootFilter drops every remaining candidate.
                val repo = mpsProject.repository
                for (rootRef in rootFilter) {
                    if (monitor.isCanceled) break
                    val root = rootRef.resolve(repo) ?: continue
                    for (node in org.jetbrains.mps.openapi.model.SNodeUtil.getDescendants(root)) {
                        if (monitor.isCanceled) break
                        val accepted = requested.any { conceptMatches(node, it, exact) } &&
                            (!rootsOnly || node.parent == null) &&
                            (filterName == null || propertyValueByName(node, filterName) == filterValue)
                        if (accepted) collectAccepted(node)
                    }
                }
            } else {
                findInstancesWithFallback(searchScope, requested.toSet(), exact, monitor) { node ->
                    // Defensive: both paths already report exact instances of the requested concepts
                    // for an exact query (the facade does not expand the query set, the fallback walk
                    // asks FastNodeFinder with includeInherited=false), so this narrows nothing today.
                    // Kept because neither guarantee is part of either contract, and generalised over
                    // the requested set so a batched query does not drop a node matching another entry.
                    val accepted = !monitor.isCanceled &&
                        (!exact || requested.any { node.concept == it }) &&
                        (!rootsOnly || node.parent == null) &&
                        (filterName == null || propertyValueByName(node, filterName) == filterValue)
                    if (accepted) collectAccepted(node)
                }
            }
            if (monitor.isCanceled) {
                return@executeBackgroundRead errJson("Operation canceled")
            }
            if (countOnly) {
                val rows = JsonArray()
                for (i in requested.indices) {
                    val row = JsonObject()
                    row.addProperty("concept", structureQualifiedName(requested[i]))
                    row.addProperty("conceptReference", PersistenceFacade.getInstance().asString(requested[i]))
                    row.addProperty("count", counts[i])
                    rows.add(row)
                }
                return@executeBackgroundRead finalizeResult(rows.toString(), maxInlineBytes)
            }
            if (sampleOnly) {
                sample?.let { results.add(it) }
            }
            val cache = ProjectMembershipCache(mpsProject)
            finalizeResult("[" + results.joinToString(",") { nodeInfoJson(it, mpsProject, cache) } + "]", maxInlineBytes)
        }
    }

    /**
     * Reads FIND_INSTANCES' concept selector: the plural `conceptRefs` (a single reference or a
     * nonempty array of them) or the singular `conceptRef` / `conceptReference`.
     *
     * `conceptRefs` is deliberately **not** a third spelling folded into [PARAM_CONCEPT_REF] here:
     * this key takes many values, while a [BlobKey] spelling is read as one. (The single-concept
     * `mps_mcp_query_structure` operations do accept it as a [BlobKey.plural], collapsed to its
     * first concept; FIND_INSTANCES keeps every concept.) Sending
     * the plural together with either singular spelling is rejected naming the one to keep — the
     * same "reject the ignored key" policy [paramString] applies to two spellings of one key,
     * because a caller who sent both cannot tell which one won. The arity conflict is reported
     * first when all three are present, so the message names the key that survives. Neither being
     * present never gets here: [FIND_INSTANCES_KEYS] requires one, and the dispatcher checks it.
     */
    private fun requestedConceptRefs(params: JsonObject): RefStrings {
        val plural = params.get(PARAM_CONCEPT_REFS)?.takeUnless { it.isJsonNull }
        val singular = PARAM_CONCEPT_REF.spellings.filter { params.get(it)?.takeUnless { v -> v.isJsonNull } != null }
        if (plural == null) {
            return RefStrings.Ok(listOf(checkNotNull(params.paramString(PARAM_CONCEPT_REF))))
        }
        if (singular.isNotEmpty()) {
            return RefStrings.Err(
                errJson(
                    "'parameters' carries '$PARAM_CONCEPT_REFS' and ${singular.joinToString(" and ") { "'$it'" }}, " +
                        "which select the concepts to search for in two different ways. Keep " +
                        "'$PARAM_CONCEPT_REFS' (it accepts a single reference as well as an array) and remove " +
                        singular.joinToString(", ") { "'$it'" } + ".",
                    McpErrorCode.INVALID_REQUEST,
                )
            )
        }
        return refStrings(plural, PARAM_CONCEPT_REFS)
    }

    private fun propertyValueByName(node: SNode, propertyName: String): String? =
        node.concept.properties.find { it.name == propertyName }?.let { node.getProperty(it) }

    // ── MPS Console access (shared by the console-insert and console-read tools) ──────────────────
    //
    // The console (jetbrains.mps.console) is an optional plugin, so these helpers reach it
    // reflectively rather than via a compile-time dependency (mirrors the run-configuration
    // toolset). The meta IDs come from the generated
    // jetbrains.mps.console.tool.DialogConsoleTab.{LINKS,CONCEPTS}.

    private companion object {
        /** Shared cap on the number of nodes/cells serialized for one selection region (see [selectionInfoJsonObject]). */
        private const val MAX_SELECTION_ITEMS = 20
        /** Shared cap on the number of editor messages serialized per cell (see [cellMessagesJsonArray]). */
        private const val MAX_CELL_MESSAGES = 5
        private const val CONSOLE_PLUGIN_ID = "jetbrains.mps.console"
        private const val CONSOLE_TOOL_FQN = "jetbrains.mps.console.plugin.ConsoleTool_Tool"
        /** Tool window id of `ConsoleTool_Tool` (the id it passes to its `BaseTool` super constructor). */
        private const val CONSOLE_TOOL_WINDOW_ID = "Console"
        private const val PROJECT_PLUGIN_MANAGER_FQN = "jetbrains.mps.plugins.projectplugins.ProjectPluginManager"
        /** The `modelReference` that names the current editable console tab's model (see [resolveEditableModelAllowingConsole]). */
        private const val CONSOLE_MODEL_ALIAS = "console"
        /** `jetbrains.mps.console.devkit`, the devkit `BaseConsoleTab.addBuiltInImports` starts from. */
        private const val CONSOLE_DEVKIT_ID = "70d3d6da-af63-483d-a75f-9c8acf8de332"

        /** Suffix of the per-reference dry-run warning for a plain-name target; [DRY_RUN_REFERENCE_RULE] keys on it. */
        private const val NAME_NOT_LOOKED_UP = " is a name, not looked up."
        private const val DRY_RUN_PROPERTY_RULE =
            "A dry run checks each property value against its data type and validator, as the write does; " +
                "it does not run property setters or referent set handlers, so a value a setter would change is not shown."
        private const val DRY_RUN_REFERENCE_RULE =
            "A dry run does not look up reference targets given by name, so every name is listed above, " +
                "existing and same-batch nodes included. The write resolves names in each role's scope; " +
                "check fixReferences.stillBroken in its response (or mps_mcp_check_root_node_problems)."

        /** Blueprint list fields and the entry shape each holds, in the order the rejection reports them (D87). */
        private val BLUEPRINT_LIST_FIELDS = linkedMapOf(
            "properties" to "{\"name\",\"value\"}",
            "references" to "{\"role\",\"target\"}",
            "children" to "{\"role\",\"nodes\"}",
        )
        private const val BLUEPRINT_SHAPE_SENTENCE =
            "Blueprint fields are arrays, not maps: properties:[{name,value}], references:[{role,target}], " +
                "children:[{role,nodes:[…]}] (mps-node-editing references/json-format.md)."
        /** Entry keys `print_node` emits for each list field, plus the reader's alternatives. */
        private val PROPERTY_ENTRY_KEYS = setOf("name", "value", "type", "isDefault", "declared")
        private val REFERENCE_ENTRY_KEYS = setOf("role", "target", "targetReference", "declared")
        private val CHILDREN_ENTRY_KEYS = setOf("role", "nodes", "declared")
        /** Longest key echoed back in a shape rejection; property and role names are short. */
        private const val ECHO_KEY_MAX = 40
        /** Longest primitive value echoed in full; a longer one is echoed as a bare `…`. */
        private const val ECHO_VALUE_FULL_MAX = 200
        /** Length a shape rejection is trimmed to by echoing fewer entries; the caller's prefix comes on top. */
        private const val SHAPE_MESSAGE_BUDGET = 550

        /** A model reference with its `(model name)` and a `/<node part>`, as in `r:<uuid>(<model>)/<node id>`. */
        private val MODEL_REFERENCE_WITH_NODE_PART = Regex("""(r:[^/()\s]+\([^()]+\))/([^/()\s]+)""")
        private val IDENTIFIER = Regex("""[A-Za-z_][A-Za-z0-9_]*""")
        /** `SPropertyId` / `SContainmentLinkId` / `SReferenceLinkId.serialize()`: language UUID, concept id, feature id. */
        private val FEATURE_ID_SHAPE = Regex("([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})/(-?\\d+)/(-?\\d+)")

        // jetbrains.mps.lang.core.structure.IResolveInfo and its resolveInfo property.
        private val IRESOLVE_INFO_CONCEPT: SAbstractConcept = MetaAdapterFactory.getInterfaceConcept(
            0xceab519525ea4f22uL.toLong(), 0x9b92103b95ca8c0cuL.toLong(),
            0x116b17c6e46L, "jetbrains.mps.lang.core.structure.IResolveInfo"
        )
        private val IRESOLVE_INFO_PROPERTY: SProperty = MetaAdapterFactory.getProperty(
            0xceab519525ea4f22uL.toLong(), 0x9b92103b95ca8c0cuL.toLong(),
            0x116b17c6e46L, 0x116b17cd415L, "resolveInfo"
        )

        // jetbrains.mps.console.base.structure.CommandHolder.command — the single editable command
        // the console input editor renders; its target concept is the console `Command` interface.
        private val CONSOLE_COMMAND_LINK: SContainmentLink = MetaAdapterFactory.getContainmentLink(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x4e27160acb4484bL, 0x4e27160acb44924L, "command"
        )

        // jetbrains.mps.console.base.structure.ConsoleRoot — the console model's single root, plus its
        // `commandHolder` child link pointing at the current (editable) CommandHolder. History lives
        // under a separate `history` link, so the current command is ConsoleRoot.commandHolder.command.
        private val CONSOLE_ROOT_CONCEPT: SConcept = MetaAdapterFactory.getConcept(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x15fb34051f725a2cL, "jetbrains.mps.console.base.structure.ConsoleRoot"
        )
        private val CONSOLE_COMMAND_HOLDER_LINK: SContainmentLink = MetaAdapterFactory.getContainmentLink(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x15fb34051f725a2cL, 0x15fb34051f725bb1L, "commandHolder"
        )

        // The console history: `ConsoleRoot.history` (a `History` node) whose `item` children are
        // `HistoryItem`s in execution order — interleaved `CommandHolder`s (executed commands) and
        // `Response`s (their output). A `ModifiedCommandHistoryItem` is a `CommandHolder` that also
        // carries a `modifiedCommand` (an edited recall); its `getCommandToEdit()` returns that
        // instead of `command`, which [effectiveConsoleCommand] mirrors.
        private val CONSOLE_HISTORY_LINK: SContainmentLink = MetaAdapterFactory.getContainmentLink(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x15fb34051f725a2cL, 0x15fb34051f725bafL, "history"
        )
        private val CONSOLE_HISTORY_ITEM_LINK: SContainmentLink = MetaAdapterFactory.getContainmentLink(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0xa835f28c1aa02beL, 0x63da33792b5df49aL, "item"
        )
        private val CONSOLE_COMMAND_HOLDER_CONCEPT: SConcept = MetaAdapterFactory.getConcept(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x4e27160acb4484bL, "jetbrains.mps.console.base.structure.CommandHolder"
        )
        private val CONSOLE_MODIFIED_HISTORY_ITEM_CONCEPT: SConcept = MetaAdapterFactory.getConcept(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x9992dadc6de20a7L, "jetbrains.mps.console.base.structure.ModifiedCommandHistoryItem"
        )
        private val CONSOLE_MODIFIED_COMMAND_LINK: SContainmentLink = MetaAdapterFactory.getContainmentLink(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x9992dadc6de20a7L, 0x9992dadc6de20d6L, "modifiedCommand"
        )

        // jetbrains.mps.console.base.structure.GeneratedCommand: the console generates and compiles such a
        // command (BLExpression, a `{ … }` block, a query) in a make session of its own before it runs it,
        // and drops it silently when that make fails or cannot open its session.
        private val CONSOLE_GENERATED_COMMAND_CONCEPT: SConcept = MetaAdapterFactory.getConcept(
            0xde1ad86d6e504a02uL.toLong(), 0xb306d4d17f64c375uL.toLong(),
            0x188f8efcef689c71L, "jetbrains.mps.console.base.structure.GeneratedCommand"
        )
    }

    /** Resolved handle to the console's current editable tab and its backing temporary model. */
    protected sealed class ConsoleResolution {
        data class Ok(val tab: Any, val consoleModel: SModel) : ConsoleResolution()
        data class Err(val errJson: String) : ConsoleResolution()
    }

    /**
     * The console `Command` interface concept (the target of `CommandHolder.command`). The
     * console-insert tool uses it to check that a blueprint resolves to an insertable command.
     */
    protected fun consoleCommandConcept(): SAbstractConcept = CONSOLE_COMMAND_LINK.targetConcept

    /**
     * Locates the MPS Console tool's current editable tab via reflection, so this plugin does not
     * carry a compile-time dependency on the optional `jetbrains.mps.console` plugin (mirrors the
     * reflective access in [MPSRunConfigurationMcpToolset]). The console classes are loaded
     * through the console plugin's own classloader; that classloader also sees `ProjectPluginManager`
     * (core MPS), so it is used for both lookups, keeping the `getTool(Class)` identity check valid.
     *
     * Returns a pre-formatted [ConsoleResolution.Err] envelope when the plugin is disabled, the tool
     * is not registered, or no editable tab exists. Must run on the EDT (reads Swing tab state).
     *
     * The Console tool window creates its content (and with it the console tabs and their models)
     * lazily, on the first content-manager access. That creation takes a write action of its own, so
     * it fails, permanently for the session, when it runs under a model lock (MPS-40309). Under a lock
     * this method therefore never triggers it: if the content does not exist yet it returns an
     * [ConsoleResolution.Err] instead. A caller that holds a lock while resolving must first call
     * [ensureConsoleContentCreated] outside the lock.
     */
    protected fun resolveConsoleEditableTab(ideaProject: Project): ConsoleResolution {
        val consoleClassLoader = PluginManagerCore.getPlugin(PluginId.getId(CONSOLE_PLUGIN_ID))?.pluginClassLoader
            ?: return ConsoleResolution.Err(
                errJson(
                    "The MPS Console plugin ($CONSOLE_PLUGIN_ID) is not available; cannot access the MPS Console.",
                    McpErrorCode.NOT_FOUND
                )
            )
        return try {
            val consoleToolClass = Class.forName(CONSOLE_TOOL_FQN, true, consoleClassLoader)
            val pluginManagerClass = Class.forName(PROJECT_PLUGIN_MANAGER_FQN, true, consoleClassLoader)
            val pluginManager = pluginManagerClass.getMethod("getInstance", Project::class.java)
                .invoke(null, ideaProject)
                ?: return ConsoleResolution.Err(
                    errJson("ProjectPluginManager is unavailable for this project.", McpErrorCode.INTERNAL_ERROR)
                )
            val tool = pluginManagerClass.getMethod("getTool", Class::class.java)
                .invoke(pluginManager, consoleToolClass)
                ?: return ConsoleResolution.Err(
                    errJson(
                        "The MPS Console tool is not registered for this project (the Console tool window may not be initialized yet).",
                        McpErrorCode.NOT_FOUND
                    )
                )
            // A missing tool window falls through: getCurrentEditableTab then creates nothing and yields no tab.
            val toolWindow = ToolWindowManager.getInstance(ideaProject).getToolWindow(CONSOLE_TOOL_WINDOW_ID)
            if (toolWindow != null && toolWindow.contentManagerIfCreated == null &&
                ProjectHelper.fromIdeaProject(ideaProject)?.modelAccess?.canRead() == true
            ) {
                return ConsoleResolution.Err(
                    errJson(
                        "The MPS Console tool window is not initialized yet and cannot be initialized under a model lock. " +
                            "Retry the same tool, open the Console tool window, or call mps_mcp_run_console_command(dryRun=true) first.",
                        McpErrorCode.INTERNAL_ERROR
                    )
                )
            }
            val tab = consoleToolClass.getMethod("getCurrentEditableTab").invoke(tool)
                ?: return ConsoleResolution.Err(
                    errJson("No editable tab is available in the MPS Console tool window.", McpErrorCode.NOT_FOUND)
                )
            val consoleModel = tab.javaClass.getMethod("getConsoleModel").invoke(tab) as? SModel
                ?: return ConsoleResolution.Err(
                    errJson("The MPS Console tab has no backing model.", McpErrorCode.INTERNAL_ERROR)
                )
            ConsoleResolution.Ok(tab, consoleModel)
        } catch (e: ReflectiveOperationException) {
            ConsoleResolution.Err(
                errJson("Failed to access the MPS Console tool: ${reflectionFailureDetail(e)}", McpErrorCode.INTERNAL_ERROR)
            )
        }
    }

    /**
     * Creates the Console tool window's lazy content, if it does not exist yet, so a later
     * [resolveConsoleEditableTab] under a model lock finds the editable tab. Dispatches to the EDT
     * itself and must be called outside any model lock, i.e. before `executeShortCommandOnEdt` /
     * `executeShortReadOnEdt`. Returns the resolution's error envelope, or null when the Console has
     * an editable tab. Return the error directly: it carries the creation failure's cause, which the
     * later resolve would only see as a missing tab.
     */
    protected suspend fun ensureConsoleContentCreated(ideaProject: Project): String? =
        withModalTimeoutOnEdt { (resolveConsoleEditableTab(ideaProject) as? ConsoleResolution.Err)?.errJson }

    /**
     * [ensureConsoleContentCreated] when [modelReference] is the `"console"` alias of
     * [resolveEditableModelAllowingConsole], else null. Call it before `executeShortCommandOnEdt`, so
     * the alias lookup under the model lock finds the editable tab (MPS-40309).
     */
    protected suspend fun ensureConsoleContentForAlias(ideaProject: Project, modelReference: String): String? =
        if (modelReference == CONSOLE_MODEL_ALIAS) ensureConsoleContentCreated(ideaProject) else null

    /** The console model's single `ConsoleRoot`, or null if the model has none. */
    private fun consoleRoot(consoleModel: SModel): SNode? =
        consoleModel.rootNodes.firstOrNull { it.concept.isSubConceptOf(CONSOLE_ROOT_CONCEPT) }

    /**
     * The command node currently shown in the MPS Console input editor — `ConsoleRoot.commandHolder.command`
     * — or null when the input is empty. Must be called under a read action on [consoleModel]'s repository.
     */
    protected fun currentConsoleCommand(consoleModel: SModel): SNode? {
        val commandHolder = consoleRoot(consoleModel)?.getChildren(CONSOLE_COMMAND_HOLDER_LINK)?.firstOrNull()
            ?: return null
        return commandHolder.getChildren(CONSOLE_COMMAND_LINK).firstOrNull()
    }

    /** A console-scoped write target: the editable temporary console model plus its tab (for import refresh). */
    protected class ConsoleTarget(val tab: Any, val consoleModel: SModel)

    /** Result of [resolveEditableNodeAllowingConsole]. [console] is non-null iff the node was admitted
     *  via the console fallback (i.e. it is inside the current console command and must NOT be persisted). */
    protected sealed class ConsoleAwareResolution {
        data class Ok(val node: SNode, val model: EditableSModel, val console: ConsoleTarget?) : ConsoleAwareResolution()
        data class Err(val errJson: String) : ConsoleAwareResolution()
    }

    /**
     * Resolves [nodeReference] for an editable write. Normal project nodes go through the standard
     * project guard. A node that the project guard rejects is admitted ONLY when it lives inside the
     * current console input command of [mpsProject]'s console (never history, never another project).
     * Must be called on the EDT (the console fallback reads Swing tab state), typically inside
     * executeShortCommandOnEdt. Under that lock the fallback never creates the Console's lazy content
     * (see [resolveConsoleEditableTab]); that is fine, since without content no console node exists,
     * and the node gets the ordinary cross-project refusal.
     */
    protected fun resolveEditableNodeAllowingConsole(
        mpsProject: MPSProject,
        nodeReference: String,
        missingMessageBuilder: (String) -> String = { "Node '$it' not found" },
        nonEditableMessage: String = "Model containing the node is not editable",
    ): ConsoleAwareResolution {
        val repository = mpsProject.repository
        val node = resolveNodeReferencePreferringProject(mpsProject, nodeReference)?.resolve(repository)
            ?: return ConsoleAwareResolution.Err(errJson(missingMessageBuilder(nodeReference), McpErrorCode.NOT_FOUND))
        val model = node.model
        model?.let { transientModelRefusal(repository, it, "Node '$nodeReference'") }?.let { return ConsoleAwareResolution.Err(it) }
        if (model !is EditableSModel) {
            return ConsoleAwareResolution.Err(errJson(nonEditableMessage, McpErrorCode.NOT_EDITABLE))
        }
        if (isModuleInProject(repository, model)) {
            return ConsoleAwareResolution.Ok(node, model, console = null)
        }
        // Not a project module — the only writes we allow are inside THIS project's current console command.
        val console = when (val r = resolveConsoleEditableTab(mpsProject.project)) {
            is ConsoleResolution.Ok -> r
            // No console available: this is just a non-project node we won't touch. Preserve the
            // cross-project refusal (do NOT surface a console-specific error here).
            is ConsoleResolution.Err -> return ConsoleAwareResolution.Err(crossProjectErr("Node '$nodeReference'"))
        }
        if (model.reference != console.consoleModel.reference) {
            return ConsoleAwareResolution.Err(crossProjectErr("Node '$nodeReference'"))
        }
        val currentCommand = currentConsoleCommand(console.consoleModel)
        if (currentCommand == null || !isSameOrDescendantOf(node, currentCommand)) {
            return ConsoleAwareResolution.Err(errJson(
                "Node '$nodeReference' is not inside the current MPS Console input command. " +
                    "Console history and stale console references cannot be edited.",
                McpErrorCode.INVALID_REQUEST
            ))
        }
        return ConsoleAwareResolution.Ok(node, model, ConsoleTarget(console.tab, console.consoleModel))
    }

    /** Result of [resolveEditableModelAllowingConsole]. [console] is non-null iff the model is the
     *  current console model, whose imports live in memory only and must NOT be persisted. */
    protected sealed class ConsoleAwareModelResolution {
        data class Ok(val model: EditableSModel, val console: ConsoleTarget?) : ConsoleAwareModelResolution()
        data class Err(val errJson: String) : ConsoleAwareModelResolution()
    }

    /**
     * Resolves [modelReference] for a write to the model itself (imports, used languages), mirroring
     * [resolveEditableNodeAllowingConsole]. The alias `"console"` names the model of [mpsProject]'s
     * current editable console tab; it is checked before any name lookup, so a project model named
     * `console` is reachable only by its persistent reference. Project models go through
     * [resolveEditableModel] unchanged. A model that gate refuses as outside the project is admitted
     * only when it is the current console model; every other model (another project's console, an
     * output tab's model, any other temporary model) keeps the gate's error. Must be called on the
     * EDT (the console lookup reads Swing tab state).
     */
    protected fun resolveEditableModelAllowingConsole(
        mpsProject: MPSProject,
        modelReference: String,
    ): ConsoleAwareModelResolution =
        resolveEditableModelAllowingConsole(mpsProject, modelReference) { resolveConsoleEditableTab(mpsProject.project) }

    private fun resolveEditableModelAllowingConsole(
        mpsProject: MPSProject,
        modelReference: String,
        lookupConsole: () -> ConsoleResolution,
    ): ConsoleAwareModelResolution {
        if (modelReference == CONSOLE_MODEL_ALIAS) {
            val console = when (val r = lookupConsole()) {
                is ConsoleResolution.Ok -> r
                is ConsoleResolution.Err -> return ConsoleAwareModelResolution.Err(r.errJson)
            }
            val model = console.consoleModel as? EditableSModel
                ?: return ConsoleAwareModelResolution.Err(
                    errJson("The MPS Console model is not editable", McpErrorCode.NOT_EDITABLE)
                )
            return ConsoleAwareModelResolution.Ok(model, ConsoleTarget(console.tab, console.consoleModel))
        }
        val refusal = when (val r = resolveEditableModel(mpsProject, modelReference)) {
            is EditableModelResolution.Ok -> return ConsoleAwareModelResolution.Ok(r.model, console = null)
            is EditableModelResolution.Err -> ConsoleAwareModelResolution.Err(r.errJson)
        }
        // Only the cross-project refusal can be lifted: a missing or read-only model stays refused.
        val candidate = resolveModel(mpsProject.repository, modelReference) as? EditableSModel ?: return refusal
        val console = lookupConsole() as? ConsoleResolution.Ok ?: return refusal
        if (candidate.reference != console.consoleModel.reference) return refusal
        return ConsoleAwareModelResolution.Ok(candidate, ConsoleTarget(console.tab, console.consoleModel))
    }

    /** What [resolveConsoleModelForTest] reports: the admitted model and whether as the console, or the error envelope. */
    internal data class ConsoleModelAdmission(val model: EditableSModel?, val console: Boolean, val errJson: String?)

    /**
     * Test seam: [resolveEditableModelAllowingConsole] with [consoleModel] standing in for the
     * console tab's model, or with no console when it is null. The headless test fixture has no
     * Console tool window, so this is the only way it reaches the alias and admission rules.
     */
    internal fun resolveConsoleModelForTest(
        mpsProject: MPSProject,
        modelReference: String,
        consoleModel: SModel?,
    ): ConsoleModelAdmission {
        val lookup = {
            consoleModel?.let { ConsoleResolution.Ok(tab = Unit, consoleModel = it) }
                ?: ConsoleResolution.Err(errJson("No MPS Console in this test.", McpErrorCode.NOT_FOUND))
        }
        return when (val r = resolveEditableModelAllowingConsole(mpsProject, modelReference, lookup)) {
            is ConsoleAwareModelResolution.Ok -> ConsoleModelAdmission(r.model, r.console != null, errJson = null)
            is ConsoleAwareModelResolution.Err -> ConsoleModelAdmission(model = null, console = false, errJson = r.errJson)
        }
    }

    /**
     * The devkits `BaseConsoleTab.addBuiltInImports` gives every console model on creation and on
     * Clear: the console devkit and each devkit extending it.
     */
    protected fun consoleBuiltInDevkits(repository: SRepository): Set<SModuleReference> {
        val consoleDevkitId = PersistenceFacade.getInstance().createModuleId(CONSOLE_DEVKIT_ID)
        return ModuleRepositoryFacade(repository).getAllModules(DevKit::class.java)
            .filter { devkit -> devkit.allExtendedDevkits.any { it.moduleReference.moduleId == consoleDevkitId } }
            .mapTo(HashSet()) { it.moduleReference }
    }

    /**
     * Finalizes a successful edit: persists a normal project model, OR — for a console target — skips
     * persistence (the console model is a throwaway temp model) and, when [refreshImports] is set,
     * refreshes the console's languages/imports/module dependencies so newly introduced references
     * stay resolvable.
     *
     * [refreshImports] mirrors the parse-java `postProcess.importUsedLanguages` flag. `addNodeImports`
     * adds used languages to the console model (it runs `ModelDependencyUpdate.updateUsedLanguages()`),
     * so a caller that opted out of import management (`importUsedLanguages=false`) must NOT have those
     * imports re-expanded behind its back — that would defeat the suppression `resolveIteratively`
     * already applied (it even strips languages its resolution passes added under the same flag), and
     * break symmetry with the root/child/replace project modes. The plain `mps_mcp_update_node` callers
     * have no such flag and pass the default (always refresh), since the console temp model has no other
     * mechanism to keep an edited node's references resolvable.
     *
     * The import refresh is best-effort; its failure is returned as a warning string (or null).
     */
    protected fun persistOrRefreshConsole(
        model: EditableSModel,
        console: ConsoleTarget?,
        refreshImports: Boolean = true,
    ): String? {
        if (console == null) {
            saveModelAndModule(model)
            return null
        }
        if (!refreshImports) return null
        return currentConsoleCommand(console.consoleModel)?.let { addConsoleNodeImports(console.tab, it) }
            ?.let { "Failed to update MPS Console imports after the edit: $it" }
    }

    protected fun insertConsoleCommand(tab: Any, command: SNode): String? {
        return try {
            tab.javaClass.getMethod("insertCommand", SNode::class.java).invoke(tab, command)
            null
        } catch (e: ReflectiveOperationException) {
            reflectionFailureDetail(e)
        }
    }

    protected fun addConsoleNodeImports(tab: Any, node: SNode): String? {
        return try {
            val method = generateSequence(tab.javaClass) { it.superclass }
                .mapNotNull { cls ->
                    try {
                        cls.getDeclaredMethod("addNodeImports", SNode::class.java)
                    } catch (_: NoSuchMethodException) {
                        null
                    }
                }
                .firstOrNull()
                ?: throw NoSuchMethodException("addNodeImports(${SNode::class.java.name})")
            method.isAccessible = true
            method.invoke(tab, node)
            null
        } catch (e: ReflectiveOperationException) {
            reflectionFailureDetail(e)
        }
    }

    protected fun isSameOrDescendantOf(node: SNode, ancestor: SNode): Boolean {
        // Compare by node reference rather than instance identity: resolve() and the parent walk
        // are not guaranteed to hand back the same SNode wrapper instance for one logical node
        // (adapter/attribute wrappers can differ), so `==` is unreliable. SNodeReference equality
        // is value-based and uniquely identifies a node, so it is the robust identity test here.
        val ancestorRef = ancestor.reference
        var current: SNode? = node
        while (current != null) {
            if (current.reference == ancestorRef) return true
            current = current.parent
        }
        return false
    }

    /**
     * The console history entries — `ConsoleRoot.history.item` — in execution order (oldest first).
     * Includes both `CommandHolder`s (executed commands) and `Response`s (their output); callers
     * filter by [isConsoleCommandHolder]. Empty when there is no console root or no history.
     * Must be called under a read action on [consoleModel]'s repository.
     */
    protected fun consoleHistoryItems(consoleModel: SModel): List<SNode> {
        val history = consoleRoot(consoleModel)?.getChildren(CONSOLE_HISTORY_LINK)?.firstOrNull()
            ?: return emptyList()
        return history.getChildren(CONSOLE_HISTORY_ITEM_LINK).toList()
    }

    /** True when [node] is a console `CommandHolder` (an executed-command history entry, incl. `ModifiedCommandHistoryItem`). */
    protected fun isConsoleCommandHolder(node: SNode): Boolean =
        node.concept.isSubConceptOf(CONSOLE_COMMAND_HOLDER_CONCEPT)

    /** True when [concept] is a console `GeneratedCommand`, which the console makes before it runs it. */
    protected fun isConsoleGeneratedCommand(concept: SAbstractConcept): Boolean =
        concept.isSubConceptOf(CONSOLE_GENERATED_COMMAND_CONCEPT)

    /** True when [node] is a `CommandHolder` sitting in the console history (`History.item`), not the current input slot. */
    protected fun isConsoleHistoryEntry(node: SNode): Boolean =
        isConsoleCommandHolder(node) && node.containmentLink == CONSOLE_HISTORY_ITEM_LINK

    /**
     * The command an entry recalls into the input slot — mirrors `CommandHolder.getCommandToEdit()`:
     * the `modifiedCommand` of a `ModifiedCommandHistoryItem`, otherwise the plain `command`. Null when
     * the entry holds neither. Must be called under a read action on the entry's repository.
     */
    protected fun effectiveConsoleCommand(historyEntry: SNode): SNode? {
        if (historyEntry.concept.isSubConceptOf(CONSOLE_MODIFIED_HISTORY_ITEM_CONCEPT)) {
            historyEntry.getChildren(CONSOLE_MODIFIED_COMMAND_LINK).firstOrNull()?.let { return it }
        }
        return historyEntry.getChildren(CONSOLE_COMMAND_LINK).firstOrNull()
    }

    // ── editor caret / selection serialization ─────────────────────────────────────────────
    // Shared, testable serializers for the caret and selection state of an MPS editor, used by
    // mps_mcp_get_current_editor_root_node (source='editor'). Kept here (rather than private in the
    // toolset) so an integration-test probe can drive them directly against a HeadlessEditorComponent.
    // Must be called under a model read action on the editor's repository.

    /**
     * The caret (cursor) position, as an always-present skeleton object: `present` plus the shared
     * cell descriptor (see [cellJsonObject]) of the cell the caret sits in. Every field is emitted
     * even when unavailable, so an agent can read the object and see explicitly that the cursor is
     * outside any node (or no editor cell holds it) instead of inferring it from a missing key.
     *
     * Derived from [EditorComponent.getDeepestSelectedCell]: the deepest (leaf) editor cell the caret
     * sits in. Note MPS returns `null` here while a multi-node range is selected (the deepest selection
     * is then not a single cell), in which case `present` is `false` and the region is reported under
     * `selection` instead.
     */
    protected fun caretInfoJsonObject(editorComponent: EditorComponent?): JsonObject {
        val cell: EditorCell? = editorComponent?.deepestSelectedCell
        val cellObj = cellJsonObject(cell)
        return jsonObject {
            addProperty("present", cell?.sNode != null)
            for ((key, value) in cellObj.entrySet()) {
                add(key, value)
            }
        }
    }

    /**
     * A single editor cell described as JSON — reused by [caretInfoJsonObject] and by every cell of a
     * selection region ([selectionInfoJsonObject]). Always a full skeleton (empty strings / `-1` /
     * `false` / an empty [feature][cellFeatureJsonObject]) when [cell] is `null`, so absence is explicit.
     *
     * Fields: `cellId`; `cellType` (the cell's runtime class, e.g. `EditorCell_Property` /
     * `EditorCell_Constant` / `EditorCell_Collection`); the cell's *semantic* node (`nodeReference` /
     * `nodeConcept` / `nodeName`, plus `nodeConceptQualifiedName` and the persistent `nodeConceptReference`);
     * the cell's *contextual* node (`contextualNodeReference` / `contextualNodeConcept` / `contextualNodeName`,
     * plus `contextualNodeConceptQualifiedName` / `contextualNodeConceptReference`) — the node whose
     * projection built the cell, which differs from the semantic node inside a RefCell; `cellText` and the
     * label offsets `caretPosition` / `selectionStart` / `selectionEnd` (label cells only, `-1` otherwise);
     * the cell flags `isBig` (a whole-node cell) / `editable` (an editable label) / `referenceCell` (a genuine
     * reference cell) / `errorState`; the interaction flags `selectable` ([EditorCell.isSelectable]) and
     * `selected` ([EditorCell.isSelected]) (a `readOnly` flag is deliberately omitted — the openapi cell
     * exposes no stable read-only accessor); the projected `feature`; and the editor `messages` attached to
     * the cell (see [cellMessagesJsonArray], `[]` when there are none or [cell] is `null`).
     */
    protected fun cellJsonObject(cell: EditorCell?): JsonObject {
        val node: SNode? = cell?.sNode
        val contextualNode: SNode? = cell?.contextualNode
        val labelCell = cell as? EditorCell_Label
        return jsonObject {
            addProperty("cellId", cell?.cellId ?: "")
            addProperty("cellType", cell?.javaClass?.simpleName ?: "")
            // The semantic node (used for selection and editor actions) and its concept identity.
            addProperty("nodeReference", node?.let { PersistenceFacade.getInstance().asString(it.reference) } ?: "")
            addProperty("nodeConcept", node?.concept?.name ?: "")
            addProperty("nodeName", node?.let { it.name ?: it.presentation } ?: "")
            addProperty("nodeConceptQualifiedName", node?.let { structureQualifiedName(it.concept) } ?: "")
            addProperty("nodeConceptReference", node?.let { PersistenceFacade.getInstance().asString(it.concept) } ?: "")
            // The contextual node: the node whose projection built the cell. Differs from the semantic
            // node inside a RefCell (semantic == the referencing node, contextual == the referenced
            // target). Empty strings when there is no contextual node; may equal the semantic node.
            addProperty("contextualNodeReference", contextualNode?.let { PersistenceFacade.getInstance().asString(it.reference) } ?: "")
            addProperty("contextualNodeConcept", contextualNode?.concept?.name ?: "")
            addProperty("contextualNodeName", contextualNode?.let { it.name ?: it.presentation } ?: "")
            addProperty("contextualNodeConceptQualifiedName", contextualNode?.let { structureQualifiedName(it.concept) } ?: "")
            addProperty("contextualNodeConceptReference", contextualNode?.let { PersistenceFacade.getInstance().asString(it.concept) } ?: "")
            // The projected text of the label cell, and the caret / character-selection offsets within
            // it. Empty / -1 for a non-label cell (e.g. a collection cell) or no cell.
            addProperty("cellText", labelCell?.text ?: "")
            addProperty("caretPosition", labelCell?.caretPosition ?: -1)
            addProperty("selectionStart", labelCell?.selectionStart ?: -1)
            addProperty("selectionEnd", labelCell?.selectionEnd ?: -1)
            addProperty("isBig", cell?.isBig ?: false)
            addProperty("editable", labelCell?.isEditable ?: false)
            addProperty("referenceCell", cell?.isReferenceCell ?: false)
            addProperty("errorState", cell?.isErrorState ?: false)
            // Interaction flags: whether the cell can be selected and whether it currently is. No stable
            // openapi read-only accessor exists, so a readOnly flag is intentionally not emitted.
            addProperty("selectable", cell?.isSelectable ?: false)
            addProperty("selected", cell?.isSelected ?: false)
            add("feature", cellFeatureJsonObject(cell))
            add("messages", cellMessagesJsonArray(cell))
        }
    }

    /**
     * The editor messages attached to [cell] ([EditorCell.getMessages]) as a compact JSON array — see
     * [messagesJsonArray] for the per-entry shape. Returns an empty array (`[]`) when the cell has no
     * messages or [cell] is `null`.
     */
    private fun cellMessagesJsonArray(cell: EditorCell?): JsonArray =
        messagesJsonArray(cell?.messages ?: emptyList())

    /**
     * Maps editor [messages] to a compact JSON array, each entry `{ status, message, priority }`: `status`
     * is the shared severity string ([problemSeverity] over [SimpleEditorMessage.getStatus]), `message` the
     * message text ([SimpleEditorMessage.getMessage]) and `priority` its integer priority
     * ([SimpleEditorMessage.getPriority]). Entries with a `null`/blank message are skipped, and at most
     * [MAX_CELL_MESSAGES] are emitted so a heavily-annotated cell cannot blow the inline-result budget.
     * Deliberately omits color / formatting / gutter data, which is not useful to an agent.
     */
    protected fun messagesJsonArray(messages: List<SimpleEditorMessage>): JsonArray {
        val array = JsonArray()
        for (message in messages) {
            val text = message.message
            if (text.isNullOrBlank()) continue
            array.add(jsonObject {
                addProperty("status", problemSeverity(message.status))
                addProperty("message", text)
                addProperty("priority", message.priority)
            })
            if (array.size() >= MAX_CELL_MESSAGES) break
        }
        return array
    }

    /**
     * The concept feature the cell projects. Uses [EditorCell.getSRole] first — set for reference and child
     * cells, and for property cells in generated editors — then falls back to the property behind an
     * [EditorCell_Property]'s model accessor for property cells whose `sRole` is `null`. The latter happens
     * in MPS's own hand-written bootstrap editors (e.g. the `ConceptDeclaration` editor), where the `name`
     * / `rootable` / … property cells carry no `sRole`; without this fallback the caret's projected property
     * would be reported as `""` there.
     */
    protected fun cellProjectedFeature(cell: EditorCell?): SConceptFeature? {
        if (cell == null) return null
        cell.sRole?.let { return it }
        return when (val accessor = (cell as? EditorCell_Property)?.modelAccessor) {
            // PropertyAccessor exposes the SProperty directly; SPropertyAccessor only exposes the property
            // name, so resolve it against the accessor's node concept (falling back to the cell's node).
            is PropertyAccessor -> accessor.property
            is SPropertyAccessor -> {
                val node = accessor.node ?: cell.sNode
                node?.concept?.properties?.firstOrNull { it.name == accessor.propertyName }
            }
            else -> null
        }
    }

    /**
     * The node whose concept declares [feature] (the cell's projected role), so property/reference values
     * are read from the correct node even in a nested RefCell projection — where the semantic node
     * ([EditorCell.getSNode], used for selection) differs from the contextual node
     * ([EditorCell.getContextualNode], the node the cell was built from). Node choice, using concept
     * assignability (inherited features included, via [SAbstractConcept.isSubConceptOf] against
     * [SConceptFeature.getOwner]):
     *  - For a genuine reference cell ([EditorCell.isReferenceCell]) the projected reference role is edited
     *    on the *semantic* (referencing) node, while the contextual node is the reference *target*; the
     *    semantic node is therefore preferred, so a self-referential link (target sharing the referencing
     *    concept) still reads the reference from the source rather than the target.
     *  - Otherwise (nested target-property/reference cells, navigation-only references, plain cells) the
     *    *contextual* node is preferred, then the semantic node — so a nested RefCell target cell reads its
     *    value from the referenced target.
     * Returns `null` when neither node supports the feature — the feature metadata is still emitted, but
     * with no value read from an incompatible node.
     */
    private fun featureNodeFor(cell: EditorCell?, feature: SConceptFeature?): SNode? {
        if (cell == null || feature == null) return null
        val owner = feature.owner
        val semantic = cell.sNode
        val contextual = cell.contextualNode
        val preferred = if (cell.isReferenceCell) semantic else contextual
        val fallback = if (cell.isReferenceCell) contextual else semantic
        if (preferred != null && preferred.concept.isSubConceptOf(owner)) return preferred
        if (fallback != null && fallback.concept.isSubConceptOf(owner)) return fallback
        return null
    }

    /**
     * Describes the concept feature the cell projects: `kind` (`property` / `reference` / `child`, or
     * `""` when the cell maps to no feature, e.g. a punctuation constant), the feature `name`, the
     * concept it is declared in (`declaredIn` simple name, plus `declaredInQualifiedName` and the
     * persistent `declaredInConceptReference`), its current `value`, the `valueNodeReference` of the node
     * the value was read from, and — for a reference role — the `targetReference` and the target concept
     * (`targetConcept` simple name, plus `targetConceptQualifiedName` and `targetConceptReference`). Every
     * field is always present.
     *
     * The value is read from [featureNodeFor] — the node whose concept actually declares the feature
     * (contextual node preferred, then semantic) — so a nested RefCell target-property/reference cell
     * reads its value from the referenced target rather than the referencing node; `valueNodeReference`
     * identifies that node.
     *
     * `navigational` distinguishes the *editing* role from a *navigation* role, addressing that
     * [EditorCell.getSRole] returns the `NAVIGATABLE_SREFERENCE` style (a Ctrl+click navigation target,
     * e.g. the constructor a `this(` keyword points at) *before* the edited role: it is `true` iff the
     * role is a reference the cell does not actually edit (a reference role on a cell whose
     * [EditorCell.isReferenceCell] is `false`). A genuine reference cell has `referenceCell == true` and
     * `navigational == false`.
     *
     * For a property cell `value` is the property's display value (enum properties resolved to the
     * literal name, matching `print_node`, via [propertyDisplayValue]); for a reference role `value` is
     * the target node's presentation, `targetReference` the target's persistent reference (or the raw
     * target reference when unresolved), and the target-concept fields the target's concept — for a child
     * cell (and when no feature applies) all target/value fields are `""`. The `kind` classification comes
     * from the shared [featureKind]; the reference resolution mirrors the node-hierarchy printout.
     */
    protected fun cellFeatureJsonObject(cell: EditorCell?): JsonObject {
        val feature: SConceptFeature? = cellProjectedFeature(cell)
        val kind = if (feature != null) featureKind(feature) else ""
        // The node whose concept actually declares the feature — contextual preferred, then semantic.
        val featureNode: SNode? = featureNodeFor(cell, feature)
        var value = ""
        // The persistent reference of the node the value was read from (empty when no compatible node).
        var valueNodeReference = ""
        // For a reference role, the persistent reference and concept of the target node — resolved when
        // possible, otherwise the raw (dangling) target reference so an agent can still diagnose it.
        // Empty for property / child cells and when no feature applies.
        var targetReference = ""
        var targetConcept = ""
        var targetConceptQualifiedName = ""
        var targetConceptReference = ""
        // A reference the cell only navigates to (not edits): getSRole() returns the NAVIGATABLE_SREFERENCE
        // style before the edited role, but only a genuine reference cell (isReferenceCell) edits it.
        val navigational = feature is SReferenceLink && cell != null && !cell.isReferenceCell
        if (feature != null && featureNode != null) {
            valueNodeReference = PersistenceFacade.getInstance().asString(featureNode.reference)
            when (feature) {
                is SProperty -> value = propertyDisplayValue(featureNode, feature) ?: ""
                is SReferenceLink -> {
                    val reference = featureNode.getReference(feature)
                    val target = reference?.targetNode
                    if (target != null) {
                        value = target.name ?: target.presentation
                        targetReference = PersistenceFacade.getInstance().asString(target.reference)
                        targetConcept = target.concept.name
                        targetConceptQualifiedName = structureQualifiedName(target.concept)
                        targetConceptReference = PersistenceFacade.getInstance().asString(target.concept)
                    }
                    else if (reference != null) {
                        targetReference = PersistenceFacade.getInstance().asString(reference.targetNodeReference)
                    }
                }
            }
        }
        return jsonObject {
            addProperty("kind", kind)
            addProperty("name", feature?.name ?: "")
            addProperty("declaredIn", feature?.owner?.name ?: "")
            addProperty("declaredInQualifiedName", feature?.let { structureQualifiedName(it.owner) } ?: "")
            addProperty("declaredInConceptReference", feature?.let { PersistenceFacade.getInstance().asString(it.owner) } ?: "")
            addProperty("value", value)
            addProperty("valueNodeReference", valueNodeReference)
            addProperty("targetReference", targetReference)
            addProperty("targetConcept", targetConcept)
            addProperty("targetConceptQualifiedName", targetConceptQualifiedName)
            addProperty("targetConceptReference", targetConceptReference)
            addProperty("navigational", navigational)
        }
    }

    /** Shared cap on the number of selection nodes/cells serialized (see [selectionInfoJsonObject]); exposed for tests. */
    protected val selectionItemLimit: Int get() = MAX_SELECTION_ITEMS

    /** Shared cap on the number of editor messages serialized per cell (see [messagesJsonArray]); exposed for tests. */
    protected val cellMessageLimit: Int get() = MAX_CELL_MESSAGES

    /**
     * The active selection region, as an always-present skeleton object. `present` is `true` only for a
     * genuine region — a non-trivial character range inside a single label cell, or one/more whole cells
     * (nodes) selected — and `false` for a bare caret. `kind` is `"text"` / `"nodes"` / `""`, and
     * `direction` the selection direction (`LEFT` / `RIGHT` / `NONE`; `""` when there is no region).
     * `nodes` lists the nodes in the region ([Selection.getSelectedNodes]) and `cells` the selected cells
     * ([Selection.getSelectedCells], via [cellJsonObject]); both are empty (`[]`) when there is no region
     * and are capped at [MAX_SELECTION_ITEMS] to keep the response inline-bounded. `nodeCount` /
     * `cellCount` are the true totals of the selection; `nodesReturned` / `cellsReturned` are the array
     * sizes and `nodesTruncated` / `cellsTruncated` flag whether the arrays were capped. `text` carries
     * the selected characters for a character range, `""` otherwise. Kept empty rather than omitted so an
     * agent can read the object and see explicitly that no region is selected.
     */
    protected fun selectionInfoJsonObject(editorComponent: EditorComponent?): JsonObject {
        val selection: Selection? = editorComponent?.selectionManager?.selection
        val selectedNodes: List<SNode> = selection?.selectedNodes ?: emptyList()
        val selectedCells: List<EditorCell> = selection?.selectedCells ?: emptyList()

        // A non-trivial character selection lives inside a single label cell (its start != end offset).
        val labelCell = selectedCells.singleOrNull() as? EditorCell_Label
        val hasTextRange = labelCell != null && labelCell.selectionStart != labelCell.selectionEnd
        val selectedText = if (hasTextRange) (labelCell.selectedText ?: "") else ""

        // A node/cell selection is any selection carrying nodes that is not a caret/text-in-label
        // selection (EditorCellLabelSelection covers the bare-caret and text-range cases). This makes a
        // single whole-node ("big" cell) selection a genuine region too, not just a multi-node range.
        val isNodeSelection = selection != null && selection !is EditorCellLabelSelection && selectedNodes.isNotEmpty()

        val present = hasTextRange || isNodeSelection
        val kind = when {
            hasTextRange -> "text"
            isNodeSelection -> "nodes"
            else -> ""
        }

        // Totals reflect the whole selection; the arrays are capped at MAX_SELECTION_ITEMS so a large
        // selection cannot blow the inline-result budget, and the capping is reported explicitly.
        val nodeCount = if (present) selectedNodes.size else 0
        val cellCount = if (present) selectedCells.size else 0
        val nodesArray = JsonArray()
        val cellsArray = JsonArray()
        if (present) {
            for (n in selectedNodes.take(MAX_SELECTION_ITEMS)) {
                nodesArray.add(jsonObject {
                    addProperty("name", n.name ?: n.presentation)
                    addProperty("concept", n.concept.name)
                    addProperty("reference", PersistenceFacade.getInstance().asString(n.reference))
                })
            }
            for (c in selectedCells.take(MAX_SELECTION_ITEMS)) {
                // A range selection only sets EditorCell.isSelected() while painting. Membership in
                // Selection.selectedCells is the stable selection signal exposed to MCP consumers.
                cellsArray.add(cellJsonObject(c).apply { addProperty("selected", true) })
            }
        }

        return jsonObject {
            addProperty("present", present)
            addProperty("kind", kind)
            addProperty("direction", if (present) (selection?.direction?.name ?: "") else "")
            addProperty("nodeCount", nodeCount)
            addProperty("nodesReturned", nodesArray.size())
            addProperty("nodesTruncated", nodeCount > nodesArray.size())
            add("nodes", nodesArray)
            addProperty("cellCount", cellCount)
            addProperty("cellsReturned", cellsArray.size())
            addProperty("cellsTruncated", cellCount > cellsArray.size())
            add("cells", cellsArray)
            addProperty("text", selectedText)
        }
    }

    /**
     * Attaches the editor-specific state to the node-info [info] object and returns it:
     * `selectedNodeReference` (the selected cell's node — present for an ordinary caret too, NOT only a
     * whole-node selection; kept for backward compatibility), `bigCellSelected` (whether the current
     * top-level selection is a genuine whole-node/"big" cell), and the always-present `caret` / `selection`
     * skeletons ([caretInfoJsonObject] / [selectionInfoJsonObject]). Mutates and returns [info]; otherwise
     * side-effect free. Shared by `mps_mcp_get_current_editor_root_node` and the headless test probe. Must
     * be called under a model read action on the editor's repository.
     */
    protected fun addEditorState(info: JsonObject, editorComponent: EditorComponent?): JsonObject {
        // NOTE: EditorComponent.getSelectedNode() returns the selected cell's node without an isBig() check,
        // so it is present for an ordinary caret too (e.g. a caret inside a property cell). Use
        // bigCellSelected to tell whether the whole node is actually selected.
        val selectedNode = editorComponent?.selectedNode
        if (selectedNode != null) {
            info.addProperty("selectedNodeReference", PersistenceFacade.getInstance().asString(selectedNode.reference))
        }
        // Whether the current (top-level) selection is a genuine whole-node ("big") cell selection, rather
        // than a caret / text selection inside a leaf cell.
        val topSelectionCell = (editorComponent?.selectionManager?.selection as? SingularSelection)?.editorCell
        info.addProperty("bigCellSelected", topSelectionCell?.isBig == true)
        info.add("caret", caretInfoJsonObject(editorComponent))
        info.add("selection", selectionInfoJsonObject(editorComponent))
        return info
    }
}
