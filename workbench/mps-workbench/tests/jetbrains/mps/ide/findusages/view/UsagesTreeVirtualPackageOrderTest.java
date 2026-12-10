package jetbrains.mps.ide.findusages.view;

import jetbrains.mps.ide.findusages.model.SearchResult;
import jetbrains.mps.ide.findusages.model.SearchResults;
import jetbrains.mps.ide.findusages.view.UsagesTree.UsagesTreeNode;
import jetbrains.mps.ide.findusages.view.treeholder.tree.DataTree;
import jetbrains.mps.ide.findusages.view.treeholder.tree.DataTreeChangesNotifier;
import jetbrains.mps.ide.findusages.view.treeholder.tree.nodedatatypes.ModelNodeData;
import jetbrains.mps.ide.findusages.view.treeholder.treeview.path.PathItemRole;
import jetbrains.mps.persistence.PersistenceRegistry;
import jetbrains.mps.project.Project;
import jetbrains.mps.smodel.SModelId;
import jetbrains.mps.smodel.SNodeUtil;
import jetbrains.mps.smodel.TrivialModelDescriptor;
import jetbrains.mps.tool.environment.Environment;
import jetbrains.mps.tool.environment.EnvironmentAware;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.mps.openapi.language.SConcept;
import org.jetbrains.mps.openapi.language.SContainmentLink;
import org.jetbrains.mps.openapi.model.SModelReference;
import org.jetbrains.mps.openapi.model.SNode;
import org.jetbrains.mps.openapi.model.SNodeAccessUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * MPS-40270: with "Group by virtual package" on, the usages tree (Find Usages, Model Checker, Refactoring View,
 * Dependencies Viewer) must place virtual-package folders before the root nodes of a model, as the project pane does,
 * and compare names naturally and case-insensitively, as the project pane does.
 *
 * <p>Runs in {@code PlatformTestSuite}: node presentations and the virtual-package property need a live
 * {@code ConceptRegistry} (see {@link PathProviderVirtualPackageTest}), and {@link UsagesTree} needs a project.
 */
public class UsagesTreeVirtualPackageOrderTest implements EnvironmentAware {
  private static final Set<PathItemRole> GROUP_BY_MODEL_PACKAGE_AND_ROOT = Set.of(
      PathItemRole.ROLE_MAIN_RESULTS, PathItemRole.ROLE_MODEL, PathItemRole.ROLE_VIRTUAL_PACKAGE,
      PathItemRole.ROLE_ROOT, PathItemRole.ROLE_TARGET_NODE);

  private Environment myEnvironment;
  private Project myProject;
  private UsagesTree myTree;
  private DataTree myDataTree;

  @Override
  public void setEnvironment(@NotNull Environment env) {
    myEnvironment = env;
  }

  @Before
  public void setUp() {
    myProject = myEnvironment.createEmptyProject();
    myTree = new UsagesTree(myProject);
    myDataTree = new DataTree(new DataTreeChangesNotifier());
  }

  @After
  public void tearDown() {
    myDataTree.dispose();
    myTree.dispose();
    myEnvironment.closeProject(myProject);
  }

  @Test
  public void virtualPackagesPrecedeRootsUnderModel() {
    List<SearchResult<SNode>> results = usagesInNewModel(new String[][]{
        {"Heading", null}, {"IsFull", null}, {"Library", null}, {"LogicalExpression", null}, {"Script", null},
        {"And", "Logical"}, {"Step", "command"}, {"North", "direction"}});

    List<UsagesTreeNode> modelChildren = modelNodeChildren(buildTree(results, GROUP_BY_MODEL_PACKAGE_AND_ROOT));

    List<String> captions = captions(modelChildren);
    int lastPackage = -1;
    int firstRoot = modelChildren.size();
    for (int i = 0; i < modelChildren.size(); i++) {
      PathItemRole role = modelChildren.get(i).getUsageData().getRole();
      if (role == PathItemRole.ROLE_VIRTUAL_PACKAGE) {
        lastPackage = i;
      } else if (role == PathItemRole.ROLE_ROOT) {
        firstRoot = Math.min(firstRoot, i);
      }
    }
    assertEquals("expected 3 virtual packages and 5 roots under the model: " + captions, 8, modelChildren.size());
    assertTrue("virtual packages must precede root nodes, as in the project pane, but got " + captions, lastPackage < firstRoot);
  }

  @Test
  public void packagesThenRootsEachInNaturalCaseInsensitiveOrder() {
    List<SearchResult<SNode>> results = usagesInNewModel(new String[][]{
        {"Script", null}, {"LogicalExpression", null}, {"Heading", null}, {"Library", null}, {"IsFull", null},
        {"North", "direction"}, {"And", "Logical"}, {"Step", "command"}});

    List<UsagesTreeNode> modelChildren = modelNodeChildren(buildTree(results, GROUP_BY_MODEL_PACKAGE_AND_ROOT));

    assertEquals(List.of("command", "direction", "Logical", "Heading", "IsFull", "Library", "LogicalExpression", "Script"),
                 captions(modelChildren));
  }

  @Test
  public void nestedPackagesPrecedeRootsAtEveryLevel() {
    List<SearchResult<SNode>> results = usagesInNewModel(new String[][]{
        {"Zed", null}, {"Top", "a"}, {"Inner", "a.b"}, {"alpha", null}, {"Other", "a.B2"}});

    List<UsagesTreeNode> modelChildren = modelNodeChildren(buildTree(results, GROUP_BY_MODEL_PACKAGE_AND_ROOT));

    assertEquals(List.of("a", "alpha", "Zed"), captions(modelChildren));
    List<UsagesTreeNode> packageA = children(modelChildren.getFirst());
    assertEquals(List.of("b", "B2", "Top"), captions(packageA));
    assertEquals(List.of("Inner"), captions(children(packageA.getFirst())));
  }

  @Test
  public void rootsWithoutPackageGroupingAreNaturalAndCaseInsensitive() {
    List<SearchResult<SNode>> results = usagesInNewModel(new String[][]{
        {"gamma", "p"}, {"Item10", null}, {"beta", null}, {"Item2", null}, {"Alpha", "p"}});

    List<UsagesTreeNode> modelChildren = modelNodeChildren(buildTree(results, Set.of(
        PathItemRole.ROLE_MAIN_RESULTS, PathItemRole.ROLE_MODEL, PathItemRole.ROLE_ROOT, PathItemRole.ROLE_TARGET_NODE)));

    assertEquals(List.of("Alpha", "beta", "gamma", "Item2", "Item10"), captions(modelChildren));
  }

  @Test
  public void withoutRootGroupingPackagesPrecedeUsagesThatKeepTheirOrder() {
    jetbrains.mps.smodel.SModel modelData = new jetbrains.mps.smodel.SModel(newModelReference());
    SearchResult<SNode> zeta = usageIn(modelData, "R1", null, "zeta");
    SearchResult<SNode> alpha = usageIn(modelData, "R2", null, "alpha");
    SearchResult<SNode> inPackage = usageIn(modelData, "R3", "pkg", "mid");
    SearchResult<SNode> mid = usageIn(modelData, "R4", null, "mid");
    new TrivialModelDescriptor(modelData);

    List<UsagesTreeNode> modelChildren = modelNodeChildren(buildTree(List.of(zeta, alpha, inPackage, mid), Set.of(
        PathItemRole.ROLE_MAIN_RESULTS, PathItemRole.ROLE_MODEL, PathItemRole.ROLE_VIRTUAL_PACKAGE, PathItemRole.ROLE_TARGET_NODE)));

    assertEquals(List.of("pkg", presentation(zeta), presentation(alpha), presentation(mid)), captions(modelChildren));
  }

  private List<SearchResult<SNode>> usagesInNewModel(String[][] rootsWithPackages) {
    jetbrains.mps.smodel.SModel modelData = new jetbrains.mps.smodel.SModel(newModelReference());
    List<SearchResult<SNode>> results = new ArrayList<>();
    for (String[] root : rootsWithPackages) {
      results.add(usageIn(modelData, root[0], root[1], "p"));
    }
    new TrivialModelDescriptor(modelData);
    return results;
  }

  private UsagesTreeNode buildTree(List<SearchResult<SNode>> results, Set<PathItemRole> grouping) {
    myDataTree.setContents(new SearchResults<>(Collections.emptySet(), results));
    myTree.setContents(myDataTree, grouping);
    return myTree.rebuild();
  }

  private static List<UsagesTreeNode> modelNodeChildren(UsagesTreeNode treeRoot) {
    UsagesTreeNode results = treeRoot.getChildren().getLast();
    assertEquals(1, results.getChildren().size());
    UsagesTreeNode model = results.getChildren().getFirst();
    assertTrue(model.getUsageData() instanceof ModelNodeData);
    return children(model);
  }

  private static List<UsagesTreeNode> children(UsagesTreeNode node) {
    return new ArrayList<>(node.getChildren());
  }

  private static List<String> captions(List<UsagesTreeNode> nodes) {
    List<String> result = new ArrayList<>();
    for (UsagesTreeNode node : nodes) {
      result.add(node.getUsageData().getCaption());
    }
    return result;
  }

  private static String presentation(SearchResult<SNode> result) {
    return SNodeUtil.getPresentation(result.getObject());
  }

  private SModelReference newModelReference() {
    PersistenceRegistry persistence = myEnvironment.getPlatform().findComponent(PersistenceRegistry.class);
    return persistence.createModelReference(null, SModelId.generate(), "mps40270.structure");
  }

  private static SearchResult<SNode> usageIn(jetbrains.mps.smodel.SModel modelData, String rootName, String virtualPackage, String usageName) {
    SNode root = new jetbrains.mps.smodel.SNode(SNodeUtil.concept_ConceptDeclaration);
    SNodeAccessUtil.setPropertyValue(root, SNodeUtil.property_INamedConcept_name, rootName);
    if (virtualPackage != null) {
      SNodeAccessUtil.setPropertyValue(root, SNodeUtil.property_BaseConcept_virtualPackage, virtualPackage);
    }
    SContainmentLink propertyLink = propertyDeclarationLink();
    SNode usage = new jetbrains.mps.smodel.SNode((SConcept) propertyLink.getTargetConcept());
    SNodeAccessUtil.setPropertyValue(usage, SNodeUtil.property_INamedConcept_name, usageName);
    root.addChild(propertyLink, usage);
    modelData.addRootNode(root);
    return new SearchResult<>(usage, usage, Collections.emptyList());
  }

  private static SContainmentLink propertyDeclarationLink() {
    for (SContainmentLink link : SNodeUtil.concept_ConceptDeclaration.getContainmentLinks()) {
      if ("propertyDeclaration".equals(link.getName())) {
        return link;
      }
    }
    throw new IllegalStateException("ConceptDeclaration.propertyDeclaration not found");
  }
}
