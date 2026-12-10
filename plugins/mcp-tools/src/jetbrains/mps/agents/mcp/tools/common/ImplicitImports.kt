package jetbrains.mps.agents.mcp.tools.common

import jetbrains.mps.smodel.Language
import jetbrains.mps.smodel.ModelImports
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SModelReference

/**
 * The accessory models of the languages [model] uses: models it sees without a model import. Mirrors
 * `ModelDependencyUpdate.updateImportedModels`, which counts them as imported, so the IDE never adds an import (or a
 * module dependency) for a reference into one. Resolved from each used language's source module, not through the
 * `LanguageRegistry`, so a language that is not deployed (yet) counts as well.
 */
internal fun accessoryModelsOfUsedLanguages(model: SModel): Set<SModelReference> {
    val repo = model.repository ?: return emptySet()
    val result = HashSet<SModelReference>()
    for (language in ModelImports(model).usedLanguages) {
        val module = language.sourceModuleReference?.resolve(repo) as? Language ?: continue
        module.moduleDescriptor?.accessoryModels?.let(result::addAll)
    }
    return result
}
