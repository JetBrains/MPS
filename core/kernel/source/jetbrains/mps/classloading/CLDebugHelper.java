/*
 * Copyright 2000-2026 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
 */
package jetbrains.mps.classloading;

import jetbrains.mps.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.mps.openapi.module.SModule;
import org.jetbrains.mps.openapi.module.SModuleReference;
import org.jetbrains.mps.openapi.module.SRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * INTERNAL CLASS, DON'T USE OUTSIDE OF MPS, SUBJECT TO CHANGE WITHOUT NOTICE
 *
 * @author Artem Tikhomirov
 */
public final class CLDebugHelper {

  private final Project myProject;

  public CLDebugHelper(@NotNull Project mpsProject) {
    myProject = mpsProject;
  }

  // CLDependencies
  public void dumpRecordedCLDependencies(@NotNull SModule module) {
    final CLDependencies cld = new CLDependencies(myProject.getRepository());
    Collection<SModuleReference> deps = cld.directlyUsedModules(module);
    System.out.printf("%s: dependencies recoded in DD(%b), deps.cp(%b) or calculated(%b)\n", module.getModuleName(), cld.useDeploymentDescriptor(), cld.useDepsCP(), cld.isCalculateDeps());
    deps.forEach(m -> {
      System.out.printf("\t%s\n", m.getModuleName());
    });
  }

  public void dumpCLGraph(@NotNull SModuleReference module) {
    ClassLoaderManager clm = myProject.getComponent(ClassLoaderManager.class);
    LinkedHashSet<CModule> firstLevelDeps = new LinkedHashSet<>();
    clm.getModulesWatcher().visitDependencies(module, firstLevelDeps::add, false);
    System.out.printf("%s(%s): dependency graph\n", module.getModuleName(), clm.getModulesWatcher().getStatus(module));
    for (CModule dep : firstLevelDeps) {
      if (module.equals(dep.getModuleReference())) {
        continue;
      }
      System.out.printf("\t%s  --  %s\n", dep, dep.getStatus());
      if (dep.getStatus().isValid()) {
        continue;
      }
      clm.getModulesWatcher().visitDependencies(dep.getModuleReference(), (d) -> {
        if (dep.getModuleReference().equals(d.getModuleReference())) {
          return;
        }
        System.out.printf("\t\t%s  --  %s\n", d, d.getStatus());
      }, true);
    }
  }

  /**
   * Explains why {@link ClassLoaderManager#getClassLoader(SModule)} gives the module no class loader of its own.
   * Each message starts with the chain of dependencies from the module to a module that is broken by itself
   * (not only through its dependencies), and ends with the reason that module is broken,
   * e.g. {@code "a.module -> b.module -> c.module: module is not in the repository"}.
   * <p>
   * Requires model read access.
   *
   * @return empty list if the module has its own class loader
   */
  @NotNull
  public List<String> explainClassLoadingProblems(@NotNull SModule module) {
    return explainClassLoadingProblems(myProject.getComponent(ClassLoaderManager.class), module);
  }

  @NotNull
  /*package*/ static List<String> explainClassLoadingProblems(@NotNull ClassLoaderManager clm, @NotNull SModule module) {
    final ModulesWatcher watcher = clm.getModulesWatcher();
    final SModuleReference start = module.getModuleReference();
    final ModulesWatcher.ClassLoadingStatus startStatus = watcher.getStatus(start);
    if (startStatus == ModulesWatcher.DefaultStatuses.INVALID_NO_RECORD) {
      return Collections.singletonList(String.format("%s: module is not tracked for class loading (does not provide classes, missing Java facet?)", start.getModuleName()));
    }
    if (startStatus.isValid()) {
      if (clm.getStatus(module) != ClassLoaderManager.DeploymentStatuses.DEPLOYED) {
        return Collections.singletonList(String.format("%s: module is valid for class loading, but has no class loader yet", start.getModuleName()));
      }
      return Collections.emptyList();
    }
    final List<String> rv = new ArrayList<>();
    // for each visited module, the module that depends on it on the shortest path from the start
    final Map<SModuleReference, SModuleReference> dependent = new HashMap<>();
    final ArrayDeque<SModuleReference> queue = new ArrayDeque<>();
    dependent.put(start, null);
    queue.add(start);
    while (!queue.isEmpty()) {
      final SModuleReference mRef = queue.removeFirst();
      final ModulesWatcher.ClassLoadingStatus status = watcher.getStatus(mRef);
      final List<SModuleReference> brokenDeps = new ArrayList<>();
      watcher.visitDependencies(mRef, d -> {
        if (!d.getStatus().isValid()) {
          brokenDeps.add(d.getModuleReference());
        }
      }, false);
      if (status == ModulesWatcher.DefaultStatuses.INVALID_DEPENDENCIES && !brokenDeps.isEmpty()) {
        for (SModuleReference d : brokenDeps) {
          if (!dependent.containsKey(d)) {
            dependent.put(d, mRef);
            queue.addLast(d);
          }
        }
        continue;
      }
      String problem = watcher.getModuleProblem(mRef);
      if (problem == null) {
        problem = String.format("%s: class loading status is %s", mRef.getModuleName(), status);
      }
      rv.add(dependencyChainPrefix(dependent, mRef) + problem);
    }
    return rv;
  }

  /**
   * @return names of the modules on the path from the start module to {@code mRef} (excluding {@code mRef}), each followed by {@code " -> "}
   */
  private static String dependencyChainPrefix(Map<SModuleReference, SModuleReference> dependent, SModuleReference mRef) {
    final ArrayDeque<String> chain = new ArrayDeque<>();
    for (SModuleReference m = dependent.get(mRef); m != null; m = dependent.get(m)) {
      chain.addFirst(m.getModuleName());
    }
    final StringBuilder sb = new StringBuilder();
    chain.forEach(name -> sb.append(name).append(" -> "));
    return sb.toString();
  }
}
