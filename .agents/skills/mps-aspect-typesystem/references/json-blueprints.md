# Typesystem JSON Blueprints and Validated Concept Reference

> Verified via `mps_mcp_get_concept_details`. Re-verify with the MCP before inserting if your MPS version differs.

> A blueprint written as JSON that holds a BaseLanguage body or nests more than ~5 node levels is generated with mps-node-editing's `scripts/blueprint.py`, not typed by hand; load the `mps-node-editing` companion skill from the same origin to run it.

One file per section, each self-contained. Read only the files for your job, and when you need more than one, Read them all in one parallel batch.

| Section | File |
|---|---|
| Body-level wrapper | `references/json-blueprints/body-level-wrapper.md` |
| Operator → concept mapping; examples (a)–(h): equations, inequations, reports, anti-quotation, names that resolve inside one insert, `when concrete` | `references/json-blueprints/operator-mapping-and-examples.md` |
| Concept refs (handy for direct insertion) | `references/json-blueprints/concept-refs.md` |
| Validated root-concept references | `references/json-blueprints/validated-root-concept-references.md` |
| Minimal `InferenceRule` blueprint | `references/json-blueprints/minimal-inference-rule.md` |
| A whole `NonTypesystemRule` (checking rule) with a `WarningStatement` | `references/non-typesystem-checking.md` ("Blueprint — warning on a property value") |
