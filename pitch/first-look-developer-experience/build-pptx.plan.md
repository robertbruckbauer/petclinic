---
name: Petclinic developer-experience PPTX
overview: Incremental English deep-dive on Petclinic DX — extension points and debugging, Meet agent Smith, outlook to Observability. Scaffold matches pitch/first-look-developer-experience/build-pptx.ps1.
status: in-progress
updated: 2026-12-28
---

# Petclinic developer experience — presentation plan

This plan describes the **current** slide deck and generator. It stays in sync with [build-pptx.ps1](build-pptx.ps1); it is not a changelog.

## Purpose and framing

- **Use:** Technical deep-dive on Petclinic developer experience (prototype).
- **Slide language:** English (titles, cards, quotes, column bodies).
- **Speaker notes:** German — help the native German speaker present. Notes add speaker-only cues; they do not restate the English paragraphs on the face.

### Sources

| Role | Path |
|---|---|
| Slide master | [`../slide-master.potx`](../slide-master.potx) |
| Architecture | [`arc42/`](../../arc42/) in this repository |
| Generator | [build-pptx.ps1](build-pptx.ps1) |
| Output | [first-look-developer-experience.pptx](first-look-developer-experience.pptx) |

---

## Narrative

### Narrative rules

1. Build the deck incrementally: when adding content slides, append rows to the slide spine, extend `Get-JourneyStops` in [build-pptx.ps1](build-pptx.ps1), and rebuild.
2. Keep agenda stop titles aligned with the narrative sections they introduce.

---

## Visual language and tooling

### Keep it simple

Prefer **title + few shapes/images**. Avoid chips, cards, and extra body text unless the slide needs them.

### Template and file size

- PowerPoint COM: `ApplyTemplate(../slide-master.potx)`.

### Palette and type

| Token | Hex |
|---|---|
| Dark / charcoal | `#3B3F41` |
| Yellow accent | `#FFD631` |
| Mid / muted | `#71787D` |
| Light / gray panel | `#F5F5F5` |
| Pale yellow panel | `#FFF3C4` |
| White | `#FFFFFF` |

Font: **Tahoma**. Widescreen 16:9.
Font sizes per element kind (identical in all pitch decks): slide title 28 bold, column title 16 bold, column text and links 13, small status card 12 bold, code 14, quote 18.

### Helpers in `build-pptx.ps1`

| Helper | Role |
|---|---|
| `RGB` / `In` | Color and inch helpers |
| `Find-Layout` / `Remove-HeavyLayouts` / `Add-SlideFromLayout` | Template layouts (keeps `Three content grey` among others) |
| `Get-ContentPlaceholders` / `Set-ContentPlaceholderTitleBody` | Fill native content placeholders (bold title 16pt + Mid body 13pt) |
| `Add-RoleLeadQuote` / `Push-ContentPlaceholdersBelow` | Yellow-gutter role quote (18pt); nudge columns below it |
| `Set-TitleText` / `Set-Notes` / `Add-TextBox` | Title, notes, body text |
| `Add-Appear` | No-op placeholder for visual groups |
| `Add-Box` / `Add-Card` / `Add-CardGrid` | Landscape cards: borderless `#F5F5F5` roundRect; pad 0.22 / title band 0.62 (fits two 16pt lines) / title→body gap 0.02; title 16 bold, body 13 muted; 3 cols; pad to 3 or 6 (blank slots skipped) |
| `Set-ContentPlaceholderTitleBody` | Column panels: same pad 0.22 / title band 0.62 / gap 0.02 as cards; Light panel behind title + body |
| `Add-CenteredUseCaseQuote` | Use-case quote: yellow gutter + italic Mid text; top-aligned; bar height matches text; optional `$top`/`$left`; returns `Bottom` for stacking |
| `Get-PictureAspect` / `Add-CenteredPicture` | Fit shared `pitch/images` asset into a content box (preserve aspect), center horizontally and vertically |
| `Add-CodeFragment` | Centered editable Consolas block (no chrome); used for AGENTS.md lean-code questions |
| `Set-HyperlinkRange` / `Set-HyperlinkByLabel` | Mid underline hyperlinks by label (use `-Last` when the label also appears in body copy) |
| `Add-JourneyTimeline` / `Add-TodaysJourneySlide` / `Get-JourneyStops` | Agenda chevrons; active yellow / inactive Mid grey; `n -eq 0` is a no-op |
| `Get-JourneyTitleLine` | Joins agenda stop titles for slide 1 subtext (stays in sync when titles change) |

### Builds and notes

- No animations.
- Editable COM shapes/text.
- German speaker notes (add-only).
- Agenda chevrons: active = Yellow; inactive = Mid grey.

### Tooling

- Scripts: `build-pptx.ps1`
- Shared assets under [../images/](../images/)
- Paths use `$ImagesRoot` → `pitch/images` (shared across pitches); save overwrites in place. If the deck is locked, the build stops and asks you to close PowerPoint (no `.new.pptx` fallback).

---

## Full slide spine (25)

| # | Title | Yellow chip | Layout |
|---|---|---|---|
| 1 | Petclinic developer experience | — | Title + purpose line + agenda titles from `Get-JourneyStops` via `Get-JourneyTitleLine` |
| 2 | Today's journey | — | Chevron timeline (3 stops; step 1 yellow) |
| 3 | Debugging | — | Title and two content + lead — see § Slide 3 |
| 4 | Petclinic components | — | Title + [../images/components.svg](../images/components.svg) (centered, scaled) |
| 5 | Extension points for business logic | — | 6 cards — see § Slide 5 |
| 6 | Petclinic entity model | — | Title + [../images/entities.png](../images/entities.png) (centered, scaled) |
| 7 | Dependent transactional propagation (bubble down) | — | Centered use-case quote + GitHub footer links — see § Slide 7 |
| 8 | Dependent transactional aggregation (bubble up) | — | Centered use-case quote + GitHub footer links — see § Slide 8 |
| 9 | Delegate business logic for cross-table queries | — | Centered use-case quote + GitHub footer links — see § Slide 9 |
| 10 | Delegate business logic for plan-optimized queries | — | Centered use-case quote + GitHub footer links — see § Slide 10 |
| 11 | Delegate business logic for mutations | — | Centered use-case quote + GitHub footer links — see § Slide 11 |
| 12 | CRUD operation with complex validation | — | Centered use-case quote + GitHub footer links — see § Slide 12 |
| 13 | CRUD operation with heavy computation | — | Centered use-case quote + GitHub footer links — see § Slide 13 |
| 14 | CRUD operation invalidates cache | — | Centered use-case quote + GitHub footer links — see § Slide 14 |
| 15 | Today's journey | — | Chevron timeline reprise (step 2 yellow) — start Meet agent Smith |
| 16 | The best code is the code never written. | — | Title + centered Consolas `Add-CodeFragment` (from `AGENTS.md`) |
| 17 | Truth model and precedence | — | Title + centered Consolas `Add-CodeFragment` (from `AGENTS.md`) |
| 18 | Programming | — | Three content grey + lead — see § Slide 18 |
| 19 | Reviewing | — | Three content grey + Reviewer lead — see § Slide 19 |
| 20 | Refactoring | — | Three content grey + Developer lead — see § Slide 20 |
| 21 | Coaching | — | Three content grey + Tutor lead — see § Slide 21 |
| 22 | Today's journey | — | Chevron timeline reprise (step 3 yellow) — start Observability |
| 23 | Cross-cutting Telemetry with Spring-Boot starter | — | Title only, empty body |
| 24 | Monitoring performance facts | — | Title only, empty body |
| 25 | Monitoring business facts | — | Title only, empty body |

### Slides 2 / 15 / 22 — agenda stops

| # | Title | Subtitle |
|---|---|---|
| 1 | Extension points for business logic and debugging | Using domain events for transactional changes, delegating business logic for queries and mutations, hooks before and after each transaction in the REST API - with the option to debug everything with ease. |
| 2 | Meet agent Smith, a new member of our team. | Joining us from the digital frontier to handle the heavy lifting, freeing you up for the work that truly matters. |
| 3 | An outlook to Observability | Cross-cutting Telemetry with Spring-Boot starter; monitoring performance facts; monitoring business facts. |

### Slide 3 — Debugging

Layout: **Title and two content**. Lead: *Debugging is how we show the use case live in this repository.* Body 13pt like all columns.

| Column | Body |
|---|---|
| Local IntelliJ + testcontainers | Run gateway/backend in IntelliJ against a local database — fast feedback without a cluster. Breakpoints in extension points (service, change-handler, domain-event constructor); step-through and hot reload in the IDE loop. For work that does not need the orchestrator (business rules, serialization, authz given claims, error mapping, idempotency keys, clock/time with a fake clock). “Unit test with Testcontainers” = narrow integration test: test runner + debugger + automated cleanup — database truth without platform truth. |
| Local Kubernetes stack | Attach debugger to gateway and backend via port-forward in the local cluster — live inspection when the issue only shows under Kubernetes. Covers service discovery/DNS, init containers, sidecars, shared volumes, resource limits → OOMKills, CPU throttling under cgroup pressure. Use when the failure depends on the orchestrator: networking identity, mounts, probes, scheduling, sidecars, multi-pod coordination. |

Notes: German framing for left vs right choice and the live repository demo.

### Slide 5 — Extension points for business logic

6 cards (2×3).

| Card | Body |
|---|---|
| Dependent transactional propagation (bubble down) | Dependent transactional change from parent to sibling with domain events and Change-Handler. |
| Dependent transactional aggregation (bubble up) | Dependent transactional change from sibling to parent with domain events and Change-Handler. |
| Delegate business logic for queries | GraphQL controllers read through repositories and batch mappings. Plan-optimized queries go through a service in one read-only transaction. |
| Delegate business logic for mutations | Controller delegates to a service bean for GraphQL mutation in one transaction. |
| CRUD operation with before-transaction hook | Controller for CRUD operations in the REST API. |
| CRUD operation with after-transaction hook | Controller for CRUD operations in the REST API. |

Notes empty.

### Slide 7 — Dependent transactional propagation (bubble down)

Centered use-case quote. Footer under the quote (↪ + Mid hyperlink):

| Link text | Path on repository `master` |
|---|---|
| `json-jpa-within-tx-callback-creator` | `.agents/skills/backend/json-jpa-within-tx-callback-creator/SKILL.md` |
| `JsonJpa ChangeHandler` | `doc/backend/json-jpa-change-handler.adoc` |
| `Permission.java` | look-ahead — not in prototype yet (see `doc/backend/json-jpa-change-handler.adoc`) |
| `Sale.java` | `lib/backend-api/src/main/java/esy/api/sale/Sale.java` |
| `SaleCancelledEvent` | look-ahead — not in prototype yet (see `doc/backend/json-jpa-change-handler.adoc`) |
| `SaleChangeHandler.java` | `lib/backend-data/src/main/java/esy/backend/sale/SaleChangeHandler.java` |

Notes: Permission and SaleCancelledEvent are look-ahead (not in the prototype yet); footer links for those labels go to the Change-Handler documentation.

### Slide 8 — Dependent transactional aggregation (bubble up)

Centered use-case quote. Footer under the quote (↪ + Mid hyperlink):

| Link text | Path on repository `master` |
|---|---|
| `json-jpa-within-tx-callback-creator` | `.agents/skills/backend/json-jpa-within-tx-callback-creator/SKILL.md` |
| `JsonJpa ChangeHandler` | `doc/backend/json-jpa-change-handler.adoc` |
| `Product.java` | `lib/backend-api/src/main/java/esy/api/product/Product.java` |
| `Sale.java` | `lib/backend-api/src/main/java/esy/api/sale/Sale.java` |
| `SaleTotalPriceEvent.java` | `lib/backend-api/src/main/java/esy/api/sale/SaleTotalPriceEvent.java` |
| `SaleChangeHandler.java` | `lib/backend-data/src/main/java/esy/backend/sale/SaleChangeHandler.java` |

### Slide 9 — Delegate business logic for cross-table queries

Centered use-case quote (ends: "The GraphQL controller reads through repositories in a read-only transaction and resolves related records with batch mappings. Plain queries need no service."). Footer under the quote (↪ + Mid hyperlink):

| Link text | Path on repository `master` |
|---|---|
| `JsonJpaGraphqlController` | `doc/backend/json-jpa-graphql-controller.adoc` |
| `Contact.java` | `lib/backend-api/src/main/java/esy/api/contact/Contact.java` |
| `Location.java` | `lib/backend-api/src/main/java/esy/api/location/Location.java` |
| `Sale.java` | `lib/backend-api/src/main/java/esy/api/sale/Sale.java` |
| `SaleGraphqlController.java` | `lib/backend-data/src/main/java/esy/backend/sale/SaleGraphqlController.java` |

### Slide 10 — Delegate business logic for plan-optimized queries

Centered use-case quote. Footer under the quote (↪ + Mid hyperlink):

| Link text | Path on repository `master` |
|---|---|
| `JsonJpaQueryController` | `doc/backend/json-jpa-query-controller.adoc` |
| `Invoice.java` | `lib/backend-api/src/main/java/esy/api/invoice/Invoice.java` |
| `Location.java` | `lib/backend-api/src/main/java/esy/api/location/Location.java` |
| `Sale.java` | `lib/backend-api/src/main/java/esy/api/sale/Sale.java` |
| `QuerySaleByPointOfSaleBuilder.java` | `lib/backend-data/src/main/java/esy/backend/sale/QuerySaleByPointOfSaleBuilder.java` |
| `QuerySaleByPointOfSaleInput` | `openapi/retail.yaml` |
| `QuerySaleByPointOfSalePayload` | `openapi/retail.yaml` |
| `SaleQueryController.java` | `lib/backend-data/src/main/java/esy/backend/sale/SaleQueryController.java` |
| `SaleService.java` | `lib/backend-data/src/main/java/esy/backend/sale/SaleService.java` |

### Slide 11 — Delegate business logic for mutations

Centered use-case quote. Footer under the quote (↪ + Mid hyperlink):

| Link text | Path on repository `master` |
|---|---|
| `JsonJpaGraphqlController` | `doc/backend/json-jpa-graphql-controller.adoc` |
| `Contact.java` | `lib/backend-api/src/main/java/esy/api/contact/Contact.java` |
| `Location.java` | `lib/backend-api/src/main/java/esy/api/location/Location.java` |
| `Sale.java` | `lib/backend-api/src/main/java/esy/api/sale/Sale.java` |
| `CreateSaleInput` | `openapi/retail.yaml` |
| `CreateSalePayload` | `openapi/retail.yaml` |
| `SaleGraphqlController.java` | `lib/backend-data/src/main/java/esy/backend/sale/SaleGraphqlController.java` |
| `SaleService.java` | `lib/backend-data/src/main/java/esy/backend/sale/SaleService.java` |

### Slide 12 — CRUD operation with complex validation

Centered use-case quote. Footer under the quote (↪ + Mid hyperlink):

| Link text | Path on repository `master` |
|---|---|
| `json-jpa-before-tx-callback-creator` | `.agents/skills/backend/json-jpa-before-tx-callback-creator/SKILL.md` |
| `JsonJpaRestController` | `doc/backend/json-jpa-rest-controller.adoc` |
| `SaleRestController` | `lib/backend-data/src/main/java/esy/backend/sale/SaleRestController.java` |

### Slide 13 — CRUD operation with heavy computation

Centered use-case quote. Footer under the quote (↪ + Mid hyperlink):

Same footer links as slide 12 (before-tx skill + rest controller guide + `SaleRestController`).

### Slide 14 — CRUD operation invalidates cache

Centered use-case quote. Footer under the quote (↪ + Mid hyperlink):

| Link text | Path on repository `master` |
|---|---|
| `json-jpa-after-tx-callback-creator` | `.agents/skills/backend/json-jpa-after-tx-callback-creator/SKILL.md` |
| `JsonJpaRestController` | `doc/backend/json-jpa-rest-controller.adoc` |
| `SaleRestController` | `lib/backend-data/src/main/java/esy/backend/sale/SaleRestController.java` |

### Slide 18 — Programming (Meet agent Smith)

Layout: **Three content grey**. Lead line under title: *The agent works in the role Developer.*
Column body = agent rules/instructions; separate plain outcome paragraph (no “Outcome:” prefix, tight spacing).

| Column | Body | Outcome |
|---|---|---|
| Broad foundation | I start from a broad foundation and look up online documentation to refine it; then I apply our skills. | I stay effective on known patterns and still learn the project-specific way of working. |
| Skills as playbooks | I follow the task as a structured playbook. | I deliver repeatable work without overflowing context or inventing a parallel process. |
| (c)lean guidance | I treat OpenSpec as the functional goal; lean/clean practices and guides steer code and tests. | I ship simple, guide-aligned code and tests instead of ad-hoc inventiveness. |

Speaker notes (German, additive only): Third-Party statt Eigenbau; well-known clean-coding practices (SOLID, DRY, YAGNI, Boy Scout Rule, naming, small functions, SRP, …); Testpyramide; Context-Limits; optional repo-wide search.

### Slide 19 — Reviewing (Meet agent Smith)

Layout: **Three content grey**. Lead: *The agent works in the role Reviewer.*

| Column | Body (agent perspective: rules → outcome) |
|---|---|
| Implementation guides and base classes | I treat guides and base classes as binding; product projects use base classes as-is; edits only in the template project. Outcome: unauthorized base-class edits are findings. |
| Extension points only | I expect business logic only in documented extension points (REST before/after callbacks, domain events, change handlers, and services). Outcome: logic elsewhere is a finding. |
| Normative and architecture | I check against OpenSpec and the architecture decisions in arc42/. Outcome: drift from normative/architectural intent is flagged. |

Notes: full German Reviewer briefing.

### Slide 20 — Refactoring (Meet agent Smith)

Layout: **Three content grey**. Lead: *The agent works in the role Developer.*

| Column | Body (agent perspective: rules → outcome) |
|---|---|
| Skills and implementation guides | I follow skills and guides as programming instructions. Outcome: refactors stay on the same playbook as new work. |
| Detect drift | I compare existing code to current or updated guides. Outcome: I report drift from the rules. |
| Retroactive improve | I apply updated guide ideas back onto existing code. Outcome: older modules catch up without a parallel style. |

Notes: full German Refactoring briefing.

### Slide 21 — Coaching (Meet agent Smith)

Layout: **Three content grey**. Lead: *The agent works in the role Tutor.*

| Column | Body (agent perspective: rules → outcome) |
|---|---|
| Frequently asked questions | I answer system questions from allowed instructions and knowledge. Outcome: consistent explanations. |
| Normative and architecture | I ground answers in OpenSpec and the architecture decisions in arc42/. Outcome: coaching stays aligned with normative intent. |
| Implementation guides and pitfalls | I coach from skills/guides, help in extension points, and flag known pitfalls. Outcome: learners ship in the right place and avoid traps. |

Notes: full German Tutor briefing.

---

## Evidence mapping (notes)

- **This repository:** footer links on slides 7–14 point to skills, guides, and sources on branch `master`; slides 16–17 quote `AGENTS.md`.
- **Look ahead:** `Permission` and `SaleCancelledEvent` are not in the prototype yet.

---

## How to rebuild

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build-pptx.ps1
```

Output: `first-look-developer-experience.pptx` next to the script.
