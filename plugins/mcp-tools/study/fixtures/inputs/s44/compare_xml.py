#!/usr/bin/env python3
"""S44 output check: compares the worker's generated Hibernate mapping files with the answer key.

usage: compare_xml.py <generated-dir> <answer-dir>

<generated-dir> is the model's output folder, `**/mcp.study.shop/source_gen/mcp/study/shop/entities/`.
<answer-dir> holds the answer key (`Customer.hbm.xml`, `Order.hbm.xml`, next to this script).

Checks, per answer-key file:
  files    the generated dir holds exactly the answer key's `*.xml` names (`trace.info` and non-xml files ignored)
  layout   line 1 is the XML declaration (version 1.0, encoding UTF-8, any spacing and quotes), line 2 starts with
           `<!DOCTYPE`, line 3 is the comment, line 4 starts with `<hibernate-mapping`
  short    no element without content is written as `<x ...></x>` (whitespace between the tags counts as no content)
  doctype  name, public id, system id and internal subset
  comments the comments before the root element; leading and trailing spaces are stripped, so
           `<!--generated ...-->` and `<!-- generated ... -->` are equal
  tree     the element tree: tag, attributes as a set (order free), child elements in order; adjacent text nodes
           joined and stripped (whitespace-only text ignored); a CDATA section must be a CDATA section with the
           same content, and text must not be CDATA; comments and processing instructions inside elements count
           as children
A UTF-8 BOM is ignored; a file that is not UTF-8 is reported as a `decode` problem.
Byte layout inside `hibernate-mapping` (indentation, line breaks, attribute order, quotes) is not checked.

Prints one JSON object {"pass": bool, "files": {...}} and exits 0 on pass, 1 on a mismatch, 2 on usage errors.
Python 3 stdlib only; run with `python3 -I`.
"""
import json
import os
import re
import sys
from xml.dom import minidom
from xml.parsers.expat import ExpatError

DECL = re.compile(r"""^<\?xml\s+version\s*=\s*(["'])1\.0\1\s+encoding\s*=\s*(["'])UTF-8\2\s*\?>$""")
LONG_EMPTY = re.compile(r"<([A-Za-z_][\w.:-]*)(\s[^<>]*)?>\s*</\1\s*>")


def canon(el):
    """("el", tag, attrs, children) with text runs joined and stripped; leaves are (kind, data)."""
    attrs = tuple(sorted((a.name, a.value) for a in el.attributes.values()))
    out, run = [], []

    def flush():
        s = "".join(run).strip()
        if s:
            out.append(("text", s))
        run.clear()

    for c in el.childNodes:
        if c.nodeType == c.TEXT_NODE:
            run.append(c.data)
            continue
        flush()
        if c.nodeType == c.ELEMENT_NODE:
            out.append(canon(c))
        elif c.nodeType == c.CDATA_SECTION_NODE:
            out.append(("cdata", c.data))
        elif c.nodeType == c.COMMENT_NODE:
            out.append(("comment", c.data.strip()))
        elif c.nodeType == c.PROCESSING_INSTRUCTION_NODE:
            out.append(("pi", c.target + " " + c.data))
    flush()
    return ("el", el.tagName, attrs, tuple(out))


def first_diff(a, b, path):
    if a == b:
        return None
    if a[0] != "el" or b[0] != "el" or a[1] != b[1]:
        return "%s: expected %r, got %r" % (path, a, b)
    here = "%s/%s" % (path, a[1])
    if a[2] != b[2]:
        return "%s: attributes expected %s, got %s" % (here, dict(a[2]), dict(b[2]))
    for i, (x, y) in enumerate(zip(a[3], b[3])):
        d = first_diff(x, y, "%s[%d]" % (here, i))
        if d:
            return d
    return "%s: %d children expected, got %d (%r)" % (here, len(a[3]), len(b[3]),
                                                    [c[1] if c[0] == "el" else c[0] for c in b[3]])


def prolog(doc):
    return [c.data.strip() for c in doc.childNodes if c.nodeType == c.COMMENT_NODE]


def check(gen_path, key_path):
    problems = []
    try:
        raw = open(gen_path, encoding="utf-8-sig").read()
    except UnicodeDecodeError as e:
        return ["decode: not UTF-8: %s" % e]
    lines = raw.split("\n")
    if not lines or not DECL.match(lines[0].strip()):
        problems.append("layout: line 1 is not the XML declaration: %r" % (lines[0] if lines else ""))
    for no, prefix in ((2, "<!DOCTYPE"), (3, "<!--"), (4, "<hibernate-mapping")):
        if len(lines) < no or not lines[no - 1].lstrip().startswith(prefix):
            problems.append("layout: line %d does not start with %s: %r"
                            % (no, prefix, lines[no - 1] if len(lines) >= no else None))
    if len(lines) >= 3 and not lines[2].rstrip().endswith("-->"):
        problems.append("layout: line 3 is not one whole comment: %r" % lines[2])
    m = LONG_EMPTY.search(raw)
    if m:
        problems.append("short: empty element in long form: %r" % m.group(0))
    try:
        got = minidom.parseString(raw.encode("utf-8"))
    except ExpatError as e:
        problems.append("parse: %s" % e)
        return problems
    want = minidom.parse(key_path)
    for attr in ("name", "publicId", "systemId", "internalSubset"):
        a = getattr(want.doctype, attr) if want.doctype else None
        b = getattr(got.doctype, attr) if got.doctype else None
        if a != b:
            problems.append("doctype: %s expected %r, got %r" % (attr, a, b))
    if prolog(want) != prolog(got):
        problems.append("comments: expected %r, got %r" % (prolog(want), prolog(got)))
    d = first_diff(canon(want.documentElement), canon(got.documentElement), "")
    if d:
        problems.append("tree: " + d)
    return problems


def main(argv):
    if len(argv) != 3 or not os.path.isdir(argv[1]) or not os.path.isdir(argv[2]):
        sys.stderr.write(__doc__)
        return 2
    gen_dir, key_dir = argv[1], argv[2]
    key = sorted(f for f in os.listdir(key_dir) if f.endswith(".xml"))
    gen = sorted(f for f in os.listdir(gen_dir) if f.endswith(".xml"))
    result = {"pass": True, "files": {}}
    if gen != key:
        result["pass"] = False
        result["fileSet"] = {"expected": key, "got": gen}
    for f in key:
        p = os.path.join(gen_dir, f)
        if not os.path.isfile(p):
            result["files"][f] = ["missing"]
            result["pass"] = False
            continue
        problems = check(p, os.path.join(key_dir, f))
        result["files"][f] = problems or "ok"
        if problems:
            result["pass"] = False
    print(json.dumps(result, indent=1))
    return 0 if result["pass"] else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
