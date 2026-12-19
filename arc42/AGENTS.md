# Agent instructions for `arc42/`

## Role of this directory

`arc42/` is the bird's-eye architecture view — for stakeholders, and for onboarding of people new to the project.
Keep it compact and strategic. Implementation detail belongs in `doc/`, skills, and the implementation repository — not here.

`index.adoc` is the book of the 12 chapters.

## Documentation structure

| Chapter | Note |
| --- | --- |
| 1. Introduction and Goals | Domain story, product goals, stakeholders |
| 2. Constraints | Hard limits on design and process |
| 3. Context and Scope | Business/technical context and system boundary |
| 4. Solution Strategy | System-wide, hard-to-reverse approaches |
| 5. Building Block View | Static decomposition (apps, libs) |
| 6. Runtime View | Important runtime scenarios |
| 7. Deployment View | Mapping to infrastructure |
| 8. Cross-cutting Concepts | Design ideas; link down to guides and skills |
| 9. Architecture Decisions | ADRs with options, consequences, concepts |
| 10. Quality Requirements | Quality goals (confirmed by ADRs) |
| 11. Risks and Debts | Risk and debt registers |
| 12. Glossary | Domain and architecture terms only |

## How a document is produced or updated

Prefer the glossary wording over synonyms.

Keep these distinct:

- **Goal** — what we want to achieve
- **Constraint** — what we must comply with
- **Solution strategy** — how we fundamentally intend to approach the solution
- **Architecture decision** — what we have committed to and why

Follow strict boundaries when changing anything under `arc42/`.
Apply changes only with the help of maintainer skills with prefix `arc42-` under `.agents/skills/`.
Ground rule is: Maintainer skills define the forward-looking tasks; this section owns the bans.

When mentioning a local path in titles and paragraphs, write it relative to the repository root. A directory path always ends with `/`, e.g. `arc42/`.

The **document linking chain** is the required general → specific path for inter-document references:

```text
Goal → ADR → Cross-Cutting Concept → Implementation Guides & Skills.
```

Do not split Implementation Guides & Skills into separate hops.

Record **risks** only in the risk register. Root cause of a risk is an **issue** (e.g. missing links on the document linking chain, stubs, “still missing”, work-in-progress).

Record **debts** only in the debt register. Root cause of a debt is a **gap** (e.g. inconsistencies between a solution strategy and the document linking chain).

### All chapters

- No implementation-level detail in arc42 chapters
- No links to `obsidian/` from arc42 chapters
- No links to `openspec/` from arc42 chapters
- No links to `plans/`
- No upward links, e.g ADR→goal
- No bidirectional links except in ADRs

### Chapter 1 — Introduction and Goals

- ADR `xref` allowed from `goals.adoc`
- No ADR `xref` from `introduction.adoc` or `stakeholder.adoc`
- No `doc/` implementation-guide links

### Chapter 2 — Constraints

- No ADR `xref`
- No `doc/` implementation-guide links

### Chapter 3 — Context and Scope

- No ADR `xref`
- No `doc/` implementation-guide links

### Chapter 4 — Solution Strategy

- No ADR `xref`
- No `doc/` implementation-guide links

### Chapter 5 — Building Block View

- No ADR `xref`
- No `doc/` implementation-guide links

### Chapter 6 — Runtime View

- No ADR `xref`
- No `doc/` implementation-guide links

### Chapter 7 — Deployment View

- No ADR `xref`
- No `doc/` implementation-guide links

### Chapter 8 — Cross-cutting Concepts

- No ADR `xref`
- Implementation guides: bullet list of guide **titles** only (no `xref`, no `link`, no `include`) or `None`
- Implementation skills: bullet list of skill **titles** only (no `xref`, no `link`, no `include`) or `None`

### Chapter 9 — Architecture Decisions

A Solution strategy provides direction for ADRs without locking every option.
Treat ADRs with Status `accepted` as given for this arc42 documentation.

- Do not delete an ADR; change its status instead
- Bi-directional ADR `xref` are allowed so each ADR can stay self-contained (sibling-relative paths under `09-architecture-decisions/`)
- ADR `xref` allowed from decision index and ADR bodies (from the book: `xref:09-architecture-decisions/NNNN-....adoc`)
- Cross-cutting concepts: bullet list of concept **titles** only (no `xref`, no `link`, no `include`) or `None`
- No `doc/` implementation-guide links from ADR bodies
- Do not duplicate ADR content as `obsidian/` notes
- `obsidian/` notes may link *to* ADRs; never the reverse

### Chapter 10 — Quality Requirements

- ADR `xref` allowed from `goals.adoc`
- No `doc/` implementation-guide links

### Chapter 11 — Risks and Debts

- Risks belong only here (risk register), not in other chapters
- Debts belong only here (debt register), not in other chapters
- ADR `xref` allowed from risks/debts when clarity needs it
- Do not create parallel risk/debt notes under `obsidian/`
- No `doc/` implementation-guide links

### Chapter 12 — Glossary

- No ADR `xref`
- No `doc/` implementation-guide links
- Definitions only (no process/linking/validation rules)
- No runtime or product internals; keep terms at bird's-eye architecture meaning
- Terms ordered alphabetically
