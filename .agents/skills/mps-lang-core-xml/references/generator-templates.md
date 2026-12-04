# XML generator templates (Patterns 9 and 10)

Open this file when a generator should emit XML through `jetbrains.mps.core.xml`: a root template that writes one file
per input root, and a reduction template that turns one input node into one XML element. Both blueprints nest 10–13
levels, so they are given as programs for `blueprint.py` of the `mps-node-editing` skill (load that companion skill from
the same origin; its "Scripts" section is the contract). Run the program with
`python3 <skills-root>/mps-node-editing/scripts/blueprint.py - <<'EOF' … EOF` and pass the printed path as `json`
(`mps_mcp_insert_root_node_from_json` into the generator's template model). Both were checked clean in a generator
model, with the placeholders replaced.

Placeholders: `<Entity sourceNode>`, `<members link sourceNode>`, `<Field sourceNode>` and `<required property
sourceNode>` are `sourceNode` values from `mps_mcp_get_concept_details` (the concept's own, or its feature's). The
template model must import the language's structure model (`mps_mcp_model_dependency`), and the insert adds the used
languages. The `featureId` constants below are fixed for every project.

## Pattern 9 — XmlFile as a generator root template

A root template for a source concept `Entity` that writes one file per entity, named `<entity name>.hbm.xml`. It
carries:
- a `RootTemplateAnnotation` (from `jetbrains.mps.lang.generator`) in its `smodelAttribute` role, with
  `applicableConcept` = the concept's `sourceNode`. A `Root_MappingRule` in the `MappingConfiguration` must name the
  template too.
- a `$PROPERTY$` on `name`, because **`name` is the output file name** ([text-output.md](text-output.md)). Without it,
  every entity writes `map_Entity.xml`.
  - The body is `node.name + ".hbm"`: a `DotExpression` over `TemplateFunctionParameter_sourceNode` with an
    `SPropertyAccess` whose `property` is the property's `sourceNode`.
  - The macro's `propertyId` is the `featureId` of the property it sets (`XmlFile.name` is `INamedConcept.name`).
- a prolog: the declaration, a line break (an empty `XmlWhitespace`), and a comment whose line text is computed, with
  its spaces.
- an attribute value computed in **one** `XmlTextValue` (`propertyId` = `XmlTextValue.text`).
- a placeholder element with `$COPY_SRCL$ node.members`. Each member is reduced by its own reduction rule
  (Pattern 10), and the order of `members` is kept. Do not put `$LOOP$` + `$COPY_SRC$` on an XML element unless a
  reduction rule turns each copied node into XML; otherwise the DSL node itself is copied into the output.

```python
G = "jetbrains.mps.lang.generator.structure."
X = "jetbrains.mps.core.xml.structure."
B = "jetbrains.mps.baseLanguage.structure."
S = "jetbrains.mps.lang.smodel.structure."
# featureId values (propertyId of a PropertyMacro) and sourceNode refs, from mps_mcp_get_concept_details
NAME_FID = "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001"   # INamedConcept.name
NAME_SRC = "r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1169194664001"
TEXT_FID = "479c7a8c-02f9-43b5-9139-d910cb22f298/6666499814681541919/6666499814681541920"   # XmlTextValue.text
LINE_FID = "479c7a8c-02f9-43b5-9139-d910cb22f298/1622293396949036126/1622293396949036127"   # XmlCommentLine.text
ENTITY = "<Entity sourceNode>"
MEMBERS = "<members link sourceNode>"

def src(): return node(G + "TemplateFunctionParameter_sourceNode")          # `node` in a macro body
def prop(p, operand=None):                                                  # node.<p>
    return node(B + "DotExpression", children={"operand": operand or src(),
        "operation": node(S + "SPropertyAccess", refs={"property": p})})
def kids(link):                                                             # node.<link> (child list)
    return node(B + "DotExpression", children={"operand": src(),
        "operation": node(S + "SLinkListAccess", refs={"link": link})})
def s(v): return node(B + "StringLiteral", props={"value": v})
def plus(a, b): return node(B + "PlusExpression", children={"leftExpression": a, "rightExpression": b})
def body(e): return node(B + "StatementList", children={"statement":
        node(B + "ExpressionStatement", children={"expression": e})})
def pm(fid, name, e):                                                       # $PROPERTY$
    return node(G + "PropertyMacro", props={"propertyId": fid, "name_DebugInfo": name},
        children={"propertyValueFunction": node(G + "PropertyMacro_GetPropertyValue", children={"body": body(e)})})
def copysrcl(e):                                                            # $COPY_SRCL$
    return node(G + "CopySrcListMacro", children={"sourceNodesQuery":
        node(G + "SourceSubstituteMacro_SourceNodesQuery", children={"body": body(e)})})
def value(e):                                                               # one XmlTextValue, computed
    return node(X + "XmlTextValue", props={"text": "x"}, children={"smodelAttribute": pm(TEXT_FID, "text", e)})

emit(node(X + "XmlFile", props={"name": "map_Entity"}, children={
    "smodelAttribute": [
        node(G + "RootTemplateAnnotation", refs={"applicableConcept": ENTITY}),
        pm(NAME_FID, "name", plus(prop(NAME_SRC), s(".hbm")))],               # file <name>.hbm.xml
    "document": node(X + "XmlDocument", children={
        "prolog": node(X + "XmlProlog", children={"elements": [
            node(X + "XmlDeclaration", props={"version": "1.0", "encoding": "UTF-8"}),
            node(X + "XmlWhitespace"),                                        # line break
            node(X + "XmlComment", children={"lines": node(X + "XmlCommentLine", props={"text": "generated"},
                children={"smodelAttribute": pm(LINE_FID, "text",
                    plus(plus(s(" generated from "), prop(NAME_SRC)), s(" ")))})})]}),
        "rootElement": node(X + "XmlElement", props={"tagName": "entity"}, children={
            "attributes": node(X + "XmlAttribute", props={"attrName": "name"},
                children={"value": value(prop(NAME_SRC))}),
            "content": node(X + "XmlElement", props={"tagName": "member"},      # placeholder, reduced per member
                children={"smodelAttribute": copysrcl(kids(MEMBERS))})})})}), single=True)
```

PLAIN TEXT of the inserted root: `xml $map_Entity.xml`, then `<?xml … ?> <!-- $generated -->`, `<entity name="$x">`,
`$COPY_SRCL$<member></member>`. The editor shows `$` where a macro sits.

## Pattern 10 — Reduction template producing an XML element

The produced `XmlElement` carries a `TemplateFragment`, or the rule emits nothing. It has `shortEmptyNotation`, so it is
written `<property … />`. The `not-null` attribute is left out by an `$IF$` on the `XmlAttribute` when the field is not
required. Reference it from a `Reduction_MappingRule` (`applicableConcept` = the same concept, consequence a
`TemplateDeclarationReference` whose `template` is this declaration).

```python
G = "jetbrains.mps.lang.generator.structure."
X = "jetbrains.mps.core.xml.structure."
B = "jetbrains.mps.baseLanguage.structure."
S = "jetbrains.mps.lang.smodel.structure."
NAME_FID = "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001"
NAME_SRC = "r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)/1169194664001"
TEXT_FID = "479c7a8c-02f9-43b5-9139-d910cb22f298/6666499814681541919/6666499814681541920"
FIELD = "<Field sourceNode>"
REQUIRED = "<required property sourceNode>"

def src(): return node(G + "TemplateFunctionParameter_sourceNode")
def prop(p): return node(B + "DotExpression", children={"operand": src(),
        "operation": node(S + "SPropertyAccess", refs={"property": p})})
def body(e): return node(B + "StatementList", children={"statement":
        node(B + "ExpressionStatement", children={"expression": e})})
def pm(fid, name, e): return node(G + "PropertyMacro", props={"propertyId": fid, "name_DebugInfo": name},
        children={"propertyValueFunction": node(G + "PropertyMacro_GetPropertyValue", children={"body": body(e)})})
def ifm(e): return node(G + "IfMacro", children={"conditionFunction":                # $IF$
        node(G + "IfMacro_Condition", children={"body": body(e)})})
def value(e): return node(X + "XmlTextValue", props={"text": "x"}, children={"smodelAttribute": pm(TEXT_FID, "text", e)})

emit(node(G + "TemplateDeclaration", props={"name": "reduce_Field"}, refs={"applicableConcept": FIELD}, children={
    "contentNode": node(X + "XmlElement", props={"tagName": "property", "shortEmptyNotation": True}, children={
        "smodelAttribute": node(G + "TemplateFragment"),                      # this element replaces the Field
        "attributes": [
            node(X + "XmlAttribute", props={"attrName": "name"}, children={"value": value(prop(NAME_SRC))}),
            node(X + "XmlAttribute", props={"attrName": "not-null"}, children={
                "smodelAttribute": [ifm(prop(REQUIRED))],                     # attribute only when required
                "value": node(X + "XmlTextValue", props={"text": "true"})})]})}), single=True)
```

Other macro shapes on XML templates (`$LOOP$` + `$COPY_SRC$` with a `sourceNodeQuery`, `$IF$` + `$PROPERTY$` on an
attribute value, template calls) are in
`references/macro-catalog/statechart-verbatim-patterns.md` in the `mps-aspect-generator` skill root after loading that companion skill from the same origin.
