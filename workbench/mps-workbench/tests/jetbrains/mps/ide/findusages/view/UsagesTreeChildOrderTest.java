package jetbrains.mps.ide.findusages.view;

import jetbrains.mps.ide.findusages.model.CategoryKind;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.BaseNodeData;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.CategoryNodeData;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.ModelNodeData;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.VirtualPackageNodeData;
import jetbrains.mps.ide.findusages.view.treeholder.treeview.path.PathItemRole;
import jetbrains.mps.smodel.SModelId;
import jetbrains.mps.smodel.SModelReference;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * MPS-40270: sibling order of the usages tree, aligned with the project pane. Root and non-root
 * {@code NodeNodeData} need a live concept registry and are covered by {@link UsagesTreeVirtualPackageOrderTest}.
 */
public class UsagesTreeChildOrderTest {
  private static final CategoryKind KIND = new CategoryKind("kind", null, "tooltip");

  @Test
  public void virtualPackagesPrecedeModelsAndCategories() {
    List<BaseNodeData> sorted = sorted(model("Z.model"), category("Models"), virtualPackage("zeta"), model("a.model"),
                                       virtualPackage("Alpha"));
    assertEquals(List.of("Alpha", "zeta", "a.model", "Models", "Z.model"), captions(sorted));
  }

  @Test
  public void captionsAreCaseInsensitive() {
    assertEquals(List.of("a", "B", "c", "D"), captions(sorted(virtualPackage("D"), virtualPackage("c"), virtualPackage("B"),
                                                              virtualPackage("a"))));
  }

  @Test
  public void numbersInCaptionsCompareByValue() {
    assertEquals(List.of("m2", "m10", "m10a"), captions(sorted(model("m10a"), model("m10"), model("m2"))));
  }

  @Test
  public void captionsDifferingOnlyInCaseHaveADeterministicOrder() {
    int forward = UsagesTreeChildOrder.INSTANCE.compare(virtualPackage("abc"), virtualPackage("ABC"));
    int backward = UsagesTreeChildOrder.INSTANCE.compare(virtualPackage("ABC"), virtualPackage("abc"));
    assertNotEquals(0, forward);
    assertEquals(-Integer.signum(forward), Integer.signum(backward));
  }

  private static List<BaseNodeData> sorted(BaseNodeData... data) {
    List<BaseNodeData> list = new ArrayList<>(List.of(data));
    list.sort(UsagesTreeChildOrder.INSTANCE);
    return list;
  }

  private static List<String> captions(List<BaseNodeData> data) {
    List<String> result = new ArrayList<>();
    for (BaseNodeData d : data) {
      result.add(d.getCaption());
    }
    return result;
  }

  private static VirtualPackageNodeData virtualPackage(String name) {
    return new VirtualPackageNodeData(PathItemRole.ROLE_VIRTUAL_PACKAGE, name, name, true);
  }

  private static ModelNodeData model(String name) {
    return new ModelNodeData(PathItemRole.ROLE_MODEL, new SModelReference(null, SModelId.regular(UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8))), name), null, false, true);
  }

  private static CategoryNodeData category(String name) {
    return new CategoryNodeData(PathItemRole.getCategoryRole(KIND), KIND, name, true);
  }
}
