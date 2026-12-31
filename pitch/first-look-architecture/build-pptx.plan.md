---
name: Petclinic architecture deep-dive PPTX
overview: Current-state plan for the English Petclinic prototype architecture deep-dive deck, matching pitch/first-look-architecture/build-pptx.ps1.
status: implemented
updated: 2026-12-28
---

# Petclinic architecture deep-dive — presentation plan

This plan describes the **current** slide deck and generator. It stays in sync with [build-pptx.ps1](build-pptx.ps1); it is not a changelog.

## Purpose and framing

- **Use:** Technical architecture deep-dive for the Petclinic prototype (decision support for patterns and delivery model).
- **Slide language:** English (titles, cards, quotes, body).
- **Look ahead:** Slide faces sketch the **target** architecture.
- **Framing:** Petclinic is the prototype — no legacy-system cutover narrative.

### Sources

| Role | Path |
|---|---|
| Slide master | [`../slide-master.potx`](../slide-master.potx) |
| Architecture | [`arc42/`](../../arc42/) in this repository |
| Generator | [build-pptx.ps1](build-pptx.ps1) |
| Output | [first-look-architecture.pptx](first-look-architecture.pptx) |

---

## Narrative

```mermaid
flowchart LR
  Partners[Partners_and_Channels] --> Gateways[Gateways_OpenAPI_ISP]
  Gateways -->|"mTLS_validated_mapping"| Backend[Monolithic_Resource_Server]
  Backend --> DB[(PostgreSQL_memory_rich)]
  Gateways -.->|"horizontal_auto_scale"| Gateways
  Backend -.->|"few_fat_instances_vertical"| Backend
```

- **Backend:** Heavy Spring Boot resource server + memory-rich DB; **few instances (≥3)**; essentially **vertical** scale.
- **Gateways:** Lightweight deployables that **implement the Adapter pattern** (anti-corruption). Contract-first OpenAPI, use-case-specific APIs (REST/SOAP/RabbitMQ…); validate + map to domain; **horizontal / auto scale** at partner peaks.
- **Terminology:** Component = **Gateway**; pattern = **Adapter**.
- **Use-case driven contracts outward = Gateways.** **Internal API triad:** REST (single-table) · GraphQL (cross-table) · QueryDSL (optimized queries).

### Goals (order used for slide sorting)

1. Scalability by design
2. Use-case driven contracts
3. Domain driven design
4. Modern delivery
5. Debuggable & observable
6. Security by design

### Vision (basis for the challenges)

Digitalization does not start with applications but with reliable data products.
A register is a domain-leading data product that manages information securely, consistently, and for the long term, and provides it to other applications through standardized interfaces.
In the public sector, registers such as the civil register, the driving-licence register, or the association register are the foundation of a networked administration.
Each register has a clear domain responsibility for its data, makes it available to other registers and digital services in a controlled way, and enables secure, standardized, and interoperable data exchange between organizations.
The same principle applies to small and medium-sized enterprises: instead of spreadsheets, isolated solutions, or the knowledge of individual employees, data is managed in clearly bounded data products, on which tailored applications can be built and evolved independently.

The architecture deliberately separates data keeping from application logic.
Registers manage the domain truth, while applications only handle user interaction and process support, which leads to modular, interoperable, and maintainable systems.
Digital services access backend and media server exclusively through the register gateway server and use standardized interfaces over X-Road for data of other registers.
They orchestrate data from several registers into human-centred solutions without violating the data sovereignty of any register.

Each register is a self-contained system: a backend server as single source of truth, a media server for large unstructured content (images, videos, audio, documents), a gateway server as the only entry for external access, and an X-Road security server for secure exchange across organizations.

Zero trust applies throughout: no user, system, or service is trusted by default, and every communication, access, and identity is continuously authenticated, authorized, and logged (security by design, privacy by design and by default).
Keycloak is the register-internal identity and access management platform (OpenID Connect, OAuth 2.0, WebAuthn/passkeys, JWT access tokens, single sign-on).
It integrates external identity sources such as Active Directory or Entra ID, so domain components stay decoupled from them.

Maintainable software comes from reviewed and quality-assured reference solutions for backend and gateway in the template project.
The template project is the basis for AI-assisted development: new features are introduced, tested, and released for customer projects there, and upgrades (Java packages, Spring, Gradle, Node packages, database) are prepared there.

Architecture creates the solution space, specifications create clarity, and AI enables their reproducible implementation.
Reliable digital processes arise from reliable data products.

### Challenges (starting point)

1. **Scalability and resilience** — growing dependency on the register; vertical ceiling; reporting hurts operations as the register and reporting needs grow
2. **Avoid model debt** — keep the backend consistent with the domain and refactor without breaking external API contracts; consistent truth; clear domain responsibility; clearly bounded data products
3. **External APIs with use-case semantics** — data exchange between organizations needs contracts; avoid catch-all mutations and bent semantics in them

### Narrative rules

1. Phrase the challenges from the register vision; the vision has no slides of its own. Petclinic is the prototype of that register architecture.
2. Claim **dual scaling**, not backend microservices as the scale story.
3. Petclinic is the **prototype** — no legacy-system cutover narrative.
4. Do not present Sale/Permission split as implemented.
5. Say **Gateway**; explain it implements **Adapter**.

---

## Visual language and tooling

### Keep it simple

Prefer **title + few shapes/images**. Avoid chips, cards, and extra body text unless the slide needs them. Picture slides stay title + one image.

### Template and file size

- PowerPoint COM: `Presentations.Add` + `ApplyTemplate(../slide-master.potx)`.
- Prune photo-heavy custom layouts (lean PPTX, ~115 KB).
- Lean layouts only (primarily **Title only**).
- Prefer editable Consolas code fragments (`Add-CodeFragment`) over screenshots for trees and short code; keep lean PNG/SVG only when a diagram cannot be text.
- Card grids end at **≤ 6.60"** (footer clearance on 7.5" slide).
- Coordinates via inch→point helper (`In`).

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
Font sizes per element kind (identical in all pitch decks): slide title 28 bold, column title 16 bold, column text and links 13, small status card 12 bold, code 14 (full-slide fragments on slides 22 and 25: 24), quote 18.

### Helpers in `build-pptx.ps1`

| Helper | Role |
|---|---|
| `Add-Card` / `Add-CardGrid` | Landscape cards: borderless `#F5F5F5` roundRect, **no** yellow discs; title 16 bold left, body 13 muted left; 3 columns; pad to 3 or 6 (empty slots stay empty) |
| `Set-HyperlinkRange` / `Set-HyperlinkByLabel` | Pattern links: underline + Mid `#71787D` |
| `Add-Chip` | Yellow label under title; width fits the label text plus fixed padding; several labels sit side by side with a fixed 0.15" gap. On goal slides = **goal title** (not `G#`) |
| `Add-JourneyTimeline` / `Add-TodaysJourneySlide` | Agenda chevrons; optional `highlightStep` paints that stop yellow (charcoal digit); others charcoal (yellow digit) |
| `Add-NumberedGoalList` | Goals list (no chip): digit **inside** yellow disc; disc and body share Top/Height + middle vertical anchor; list starts at Y≈1.20 |
| `Add-TwoColumnCompare` | Closing evidence: left gray / right pale yellow panels, equal columns, **no** middle arrow |
| `Add-CodeBlock` / `Add-CodeFragment` / `Add-TwoColumnCode` | `Add-CodeFragment`: centered Consolas block, no title/frame/shadow (Repository structure template). `Add-TwoColumnCode` / `Add-CodeBlock`: editor chrome for side-by-side SQL/QueryDSL |
| `Add-QuoteCaption` | Quote strip under content (above the cards on slides 3–5): yellow gutter bar + italic muted Tahoma caption |
| `Add-CenteredPicture` | Fit image into a content box (preserve aspect), center horizontally and vertically |

### Builds

- Appear animations on content groups.
- Editable COM shapes/text.

### Tooling

- Scripts: `build-pptx.ps1`
- Shared assets under [../images/](../images/)
- Paths use `$ImagesRoot` → `pitch/images` (shared across pitches); save overwrites in place (falls back to `.new.pptx` if locked)

---

## Full slide spine (31)

| # | Title | Yellow chip | Layout |
|---|---|---|---|
| 1 | Petclinic architecture deep-dive | — | Title + subtitle |
| 2 | Today's journey | — | Chevron timeline (3 stops; step 1 yellow) |
| 3 | Challenge 1: Scalability and resilience | — | quote above 3 cards |
| 4 | Challenge 2: Consistent model, stable contracts | — | quote above 3 cards |
| 5 | Challenge 3: External APIs with use-case semantics | — | quote above 3 cards (exchange needs contracts; avoid catch-all mutations; avoid bent semantics) |
| 6 | Today's journey | — | Chevron timeline reprise (step 2 yellow) |
| 7 | Goals for Petclinic | — | Numbered list (6 goals), starts at former chip height; G6 Security by design |
| 8 | Dual scaling model | Scalability by design | 3 cards L→R: Gateways & DbQueue (horizontal); Backend (vertical with high availability); Partners & channels |
| 9 | Petclinic components | — | Title + [../images/components.svg](../images/components.svg) (centered, scaled) |
| 10 | Scalability by design | Scalability by design | 3 cards — see § Slide 10 |
| 11 | Closed resource server + Gateways | Scalability by design + Security by design | Col1 Trust boundary (text: Gateway-only access, consumer protocols, caller identification, mTLS, database isolated); col2 Gateway & DbQueue as Adapter; col3 patchable |
| 12 | Edge identity and zero trust | Scalability by design + Security by design | 3 cards — see § Slide 12 |
| 13 | Use-case driven contracts — answer to partner APIs | Use-case driven contracts | 3 cards: outward contracts; inward surfaces; Partner blast radius (rate limit, back-pressure, partner-specific caching) |
| 14 | Domain driven design | Domain driven design | 3 cards — see § Slide 14 |
| 15 | Domain clarity — answer to model debt | Domain driven design | 6 cards — see § Slide 15 |
| 16 | Petclinic entity model | — | Title + [../images/entities.png](../images/entities.png) (centered, scaled) |
| 17 | Internal API triad — same domain model | Domain driven design + Scalability by design | 3 cards: REST (QueryDSL + footer Spring Data JPA/REST links); GraphQL (footer GraphQL + Spring GraphQL); QueryDSL (footer QueryDSL → github.com/OpenFeign/querydsl) |
| 18 | Explore the CRUD operations | — | Title + [../images/explorer.png](../images/explorer.png) (centered, scaled) |
| 19 | Explore GraphQL queries and mutations | — | Title + [../images/graphiql.png](../images/graphiql.png) (centered, scaled) |
| 20 | Craft a complex query with QueryDSL | — | Two-column code (SQL \| QueryDSL) |
| 21 | Monorepo building blocks | Modern delivery | 6 cards — see § Slide 21 |
| 22 | Repository structure | — | Title + centered `Add-CodeFragment` ASCII tree (no frame/title chrome) |
| 23 | Lean code & extension points | Modern delivery | 3 cards: Clear extension points; Cross-cutting concerns (short Spring Security → Edge identity and zero trust); Fast startup at the edge |
| 24 | Spec-driven delivery — AI as colleague | Modern delivery | 6 cards: arc42/; openapi/ (external API contracts of the gateway); openspec/; doc/* (backend, gateway, migrate); .agents/skills; obsidian/ |
| 25 | Truth model and precedence | — | Title + centered `Add-CodeFragment` numbered list (layout of slide 22) |
| 26 | Debuggable & observable | Debuggable & observable | 3 cards: Lifecycle logging; Central exception mapping; Extension points |
| 27 | Today's journey | — | Chevron timeline reprise (step 3 yellow) |
| 28 | In practice: Multi-module repository | Modern delivery | 3 cards — see § Slide 28 |
| 29 | In practice: Security and privacy | Security by design | 3 cards — see § Slide 29 |
| 30 | In practice: Observability | Debuggable & observable | 3 cards — see § Slide 30 |
| 31 | In practice: Leave maximum room to tune | Domain driven design + Modern delivery | 3 cards — see § Slide 31 |

Slides 8–26 follow goal order (slides 9, 16, 18–20, 22 and 25 are lean evidence slides without a chip). Journey reprises sit before Goals and before closing evidence. Slide titles do **not** include `G#`. Slides 28–30 show the practice per topic; slide 30 covers two goals.

### Slides 2 / 6 / 27 — agenda stops

| # | Title | Subtitle |
|---|---|---|
| 1 | Architecture drivers | Scalability and resilience, avoid model debt, external APIs with use-case semantics |
| 2 | Petclinic goals | Dual scale, use-case driven contracts, domain driven design, resource server, monorepo, lean code, spec driven, debuggable, observable |
| 3 | Petclinic in practice | This repository, arc42, AI as a colleague, agile development |

### Slide 10 — Scalability by design

3 cards. Chip: Scalability by design. Challenge 1 replies after Dual scaling.

| Card | Body |
|---|---|
| Reporting & DB I/O | A cleaner domain means simpler queries — less OLTP/reporting tangle on the same fragile paths. Residual heavies use intentional QueryDSL (plan-tuned queries), not catch-all ORM graphs. |
| Short transactions | Keep DB work short. Long work stays outside the lock window. Speaking bar: anything over about one second in a transaction is treated as a bug. |
| Why the ceiling moves | Gateways take partner peaks; ≥3 resource-server pods are an HA floor, not infinite vertical scale. A refactorable model enables sharper queries and later caching — and avoids the “cannot change the model” trap. |

### Slide 12 — Edge identity and zero trust

3 cards. Chips: Scalability by design + Security by design. Normative security story (look-ahead).

| Card | Body |
|---|---|
| Edge identity | Gateways own partner-facing identity (OAuth, OIDC, WebAuthn, SSO, partner mTLS); DbQueue owns outbound edge identity/credentials; dialects stop at the edge. |
| Resource server JWT | Spring Security resource server; normalized JWT (tenant, roles); not every partner IdP protocol. |
| Transport trust | Only Petclinic gateways reach RS; Gateway-only mTLS; Applied Zero trust ("never trust, always verify."); trust gateway certificates; Zero trust principles → MS Learn; X-Road Documentation → docs.x-road.global |

### Slide 14 — Domain driven design

3 cards. Chip: Domain driven design. Opens the goal.

| Card | Body |
|---|---|
| Domain model first | The backend is built around the JsonJpa model in the ubiquitous language of the domain. One entity type serves persistence, JSON, and the internal API. Database and GraphQL schemas are written explicitly, not generated from code. |
| Repositories with little code | Spring Data abstractions replace hand-written data access. A repository is an interface that brings CRUD, paging, sorting, and type-safe QueryDSL predicates. |
| CRUD and GraphQL | Spring Data REST exposes CRUD directly from the repositories. GraphQL adds cross-table queries and mutations. Custom code is written only where the domain needs it. |

### Slide 15 — Domain clarity — answer to model debt

6 cards (2×3). Chip: Domain driven design.

| Card | Body |
|---|---|
| Ownership-bound concepts | Explicit entities and embeddings over a global attribute soup. JsonJpa entity = persistence + JSON + default REST. |
| Validate at the edge of persist | verify() applies Bean Validation before save, so the domain never persists an invalid record. Checks on value ranges and across records sit in the REST controller callbacks. |
| Separate identity from business equality | equals/hashCode use id + version for JPA; isEqual compares semantic fields for tests and domain logic. |
| Mutate intentionally | Few chainable setters for optional/relation updates; merge / withId for copy and persistence without ad-hoc field plumbing. |
| One type for JPA and API | The entity is the JPA map and the JSON contract (writeJson / builder / extraJson), so you avoid a parallel DTO layer for the core model. |
| Uniform, lean subclasses | Lifecycle helpers (isNew, isPersisted) and cross-cutting behavior stay in the base; entity classes mainly declare fields, constraints, and the required operations. |

### Slide 16 — Petclinic entity model

- Title only + [../images/entities.png](../images/entities.png) (from [../images/entities.adoc](../images/entities.adoc) PlantUML with plain `left to right direction`; Option ranked left of Sale via reversed composition edge), centered and scaled.
- No chip, no cards on the slide.

### Slide 17 — Internal API triad

| Card | Body highlights |
|---|---|
| REST | Spring Data REST/JPA; QueryDSL; relations out of default payload (lazy-load safe); footers Spring Data JPA/REST |
| GraphQL | Schema-first cross-table use cases; N+1 under control vs chatty REST; footers GraphQL + Spring GraphQL |
| QueryDSL | Type-safe plan-sensitive queries (vs hand-written strings); footer QueryDSL |

### Slide 18 — Explore the CRUD operations

- Title only + [../images/explorer.png](../images/explorer.png), centered and scaled to fit the content area.
- No chip, no cards, no extra text on the slide.

### Slide 19 — Explore GraphQL queries and mutations

- Title only + [../images/graphiql.png](../images/graphiql.png), centered and scaled to fit the content area.
- No chip, no cards, no extra text on the slide.

### Slide 20 — Craft a complex query with QueryDSL

- Two equal columns: left **SQL**, right **QueryDSL**.
- Editor-window code blocks (not cards): yellow gutter + charcoal title line carrying the language label + white body; Consolas 14pt; no chip.
- Quote caption under columns (yellow gutter + italic): execution-plan-tuned query implemented with type-safe QueryDSL; services run it in a read-only transaction under `/api`. Source: `doc/backend/json-jpa-query-controller.adoc`.

### Slide 21 — Monorepo building blocks

Order: row1 `app/backend` · `app/gateway` · `app/migrate`; row2 `lib/backend-api` · `lib/backend-data` · `lib/gateway-retail`.

| Card | Body |
|---|---|
| `app/backend` | Resource server of the system. Delivered as a container image for deployment in a Kubernetes cluster. |
| `app/gateway` | Gateway service for the prototype. The final design allows different technologies: SOAP for existing WSDL contracts, REST with OpenAPI (preferred), and RabbitMQ to synchronize other systems. |
| `app/migrate` | One-shot job that applies schema changes once, on purpose. A failed migration fails the deploy step cleanly. It uses a privileged DB user; the backend stays least-privilege. |
| `lib/backend-api` | Thin shared library with domain entities and API types. Modules reuse the domain model without pulling complex dependencies, keeping the app classpath small. |
| `lib/backend-data` | The heavy runtime: Spring Boot starters for JPA, REST, GraphQL, QueryDSL, Security, and Liquibase, plus repositories, controllers, and services. Builds on backend-api. |
| `lib/gateway-retail` | One example for the contract implementation in the gateway: implements the retail API from openapi/retail.yaml. Server interfaces are generated from the contract; builds on lib/gateway-base. |

### Slide 22 — Repository structure

- Title only + centered editable Consolas ASCII tree (`Add-CodeFragment`): no fragment title, no border/frame; short same-line description per node.
- Template for other code-fragment slides; QueryDSL still uses editor chrome via `Add-TwoColumnCode`.
- No chip, no cards, no extra text on the slide.

### Slide 25 — Truth model and precedence

- Title only + centered editable Consolas list (`Add-CodeFragment`), same layout as Repository structure.
- Six entries: code and tests, arc42, doc, openapi, openspec, obsidian.
- No chip, no cards.

### Slide 26 — Debuggable & observable

3 cards. Chip: Debuggable & observable.

| Card | Body highlights |
|---|---|
| Lifecycle logging | Controller Before/After hooks; REST (by HTTP verb) / GraphQL breakpoints; Hibernate SQL + bind values |
| Central exception mapping | Shared status + message mappers; breakpoints on expected exceptions; consistent log status/message |
| Extension points | API triad controllers; complex custom code in services with controller delegation |

### Slide 28 — In practice: Multi-module repository

3 cards. Chip: Modern delivery.

| Card | Body |
|---|---|
| Gradle multi-module | One repository with apps (backend, gateway, migrate) and shared libraries. Gradle replaces Maven as the single build for compile, test, and container images. |
| Automated quality | Renovate keeps dependencies current. Spotless keeps the code format consistent. Continuous integration checks the format, builds, tests with Testcontainers, and builds container images. |
| Local verification | Local Kubernetes with Rancher Desktop and k3s runs the whole system on a developer machine. Local load tests with k6 show how changes behave under load. |

### Slide 29 — In practice: Security and privacy

3 cards. Chip: Security by design.

| Card | Body |
|---|---|
| External identity provider | Keycloak is one option for managing user identities, authentication, and token issuance. The backend remains independent of the chosen identity provider by relying on a normalized JWT for authorization. |
| Token-based authorization | The backend is a Spring Security resource server. Security is a cross-cutting concern: configured once, not repeated in business code. Every request carries a JSON Web Token (JWT) with tenant id and roles, and the backend authorizes against it. |
| Tenant separation | Hibernate @TenantId takes the tenant from the token and scopes every query and mutation. Privacy by default: no tenant sees data of another one. |

### Slide 30 — In practice: Observability

3 cards. Chip: Debuggable & observable.

| Card | Body |
|---|---|
| Telemetry | OpenTelemetry through the Spring Boot starter: traces, metrics, and logs are correlated across gateway and backend without custom instrumentation code. |
| Transparency | Structured JSON logging makes events searchable. A SIEM evaluates security-relevant events. |
| Dashboards | Dashboards show technical and business facts together: response times, error rates, database load, and the use of business functions. Alerting reports failures and unusual load early. |

### Slide 31 — Performance — leave maximum room to tune

3 cards. Chips: Domain driven design + Modern delivery.

| Card | Body highlights |
|---|---|
| Clean model first | Leave room to tune; prioritize clean domain and APIs |
| Optimization flexibility | Performance-critical paths can be optimized in production without redesigning the architecture — for example, through database indexes, QueryDSL for execution-plan-optimized backend queries (e.g. statistics), Gateway-level caching for idempotency, or caching of picklist queries for rarely changing master data (e.g. contacts). |
| Prove it under load | Load tests; pays off most with a clean data model |

---

## Evidence mapping

- **Arc42:** solution strategy, building blocks, cross-cutting concepts (bird's-eye still draft).
- **This repository:** multi-module build; Sale-centric domain + REST/GraphQL/QueryDSL; OpenSpec/skills/guides; gateway skeleton and migrate job; no OTel; performance tuning deferred.

---

## How to rebuild

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build-pptx.ps1
```

Output: `first-look-architecture.pptx` next to the script.
