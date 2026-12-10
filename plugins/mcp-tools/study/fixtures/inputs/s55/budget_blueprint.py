import json, sys
S = "mcp.study.calc.structure."
def i(v): return {"concept": S+"IntLiteral", "properties":[{"name":"value","value":str(v)}]}
def d(v): return {"concept": S+"DecLiteral", "properties":[{"name":"value","value":v}]}
def b(v): return {"concept": S+"BoolLiteral", "properties":[{"name":"value","value":"true" if v else "false"}]}
def r(n): return {"concept": S+"EntryRef", "references":[{"role":"entry","target":n}]}
def bin(c, l, rr): return {"concept": S+c, "children":[{"role":"left","nodes":[l]},{"role":"right","nodes":[rr]}]}
def lst(*es): return {"concept": S+"ListLiteral", "children":[{"role":"elements","nodes":list(es)}]} if es else {"concept": S+"ListLiteral"}
def t(c, el=None):
    n = {"concept": S+c}
    if el: n["children"] = [{"role":"elementType","nodes":[el]}]
    return n
def e(name, val, ty=None):
    ch = []
    if ty: ch.append({"role":"declaredType","nodes":[ty]})
    ch.append({"role":"value","nodes":[val]})
    return {"concept": S+"Entry", "properties":[{"name":"name","value":name}], "children": ch}
def sheet(name, entries):
    return {"concept": S+"Sheet", "properties":[{"name":"name","value":name}], "children":[{"role":"entries","nodes":entries}]}
budget = sheet("Budget", [
  e("count", i(3)),
  e("price", d("2.5")),
  e("total", bin("TimesExpr", r("count"), r("price"))),
  e("cheap", bin("LessExpr", r("total"), i(10))),
  e("prices", lst(r("count"), r("price"))),
  e("more", lst(i(1), i(2)), t("ListType", t("DecType"))),
  e("label", r("price"), t("IntType")),
  e("ratio", d("0.5"), t("IntType")),
  e("bad", bin("PlusExpr", r("cheap"), i(1))),
])
json.dump(budget, open(sys.argv[1], "w"), indent=1)
