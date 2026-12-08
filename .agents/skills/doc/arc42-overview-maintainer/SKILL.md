---
name: arc42-overview-maintainer
description: 'Update an arc42 chapter, keeping it at bird''s-eye level; use for prompts like "Update arc42 chapter ... for ..." or "Reflect this architectural change in arc42" or "Add a architectural decision about ..." or "Add a architectural risk about ..." or "Add a architectural debt about ...".'
---

## Task preconditions

You MUST NOT generate a chapter edit if even one of the preconditions is not met.

### Identify target chapter

Extract the chapter number/title from the request.
Check that `arc42/{NN}-{title}/` exists among the 12 standard chapter folders.
Replace placeholder `{NN}-{title}` with the matched folder name.
Edit the appropriate file(s) inside that folder (see chapter-specific format rules below).
If `arc42/index.adoc` must list a newly added file, add its `include::` there as well.

## Task steps

See `arc42/AGENTS.md` on how a document is produced or updated.

### Apply the removal test before adding anything

For each candidate sentence: would removing it change a stakeholder's understanding of the architecture, or an architect's fundamental implementation choice?
If not, it belongs in `obsidian/` instead — write it there (via `obsidian-maintainer`) and do not inline it in the chapter.

### Classify the statement before editing

Classify by semantics, origin, and commitment — not by wording or abstraction level:

1. Desired outcome or property → **Goal** (chapter 1 or 10)
2. Restriction imposed outside this decision scope → **Constraint** (chapter 2)
3. Intended solution direction without locking one alternative → **Solution strategy** (chapter 4)
4. Deliberate commitment inside this decision scope → **ADR** (chapter 9 via `arc42-adr-maintainer`)

Watch these swaps:

- **Goal vs strategy** — outcome (“what”) vs approach (“how we intend”)
- **Constraint vs ADR** — externally imposed vs internally chosen
- **Strategy vs ADR** — directional intention vs binding option pick

Watch these relations:

- **Cross-cutting concept** — shared design idea that evidences an ADR. 
*What design idea do implementers share?*
- **Implementation guides & skills** — how-tos and the playbooks that apply them. 
*How do we implement that idea, and how does an agent apply it?*

If the request mixes roles, split into separate elements before editing.
If origin or bindingness is unclear, ask; do not invent mandates, decision history, or alternatives.
If the classified target is not the chapter the user named, say so and edit (or hand off) the correct artifact.

### Edit the chapter

Keep the chapter's existing content boundary — each of the 12 standard arc42 chapters is scoped to one facet (introduction/goals, constraints, context and scope, solution strategy, building blocks, runtime view, deployment view, cross-cutting concepts, architecture decisions, quality requirements, risks and debt, glossary) and stays within it.
Add or update only what's architecturally significant.

### Link general → specific

Follow the **document linking chain** defined in `arc42/AGENTS.md`.

Linking rules:

1. Product goal → ADR (at least one or more) — mandatory confirmation
2. Quality goal → ADR (at least one or more) — mandatory confirmation
3. ADR → cross-cutting concept (at least one or more) — via `arc42-adr-maintainer`
4. Cross-cutting concept → implementation guides & skills — via chapter 8 format rules

Solution strategy sits beside the document linking chain as high-level additional information and a **cross-check** of direction — not as an xref.

### Cross-check solution strategies against the document linking chain

When editing a solution strategy, or when the user asks to review strategies or consistency, check that the strategy does not contradict the document linking chain.
On contradiction, record or update a **debt** for the gap via `arc42-debt-maintainer`.
When the gap is closed, remove that debt via `arc42-debt-maintainer`.

Missing links on the document linking chain are issues recorded as **risks** via `arc42-risk-maintainer`.
When the issue is resolved, remove that risk via `arc42-risk-maintainer`.

### Apply the chapter-specific format rule

Each of the 12 chapters has its own established format below (sections, table shape, list style, file layout).
Match it — do not introduce a new structure for a chapter that already has one.

#### 1. Introduction and Goals (`arc42/01-introduction-and-goals/`)

Product goals are Goals — classify before editing.
Describes the relevant requirements and the driving forces that software architects and development team must consider.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-1/) for more information.

`introduction.adoc` has a level 2 section `Domain story` with a few sentences about the main purpose of the system.

`goals.adoc` has a level 2 section `Product Goals` with level 3 sections having a short but concise title for the goal, each with a management summary.
Each product goal links forward to at least one confirming ADR (or a risk is recorded for the issue).

`stakeholder.adoc` has a level 2 section `Stakeholders` with a table with columns `Name | Concern`, one row per stakeholder with a list of concerns.

Nest under level 1 section `1. Introduction and Goals` in `arc42/index.adoc`.

#### 2. Constraints (`arc42/02-constraints/overview.adoc`)

Constraints are Constraints — classify before editing.
Any requirement that constrains software architects in their freedom of design and implementation decisions or decision about the development process. These constraints sometimes go beyond individual systems and are valid for whole organizations and companies.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-2/) for more information.

`overview.adoc` has a level 2 section `Constraints` with constraints, each with a title and a management summary (description list style).

Nest under level 1 section `2. Constraints` in `arc42/index.adoc`.

#### 3. Context and Scope (`arc42/03-context-and-scope/`)

System scope and context - as the name suggests - delimits your system (i.e. your scope) from all its communication partners (neighboring systems and users, i.e. the context of your system). It thereby specifies the external interfaces.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-3/) for more information.

`context.adoc` has a level 2 section `Business context` with a description list of actors and external systems, plus PlantUML C4 Context diagrams.

`context.adoc` has a level 2 section `Technical context` with a level 3 section `Components` (description list of components inside the system boundary) and a PlantUML C4 Component diagram that opens that boundary (gateways, backend, persistence, outbound messaging) against neighboring systems.

`scope.adoc` has a level 2 section `Scope` that primarily holds a management summary of the project's scope and important demarcations that are not obvious.

Nest under level 1 section `3. Context and Scope` in `arc42/index.adoc`.

#### 4. Solution Strategy (`arc42/04-solution-strategy/`)

Solution strategies are Solution strategies — classify before editing; cross-check against the document linking chain when editing (see Cross-check solution strategies against the document linking chain).
A solution strategy is a system-wide, hard-to-reverse strategy.
A solution that isn't strategic doesn't get a place here — apply the removal test.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-4/) for more information.

Each strategy is its own slug-named `.adoc` with an level 2 section and a short bird's-eye description without implementation details.

For `enterprise-application-patterns.adoc`, keep the PlantUML mind map and the description list in sync. Use the mind map alone to show grouping under ISO/IEC 25010 product quality characteristics. The mind map root is the project name; under it there are exactly two levels (characteristic → pattern). The description list is flat, alphabetical by pattern name. Every bullet in a pattern description MUST be an exact level-3 section title from level-2 `Applications` or `Libraries` in `arc42/05-building-block-view/overview.adoc`.

Accepted sources of truth for pattern links:
- https://learn.microsoft.com/en-us/azure/architecture/patterns/
- https://martinfowler.com/eaaCatalog/

Nest under level 1 section `4. Solution Strategy` in `arc42/index.adoc`.

#### 5. Building Block View (`arc42/05-building-block-view/overview.adoc`)

The building block view shows the static decomposition of the system into building blocks (modules, components, subsystems, classes, interfaces, packages, libraries, frameworks, layers, partitions, tiers, functions, macros, operations, data structures, …) as well as their dependencies (relationships, associations, …).
Visit the [Arc42 online documentation](https://docs.arc42.org/section-5/) for more information.

`overview.adoc` has a level 2 section `Applications` with level 3 sections for top-level applications, each with a static decomposition without implementation details and optional technology links.

`overview.adoc` has a level 2 section `Libraries` with level 3 sections for top-level libraries.
Each library from this repository has its own level 3 section with artifact id as title and a paragraph with a static decomposition without implementation details.
Each requested third-party library has its own level 3 section with artifact id as title, a paragraph with the role of the library and its key features and a paragraph with the link to the public repository prefixed with `↪` (U+21AA).
When renaming, adding, or removing any level-3 title under `Applications` or `Libraries`, update the bullets in the patterns sections in `arc42/04-solution-strategy/enterprise-application-patterns.adoc` so every bullet matches a live level-3 title exactly.

Nest under level 1 section `5. Building Block View` in `arc42/index.adoc`.

#### 6. Runtime View (`arc42/06-runtime-view/overview.adoc`)

The runtime view describes concrete behavior and interactions of the building blocks in form of scenarios.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-6/) for more information.

`overview.adoc` has a level 2 section `Applications` with level 3 sections for top-level applications, each with a description of behavior and interactions.

Nest under level 1 section `6. Runtime View` in `arc42/index.adoc`.

#### 7. Deployment View (`arc42/07-deployment-view/overview.adoc`)

The deployment view describes technical infrastructure and the mapping of building blocks to that infrastructure elements.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-7/) for more information.

`overview.adoc` has a level 2 section `Applications` with level 3 sections for top-level applications, each with a description of the technical infrastructure and optional technology links.

Nest under level 1 section `7. Deployment View` in `arc42/index.adoc`.

#### 8. Cross-cutting Concepts (`arc42/08-cross-cutting-concepts/`)

Cross-cutting concepts sit on the document linking chain after ADRs — classify before editing (see Classify the statement before editing).
This section describes crosscutting concepts (practices, patterns, regulations or solution ideas).
Visit the [Arc42 online documentation](https://docs.arc42.org/section-8/) for more information.
A concept that isn't strategic doesn't get a place here — apply the removal test.

Each concept is its own slug-named `.adoc` with a level 2 section and a short bird's-eye design idea without deep implementation detail.

- Keep the concept at bird's-eye design level.
- Add `Implementation guides:` with a bullet list of guide **titles** only (no `xref`, no `link`, no `include`), or paragraph `None`.
- Add `Implementation skills:` with a bullet list of skill **titles** only (no `xref`, no `link`, no `include`), or paragraph `None`.

Each concept SHOULD name at least one implementation guide under `doc/` and at least one skill that applies that guide to the code (by title).
If a concept has no implementation guide or no skill yet (`None`), record a risk for the issue via `arc42-risk-maintainer` (usually low risk, other if requested).

Nest under level 1 section `8. Cross-cutting Concepts` in `arc42/index.adoc`.

#### 9. Architecture Decisions (`arc42/09-architecture-decisions/`)

Architecture decisions are Architecture decisions — classify before editing; create or update via `arc42-adr-maintainer`.
Important, expensive, large scale or risky architecture decisions including rationales.
A decision that isn't strategic doesn't get a place here — apply the removal test.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-9/) for more information.

Each decision is its own slug-named `NNNN-*.adoc` with a standard structure.
Create or update decisions via `arc42-adr-maintainer`.

`overview.adoc` holds an index of decisions in a level 2 section `Decision index` in a table with columns `ADR | Title | Status`:

- **ADR** — xref of `NNNN-*.adoc` with label `NNNN`, e.g. `xref:09-architecture-decisions/0001-self-contained-system.adoc[0001]`.
- **Title** - Title of `NNNN-*.adoc` 
- **Status** - Status of `NNNN-*.adoc`

Nest under level 1 section `9. Architecture Decisions` in `arc42/index.adoc` by including **only** `09-architecture-decisions/overview.adoc`.
Do **not** add individual ADR files to `arc42/index.adoc`.

#### 10. Quality Requirements (`arc42/10-quality-requirements/overview.adoc`)

Quality goals are Goals — classify before editing.
This section contains all relevant quality requirements.
A quality goal is a system-wide, hard-to-reverse goal.
A goal that isn't strategic doesn't get a place here — apply the removal test.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-10/) for more information.

`goals.adoc` has a level 2 section `Quality Goals` with level 3 sections having a short but concise title for the goal, each with a management summary.
Each quality goal links forward to at least one confirming ADR (or a risk is recorded for the issue).

Nest under level 1 section `10. Quality Requirements` in `arc42/index.adoc`.

#### 11. Risks and Debts (`arc42/11-risks-and-debts/`)

A list of identified technical risks or debts, ordered by priority.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-11/) for more information.

`risks.adoc` has a level 2 section `Risks` containing risks as a table. 
Create or update risks via `arc42-risk-maintainer`.

`debts.adoc` has a level 2 section `Debts` containing any significant debt (not only technical). 
Create or update debts via `arc42-debt-maintainer`.

Nest under level 1 section `11. Risks and Debts` in `arc42/index.adoc`.

#### 12. Glossary (`arc42/12-glossary/`)

The most important domain and technical terms that your stakeholders use when discussing the system.
Visit the [Arc42 online documentation](https://docs.arc42.org/section-12/) for more information.

`domain.adoc` has a level 2 section `Domain` with included entity fact sheets (description list style), e.g. `Owner::` followed by an `include::` of the entity fact sheet.

`terms.adoc` has a level 2 section `Terms` with architecture terms, each with a unique name and a hand-written one- or two-sentence summary (description list style).
Keep terms ordered alphabetically.

Nest under level 1 section `12. Glossary` in `arc42/index.adoc`.

## Validation checklist

- [ ] No sentence added fails the removal test
- [ ] The chapter's content boundary wasn't widened without reason
- [ ] New content matches the semantic role for that chapter (Classify the statement before editing)
- [ ] Complies on how a document is produced or updated (`arc42/AGENTS.md`)
- [ ] Document linking chain respected (`arc42/AGENTS.md`)
- [ ] Product and quality goals each reference ≥1 ADR, or a risk was recorded via `arc42-risk-maintainer`
- [ ] Debts recorded or cleared via `arc42-debt-maintainer`
- [ ] Risks recorded or cleared via `arc42-risk-maintainer`
- [ ] Cross-cutting concepts list guide and skill titles as plain bullets (or `None`)
- [ ] Cross-cutting concepts each name ≥1 implementation guide and applying skill(s), or a risk was recorded
- [ ] Glossary terms are ordered alphabetically
- [ ] When the file uses `include::`, targets use `{projectdir}` as base path (repository root)
- [ ] When the file uses `xref` to an ADR from the book, paths are document-relative (e.g. `xref:09-architecture-decisions/NNNN-....adoc`)
- [ ] Concept guide/skill lists and ADR concept lists are title bullets only (no `xref`/`link`/`include`)

## Task output

Report which chapter/file was edited, what was added/changed, and what (if anything) was moved out.
