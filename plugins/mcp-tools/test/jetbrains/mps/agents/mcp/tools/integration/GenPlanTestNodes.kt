package jetbrains.mps.agents.mcp.tools.integration

import jetbrains.mps.smodel.SNodeUtil
import jetbrains.mps.smodel.adapter.ids.MetaIdHelper
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import org.jetbrains.mps.openapi.language.SConcept
import org.jetbrains.mps.openapi.language.SLanguage
import org.jetbrains.mps.openapi.model.SNode

/**
 * Detached `jetbrains.mps.lang.generator.plan` nodes for the generation tests' explicit plans, and the metamodel
 * handles they need: the plan language as `GenPlanTranslator` reads it, and smodel's `LanguageId`.
 */
internal object GenPlanTestNodes {
    private const val PLAN_LANG_HI = 0x7ab1a6fa0a114b95L
    private val PLAN_LANG_LO = 0x9e4875f363d6cb00uL.toLong()
    private val PLAN: SConcept = MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x19443180a20717fbL, "jetbrains.mps.lang.generator.plan.structure.Plan")
    private val CHECKPOINT: SConcept = MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x19443180a2071801L, "jetbrains.mps.lang.generator.plan.structure.Checkpoint")
    private val IN_PLACE_CHECKPOINT_SPEC: SConcept = MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x340cd07aed7ca161L, "jetbrains.mps.lang.generator.plan.structure.InPlaceCheckpointSpec")
    private val CHECKPOINT_SPEC = MetaAdapterFactory.getContainmentLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x19443180a2071801L, 0x340cd07aed7cb2d2L, "cpSpec")
    private val TRANSFORM: SConcept = MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x19443180a2071802L, "jetbrains.mps.lang.generator.plan.structure.Transform")
    private val TRANSFORM_LANGUAGES = MetaAdapterFactory.getContainmentLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x19443180a2071802L, 0x28dd6d5a7549fa8dL, "languages")
    private val FORK: SConcept = MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x2bf683196b12a3cbL, "jetbrains.mps.lang.generator.plan.structure.Fork")
    private val FORK_PLAN = MetaAdapterFactory.getReferenceLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x2bf683196b12a3cbL, 0x2bf683196b12a3ccL, "plan")

    /** A plan's `steps`. */
    val PLAN_STEPS = MetaAdapterFactory.getContainmentLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x19443180a20717fbL, 0x19443180a2071807L, "steps")

    // jetbrains.mps.lang.smodel's LanguageId, the language reference a plan's Transform step holds.
    private const val SMODEL_LANG_HI = 0x7866978ea0f04cc7L
    private val SMODEL_LANG_LO = 0x81bc4d213d9375e1uL.toLong()
    private val LANGUAGE_ID: SConcept = MetaAdapterFactory.getConcept(SMODEL_LANG_HI, SMODEL_LANG_LO, 0x312abca18ab8c8c0L, "jetbrains.mps.lang.smodel.structure.LanguageId")
    private val LANGUAGE_ID_ID = MetaAdapterFactory.getProperty(SMODEL_LANG_HI, SMODEL_LANG_LO, 0x312abca18ab8c8c0L, 0x312abca18ab8ccd8L, "languageId")
    private val LANGUAGE_ID_NAMESPACE = MetaAdapterFactory.getProperty(SMODEL_LANG_HI, SMODEL_LANG_LO, 0x312abca18ab8c8c0L, 0x312abca18ab8ccd7L, "namespace")

    fun planNode(name: String): SNode =
        jetbrains.mps.smodel.SNode(PLAN).apply { setProperty(SNodeUtil.property_INamedConcept_name, name) }

    /** A Transform step that applies the generators of [languages]. */
    fun transformNode(vararg languages: SLanguage): SNode = jetbrains.mps.smodel.SNode(TRANSFORM).apply {
        for (language in languages) {
            addChild(TRANSFORM_LANGUAGES, jetbrains.mps.smodel.SNode(LANGUAGE_ID).apply {
                setProperty(LANGUAGE_ID_ID, MetaIdHelper.getLanguage(language).serialize())
                setProperty(LANGUAGE_ID_NAMESPACE, language.qualifiedName)
            })
        }
    }

    fun checkpointNode(name: String): SNode = jetbrains.mps.smodel.SNode(CHECKPOINT).apply {
        addChild(CHECKPOINT_SPEC, jetbrains.mps.smodel.SNode(IN_PLACE_CHECKPOINT_SPEC).apply {
            setProperty(SNodeUtil.property_INamedConcept_name, name)
        })
    }

    private val FORK_FILTER = MetaAdapterFactory.getContainmentLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x2bf683196b12a3cbL, 0x1ea8fc1842bbe7efL, "filter")
    private val CONCEPT_LIST_SELECTOR: SConcept =
        MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x1ea8fc1842bbe7f2L, "jetbrains.mps.lang.generator.plan.structure.ConceptListSelector")
    private val PLAN_CONTRIBUTION: SConcept =
        MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x1cc6e9754a7aa3f9L, "jetbrains.mps.lang.generator.plan.structure.PlanContribution")
    private val PLAN_CONTRIBUTION_PLAN = MetaAdapterFactory.getReferenceLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x1cc6e9754a7aa3f9L, 0x1cc6e9754a7aa3fbL, "plan")

    /** A Fork step that runs [plan] on a copy of the model. */
    fun forkNode(plan: SNode): SNode = jetbrains.mps.smodel.SNode(FORK).apply { setReferenceTarget(FORK_PLAN, plan) }

    /** A Fork step into [plan] filtered by a ConceptListSelector, which MPS's plan translator cannot build. */
    fun conceptListForkNode(plan: SNode): SNode = forkNode(plan).apply { addChild(FORK_FILTER, jetbrains.mps.smodel.SNode(CONCEPT_LIST_SELECTOR)) }

    /** A PlanContribution root that forks into [plan]. */
    fun contributionNode(plan: SNode): SNode =
        jetbrains.mps.smodel.SNode(PLAN_CONTRIBUTION).apply { setReferenceTarget(PLAN_CONTRIBUTION_PLAN, plan) }

    private val FORK_GENTARGET = MetaAdapterFactory.getProperty(PLAN_LANG_HI, PLAN_LANG_LO, 0x2bf683196b12a3cbL, 0x33ac1343399331bdL, "gentarget")
    private val INCLUDE_PLAN: SConcept = MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x336c2500000e1b2fL, "jetbrains.mps.lang.generator.plan.structure.IncludePlan")
    private val INCLUDE_PLAN_PLAN = MetaAdapterFactory.getReferenceLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x336c2500000e1b2fL, 0x336c2500000e1b32L, "plan")
    private val MODEL_ATTRIBUTE_DECLARATION: SConcept =
        MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a45801a6L, "jetbrains.mps.lang.generator.plan.structure.ModelAttributeDeclaration")
    private val INIT_MODEL_ATTRIBUTES: SConcept =
        MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a45808b5L, "jetbrains.mps.lang.generator.plan.structure.InitModelAttributes")
    private val INIT_MODEL_ATTRIBUTES_ENTRIES = MetaAdapterFactory.getContainmentLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a45808b5L, 0x5a533c20a4581c6cL, "entries")
    private val MODEL_ATTRIBUTE_ASSIGNMENT: SConcept =
        MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a458048fL, "jetbrains.mps.lang.generator.plan.structure.ModelAttributeAssignment")
    private val ASSIGNMENT_ATTRIBUTE = MetaAdapterFactory.getReferenceLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a458048fL, 0x5a533c20a458070cL, "attribute")
    private val ASSIGNMENT_VALUE = MetaAdapterFactory.getContainmentLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a458048fL, 0x5a533c20a4580ac9L, "value")
    private val STRING_ATTRIBUTE_VALUE: SConcept =
        MetaAdapterFactory.getConcept(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a4581102L, "jetbrains.mps.lang.generator.plan.structure.StringAttributeValue")
    private val STRING_ATTRIBUTE_VALUE_VALUE = MetaAdapterFactory.getProperty(PLAN_LANG_HI, PLAN_LANG_LO, 0x5a533c20a4581102L, 0x5a533c20a45813b5L, "value")

    /** A plan's `modelAttributes`. */
    val PLAN_MODEL_ATTRIBUTES = MetaAdapterFactory.getContainmentLink(PLAN_LANG_HI, PLAN_LANG_LO, 0x19443180a20717fbL, 0x5a533c20a4592e1eL, "modelAttributes")

    /** A Fork step into [plan] with the legacy `gentarget` property (the facet type the branch needs and targets). */
    fun gentargetForkNode(plan: SNode, gentarget: String): SNode = forkNode(plan).apply { setProperty(FORK_GENTARGET, gentarget) }

    /** An IncludePlan step of [plan]. */
    fun includePlanNode(plan: SNode): SNode = jetbrains.mps.smodel.SNode(INCLUDE_PLAN).apply { setReferenceTarget(INCLUDE_PLAN_PLAN, plan) }

    /**
     * A ModelAttributeDeclaration root named [name]; `GenPlanTranslator` keys an assignment by its declaration's name, so
     * a local `targetFacet` declaration acts as `jetbrains.mps.generator.extensions.common`'s.
     */
    fun attributeDeclarationNode(name: String): SNode =
        jetbrains.mps.smodel.SNode(MODEL_ATTRIBUTE_DECLARATION).apply { setProperty(SNodeUtil.property_INamedConcept_name, name) }

    /** InitModelAttributes setting [declaration] to [value], for a plan's [PLAN_MODEL_ATTRIBUTES]. */
    fun initModelAttributesNode(declaration: SNode, value: String): SNode = jetbrains.mps.smodel.SNode(INIT_MODEL_ATTRIBUTES).apply {
        addChild(INIT_MODEL_ATTRIBUTES_ENTRIES, jetbrains.mps.smodel.SNode(MODEL_ATTRIBUTE_ASSIGNMENT).apply {
            setReferenceTarget(ASSIGNMENT_ATTRIBUTE, declaration)
            addChild(ASSIGNMENT_VALUE, jetbrains.mps.smodel.SNode(STRING_ATTRIBUTE_VALUE).apply { setProperty(STRING_ATTRIBUTE_VALUE_VALUE, value) })
        })
    }
}
