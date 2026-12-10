#!/usr/bin/env python3
"""Write the S57 entries appended to `Budget` (references by name). usage: budget_additions.py <out.json>"""
import json, sys
S = "mcp.study.calc.structure."
def n(c, props=None, refs=None, ch=None):
    d = {"concept": S + c}
    if props: d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs: d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch: d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d
i = lambda v: n("IntLiteral", {"value": v}); d = lambda v: n("DecLiteral", {"value": v}); h = lambda v: n("HoursLiteral", {"value": v})
r = lambda x: n("EntryRef", refs={"entry": x})
fn = lambda c, role, a: n(c, ch={role: a})
def e(name, val, t=None):
    ch = {"declaredType": t} if t else {}
    ch["value"] = val
    return n("Entry", {"name": name}, ch=ch)
ENTRIES = [
    e("days", n("RangeLiteral", ch={"from": i(1), "to": i(5)})),
    e("shifts", n("ListLiteral", ch={"elements": [r("shift"), h(4)]})),
    e("units", fn("SumExpr", "list", r("days"))),
    e("costs", fn("SumExpr", "list", r("prices"))),
    e("hoursAll", fn("SumExpr", "list", r("shifts"))),
    e("mean", fn("AvgExpr", "list", r("days"))),
    e("meanHours", fn("AvgExpr", "list", r("shifts"))),
    e("rounded", fn("RoundExpr", "value", r("price"))),
    e("whole", fn("RoundExpr", "value", r("count"))),
    e("span", fn("AbsExpr", "value", r("week"))),
    e("absInt", fn("AbsExpr", "value", r("count"))),
    e("flag", fn("AbsExpr", "value", r("cheap"))),
    e("noList", fn("SumExpr", "list", r("count"))),
]
if __name__ == "__main__":
    open(sys.argv[1], "w").write(json.dumps(ENTRIES))
