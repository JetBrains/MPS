# S42 fixture step 6: writes the PlannerTest NodesTestCase blueprint (six node-ptr utility methods, no tests). usage: planner_test.py <out.json>
import json, sys
BL="jetbrains.mps.baseLanguage.structure."
REPO="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.project(MPS.Core/)/~Project.getRepository%28%29"
STRUCT="r:1cb60491-97cd-473a-a80d-bee19374c6a4(mcp.study.recipes.structure)/"
CONC={"Cookbook":STRUCT+"12157282221657559","Recipe":STRUCT+"12157282221657557"}
def ptr(name):
    return {"concept":BL+"DotExpression","children":[
      {"role":"operand","nodes":[{"concept":"jetbrains.mps.lang.smodel.structure.NodePointerExpression","children":[
        {"role":"ref","nodes":[{"concept":"jetbrains.mps.lang.modelapi.structure.NamedNodeReference","references":[{"role":"target","target":name}]}]}]}]},
      {"role":"operation","nodes":[{"concept":"jetbrains.mps.lang.smodel.structure.NodePointer_ResolveOperation","children":[
        {"role":"repositoryArg","nodes":[{"concept":BL+"DotExpression","children":[
          {"role":"operand","nodes":[{"concept":"jetbrains.mps.lang.test.structure.ProjectExpression"}]},
          {"role":"operation","nodes":[{"concept":BL+"InstanceMethodCallOperation","references":[{"role":"baseMethodDeclaration","target":REPO}]}]}]}]}]}]}]}
def meth(mname, concept, target):
    return {"concept":"jetbrains.mps.baseLanguage.classifiers.structure.DefaultClassifierMethodDeclaration",
      "properties":[{"name":"name","value":mname}],
      "children":[
        {"role":"returnType","nodes":[{"concept":"jetbrains.mps.lang.smodel.structure.SNodeType","references":[{"role":"concept","target":CONC[concept]}]}]},
        {"role":"visibility","nodes":[{"concept":BL+"PublicVisibility"}]},
        {"role":"body","nodes":[{"concept":BL+"StatementList","children":[{"role":"statement","nodes":[{"concept":BL+"ReturnStatement","children":[{"role":"expression","nodes":[ptr(target)]}]}]}]}]}]}
ms=[meth("brunch","Cookbook","Brunch"),meth("emptyShelf","Cookbook","Empty Shelf"),
    meth("waffles","Recipe","Waffles"),meth("scrambledEggs","Recipe","Scrambled Eggs"),
    meth("scones","Recipe","Scones"),meth("porridge","Recipe","Porridge")]
root={"concept":"jetbrains.mps.lang.test.structure.NodesTestCase","properties":[{"name":"name","value":"PlannerTest"}],
      "children":[{"role":"methods","nodes":ms}]}
json.dump(root,open(sys.argv[1],"w"),indent=1)
