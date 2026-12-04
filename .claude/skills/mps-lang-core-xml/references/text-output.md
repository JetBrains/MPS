# How the XML text gen writes files

Open this file before you decide how an `XmlFile` (authored directly, or produced by a generator template) should look on
disk: file name and folder, line breaks, empty elements, attribute values, comments and escaping. Everything here was
read from `jetbrains.mps.core.xml` (`textGen`, `behavior`) and checked on generated output (MPS 2026.1).

## File name and folder

- The file is `<name>.<extension>`. `name` is the `XmlFile`'s `name`. The extension is its `fileExtension` property, or
  `xml` when that is empty.
- The folder is the model's: `<module>/source_gen/<model name with dots as slashes>/`. For example, model
  `mcp.study.shop.entities` writes to `source_gen/mcp/study/shop/entities/Customer.hbm.xml`.
- **In a generator, the output root is a copy of the template**, so it keeps the template's `name` (`map_Entity`)
  unless a `$PROPERTY$` on `name` computes it from the input (`node.name`, `node.name + ".hbm"`). Without that macro,
  every input root writes the same file.
  - The make still answers `success:true`. It reports the clash only as a `WARNING` in `details` ("Duplicate unit
    name map_Entity.xml in model …, output likely corrupt"), and one file is left.
  - Read the make's `details` after the first consumer make.
- For a double extension (`Customer.hbm.xml`), set `name` to `Customer.hbm` and keep the default extension, or set
  `fileExtension` to `hbm.xml`. Do not put the extension into `name` while `fileExtension` is empty: that writes
  `Customer.hbm.xml.xml`.

## Layout

- **Prolog items are written one after another on one line**:
  `<?xml version = "1.0" encoding = "UTF-8"?><!DOCTYPE …><!-- … -->`.
  - An **empty `XmlWhitespace`** between two items is a line break, which is what Enter in the editor's prolog stores.
    An `XmlWhitespace` whose `value` is `"\n"` works too, but it is always LF, while the text gen's own breaks use
    the platform's line separator; prefer the empty form.
  - Two empty `XmlWhitespace`s in a row still give one line break: the second starts a line and does not end one. For
    a blank line, write a `value` of `"\n"` after an empty one.
  - The prolog always ends with a line break before the root element.
- Inside the root element, the text gen indents by two spaces per level and puts child elements on their own lines.
  You cannot configure it.
- An `XmlText` run in an element that also holds elements, or an `XmlText` that follows another text run, goes on its
  own indented line, so a parser sees extra whitespace around it. A single text child stays inline:
  `<comment>text</comment>`. So does a text run followed by a CDATA section.
- `XmlSingleLineText` makes no line break by itself: adjacent `XmlSingleLineText`s stay on one line (`<s>pq</s>`).
  Use it when a template emits several text pieces (`$LOOP$`, `$COPY_SRCL$`) into one element. After a child element,
  or in an element that is multiline for another reason, it still starts a new line, and an `XmlText` after it goes
  on its own line.
- The file ends without a final newline.
- The declaration is written with spaces around `=` (`version = "1.0"`). DOCTYPE ids are written in single quotes,
  or in double quotes when the id contains `'`. Both are valid XML; there is no switch to change them.

## Elements

- An element without content is written `<x></x>`. Set `shortEmptyNotation` to `true` to get `<x />`. The flag
  applies only while `content` is empty.

## Attribute values

- The value is `name="` + the value parts + `"`. An attribute with **no** `value` children is written `name=""`, not
  as a bare (boolean) attribute.
- **Two adjacent `XmlTextValue` parts are a line break inside the value.** This is how the editor stores Enter in a
  value. The attribute moves to its own line: the opening tag keeps a trailing space, and the next line is indented one
  level deeper than the element, then a tab and the attribute. The continuation part follows after a newline, the indentation and
  two tabs: `<a ⏎    \tv="a⏎    \t\tb"`.
  - An empty `XmlTextValue` followed by any part is a line break too.
  - Other parts (`XmlEntityRefValue`, `XmlCharRefValue`) are joined to their neighbours with nothing in between.
  - `XmlNoSpaceValue` writes nothing, but it separates two `XmlTextValue`s, so `text`, `XmlNoSpaceValue`, `text`
    is written joined on one line. This is the way to keep several text parts together.
  - In a template, compute a value in **one** `XmlTextValue` with one `$PROPERTY$` on `text`
    (`node.first + " " + node.second`); do not `$LOOP$` over `XmlTextValue` parts.

## Comments

- `XmlComment` writes `<!--`, its `XmlCommentLine` texts joined with nothing in between, and `-->`. Put the spaces
  and line breaks into the texts yourself: `" generated from " + node.name + " "` gives
  `<!-- generated from Customer -->`.
- Comments are not escaped; do not put `--` into a line.

## Escaping

The text gen escapes for you (`XmlCharEscape`). **Do not escape text or attribute values yourself.**

| written from | escaped characters |
|---|---|
| `XmlText.value`, `XmlSingleLineText.value` | `&` → `&amp;`, `<` → `&lt;` |
| `XmlTextValue.text` (attribute values) | `&`, `"`, `<` |
| `tagName`, `attrName` | `&`, `"`, `'`, `<`, `>` |
| `XmlCDATA.content`, `XmlCommentLine.text`, processing instructions, `XmlWhitespace`, `XmlDeclaration` (`version`, `encoding`, `standalone`), `doctypeName`, the `XmlExternalId` ids, `entityName` / `charCode` of the reference concepts | nothing (written raw) |

An `&` is **left alone** when what follows already looks like a reference:
- a predefined entity: `&amp;`, `&lt;`, `&gt;`, `&quot;`, `&apos;`;
- `&` + a run up to the next `;` that is not empty, holds no whitespace and none of `& " ' < >`. This covers every
  character reference (`&#38;`, `&#1234;`, `&#x26;`) and any `&name;`, declared or not.

Consequences:
- Escaping by hand does no harm in text and attribute values (`&amp;` stays `&amp;`), but in a CDATA section it is
  wrong: `&lt;` is read back literally.
- Typing `&amp;` into a value does not give the reader a literal `&amp;`: `z &amp; w` is read back as `z & w`. Write
  `&#38;amp;` (kept as is, read back as `&amp;`), or an `XmlEntityRef` `amp` followed by the text `amp;`.
- A value such as `R&D;` is written raw and makes the file not well-formed. Avoid `&…;` runs in plain values, or
  build them from `XmlEntityRef` / `XmlEntityRefValue` nodes.
- Text that holds `<` and `&` and must reach the reader unchanged, such as a query or a script, belongs in an
  `XmlCDATA`. Its content must not contain `]]>`.
