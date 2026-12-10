# `extendedLanguages` vs. `usedLanguages`

- **`extendedLanguages`** — your language *inherits* from another language. Your concepts may subclass the other language's concepts; your editor may override theirs. Required (directly or through another extended language) for a super-concept from that language, and wanted for an implemented interface from it; see `mps-language-inheritance` (Critical Directives). Use sparingly.
- **`usedLanguages`** — your language *depends on* another language's concepts as peers (composition). Used by most real languages (e.g. a DSL that embeds BaseLanguage expressions).
- **Module dependency** (`dependencies`, scope `Default`) — what a child or reference whose target concept is in another language needs, with that language's structure model imported; not an extension and not a used language.
