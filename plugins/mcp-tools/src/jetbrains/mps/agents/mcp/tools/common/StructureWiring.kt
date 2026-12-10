package jetbrains.mps.agents.mcp.tools.common

import jetbrains.mps.project.AbstractModule
import jetbrains.mps.project.structure.modules.Dependency
import jetbrains.mps.smodel.Language
import jetbrains.mps.smodel.SModelInternal
import jetbrains.mps.smodel.SNodeUtil
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import org.jetbrains.mps.openapi.language.SContainmentLink
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SModelReference
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.module.SModule
import org.jetbrains.mps.openapi.module.SModuleReference

/**
 * Completes the module and model wiring of concept declarations written into a structure [model]
 * by reference only (D225): every model their references point at is imported, the module gets a
 * dependency on each such module it cannot see, and the language extensions MPS requires are added.
 *
 * The extension rule follows MPS's own checks. A super-concept, or an interface's extended
 * interface, from a language the declaring language does not extend (directly or through extended
 * languages) is an error (`check_ExtendedConceptsAreInExtendedLanguages`), so that extension is
 * added — unless it would close a cycle, which is reported instead. An interface a concept
 * implements from such a language is only a module warning (`LanguageValidator`, "Subconcepts for
 * language … found, missing extends dependency"), so it is reported, not added. Marker interfaces
 * need no extension; `lang.core` is extended implicitly.
 *
 * Mutates under the caller's write command and records every change, so [revert] can undo them
 * when the write that triggered them fails. Saving is the caller's.
 */
internal class StructureWiring(private val model: SModel) {

    private val module = model.module as? AbstractModule
    private val language = module as? Language

    private val importedModels = mutableListOf<SModelReference>()
    private val addedDependencies = mutableListOf<Dependency>()
    private val extendedLanguages = mutableListOf<Pair<SModuleReference, String>>()

    /** Envelope warnings: missing extensions MPS only warns about, and extensions not added because they would close a cycle. */
    val warnings = mutableListOf<String>()

    /** With [extendLanguages] false only imports and dependencies are added (a feature edit cannot introduce a super-concept). */
    fun apply(declarations: Collection<SNode>, extendLanguages: Boolean) {
        val language = language
        if (extendLanguages && language != null) {
            for (declaration in declarations) {
                for ((ancestor, reason) in requiredExtensions(declaration)) extend(language, ancestor, reason)
            }
            reportImplementedInterfaces(language, declarations)
        }
        val module = module ?: return
        val internal = model as? SModelInternal
        val targetModels = declarations.asSequence()
            .flatMap { org.jetbrains.mps.openapi.model.SNodeUtil.getDescendants(it).asSequence() }
            .flatMap { node -> node.references.asSequence().mapNotNull { it.targetNode?.model } }
            .filter { it != model }
            .distinct()
        for (target in targetModels) {
            if (internal != null && !internal.modelImports.contains(target.reference)) {
                internal.addModelImport(target.reference)
                importedModels += target.reference
            }
            val targetModule = target.module ?: continue
            if (targetModule != module && !canSee(module, targetModule)) {
                module.addDependency(targetModule.moduleReference, false)?.let(addedDependencies::add)
            }
        }
    }

    /** The `data` fields a structure write reports; empty lists are left out. */
    fun reportInto(result: MutableMap<String, Any>) {
        if (importedModels.isNotEmpty()) result["addedModelImports"] = importedModels.map { it.name.longName }
        if (addedDependencies.isNotEmpty()) result["addedModuleDependencies"] = addedDependencies.map { it.moduleRef.moduleName ?: it.moduleRef.toString() }
        if (extendedLanguages.isNotEmpty()) {
            result["addedExtendedLanguages"] = extendedLanguages.map { (ref, reason) -> mapOf("language" to (ref.moduleName ?: ref.toString()), "reason" to reason) }
        }
    }

    fun revert() {
        val internal = model as? SModelInternal
        importedModels.forEach { internal?.deleteModelImport(it) }
        addedDependencies.forEach { module?.removeDependency(it) }
        val language = language
        if (language != null && extendedLanguages.isNotEmpty()) {
            // Module listeners are not fired: only setModuleDescriptor (a reload) would; this runs on a failed write only.
            language.moduleDescriptor?.extendedLanguages?.removeAll(extendedLanguages.map { it.first }.toSet())
            language.setChanged()
        }
        importedModels.clear()
        addedDependencies.clear()
        extendedLanguages.clear()
        warnings.clear()
    }

    private fun requiredExtensions(declaration: SNode): List<Pair<SNode, String>> {
        val name = declaration.name()
        return when {
            declaration.concept.isSubConceptOf(SNodeUtil.concept_ConceptDeclaration) ->
                listOfNotNull(declaration.getReferenceTarget(LINK_ConceptDeclaration_extends)?.let { it to "$name extends ${it.name()}" })
            declaration.concept.isSubConceptOf(SNodeUtil.concept_InterfaceConceptDeclaration) ->
                interfaces(declaration, LINK_InterfaceConceptDeclaration_extends).map { it to "$name extends ${it.name()}" }
            else -> emptyList()
        }
    }

    private fun extend(language: Language, ancestor: SNode, reason: String) {
        val missing = missingExtension(language, ancestor) ?: return
        if (language in missing.allExtendedLanguages) {
            warnings += "$reason, but ${missing.moduleName} already extends ${language.moduleName}: making " +
                "${language.moduleName} extend it would close a cycle (\"Cycle in extended language hierarchy\"), so no " +
                "extension was added and MPS reports \"language ${missing.moduleName} of concept ${ancestor.name()} is not " +
                "extended by ${language.moduleName}\". A concept usually extends a concept of a language its own language extends."
            return
        }
        language.addExtendedLanguage(missing.moduleReference)
        extendedLanguages += missing.moduleReference to reason
    }

    /** After every extension is in place, one warning per language whose interfaces are implemented without an extension. */
    private fun reportImplementedInterfaces(language: Language, declarations: Collection<SNode>) {
        val byLanguage = linkedMapOf<Language, MutableList<String>>()
        for (declaration in declarations) {
            if (!declaration.concept.isSubConceptOf(SNodeUtil.concept_ConceptDeclaration)) continue
            for (iface in interfaces(declaration, LINK_ConceptDeclaration_implements)) {
                val missing = missingExtension(language, iface) ?: continue
                byLanguage.getOrPut(missing) { mutableListOf() } += "${declaration.name()} implements ${iface.name()}"
            }
        }
        for ((missing, uses) in byLanguage) {
            warnings += "${uses.joinToString(", ")} of language ${missing.moduleName}, which ${language.moduleName} does not " +
                "extend: MPS reports the module warning \"Subconcepts for language ${missing.moduleName} found, missing " +
                "extends dependency\". If the language is meant to extend it, add it with mps_mcp_module_dependency ADD, scope Extends."
        }
    }

    /** The language of [ancestor] when [language] neither is nor extends it, directly or transitively. */
    private fun missingExtension(language: Language, ancestor: SNode): Language? {
        val declaring = ancestor.model?.module as? Language ?: return null
        if (declaring in language.allExtendedLanguages) return null
        return declaring
    }

    private companion object {
        val LINK_ConceptDeclaration_extends =
            MetaAdapterFactory.getReferenceLink(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0xf979ba0450L, 0xf979be93cfL, "extends")
        val LINK_ConceptDeclaration_implements =
            MetaAdapterFactory.getContainmentLink(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0xf979ba0450L, 0x110358d693eL, "implements")
        val LINK_InterfaceConceptDeclaration_extends =
            MetaAdapterFactory.getContainmentLink(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0x1103556dcafL, 0x110356e9df4L, "extends")
        val LINK_InterfaceConceptReference_intfc =
            MetaAdapterFactory.getReferenceLink(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0x110356fc618L, 0x110356fe029L, "intfc")
        val CONCEPT_MarkerInterfaceAttribute =
            MetaAdapterFactory.getConcept(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0x4d7dcbe8bf135fd0L, "jetbrains.mps.lang.structure.structure.MarkerInterfaceAttribute")

        /**
         * Any declared dependency makes the target's models visible, whatever its scope; a language's
         * declared view includes its `Extends` entries and the implicit `lang.core`, and an `Extends`
         * dependency is re-exported, so every language extended transitively is visible too. Unlike
         * `addModelImports`, a Design-only dependency is not flagged: structure declarations load no
         * Java classes of the target.
         */
        fun canSee(module: AbstractModule, target: SModule): Boolean =
            module.declaredDependencies.any { it.targetModule.moduleId == target.moduleReference.moduleId } ||
                (module is Language && target is Language && target in module.allExtendedLanguages)

        /** The non-marker interfaces [declaration] lists in [link]; the marker attribute sits on the interface declaration. */
        fun interfaces(declaration: SNode, link: SContainmentLink): List<SNode> =
            declaration.getChildren(link).mapNotNull { it.getReferenceTarget(LINK_InterfaceConceptReference_intfc) }
                .filter { iface -> iface.getChildren(SNodeUtil.link_BaseConcept_smodelAttribute).none { it.concept.isSubConceptOf(CONCEPT_MarkerInterfaceAttribute) } }

        fun SNode.name(): String = getProperty(SNodeUtil.property_INamedConcept_name) ?: reference.toString()
    }
}
