/*
 * Copyright 2003-2026 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package jetbrains.mps.ide.findusages.view;

import com.intellij.openapi.util.text.NaturalComparator;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.BaseNodeData;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.NodeNodeData;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.VirtualPackageNodeData;

import java.util.Comparator;

/**
 * Order of sibling elements in {@link UsagesTree}, aligned with the project pane (folders always on top,
 * names compared like file names, i.e. natural and case-insensitive):
 * <ol>
 *   <li>virtual packages, by name;</li>
 *   <li>non-root nodes, which keep the order they were supplied in, i.e. as seen in an editor (MPS-6113);</li>
 *   <li>everything else (root nodes, models, modules, categories), by caption.</li>
 * </ol>
 * Relies on a stable sort for the second group.
 */
/*package*/ final class UsagesTreeChildOrder implements Comparator<BaseNodeData> {
  /*package*/ static final UsagesTreeChildOrder INSTANCE = new UsagesTreeChildOrder();

  private static final Comparator<String> CAPTION_ORDER =
      Comparator.nullsFirst((s1, s2) -> NaturalComparator.naturalCompare(s1, s2, true, true));

  private UsagesTreeChildOrder() {
  }

  @Override
  public int compare(BaseNodeData d1, BaseNodeData d2) {
    int tier1 = tier(d1);
    int tier2 = tier(d2);
    if (tier1 != tier2) {
      return Integer.compare(tier1, tier2);
    }
    if (tier1 == 1) {
      return 0;
    }
    return CAPTION_ORDER.compare(d1.getCaption(), d2.getCaption());
  }

  private static int tier(BaseNodeData data) {
    if (data instanceof VirtualPackageNodeData) {
      return 0;
    }
    if (data instanceof NodeNodeData && !((NodeNodeData) data).isRootNode()) {
      return 1;
    }
    return 2;
  }
}
