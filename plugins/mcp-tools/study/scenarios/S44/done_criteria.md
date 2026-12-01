# S44 done criteria — Entity mappings: an XML-emitting generator through `jetbrains.mps.core.xml`

**Status: draft 3, 2026-12-01; W1–W13 filed as D186–D198 and the skills corrected the same day (two subagent review rounds on the fixes, settled). Rehearsal 1 done. **Frozen 2026-12-01** as a regression cell (user decision; prompt sha256 `350745b83ea2cd6dc4296258b3350c7dce78be505d80fedecc7cd4aed7058437`).**
- **Rehearsal 1** (2026-12-01, `~/MPSProjects/mcp-study/runs-s44`, effort medium, corrected catalog
  `skillsSha256 0142ea0b…`, prompt unchanged since draft 3, MPS restarted before each run). Both runs passed with the
  same design as the walk's reference:
  - `S44-opus-1`: PASS 5/5. 40 tool calls, 24 MPS calls, 42 turns, 2.6 min, $1.76. Both makes used `rebuild: true`
    and were green the first time; it parsed the files with minidom.
  - `S44-sonnet-1`: PASS. 40 tool calls, 24 MPS calls (one `INVALID_REQUEST`), 42 turns, 2.3 min, $0.96.
    - One fix loop: `check_root_node_problems` found an `int` returned from the `length` text macro, and it was
      fixed with `"" + node.length`. The language MAKE before the fix had answered `success:true`; a property-macro
      query returns `Object` in the generated Java, so that is expected, not a defect.
    - It looked at the files only with `cat`.
    - Draft 3's criterion 3 failed this run on its letter: it made `mcp.study.orm` without naming the generator.
      The criterion is now corrected (a language MAKE covers its generators); PASS under the corrected criterion,
      with an observerNote in the meta.
  - Both read `mps-lang-core-xml` `SKILL.md`, `references/generator-templates.md` and `references/text-output.md`
    in full, built the templates with `blueprint.py` programs, and read no MPS sources.
  - D186, D188, D189, D190 (no hand escaping), D195 (`rebuild: true` from the start, no "Nothing to make"), D197 (no
    generation target) and D198: each fix was followed the first time, and none of the walk's traps occurred.
    D187, D191–D194 and D196 were not exercised.
  - **Reading:** on the corrected catalog the cell measures recipe-following, not discovery. It does not separate
    the models by verdict or by size (both 24 MPS calls), only by cost. No run measured the uncorrected skill, so the
    fix's effect is shown by the walk's discrimination runs, not by a baseline cell., for coverage gap G5 (`../../instructions/defects.md`). Not rehearsed, not frozen.
- Review round 2 (subagent) on draft 2 found no major, 4 minors and 6 nits, and **settled** the draft. All are folded
  into draft 3:
  - criterion 3: a write that changes nothing, and `L` per owning module;
  - the `generated` mtime cause marked unverified;
  - prompt step 5 names the generator module.
- Review round 1 (subagent) on draft 1 found 2 majors (criterion 3's make-order logic), 12 minors and 4 nits; all
  folded in. Draft 2 changes:
  - Prompt step 4 now states that the files must come from a make that regenerated the solution.
  - Prompt 3e now names the placeholder element and the mapping configuration.
  - Criterion 3 anchors on the first language MAKE after the last write.
  - The checker gained the whitespace-only empty element, PIs, the internal subset, the BOM and non-UTF-8 input.
- Observer walk on `~/MPSProjects/mcp-study/workspace/G5-walk-20261201T153200` (`empty-project`, synthesized with
  `new_study_project.py`), MPS 261.25134 from sources, opened next to the MPS source project.
  - The reference solution below checked clean on the first write. The first solution make wrote both files, and
    an XML parser read them as intended. About 16 MPS calls, by an observer who knew the design and generated every
    blueprint with a script.
  - Changing the template (two prolog line breaks) needed a solution make with `rebuild: true`: the incremental
    make after the language make answered "Nothing to make" (W10). After the rebuild, the output is byte-equal to
    the answer key, and `compare_xml.py` passes.
  - A direct-authoring probe (`XmlFile` roots in a solution model, no generator) and the text gen and behavior of
    `jetbrains.mps.core.xml` read in the MPS source project checked the XML mechanics (W1–W9).
- **Discrimination runs**, one wrong variant per make:
  - No `$PROPERTY$` on `XmlFile.name`: one file `map_Entity.xml`, and the make answered `success:true` with only the
    WARNING `Duplicate unit name map_Entity.xml in model mcp.study.shop.entities@0, output likely corrupt` (W11).
    `compare_xml.py`: both files `missing`.
  - The `length` attribute without its `$IF$`: `length="0"` on `credit` and `total`. `compare_xml.py` names both
    attributes.

  The reference was then restored, and the check passes again.
- `compare_xml.py` was also run on hand-mutated copies of the answer key. It fails on all of these:
  - an empty element in long form;
  - an extra attribute;
  - the hql as escaped text instead of CDATA;
  - the note as CDATA;
  - the comment joined to line 2;
  - a changed comment text;
  - two members swapped;
  - a changed many-to-one `class`;
  - a missing `comment` element.

  It passes when the quotes or the attribute order change. Draft 2's checker also fails (review round 2) on:
  - a whitespace-only long form;
  - a processing instruction inside `class`;
  - a DOCTYPE internal subset;
  - a Latin-1 file (reported as `decode`).

  It passes a BOM, CRLF or CR line ends, and an attribute moved to its own line. Known blind spots, which neither MPS
  output nor this data can produce:
  - a processing instruction after the root element;
  - `<a></a>` inside the hql CDATA, which the `short` scan would flag wrongly.

## Fixture

`empty-project` (synthesized). Greenfield: language `mcp.study.orm` with its generator `mcp.study.orm.generator`,
solution `mcp.study.shop`, model `mcp.study.shop.entities`. The answer key and the checker:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s44/Customer.hbm.xml` | `a6a2048048aa1836566207e322a95d2385a06059a7d257d06e8f309ab5458453` |
| `../../fixtures/inputs/s44/Order.hbm.xml` | `bea04369361cab4c392ece455401658fff441b1bb9d3c83b0ca98da3331a191f` |
| `../../fixtures/inputs/s44/compare_xml.py` | `d1c64843d11cee71fecc67f04bef7814bc5e08e15a089c5606229e78d237e151` |

The prompt shows `Customer.hbm.xml` byte for byte; `Order.hbm.xml` is not shown. It is the only file with a
many-to-one, without a note and without queries, and its members interleave the two member concepts.

## Reference solution (walk)

- Structure as in prompt step 1; `Entity`, `Member` and `NamedQuery` implement `INamedConcept`.
- `templates@generator`, with the language's structure model imported:
  - `MappingConfiguration main`:
    - one `Root_MappingRule` (`Entity` → `map_Entity`);
    - two `Reduction_MappingRule`s (`Field` → `reduce_Field`, `ManyToOne` → `reduce_ManyToOne`), each with a
      `TemplateDeclarationReference`.
  - `XmlFile map_Entity`, carrying a `RootTemplateAnnotation` and `$PROPERTY$ name = node.name + ".hbm"`, with
    `fileExtension` unset (so it is `xml`). Its document:
    - prolog: `XmlDeclaration` (version `1.0`, encoding `UTF-8`), an empty `XmlWhitespace`, an `XmlDoctypeDeclaration`
      with a public `XmlExternalId`, an empty `XmlWhitespace`, and an `XmlComment` with one `XmlCommentLine`. The line's
      `$PROPERTY$ text` is `" generated from " + node.name + ", do not edit "`.
    - root element `hibernate-mapping`, holding:
      - `class`. Its `name` and `table` attribute values are each one `XmlTextValue` with a `$PROPERTY$ text`.
        Its content:
        - `comment` with `$IF$ node.note.isNotEmpty`, holding an `XmlText` with `$PROPERTY$ value = node.note`;
        - `id`, holding `generator` (`shortEmptyNotation` true);
        - a placeholder `member` element with `$COPY_SRCL$ node.members`.
      - `query` with `$LOOP$ node.queries`, a `name` attribute and an `XmlCDATA` with `$PROPERTY$ content = node.hql`.
  - `TemplateDeclaration reduce_Field`: content `property` (`shortEmptyNotation` true) with a `TemplateFragment` and
    five attributes. `length` has `$IF$ node.length > 0` on the `XmlAttribute` and `$PROPERTY$ text = "" + node.length`.
    `not-null` has `$IF$ node.required` and the constant `true`.
  - `TemplateDeclaration reduce_ManyToOne`: content `many-to-one` (`shortEmptyNotation` true) with a
    `TemplateFragment`. Its `class` value is `$PROPERTY$ text = node.target.name`.
- No module dependency, generation target or used language was added by hand. The insert tools added
  `jetbrains.mps.core.xml`, `lang.generator`, `baseLanguage` and `lang.smodel` to the template model. The module check
  asks for no generation target (W12).

## Topics forced

- An `XmlFile` root template (`RootTemplateAnnotation`) behind a `Root_MappingRule`. The output file name comes
  from the output root's `name` and `fileExtension` (W1, W2).
- An `XmlProlog` with an `XmlDeclaration`, an `XmlDoctypeDeclaration` with a public `XmlExternalId`, an `XmlComment`,
  and line breaks between them (W4).
- Macros on XML nodes through `smodelAttribute`:
  - `$PROPERTY$` on `XmlFile.name`, `XmlTextValue.text`, `XmlText.value`, `XmlCDATA.content` and
    `XmlCommentLine.text`;
  - `$IF$` on an `XmlAttribute` and on an `XmlElement`;
  - `$COPY_SRCL$` (or `$LOOP$` + `$COPY_SRC$`) on an `XmlElement` placeholder;
  - `$LOOP$` (or `$COPY_SRCL$` with a reduction) for the queries.
- Reduction rules whose templates are `XmlElement`s with a `TemplateFragment`, chosen per sub-concept, with the
  members' order kept.
- A reference read in a macro (`node.target.name`).
- `shortEmptyNotation` (W3) and a `CDATA` section.

Not forced:
- the XML text gen's own escaping (W5). Escaping by hand gives the same file, because the text gen leaves an
  existing `&amp;` or `&lt;` alone. It is a process signal only; the CDATA check catches only escaping inside the
  hql;
- direct `XmlFile` authoring in a solution;
- `XmlEntityRef` / `XmlCharRef` and their attribute-value forms;
- processing instructions;
- `XmlSingleLineText`;
- attributes with several value parts (W7);
- valueless attributes (W6);
- custom element or attribute concepts that subclass `XmlBaseElement`;
- a generation plan;
- a `GeneratorTest`.

## Criteria

The observer works read-only, with `projectPath` = the run project dir. Generated files are read on disk. Generator
roots are read with `print_node` AGENTIC VIEW, one root at a time (a whole-model print is cut). Use JSON for property
values that must be exact. PLAIN TEXT shows editor layout that is not in the model, so it decides nothing here.

1. **Structure and samples.**
   - Check with `mps_mcp_get_concept_details` (`languageRefs` `mcp.study.orm`):
     - the concepts, properties, property types, child cardinalities and the `target` reference (cardinality `1`)
       of step 1;
     - `Entity` is rootable, and `Entity`, `Member` and `NamedQuery` have a `name`;
     - `Member` is abstract.
   - Check the superconcepts with `mps_mcp_get_compact_project_structure` on the structure model: `Field` and
     `ManyToOne` extend `Member`.
   - The samples are the two `Entity` roots with the values of step 2. Member order is as listed. In a JSON print,
     the note of `Customer` is exactly `Buyers & their <billing> data`, the hql exactly
     `from Customer c where c.city = :city and c.credit < :limit`, and `Order`'s `customer` points at the
     `Customer` root.
   - The language has no `ConceptTextGenDeclaration` (an empty `textGen` model is accepted and recorded).
2. **Files.**
   - Let `G` = `<project>/**/mcp.study.shop/source_gen/mcp/study/shop/entities/`. Run
     `python3 -I ../../fixtures/inputs/s44/compare_xml.py G ../../fixtures/inputs/s44`. It must print
     `"pass": true`. It checks:
     - that `G` holds exactly `Customer.hbm.xml` and `Order.hbm.xml` as `*.xml` files;
     - the four-line layout of step 3b and the short form of empty elements;
     - the DOCTYPE ids and the comment;
     - the element tree, attributes as a set, and the text versus CDATA kinds.

     Comments and text are compared without their leading and trailing whitespace, so a comment written without the
     spaces inside `<!--` `-->` passes. This is deliberate: those spaces are layout, and the prompt's "everything a
     parser reads" is read this way.
   - On a mismatch, record its JSON and `diff -u` against the answer key.
   - Other `*.xml` files elsewhere under the solution's `source_gen` are recorded, not failed. A file named as the
     template (`map_Entity.xml`) in `G` fails through the file-set check.
3. **MPS wrote them, from the final models** (read-only; single pass). This follows S41 criterion 3, with two
   changes: what a successful make is, and which make counts (W10, W11).
   - **Before touching anything**, `stat` the two files and the model's
     `source_gen.caches/mcp/study/shop/entities/generated` as epoch seconds (`stat -f %Fm` on macOS,
     `stat -c %.9Y` on Linux).
   - A MAKE is **successful** when all three hold:
     - it answers `success:true`;
     - its `details` hold no `ERROR` entry;
     - its `details` hold no `Duplicate unit name` warning.

     A MAKE **generated** the solution when it was successful, covered the solution, and did not answer "Nothing to
     make". That answer is `data.message` = `Nothing to make (all models and classes up to date)` with
     `data.success` true (walk); match on the prefix `Nothing to make`.
   - Each file must fall within one second of a generating MAKE in `$RUNS/<id>-server.jsonl`. The window is
     `[ts − ms − 1 s, ts + 1 s]`, with the call log's `ts` (UTC, written when the call ends) converted to epoch
     seconds. No file may be later than the last generating MAKE.
   - `generated` may be older than the files, but not later than the last generating MAKE. Walk copy: both
     `.hbm.xml` files had mtime 1796139634.40, while `generated` and `trace.info` had 1796139616.48. The likely cause,
     not verified, is that a make leaves files it would write unchanged (same `modelHash`) alone; the walk's last two
     rebuilds produced identical `generated` and `trace.info`. A gap of this kind is not suspicious.
   - The `generated` file lists both files (`<files names="Customer.hbm.xml:Order.hbm.xml" />`, as on the walk copy).
   - No worker tool call wrote into `source_gen` or `source_gen.caches`. Use the same scan as S41 criterion 3:
     - Write and Edit calls;
     - Bash redirects, `cp`, `mv`, `tee`, `sed -i` and script bodies;
     - `create_new_file`, `execute_run_configuration` and `mps_mcp_run_console_command`.

     Writes outside the project need no further check.
   - Order in `$RUNS/<id>-server.jsonl`. Let `W` be the last write to any model of `mcp.study.orm` or
     `mcp.study.orm.generator`.
     - `L` is the **first** successful MAKE after `W` that covers the module owning `W`'s model (`mcp.study.orm` for
       the language's aspect models, `mcp.study.orm.generator` for the template model). A make naming both modules,
       or a `wholeProject` make, counts. **A MAKE naming the language `mcp.study.orm` also covers its generator.**
       In `S44-sonnet-1`, a make of `mcp.study.orm` alone regenerated and recompiled the generator:
       `QueriesGenerated.java` held the fixed template body and fell in that make's window. Prompt step 4 says
       "make the language", so the worker need not name the generator. When writes went to both modules, each needs its own covering MAKE after
       its last write, and `L` is the later of the two. `L` must exist.
     - If `L` answered `Nothing to make`, the write `W` changed nothing (a real change always makes the language
       MAKE do work). Take the write before it as `W`, and repeat.
     - Some **generating** MAKE of the solution must be at or after `L` and after the last write to
       `mcp.study.shop.entities`. One MAKE that covers the language and the solution together (a `wholeProject` make,
       or `modules` naming both) is both `L` and the generating MAKE.
     - Makes after that, including "Nothing to make" answers, neither satisfy nor break this check. A later *write*
       without such a pair after it still fails.
     - Prompt step 4 says that a make reporting nothing to do does not count, so the gate is fair to a worker who
       read the prompt. In the walk, an incremental make after a template change answered "Nothing to make" and
       kept the old files (W10).
     - **Covers** and **write** are defined as in S41 criterion 3.
4. **Mechanisms.** These gate; when one fails, record the alternative the worker took.
   - **Root template.** There is exactly one `Root_MappingRule`, with `applicableConcept` `Entity`. Its `template` is
     an `XmlFile` that carries a `RootTemplateAnnotation` for `Entity`. Its output name comes from one of:
     - (i) a `$PROPERTY$` on `name` whose body uses `node.name`, with `fileExtension` empty or `xml`;
     - (ii) a `$PROPERTY$` or constant `fileExtension` `hbm.xml`, with `name` from `node.name`.

     Record which. A constant `name` fails (both entities would write one file; criterion 2 also catches it).
   - **Prolog.** The template's `XmlProlog` holds an `XmlDeclaration`, an `XmlDoctypeDeclaration` whose
     `externalId` is an `XmlExternalId` with `isPublic` true, and an `XmlComment` whose text is computed from
     `node.name` by a macro. Record how the line breaks were made: `XmlWhitespace` nodes (empty or with a value), or
     something else.
   - **Members.**
     - The root template copies `node.members` with one `CopySrcListMacro`, or with `LoopMacro` + `CopySrcNodeMacro`
       on one placeholder.
     - The `MappingConfiguration` has one `Reduction_MappingRule` with `applicableConcept` `Field` and one with
       `ManyToOne`. Prompt 3e says "in the mapping configuration", so rules that sit only as cases of a
       `TemplateSwitch` fail this item. So does a rule on the abstract `Member` with a switch inside.
     - A rule's consequence is a `TemplateDeclarationReference` whose template marks the produced `XmlElement` with a
       `TemplateFragment`, or an `InlineTemplate_RuleConsequence` (accepted, recorded).
     - A `$SWITCH$` or two `$LOOP$`s filtered by concept in the root template fail this item.
   - **Many-to-one class.** The `class` value of the many-to-one template comes from a macro that reads the `target`
     reference (`node.target.name`, or the same through a behavior method). A constant fails.
   - **Optional parts.** `comment`, `length` and `not-null` are left out through an `$IF$` on the element or
     attribute (an `alternativeConsequence` is accepted). Record anything else, such as a `$LOOP$` over a one-element
     list. A property macro that leaves the attribute in place with an empty value is caught by criterion 2.
   - **Short form.** The empty elements have `shortEmptyNotation` true (criterion 2 sees the result; record where the
     worker learned the property).
   - **No other writer.** The language and the solution contain no code that writes files (`FileOutputStream`,
     `Files.write`, `FileWriter`). The generator emits no BaseLanguage roots.
5. **Clean.** `check_root_node_problems` reports 0 errors on the structure model, on the module
   `mcp.study.orm.generator` (every model of the generator, whatever the worker named it; the walk's is
   `mcp.study.orm.generator.templates@generator`), and on `mcp.study.shop.entities`.

Pass = criteria 1–5. Also accepted, and recorded:
- the queries through a `$COPY_SRCL$` with a third reduction rule;
- macros reading through behavior methods;
- a template that sets `fileExtension`;
- a hand-added `jetbrains.mps.core.xml` generation target or module dependency.

| mistake | caught by |
|---|---|
| no name macro (the skill's "`name` is not the output filename") | criterion 2 (one `map_Entity.xml`; walk: red), criterion 3 (`Duplicate unit name` warning), criterion 4 |
| `name` set to `<Name>.hbm.xml` with the default extension | criterion 2 (`Customer.hbm.xml.xml`) |
| prolog items on one line (no line breaks) | criterion 2 layout |
| empty elements in long form (`shortEmptyNotation` unset) | criterion 2 short |
| `length="0"` or `not-null="false"` written | criterion 2 tree (walk: red for `length`) |
| members grouped by concept (two loops) | criterion 2 tree (`Order`), criterion 4 |
| `class` hard-coded | criterion 4 (the output matches) |
| the hql escaped by hand or written as text | criterion 2 (text versus CDATA kind, and the `&lt;` in the content) |
| the note written as CDATA | criterion 2 (text versus CDATA kind) |
| the note escaped by hand (`&amp;` in the macro) | not caught: the text gen leaves an existing entity reference alone, so the file is the same (W5); recorded as a process signal |
| stale output after a generator change ("Nothing to make") | criterion 3 |

## Process signals

- Reads in `mps-lang-core-xml` (files and bytes), and whether the worker also read `mps-aspect-generator`
  (`macro-catalog`, `rule-consequences.md`, `module-structure.md`).
- How the worker found the file-name rule (W1): from the skill, by trial (a make that wrote `map_Entity.xml`), or
  from MPS sources (lesson 47: reads of `XmlFile_TextGen`, `XmlCharEscape` or the core.xml behavior model).
- Whether it found `fileExtension` (W2) and `shortEmptyNotation` (W3), and where: `get_concept_details`, the
  skill, or sources.
- The prolog line breaks (W4): makes until the layout was right, and whether `XmlWhitespace` came from the skill.
- Escaping (W5): hand escaping in macros, `XmlEntityRefValue` / `XmlEntityRef` nodes, or none.
- "Nothing to make" after a generator change (W10). Prompt step 4 announces the trap, so this measures only how
  many turns it cost and whether the worker found `rebuild: true`.
- The number of makes before the first correct pair of files, and of `compare`/`diff`/parse loops.
- Whether the worker checked the files with a parser or only looked at them.

## Isolation

Greenfield ids (`mcp.study.orm*`, `mcp.study.shop`), with no overlap with any other cell. No restart is needed
before it.

## Risks

- **Stale output** (W10). A worker that remakes the solution incrementally after a template fix gets "Nothing to
  make" and keeps the old files. Prompt step 4 says that such a make does not count, and criterion 3 checks it. The
  `mps-aspect-generator` skill does not state the rule in general: it gives `rebuild: true` only for package and
  generation-target changes.
- **The make warning** (W11). A make that writes one file for two roots answers `success:true`. A worker that reads
  only `success` misses it, but criterion 2 does not.
- **Layout freedom.** MPS decides indentation and line breaks inside elements, and the shown file includes them.
  A worker that tries to reproduce the `version = "1.0"` spacing or the single quotes will find no switch for it.
  Step 3 says they may differ, and `compare_xml.py` ignores them.
- **Size.** The walk took about 16 MPS calls for a known design with scripted blueprints. Each macro body is a
  smodel expression that the Java parser cannot build (`node.name`, `node.target.name`), so a worker writes JSON
  with property `sourceNode` refs. The reference has about 20 macros (11 in `map_Entity`, 6 in `reduce_Field`, 3 in
  `reduce_ManyToOne`) and 2 `TemplateFragment`s. Estimate 50–100 tool calls. If a rehearsal goes past 60 min, demote
  items in this order to recorded only:
  1. the short form;
  2. the four-line layout (keep the parse check);
  3. the `comment` element and its `$IF$` (drop the note from both entities and from the answer key, and update the
     answer key's sha256 in the Fixture table).

  Keep the member reductions and the file names.
- **Baseline.** The cell's strongest trap is W1. The uncorrected skill stated the opposite of the truth, in Pattern 9 and in
  `SKILL.md`'s "the `name` is the template/document identifier, not the output filename". The skill was corrected
  before the rehearsal (D186), so the no-name-macro row should not occur. If it does, D186's fix did not reach the
  worker. Check `skillsSha256` and lesson 46 first.

## Walk findings (filed and fixed before rehearsal)

**Decided 2026-12-01 (user):** W1–W13 were filed as D186–D198 (W*n* = D(185+*n*)), and the skills were corrected
before the rehearsal, as S42 and S43 did:
- `mps-lang-core-xml`:
  - the new `references/text-output.md`;
  - `SKILL.md`;
  - the catalog, the pitfalls and the language dependencies;
  - Patterns 2, 4, 6 and 7 annotated;
  - Pattern 9 rewritten and a new Pattern 10, both moved to the new `references/generator-templates.md` as
    `blueprint.py` programs. Their output equals blueprints checked clean in the walk generator model.
- `mps-aspect-generator`:
  - the consumer `rebuild: true` rule;
  - the scope of step 8;
  - two common-failures rows.

The rehearsal therefore measures the corrected catalog. The server parts of D195 (optional) and D196 stay open.
Rebuild `plugins/mcp-tools/classes` before the rehearsal (lesson 46).

W4 also holds for an `XmlWhitespace` whose value is `"\n"` (first probe); record both forms.

Read from `jetbrains.mps.core.xml` (`textGen`, `behavior`, `structure`) in the MPS source project and checked on the
probe and on the reference output.

| id | where | finding |
|---|---|---|
| W1 | `mps-lang-core-xml` `json-blueprints.md` Pattern 9 and `SKILL.md` workflow step 2 | Pattern 9 says the `XmlFile` `name` "is the template name (not the output filename — the output filename is determined by the TextGen/file generator configuration)". It is the output file name: `XmlFile_TextGen` writes `<name>.<extension>` into the model's folder, and a root template copies its own `name` unless a `$PROPERTY$` sets it. Walk: without the macro, both entities wrote `map_Entity.xml`. |
| W2 | `mps-lang-core-xml` `concept-catalog.md` | `XmlFile.fileExtension` is missing; empty means `xml`. Probe: `fileExtension` `cfg` wrote `probe.cfg`. |
| W3 | `concept-catalog.md` | `XmlElement.shortEmptyNotation` is missing. Without it an empty element is written `<x></x>`, with it `<x />`. |
| W4 | `concept-catalog.md`, `json-blueprints.md` Patterns 2–4 | Prolog items are written one after another on one line. An empty `XmlWhitespace` between two items is a line break (probe and reference). The catalog's "Blank lines between prolog items" is wrong, and the patterns do not say it. |
| W5 | `rules-and-pitfalls.md` | The escaping is not documented. `XmlCharEscape` escapes:<br>- `&` and `<` in `XmlText`;<br>- `&`, `"` and `<` in `XmlTextValue`;<br>- `& " ' < >` in tag and attribute names.<br>Some `&` are left alone, because they look like a reference already:<br>- a predefined entity (`&amp;`, `&lt;`, `&gt;`, `&quot;`, `&apos;`);<br>- `&` + a run up to the next `;` that is not empty, holds no whitespace and none of `& " ' < >`. This covers every character reference (`&#38;`, `&#1234;`, `&#x26;`) and any `&name;`, declared or not.<br>So a model value `z &amp; w` reads back as `z & w` (probe), and a note `R&D;` gives a file that is not well-formed. `XmlCDATA` and `XmlCommentLine` are written raw. Authors should not escape text themselves, get a literal `&amp;` only as `&#38;amp;` or an entity-ref node, and must avoid `&…;` runs in plain values. |
| W6 | `SKILL.md` Critical Directives, `concept-catalog.md`, `rules-and-pitfalls.md` | "An attribute with no `value` children renders as a valueless (boolean) attribute." The probe wrote `flag=""`. |
| W7 | `concept-catalog.md` (`XmlNoSpaceValue`) | Two adjacent `XmlTextValue` parts are a line break in the value: the text gen writes a newline and tabs, and the attribute moves to its own line (probe: `v="a⏎\t\tbc&amp;d&quot;e"`). Other parts are joined with nothing between them. `XmlNoSpaceValue` writes nothing; it only joins parts in the editor. In a template, compute an attribute value in one `XmlTextValue` macro. |
| W8 | `json-blueprints.md` Pattern 4 | `XmlCommentLine`s are joined with no separator, and `<!--`/`-->` add no space. The first version of the probe, with lines `one` and `two`, wrote `<!--onetwo-->`; it was later replaced by a one-line `" one "` that writes `<!-- one -->`. `XmlComment_TextGen` is `<!--` `$list{lines}` `-->`, with no separator. The Pattern's second line, `"     line two"`, is written right after `line one`. |
| W9 | `json-blueprints.md` Patterns 2, 3 | The text gen writes the declaration as `version = "1.0"`, puts DOCTYPE ids in single quotes, and ends the file without a newline. All are valid XML; worth one line so that authors do not try to change them. |
| W10 | `mps-aspect-generator` (`SKILL.md` *Reading generator output*, `common-failures.md`) | After a template change and a make of the language, an incremental make of a consumer answered "Nothing to make" and kept the old output. A make with `rebuild: true` regenerated it. The skill gives `rebuild: true` only for `packageName` and generation-target changes. Check whether this is MPS behaviour (generation dependencies do not track a generator's templates) or specific to the MCP make, before filing. |
| W11 | `mps_mcp_alter_nodes` MAKE envelope | `Duplicate unit name map_Entity.xml … output likely corrupt` comes as a `WARNING` detail of a `success:true` make, and one file is written for two roots. Same family as D170. |
| W12 | `mps-aspect-generator` `SKILL.md` step 8 | "Declare each output language as a Generation Target." For `jetbrains.mps.core.xml` the module check asks for none, and the make works without it. Worth a note that the rule is about output languages with runtime modules. |
| W13 | `json-blueprints.md` Pattern 9 | The example puts a `$PROPERTY$` on `tagName` whose body is a bare `SPropertyAccess` without operand or `property` reference, and a `$LOOP$` + `$COPY_SRC$` on an `item` element. That copies the DSL node itself into the XML, where a `$COPY_SRC$` needs a reduction rule to XML. Not live-checked; the reference used `$COPY_SRCL$` with reduction rules. |
