#!/usr/bin/env python3
"""Write the S56 entries appended to `Budget` (references by name). usage: budget_additions.py <out.json>"""
import json, sys
S = "mcp.study.calc.structure."
def n(c, props=None, refs=None, ch=None):
    d = {"concept": S + c}
    if props: d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs: d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch: d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d
i = lambda v: n("IntLiteral", {"value": v}); d = lambda v: n("DecLiteral", {"value": v}); h = lambda v: n("HoursLiteral", {"value": v})
b = lambda v: n("BoolLiteral", {"value": "true" if v else "false"}); r = lambda x: n("EntryRef", refs={"entry": x})
op = lambda c, l, rr: n(c, ch={"left": l, "right": rr})
def e(name, val, t=None):
    ch = {"declaredType": t} if t else {}
    ch["value"] = val
    return n("Entry", {"name": name}, ch=ch)
ENTRIES = [
    e("shift", h(8)),
    e("week", op("TimesExpr", r("shift"), i(5))),
    e("fullDay", op("EqExpr", r("shift"), i(8))),
    e("wage", d("25.5"), n("PriceType")),
    e("pay", op("TimesExpr", r("wage"), i(40))),
    e("tip", n("CastExpr", ch={"value": i(3), "type": n("PriceType")})),
    e("late", op("PlusExpr", r("shift"), i(1))),
    e("odd", op("EqExpr", b(True), i(1))),
]
if __name__ == "__main__":
    open(sys.argv[1], "w").write(json.dumps(ENTRIES))
