# XML JSON Blueprint Patterns

Copy-paste blueprints for `mps_mcp_insert_root_node_from_json`, `mps_mcp_update_node`. All concepts qualified under `jetbrains.mps.core.xml.structure` unless noted. The "Represents" snippets show the XML a parser reads; for the exact bytes the text gen writes (spacing in the declaration, line breaks, escaping), see `references/text-output.md`.

## Pattern 1 — Minimal XmlFile (no prolog)

Represents:
```xml
<root/>
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlFile",
  "properties": [{ "name": "name", "value": "output" }],
  "children": [
    {
      "role": "document",
      "nodes": [{
        "concept": "jetbrains.mps.core.xml.structure.XmlDocument",
        "children": [
          {
            "role": "rootElement",
            "nodes": [{
              "concept": "jetbrains.mps.core.xml.structure.XmlElement",
              "properties": [{ "name": "tagName", "value": "root" }]
            }]
          }
        ]
      }]
    }
  ]
}
```

## Pattern 2 — XML declaration in prolog

Represents:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<root/>
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlFile",
  "properties": [{ "name": "name", "value": "output" }],
  "children": [
    {
      "role": "document",
      "nodes": [{
        "concept": "jetbrains.mps.core.xml.structure.XmlDocument",
        "children": [
          {
            "role": "prolog",
            "nodes": [{
              "concept": "jetbrains.mps.core.xml.structure.XmlProlog",
              "children": [
                {
                  "role": "elements",
                  "nodes": [{
                    "concept": "jetbrains.mps.core.xml.structure.XmlDeclaration",
                    "properties": [
                      { "name": "version", "value": "1.0" },
                      { "name": "encoding", "value": "UTF-8" }
                    ]
                  }]
                }
              ]
            }]
          },
          {
            "role": "rootElement",
            "nodes": [{
              "concept": "jetbrains.mps.core.xml.structure.XmlElement",
              "properties": [{ "name": "tagName", "value": "root" }]
            }]
          }
        ]
      }]
    }
  ]
}
```

The text gen writes `<?xml version = "1.0" encoding = "UTF-8"?>`. To put a second prolog item (a DOCTYPE, a comment) on its own line, add an empty `XmlWhitespace` (`{ "concept": "jetbrains.mps.core.xml.structure.XmlWhitespace" }`) between the two items in `elements`; without it they share one line.

## Pattern 3 — DOCTYPE declaration in prolog

Represents (the text gen writes the ids in single quotes):
```xml
<!DOCTYPE html PUBLIC '-//W3C//DTD HTML 4.01//EN' 'http://www.w3.org/TR/html4/strict.dtd'>
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlDoctypeDeclaration",
  "properties": [{ "name": "doctypeName", "value": "html" }],
  "children": [
    {
      "role": "externalId",
      "nodes": [{
        "concept": "jetbrains.mps.core.xml.structure.XmlExternalId",
        "properties": [
          { "name": "isPublic", "value": "true" },
          { "name": "publicId", "value": "-//W3C//DTD HTML 4.01//EN" },
          { "name": "systemId", "value": "http://www.w3.org/TR/html4/strict.dtd" }
        ]
      }]
    }
  ]
}
```

## Pattern 4 — Comment in prolog

The lines are written one after another with **no separator**, and `<!--` / `-->` add no space. The blueprint below
is written `<!--line one     line two-->`, all on one line. For `<!-- text -->`, use one line whose text is
`" text "`.

Represents:
```xml
<!--line one     line two-->
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlComment",
  "children": [
    {
      "role": "lines",
      "nodes": [
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlCommentLine",
          "properties": [{ "name": "text", "value": "line one" }]
        },
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlCommentLine",
          "properties": [{ "name": "text", "value": "     line two" }]
        }
      ]
    }
  ]
}
```

## Pattern 5 — Element with attributes and text content

Represents:
```xml
<dependency groupId="org.example" artifactId="lib" version="1.0"/>
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlElement",
  "properties": [{ "name": "tagName", "value": "dependency" }],
  "children": [
    {
      "role": "attributes",
      "nodes": [
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlAttribute",
          "properties": [{ "name": "attrName", "value": "groupId" }],
          "children": [
            {
              "role": "value",
              "nodes": [{
                "concept": "jetbrains.mps.core.xml.structure.XmlTextValue",
                "properties": [{ "name": "text", "value": "org.example" }]
              }]
            }
          ]
        },
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlAttribute",
          "properties": [{ "name": "attrName", "value": "artifactId" }],
          "children": [
            {
              "role": "value",
              "nodes": [{
                "concept": "jetbrains.mps.core.xml.structure.XmlTextValue",
                "properties": [{ "name": "text", "value": "lib" }]
              }]
            }
          ]
        },
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlAttribute",
          "properties": [{ "name": "attrName", "value": "version" }],
          "children": [
            {
              "role": "value",
              "nodes": [{
                "concept": "jetbrains.mps.core.xml.structure.XmlTextValue",
                "properties": [{ "name": "text", "value": "1.0" }]
              }]
            }
          ]
        }
      ]
    }
  ]
}
```

## Pattern 6 — Mixed attribute value (text + entity reference)

Represents:
```
value="hello &amp; world"
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlAttribute",
  "properties": [{ "name": "attrName", "value": "value" }],
  "children": [
    {
      "role": "value",
      "nodes": [
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlTextValue",
          "properties": [{ "name": "text", "value": "hello " }]
        },
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlEntityRefValue",
          "properties": [{ "name": "entityName", "value": "amp" }]
        },
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlTextValue",
          "properties": [{ "name": "text", "value": " world" }]
        }
      ]
    }
  ]
}
```

This three-part form is right when the value mixes literal text and entity references. For an ordinary value, one `XmlTextValue` with the text `hello & world` writes the same `hello &amp; world`, because the text gen escapes `&`. Two adjacent `XmlTextValue` parts would write a newline and tabs between them.

## Pattern 7 — CDATA section and text content

Written as one line, because a non-empty first text run and a CDATA section start no new line:
```xml
<script>  plain text<![CDATA[if (a < b) { return; }]]></script>
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlElement",
  "properties": [{ "name": "tagName", "value": "script" }],
  "children": [
    {
      "role": "content",
      "nodes": [
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlText",
          "properties": [{ "name": "value", "value": "  plain text" }]
        },
        {
          "concept": "jetbrains.mps.core.xml.structure.XmlCDATA",
          "properties": [{ "name": "content", "value": "if (a < b) { return; }" }]
        }
      ]
    }
  ]
}
```

The leading spaces of `"  plain text"` are written as they are; do not put layout into `XmlText.value`, because where the text gen breaks lines it indents by itself. The `XmlText` is escaped (`<` → `&lt;`), the `XmlCDATA` is written raw.

## Pattern 8 — Processing instruction in content

Represents:
```xml
<?xml-stylesheet type="text/xsl" href="style.xsl"?>
```

```json
{
  "concept": "jetbrains.mps.core.xml.structure.XmlProcessingInstruction",
  "properties": [
    { "name": "target",  "value": "xml-stylesheet" },
    { "name": "rawData", "value": "type=\"text/xsl\" href=\"style.xsl\"" }
  ]
}
```

## Patterns 9 and 10 — generator templates

A root template (`XmlFile` with a `RootTemplateAnnotation` and a name macro) and a reduction template (`XmlElement` with
a `TemplateFragment`) are deep, so they are given as `blueprint.py` programs: see
[generator-templates.md](generator-templates.md).
