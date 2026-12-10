import json, sys
S = "mcp.study.calc.structure."; T = "jetbrains.mps.lang.test.structure."
def n(c, props=None, refs=None, ch=None, attrs=None):
    d={"concept":c}
    if props: d["properties"]=[{"name":k,"value":str(v)} for k,v in props.items()]
    if refs: d["references"]=[{"role":k,"target":v} for k,v in refs.items()]
    chs=[{"role":k,"nodes":v if isinstance(v,list) else [v]} for k,v in (ch or {}).items()]
    if attrs: chs.append({"role":"smodelAttribute","nodes":[n(T+"NodeOperationsContainer", ch={"nodeOperations":attrs})]})
    if chs: d["children"]=chs
    return d
i=lambda v,**k: n(S+"IntLiteral",{"value":v},**k)
dl=lambda v,**k: n(S+"DecLiteral",{"value":v},**k)
bl=lambda v,**k: n(S+"BoolLiteral",{"value":"true" if v else "false"},**k)
r=lambda x,**k: n(S+"EntryRef",refs={"entry":x},**k)
b=lambda c,l,rr,**k: n(S+c,ch={"left":l,"right":rr},**k)
lst=lambda *es,**k: n(S+"ListLiteral",ch={"elements":list(es)},**k)
ty=lambda c,el=None: n(S+c,ch={"elementType":el} if el else None)
def e(name,val,t=None,**k):
    ch={}
    if t: ch["declaredType"]=t
    ch["value"]=val
    return n(S+"Entry",{"name":name},ch=ch,**k)
hastype=lambda t: n(T+"NodeTypeCheckOperation", ch={"type":t})
haserr=lambda: n(T+"NodeErrorCheckOperation")
cases=n(S+"Sheet",{"name":"Cases"},ch={"entries":[
  e("a", b("PlusExpr", i(1), i(2), attrs=[hastype(ty("IntType"))])),
  e("b", b("TimesExpr", r("a"), dl("0.5"), attrs=[hastype(ty("DecType"))])),
  e("d", lst(r("a"), dl("1.5"), attrs=[hastype(ty("ListType", ty("DecType")))])),
  e("e", lst(i(1), i(2)), ty("ListType", ty("DecType"))),
  e("f", b("PlusExpr", bl(True), i(1), attrs=[haserr()])),
  e("g", dl("0.5"), ty("IntType"), attrs=[haserr()]),
]}, attrs=[n(T+"CheckNodeForErrorMessagesOperation",{"includeSelf":"true"})])
tc=n(T+"NodesTestCase",{"name":"TypesTest"},ch={"nodesToCheck":n(T+"TestNode",ch={"nodeToCheck":cases})})
json.dump(tc,open(sys.argv[1],"w"))
