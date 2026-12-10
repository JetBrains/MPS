package jetbrains.mps.agents.mcp.tools.common

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.intellij.openapi.progress.ProcessCanceledException
import jetbrains.mps.extapi.model.ModelWithAttributes
import jetbrains.mps.generator.GenPlanExtractor
import jetbrains.mps.generator.GenerationFacade
import jetbrains.mps.generator.ModelGenerationPlan
import jetbrains.mps.generator.impl.plan.Conflict
import jetbrains.mps.generator.impl.plan.EngagedGeneratorCollector
import jetbrains.mps.generator.impl.plan.GenerationPartitioningUtil
import jetbrains.mps.generator.impl.plan.GenerationPlan
import jetbrains.mps.generator.impl.plan.ModuleFacetPresentLegacyForkCondition
import jetbrains.mps.generator.plan.ForkCondition
import jetbrains.mps.generator.runtime.TemplateModule
import jetbrains.mps.messages.IMessage
import jetbrains.mps.messages.IMessageHandler
import jetbrains.mps.messages.MessageKind
import jetbrains.mps.project.DevKit
import jetbrains.mps.project.facets.GenerationTargetFacet
import jetbrains.mps.project.facets.JavaModuleFacet
import jetbrains.mps.project.facets.TestsFacet
import jetbrains.mps.smodel.SModelInternal
import jetbrains.mps.smodel.SModelStereotype
import jetbrains.mps.smodel.language.LanguageRegistry
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SModelReference
import org.jetbrains.mps.openapi.model.SNodeReference
import org.jetbrains.mps.openapi.module.SModuleReference
import org.jetbrains.mps.openapi.module.SRepository
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy
import java.util.function.BiConsumer
import kotlin.coroutines.cancellation.CancellationException

/** Where the plan [GenerationOps.planJson] renders came from: the model's external plan, or the one computed from its languages. */
internal enum class PlanSource { EXPLICIT, DEFAULT }

/** Which mechanism attaches a model's external plan; no MPS API says, so [GenerationOps] probes the owning module. */
internal enum class ExplicitPlanOrigin { FACET, DEVKIT }

/** How a deployed language the model uses is covered by the plan's generators, as the console's `#showGenPlan` classifies it. */
internal enum class LanguageCoverage { IN_PLAN, NOT_IN_PLAN, NO_GENERATORS }

/** Why make writes a branch elsewhere than its `targetFacet` model attribute asks (see [GenerationOps.outputFacetOf]). */
internal enum class TargetFacetIgnored { TESTS_MODEL, NO_SUCH_FACET, NOT_A_GENERATION_TARGET }

/** The renderers behind `mps_mcp_generation`. Every function needs read access to the model's repository. */
internal object GenerationOps {

    /** The rendered plan and the envelope warnings its computation raised. */
    class Rendered(val json: JsonObject, val warnings: List<String>)

    internal val PLAN_NOTES: List<String> = listOf(
        "The plan is computed now, from the model's current content and the generators deployed now; the plan the last make used is not retained.",
        "Mapping configurations with an isApplicable condition and fork conditions are evaluated at generation time; the static plan lists all of them.",
        "A TRANSFORM step whose transientStereotypePrefix is P writes its transient models as <model long name>@P<minor> when a make keeps " +
            "transient models; minor counts on through a branch rather than restarting per step. Every step consumes an index; CHECKPOINT " +
            "steps write no step model, and a FORK writes its branch's input copy as <branchInputStereotypePrefix><minor + 100>, after which " +
            "the branch numbers its steps on from the fork's own index with minors of 101 and up (above 200 in a nested branch). " +
            "Prefixes can therefore repeat across branches (prefixShared:true): tell such models apart by reference and branch, not by name.",
    )

    internal const val EMPTY_TRANSFORM_NOTE =
        "A TRANSFORM step with no transformations ends its branch: generation stops after it and later steps of that branch do not run."

    internal const val FORK_CONDITION_NOTE =
        "Fork conditions cannot be printed (conditionPrintable:false); a branch with a condition runs only when it holds at generation time."

    internal const val OUTPUT_NOTE =
        "output (top level and on each FORK) is where make writes that branch's files, resolved now from the module's facets and the " +
            "branch's own targetFacet model attribute as make resolves it; a fork branch inherits no attributes from the main plan or a " +
            "parent branch. A make with an alternate output folder redirects all of it."

    internal const val SHARED_OUTPUT_NOTE =
        "sharesMainOutput:true marks a FORK whose output root is the main branch's: a rebuild cleans and rewrites that root, and files " +
            "of the same name overwrite each other (PLAN cannot tell which file names a branch writes). Route the branch with an " +
            "InitModelAttributes targetFacet of a facet with its own folder (mps-aspect-generation-plan references/model-attributes.md)."

    internal const val SKIPPED_BRANCH_NOTE =
        "A FORK with facetPresent:false never runs for this model: its legacy facet condition (gentarget / forkAs) needs a module facet " +
            "of type runsOnlyIfFacet, which the model's module lacks."

    /**
     * The generation plan of [model] as make would use it: the external plan of a `generator` module facet or an imported
     * devkit when there is one and [ignoreExternalPlan] is false, otherwise the default plan computed from the model's
     * languages. Mirrors the console's `#showGenPlan` (`ShowGenPlan__BehaviorDescriptor`, `PartitioningHelper`).
     */
    fun planJson(model: SModel, repository: SRepository, ignoreExternalPlan: Boolean, compact: Boolean = false): Rendered {
        val warnings = mutableListOf<String>()
        val result = JsonObject()
        result.addProperty("model", model.name.value)
        result.addProperty("modelReference", PersistenceFacade.getInstance().asString(model.reference))
        val generatable = GenerationFacade.canGenerate(model)
        result.addProperty("generatable", generatable)
        if (!generatable) {
            warnings.add("Model '${model.name.value}' is not generatable (e.g. a stub or a do-not-generate model), so make skips it; the plan is what generation would use.")
        }

        val languageRegistry = LanguageRegistry.getInstance(repository)
        val collector = EngagedGeneratorCollector(languageRegistry, model)
        // Every plan computation logs an error per used language that is not deployed, so none is attempted then.
        // A missing language an engaged generator needs still logs; that is a broken deployment, left as the console has it.
        val notDeployed = collector.directlyUsedLanguages.filter { languageRegistry.getLanguage(it) == null }.map { it.qualifiedName }.sorted()
        if (notDeployed.isNotEmpty()) {
            result.addProperty("planComputed", false)
            result.add("notDeployedLanguages", stringArray(notDeployed))
            warnings.add(
                "The model uses languages that are not deployed (${notDeployed.joinToString(", ")}), so no plan was computed: build them with " +
                    "mps_mcp_alter_nodes MAKE first, then ask again."
            )
            return Rendered(result, warnings)
        }
        result.addProperty("planComputed", true)
        val sources = explicitPlanSources(model, repository, ignoreExternalPlan, warnings)
        if (sources.size() > 0) result.add("explicitPlanSources", sources)

        renderPlan(model, repository, ignoreExternalPlan, compact, collector, languageRegistry, result, warnings)
        return Rendered(result, warnings)
    }

    private fun renderPlan(
        model: SModel,
        repository: SRepository,
        ignoreExternalPlan: Boolean,
        compact: Boolean,
        collector: EngagedGeneratorCollector,
        languageRegistry: LanguageRegistry,
        result: JsonObject,
        warnings: MutableList<String>,
    ) {
        val diagnostics = JsonArray()
        val seen = HashSet<String>()
        val extractor = GenPlanExtractor(repository, object : IMessageHandler {
            override fun handle(msg: IMessage) {
                if (!seen.add(msg.text)) return
                diagnostics.add(diagnosticJson(msg))
                if (msg.kind == MessageKind.ERROR || msg.kind == MessageKind.WARNING) {
                    warnings.add("Plan lookup ${msg.kind.name.lowercase()}: ${msg.text}")
                }
            }
        })
        var hasExternalPlan: Boolean
        var externalPlan: ModelGenerationPlan?
        try {
            hasExternalPlan = extractor.hasPlan(model)
            // Asked for even when ignored, as the console does, for the diagnostics it reports.
            externalPlan = if (hasExternalPlan) extractor.getPlan(model) else null
        } catch (e: Throwable) {
            // A plan MPS cannot build (a ConceptListSelector fork filter, a Plan next to a PlanContribution of another plan,
            // DevKit plans that are all contributions, a plan that includes itself) throws while the extractor builds it, an
            // AssertionError when assertions are on and a StackOverflowError for the cycle; make fails the same way.
            if (e is CancellationException || e is ProcessCanceledException || (e is VirtualMachineError && e !is StackOverflowError)) throw e
            val reason = e.javaClass.simpleName + (e.message?.let { ": $it" } ?: "")
            result.addProperty("planError", reason)
            warnings.add(
                "Building the attached generation plan failed ($reason); make fails the same way. Check the plan models in " +
                    "explicitPlanSources (see the mps-aspect-generation-plan skill)" +
                    (if (ignoreExternalPlan) "; the default plan below ignores it." else "; ignoreExternalPlan:true shows the default plan.")
            )
            if (!ignoreExternalPlan) {
                result.addProperty("planComputed", false)
                result.add("planDiagnostics", diagnostics)
                return
            }
            hasExternalPlan = true
            externalPlan = null
        }
        val useExternalPlan = externalPlan != null && !ignoreExternalPlan
        val plan: ModelGenerationPlan = if (useExternalPlan) externalPlan!! else GenerationPlan(model)

        // getGenerators() runs the engagement walk that dump() prints.
        collector.generators
        val trace = mutableListOf<String>()
        collector.dump { trace.add(it.trim()) }

        result.addProperty("planSource", (if (useExternalPlan) PlanSource.EXPLICIT else PlanSource.DEFAULT).name)
        if (hasExternalPlan && !result.has("planError")) {
            result.addProperty("explicitPlanOrigin", explicitPlanOrigin(model).name)
        }
        result.addProperty("externalPlanIgnored", hasExternalPlan && ignoreExternalPlan)
        result.add("planDiagnostics", diagnostics)

        val generatable = result.get("generatable").asBoolean
        val mainAttributes = modelAttributesOf { plan.configure(it) }
        when {
            mainAttributes == null -> result.addProperty("modelAttributesKnown", false)
            mainAttributes.isNotEmpty() -> result.add("modelAttributes", attributesJson(mainAttributes))
        }
        val mainTarget = mainAttributes?.get(GenerationTargetFacet.TARGET_MODEL_ATTR)
        val mainOutput = if (generatable) outputJson(model, mainTarget, "the main plan", warnings) else null
        mainOutput?.let { result.add("output", it) }
        if (mainOutput != null && mainTarget != null) {
            val routed = outputFacetOf(model, mainTarget).first
            val unrouted = outputFacetOf(model, null).first
            if (routed != null && routed !== unrouted && routed.getOutputRoot(model) != null) {
                val lookupFacet = GenerationTargetFacet.find(model)
                val lookups = if (lookupFacet == null || lookupFacet === routed) "" else
                    ", and cross-model lookups of other models still read this model's checkpoints from " +
                        "${lookupFacet.getOutputLocation(model)?.path}"
                warnings.add(
                    "The main plan routes ${model.name.value}'s output to facet ${routed.facetType} " +
                        "(${routed.getOutputLocation(model)?.path}): Java there is not compiled$lookups. " +
                        "Put InitModelAttributes on a branch plan instead."
                )
            }
        }
        val mainRoot = mainOutput?.get("root")?.takeUnless { it.isJsonNull }?.asString
        var sharedOutput = false
        var skippedBranch = false
        val forkDetails = { fork: ModelGenerationPlan.Fork, path: String, legacy: LegacyFacetCondition? ->
            JsonObject().apply {
                val attributes = modelAttributesOf { fork.configure(it) }
                when {
                    attributes == null -> addProperty("modelAttributesKnown", false)
                    attributes.isNotEmpty() -> add("modelAttributes", attributesJson(attributes))
                }
                val conditionFacet = legacy?.facet
                val runs = conditionFacet == null || model.module?.getFacetOfType(conditionFacet) != null
                if (conditionFacet != null) addProperty("facetPresent", runs)
                if (!runs) {
                    skippedBranch = true
                } else if (generatable) {
                    val target = attributes?.get(GenerationTargetFacet.TARGET_MODEL_ATTR)
                    val output = outputJson(model, target, "the FORK at $path", warnings)
                    add("output", output)
                    val root = output.get("root")?.takeUnless { it.isJsonNull }?.asString
                    if (root != null && root == mainRoot) {
                        addProperty("sharesMainOutput", true)
                        sharedOutput = true
                    }
                }
            }
        }

        val steps = stepsJson(plan.steps, model.name.longName, compact, forkDetails)
        result.add("steps", steps.array)
        if (!compact) {
            result.add("generators", JsonArray().apply { plan.generators.sortedBy { it.moduleReference.moduleName }.forEach { add(generatorJson(it)) } })
        }

        val covered = plan.generators.map { it.sourceLanguage.identity }.toSet()
        val usedLanguages = JsonArray()
        for (language in collector.directlyUsedLanguages.sortedBy { it.qualifiedName }) {
            val runtime = languageRegistry.getLanguage(language)
            val coverage = when {
                language in covered -> LanguageCoverage.IN_PLAN
                // Every used language is deployed by now (see notDeployed above).
                runtime == null || runtime.generators.isEmpty() -> LanguageCoverage.NO_GENERATORS
                else -> LanguageCoverage.NOT_IN_PLAN
            }
            usedLanguages.add(JsonObject().apply {
                addProperty("language", language.qualifiedName)
                addProperty("coverage", coverage.name)
            })
        }
        result.add("usedLanguages", usedLanguages)

        if (plan is GenerationPlan) {
            if (compact) {
                result.addProperty("conflictCount", plan.conflicts.size)
                result.addProperty("ignoredPriorityRuleCount", plan.ignoredPriorityRules.size)
            } else {
                result.add("conflicts", conflictsJson(plan.conflicts))
                result.add("ignoredPriorityRules", conflictsJson(plan.ignoredPriorityRules))
            }
        }
        if (compact) return
        result.add("engagedGeneratorTrace", stringArray(trace))

        val notes = PLAN_NOTES.toMutableList()
        if (steps.hasEmptyTransform) notes.add(EMPTY_TRANSFORM_NOTE)
        if (steps.hasForkCondition) notes.add(FORK_CONDITION_NOTE)
        if (generatable) notes.add(OUTPUT_NOTE)
        if (sharedOutput) notes.add(SHARED_OUTPUT_NOTE)
        if (skippedBranch) notes.add(SKIPPED_BRANCH_NOTE)
        result.add("notes", stringArray(notes))
    }

    /**
     * Every plan attached to [model], in the order [GenPlanExtractor] consults them: its module's Custom Generation facet,
     * then the plans of the devkits the model imports directly (a plan of an extended devkit is not inherited). A facet
     * plan whose model resolves to a model with roots shadows every DevKit plan; otherwise MPS falls back silently, which
     * is reported in [warnings].
     */
    private fun explicitPlanSources(model: SModel, repository: SRepository, ignoreExternalPlan: Boolean, warnings: MutableList<String>): JsonArray {
        val array = JsonArray()
        val module = model.module
        val facetRef = module?.let { GenerationPlanAttachment.facetPlanOf(it) }
        val facetModel = facetRef?.resolve(repository)
        val facetInfo = facetModel?.let { GenerationPlanAttachment.inspect(it) }
        // CustomGenerationModuleFacet.getPlan gives null, so MPS goes on to the devkits, unless the model has a plan root.
        val facetApplies = facetInfo?.hasPlanRoot == true
        if (facetRef != null) {
            array.add(planSourceJson("FACET", module.moduleName ?: "", facetRef, facetInfo, facetApplies && !ignoreExternalPlan))
            if (!facetApplies) {
                warnings.add(
                    "The Custom Generation facet of '${module.moduleName}' names plan model '${facetRef.modelName}', which " +
                        (if (facetModel == null) "does not resolve" else "has no Plan or PlanContribution root") + "; MPS ignores it " +
                        "silently and falls back to DevKit plans or the default plan."
                )
            }
        }
        for (dkRef in (model as? SModelInternal)?.importedDevkits().orEmpty()) {
            val planRef = (dkRef.resolve(repository) as? DevKit)?.moduleDescriptor?.associatedGenPlan ?: continue
            val info = planRef.resolve(repository)?.let { GenerationPlanAttachment.inspect(it) }
            val applied = !facetApplies && info?.hasPlanRoot == true && !ignoreExternalPlan
            array.add(planSourceJson("DEVKIT", dkRef.moduleName ?: "", planRef, info, applied))
        }
        return array
    }

    /** One attached plan; [info] is null when the plan model does not resolve. `applied` is false when ignored or shadowed. */
    private fun planSourceJson(via: String, by: String, planRef: SModelReference, info: GenerationPlanAttachment.PlanModelInfo?, applied: Boolean) =
        JsonObject().apply {
            addProperty("via", via)
            addProperty("by", by)
            addProperty("planModel", planRef.modelName)
            addProperty("planModelReference", PersistenceFacade.getInstance().asString(planRef))
            if (info == null) {
                addProperty("resolved", false)
            } else {
                info.planName?.let { addProperty("planName", it) }
                if (info.contributed) addProperty("contribution", true)
                info.rejection?.let { addProperty("problem", it) }
            }
            addProperty("applied", applied)
        }

    /**
     * `FACET` when the first plan-providing facet of the model's module gives it a plan, which is the precedence
     * [GenPlanExtractor] applies; otherwise the plan comes from an imported devkit.
     */
    private fun explicitPlanOrigin(model: SModel): ExplicitPlanOrigin {
        val facet = model.module?.facets?.filterIsInstance<ModelGenerationPlan.Provider>()?.firstOrNull()
        return if (facet?.getPlan(model) != null) ExplicitPlanOrigin.FACET else ExplicitPlanOrigin.DEVKIT
    }

    /** A message [GenPlanExtractor] reported, with the reference of the plan node, model or module it names. */
    private fun diagnosticJson(msg: IMessage): JsonObject = JsonObject().apply {
        addProperty("kind", msg.kind.name)
        addProperty("text", msg.text)
        val persistence = PersistenceFacade.getInstance()
        when (val hint = msg.hintObject) {
            is SNodeReference -> addProperty("reference", persistence.asString(hint))
            is SModelReference -> addProperty("reference", persistence.asString(hint))
            is SModuleReference -> addProperty("reference", persistence.asString(hint))
        }
    }

    /** The rendered steps, and whether any of them needs the empty-transform or fork-condition note. */
    class RenderedSteps(val array: JsonArray, val hasEmptyTransform: Boolean, val hasForkCondition: Boolean)

    /**
     * [steps] as JSON. Each step's `index` is 1-based within its branch; `transientStereotypePrefix` is
     * `<majorStep + 1>_`, the stereotype prefix `GenerationSession` gives the step's transient models, where the
     * main branch's majorStep is the step's position and a fork branch starts counting at its fork's majorStep.
     * [modelLongName] names the checkpoint models. [forkDetails], when given, is asked once per FORK (with its path, e.g.
     * `steps[2].branch[1]`, 1-based like `index`, and its legacy facet condition) for model-dependent properties, which are
     * added to that FORK's object.
     */
    fun stepsJson(
        steps: List<ModelGenerationPlan.Step>,
        modelLongName: String,
        compact: Boolean = false,
        forkDetails: ((ModelGenerationPlan.Fork, String, LegacyFacetCondition?) -> JsonObject?)? = null,
    ): RenderedSteps {
        val prefixCounts = HashMap<String, Int>()
        countTransformPrefixes(steps, 0, prefixCounts)
        val flags = Flags(compact, forkDetails)
        val array = branchJson(steps, 0, modelLongName, "steps", flags) { (prefixCounts[it] ?: 0) > 1 }
        return RenderedSteps(array, flags.emptyTransform, flags.forkCondition)
    }

    private class Flags(
        val compact: Boolean,
        val forkDetails: ((ModelGenerationPlan.Fork, String, LegacyFacetCondition?) -> JsonObject?)?,
    ) {
        var emptyTransform = false
        var forkCondition = false
    }

    private fun countTransformPrefixes(steps: List<ModelGenerationPlan.Step>, firstMajorStep: Int, counts: MutableMap<String, Int>) {
        for ((position, step) in steps.withIndex()) {
            val majorStep = firstMajorStep + position
            when (step) {
                is ModelGenerationPlan.Transform -> counts.merge(prefix(majorStep), 1, Int::plus)
                is ModelGenerationPlan.Fork -> countTransformPrefixes(step.branch, majorStep, counts)
            }
        }
    }

    private fun prefix(majorStep: Int) = "${majorStep + 1}_"

    private fun branchJson(
        steps: List<ModelGenerationPlan.Step>,
        firstMajorStep: Int,
        modelLongName: String,
        path: String,
        flags: Flags,
        shared: (String) -> Boolean,
    ): JsonArray {
        val array = JsonArray()
        for ((position, step) in steps.withIndex()) {
            val majorStep = firstMajorStep + position
            val stepPath = "$path[${position + 1}]"
            val obj = JsonObject()
            obj.addProperty("index", position + 1)
            when (step) {
                is ModelGenerationPlan.Transform -> {
                    obj.addProperty("kind", "TRANSFORM")
                    val prefix = prefix(majorStep)
                    obj.addProperty("transientStereotypePrefix", prefix)
                    if (shared(prefix)) obj.addProperty("prefixShared", true)
                    if (step.transformations.isEmpty()) flags.emptyTransform = true
                    obj.add("transformations", transformationsJson(step, flags.compact))
                }
                is ModelGenerationPlan.Checkpoint -> {
                    obj.addProperty("kind", "CHECKPOINT")
                    obj.addProperty("name", step.name)
                    obj.addProperty("plan", step.identity.plan.name)
                    obj.addProperty("persisted", step.isPersisted)
                    if (step.isPersisted) obj.addProperty("checkpointModelName", "$modelLongName@${step.identity.persistenceValue}")
                }
                is ModelGenerationPlan.Fork -> {
                    obj.addProperty("kind", "FORK")
                    val hasCondition = step.condition != null
                    obj.addProperty("hasCondition", hasCondition)
                    val legacy = legacyFacetCondition(step.condition)
                    if (legacy != null) {
                        obj.addProperty("legacyFacetCondition", true)
                        legacy.facet?.let { obj.addProperty("runsOnlyIfFacet", it) }
                    }
                    if (hasCondition && legacy?.facet == null) {
                        obj.addProperty("conditionPrintable", false)
                        flags.forkCondition = true
                    }
                    obj.addProperty("branchInputStereotypePrefix", prefix(majorStep))
                    flags.forkDetails?.invoke(step, stepPath, legacy)?.entrySet()?.forEach { (key, value) ->
                        check(!obj.has(key)) { "fork detail '$key' would replace a step property" }
                        obj.add(key, value)
                    }
                    obj.add("branch", branchJson(step.branch, majorStep, modelLongName, "$stepPath.branch", flags, shared))
                }
                else -> {
                    obj.addProperty("kind", "UNKNOWN")
                    obj.addProperty("stepClass", step.javaClass.name)
                }
            }
            array.add(obj)
        }
        return array
    }

    /**
     * One entry per label `GenerationPartitioningUtil` gives the step, as the console prints it: `<templateModel>.*`
     * when the step applies every mapping configuration of that template model, `<templateModel>.<mc>` otherwise.
     */
    private fun transformationsJson(step: ModelGenerationPlan.Transform, compact: Boolean): JsonArray {
        val array = JsonArray()
        val persistence = PersistenceFacade.getInstance()
        for (labelled in GenerationPartitioningUtil.toStrings(step.transformations)) {
            val label = labelled.o1
            val templateModel = labelled.o2.model
            val module = templateModel.module
            val configurations = if (label.endsWith(".*")) step.transformations.filter { it.model == templateModel } else listOf(labelled.o2)
            array.add(JsonObject().apply {
                addProperty("label", label)
                addProperty("templateModel", templateModel.longName)
                addProperty("generatorModule", module.moduleReference.moduleName)
                addProperty("sourceLanguage", module.sourceLanguage.namespace)
                if (compact) return@apply
                addProperty("templateModelReference", persistence.asString(templateModel.sModelReference))
                add("mappingConfigurations", JsonArray().apply {
                    configurations.sortedBy { it.name }.forEach { mc ->
                        add(JsonObject().apply {
                            addProperty("name", mc.name)
                            mc.mappingNode?.let { addProperty("reference", persistence.asString(it)) }
                        })
                    }
                })
            })
        }
        return array
    }

    private fun generatorJson(generator: TemplateModule): JsonObject = JsonObject().apply {
        addProperty("module", generator.moduleReference.moduleName)
        addProperty("moduleReference", PersistenceFacade.getInstance().asString(generator.moduleReference))
        addProperty("alias", generator.alias)
        addProperty("sourceLanguage", generator.sourceLanguage.namespace)
        add("targetLanguages", stringArray(generator.targetLanguages.map { it.qualifiedName }.sorted()))
    }

    private fun conflictsJson(conflicts: List<Conflict>): JsonArray = JsonArray().apply {
        for (conflict in conflicts) {
            add(JsonObject().apply {
                addProperty("text", conflict.text)
                conflict.origin?.let { addProperty("origin", it.moduleName) }
                add("rules", stringArray(conflict.rules.map { it.toString() }.sorted()))
            })
        }
    }

    private fun stringArray(values: Iterable<String>): JsonArray = JsonArray().apply { values.forEach(::add) }

    private fun attributesJson(attributes: Map<String, String>): JsonObject =
        JsonObject().apply { attributes.toSortedMap().forEach { (key, value) -> addProperty(key, value) } }

    /**
     * The model attributes [configure] writes, observed on a recording probe: a [ModelWithAttributes] proxy that records
     * `setAttribute` (a null value removes the key), answers the attribute getters from the record and throws
     * [UnsupportedOperationException] for every other model method. `ModelSetupImpl`, the only `ModelSetup` MPS builds
     * (`ModelSetup.withAttributes`), only calls `setAttribute` on a [ModelWithAttributes]; `configure` reads the setup and
     * changes nothing else. Null when the setup touched other model API (a custom setup, unknown to MPS today); a custom
     * setup that does nothing behind its own type check reads as no attributes.
     */
    fun modelAttributesOf(configure: (SModel) -> Unit): Map<String, String>? {
        val recorded = LinkedHashMap<String, String>()
        val handler = InvocationHandler { proxy, method, args ->
            val arity = args?.size ?: 0
            when {
                method.name == "setAttribute" && arity == 2 -> {
                    val key = args!![0] as String
                    (args[1] as String?)?.let { recorded[key] = it } ?: recorded.remove(key)
                    null
                }
                method.name == "getAttribute" && arity == 1 -> recorded[args!![0] as String]
                method.name == "getAttribute" && arity == 2 -> recorded[args!![0] as String] ?: args[1]
                method.name == "forEachAttribute" && arity == 1 -> {
                    @Suppress("UNCHECKED_CAST")
                    val action = args!![0] as BiConsumer<String, String>
                    recorded.toMap().forEach(action::accept)
                    null
                }
                method.name == "equals" && arity == 1 -> proxy === args!![0]
                method.name == "hashCode" && arity == 0 -> System.identityHashCode(proxy)
                method.name == "toString" && arity == 0 -> "model attribute probe"
                else -> throw UnsupportedOperationException("model attribute probe: ${method.name}")
            }
        }
        val loader = ModelWithAttributes::class.java.classLoader
        val probe = Proxy.newProxyInstance(loader, arrayOf(ModelWithAttributes::class.java), handler) as SModel
        return try {
            configure(probe)
            recorded
        } catch (e: Throwable) {
            if (e is CancellationException || e is ProcessCanceledException || e is VirtualMachineError) throw e
            null
        }
    }

    /** A legacy `gentarget` / `forkAs` condition and the facet type it needs, when its private field can be read. */
    class LegacyFacetCondition(val facet: String?)

    /**
     * [condition] as the legacy facet condition `RegularPlanBuilder.fork().setGenerationTarget` installs on a fork without a
     * filter (the branch runs only when the original model's module has a facet of that type), or null for any other
     * condition. The facet type is `ModuleFacetPresentLegacyForkCondition.myGenerationTarget`, read reflectively; the
     * branch's `targetFacet` attribute is no substitute, as an `InitModelAttributes` of the branch plan may replace it.
     */
    fun legacyFacetCondition(condition: ForkCondition?): LegacyFacetCondition? {
        if (condition !is ModuleFacetPresentLegacyForkCondition) return null
        val facet = try {
            val field = ModuleFacetPresentLegacyForkCondition::class.java.getDeclaredField("myGenerationTarget")
            field.isAccessible = true
            field.get(condition) as? String
        } catch (e: ReflectiveOperationException) {
            null
        } catch (e: RuntimeException) {
            null
        }
        return LegacyFacetCondition(facet)
    }

    /**
     * The facet make writes [model]'s files of a branch with [targetFacet] to, and why it is not the facet [targetFacet]
     * names, as `ModuleStaleFileManager.getGenerationTargetFacet` (`jetbrains.mps.make.facets`, generated; a private method
     * of a package-private class, so replicated here — keep in step) chooses it: a `@tests` model with a [TestsFacet] →
     * that; else the module facet of type [targetFacet] when it is a [GenerationTargetFacet]; else the [JavaModuleFacet];
     * else the first [GenerationTargetFacet]. Make resolves it for the original model, as here.
     */
    fun outputFacetOf(model: SModel, targetFacet: String?): Pair<GenerationTargetFacet?, TargetFacetIgnored?> {
        val module = model.module ?: return null to null
        if (SModelStereotype.isTestModel(model)) {
            module.getFacet(TestsFacet::class.java)?.let {
                return it to (if (targetFacet != null && targetFacet != it.facetType) TargetFacetIgnored.TESTS_MODEL else null)
            }
        }
        var ignored: TargetFacetIgnored? = null
        if (targetFacet != null) {
            when (val facet = module.getFacetOfType(targetFacet)) {
                is GenerationTargetFacet -> return facet to null
                null -> ignored = TargetFacetIgnored.NO_SUCH_FACET
                else -> ignored = TargetFacetIgnored.NOT_A_GENERATION_TARGET
            }
        }
        val java = module.getFacet(JavaModuleFacet::class.java)
        return (java ?: module.getFacet(GenerationTargetFacet::class.java)) to ignored
    }

    /**
     * `{facet, root, modelFolder, targetFacet?, targetFacetApplied?, targetFacetIgnoredBecause?}` for a branch of [model] whose
     * `targetFacet` attribute is [targetFacet]; [who] names the branch in [warnings]. A null `root` means make writes none of
     * the branch's files (`ModuleStaleFileManager.forOutputModel`). Files land under `root` by their package (or textgen
     * path); `modelFolder` is `root` plus the model's namespace, where only roots of the model's own package land.
     */
    private fun outputJson(model: SModel, targetFacet: String?, who: String, warnings: MutableList<String>): JsonObject {
        val (facet, ignored) = outputFacetOf(model, targetFacet)
        val root = facet?.getOutputRoot(model)?.path
        val json = JsonObject().apply {
            addProperty("facet", facet?.facetType)
            addProperty("root", root)
            addProperty("modelFolder", facet?.getOutputLocation(model)?.path)
            if (targetFacet != null) {
                addProperty("targetFacet", targetFacet)
                addProperty("targetFacetApplied", ignored == null)
                ignored?.let { addProperty("targetFacetIgnoredBecause", it.name) }
            }
        }
        if (ignored != null) {
            val reason = when (ignored) {
                TargetFacetIgnored.TESTS_MODEL -> "a @tests model always writes to its module's tests facet"
                TargetFacetIgnored.NO_SUCH_FACET -> "module '${model.module?.moduleName}' has no facet of that type"
                TargetFacetIgnored.NOT_A_GENERATION_TARGET -> "facet '$targetFacet' of '${model.module?.moduleName}' takes no generated files"
            }
            warnings.add(
                "${who.replaceFirstChar { it.uppercase() }} asks for targetFacet '$targetFacet', but make writes its files to facet " +
                    "${facet?.facetType ?: "none"} ($reason)."
            )
        }
        if (root == null) {
            val hint = if (facet is TestsFacet) " (the tests facet serves @tests models only)" else ""
            warnings.add(
                "Make writes none of the files of $who: facet ${facet?.facetType ?: "none"} has no output location for " +
                    "${model.name.value}$hint."
            )
        }
        return json
    }
}
