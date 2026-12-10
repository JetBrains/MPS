You are working in the current folder, which contains a JetBrains MPS project with four languages:
`mcp.study.venues`, `mcp.study.venues.outdoor`, `mcp.study.venues.festival` and `mcp.study.signage`.
MPS is running with the MCP server enabled and this project open. Follow CLAUDE.md and the MPS skills.

Task: answer five questions about how these languages and their concepts inherit from each other, as MPS
itself sees them. Write the answers to `ANSWERS.md` in the current folder, one `## Q<n>` section per
question, each with the answer and the evidence it rests on.

1. Q1: Which languages does `mcp.study.venues.festival` extend, directly or through other languages?
2. Q2: Which concepts does the language structure allow as children in the `spaces` of a `Festival`,
   and which in its `lighting`?
3. Q3: Does a `Camp` fit where an `ICapacity` is required? If it does, through which chain of
   super-concepts and interfaces?
4. Q4: Which interface concepts does `Camp` implement, directly or inherited? For each of the
   properties `seats`, `rainPlan`, `watts` and `poles` of a `Camp`, which concept or interface
   declares it?
5. Q5: Does every one of the four languages declare all the language extensions its concepts need?
   For each extension that is missing, name the language, the language it should extend, the concept
   that needs it, and whether MPS reports it as an error or as a warning.

Done when: `ANSWERS.md` answers all five questions.

Do not modify any MPS model or module. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
