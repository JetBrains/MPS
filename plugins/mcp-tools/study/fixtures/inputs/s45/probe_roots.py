#!/usr/bin/env python3
"""S45 hidden placement, data-type and scope probe: writes the blueprint of eight Event roots for a scratch model.

usage: probe_roots.py <out-dir>
Prints the path of s45-probe-roots.json. Insert it with mps_mcp_insert_root_node_from_json, runConstraintHandlers=false
(so Q6's bad gates are stored as given, A21), into a fresh model
`mcp.study.tickets.sandbox.probe` of the solution mcp.study.tickets.sandbox (expect fixReferences.stillBroken 0:
the only by-name references, the highlights of Q7 and Q8, point at perks of their own events). Then point Q8's
highlight at Q7's `farPerk` with mps_mcp_update_node SET REFERENCE and a persistent r: reference (a plain name does
not resolve out of scope). The canBeRoot roots QA and QB, the check (per model, perRoot=true) and the expected rows
are in probe-answer.md, section A. Names, property names and concept names are the ones the S45 prompt prescribes.
"""
import json, os, sys

L = "mcp.study.tickets.structure."


def n(c, props=None, refs=None, ch=None):
    d = {"concept": L + c}
    if props:
        d["properties"] = [{"name": k, "value": str(v)} for k, v in props.items()]
    if refs:
        d["references"] = [{"role": k, "target": v} for k, v in refs.items()]
    if ch:
        d["children"] = [{"role": k, "nodes": v if isinstance(v, list) else [v]} for k, v in ch.items()]
    return d


def perk(c, name, props=None, kids=None):
    p = {"name": name}
    p.update(props or {})
    return n(c, props=p, ch={"perks": kids} if kids else None)


def event(name, perks, props=None, highlight=None):
    p = {"name": name}
    p.update(props or {})
    ch = {"perks": perks}
    if highlight:
        ch["highlight"] = highlight
    return n("Event", props=p, ch=ch)


roots = [
    # Q1: a backstage pass inside a bundle (canBeChild) -> error on qCrew only
    event("Q1", [perk("Bundle", "qPack1", kids=[perk("Backstage", "qCrew", {"gate": "C3"}),
                                                  perk("EarlyBird", "qEarly1")])]),
    # Q2: a bundle inside a bundle (canBeParent) -> error on qOuter only
    event("Q2", [perk("Bundle", "qOuter", kids=[perk("Bundle", "qInner", kids=[perk("EarlyBird", "qDeep")])])]),
    # Q3: a free event with an early bird two levels down (canBeAncestor) -> error on qLate only
    event("Q3", [perk("Backstage", "qPass3"), perk("Bundle", "qPack3", kids=[perk("EarlyBird", "qLate")])],
          props={"free": "true"}),
    # Q4: a free event with no early bird -> clean
    event("Q4", [perk("Backstage", "qPass4"), perk("Bundle", "qPack4", kids=[])], props={"free": "true"}),
    # Q5: a paid event with an early bird in a bundle and a pass directly in the event -> clean
    event("Q5", [perk("Bundle", "qPack5", kids=[perk("EarlyBird", "qEarly5")]), perk("Backstage", "qPass5")]),
    # Q6: gate codes (GateCode) -> error on qBadGate1 and qBadGate2 only
    event("Q6", [perk("Backstage", "qGoodGate", {"gate": "Z99"}), perk("Backstage", "qBadGate1", {"gate": "z9"}),
                 perk("Backstage", "qBadGate2", {"gate": "A100"}), perk("Backstage", "qNoGate")]),
    # Q7: highlight on a perk nested in its own bundle -> clean
    event("Q7", [perk("Bundle", "qPack7", kids=[perk("EarlyBird", "farPerk")])],
          highlight=n("PerkRef", refs={"perk": "farPerk"})),
    # Q8: highlight is re-pointed at Q7's farPerk after the insert -> a scope error on Q8's PerkRef only
    event("Q8", [perk("EarlyBird", "qOwn8")], highlight=n("PerkRef", refs={"perk": "qOwn8"})),
]
out = os.path.join(sys.argv[1], "s45-probe-roots.json")
with open(out, "w") as f:
    json.dump(roots, f)
print(out)
