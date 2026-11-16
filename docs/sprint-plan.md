# Sprint Plan — ProjectPos_2026

Time-boxes: three one-week sprints (Scrum). If the scope does not fit, scope is removed —
the sprint length never changes.

## Sprint 1 — Requirements and environment (week 1)

* Goal: a shared repository, a prioritised backlog, and an agreed architecture.
* Stories: US1, US2 (design only), setup tasks.
* Deliverables: GitHub repository `ProjectPos_2026`, branch per member, product backlog,
  package diagram (UI / Domain / Services).
* Demo: repository walk-through, backlog review with the stakeholder.

## Sprint 2 — Core Process Sale (week 2)

* Goal: a customer can be served end-to-end at the register.
* Stories: US1–US6.
* Deliverables: `ProductSpecification`, `ProductCatalog`, `SalesLineItem`, `Sale`,
  `Payment`, `Register` sale operations, `ReceiptPrinter`, console UI, unit tests.
* Demo: Process Sale main success scenario plus extension 3a (invalid item ID).

## Sprint 3 — Returns, persistence, integration (week 3)

* Goal: complete the second use case and make the system demonstrable.
* Stories: US7–US10, plus technical debt items.
* Deliverables: `ReturnTransaction`, `ReturnLineItem`, `Register` return operations,
  `SaleRepository` + in-memory implementation, `AuditLog`, scripted `--demo` run,
  retrospective notes.
* Demo: Handle Returns main success scenario plus extension 4a (item not in the sale).

## Burndown data (story points remaining, end of day)

The sprint begins with 8 points of committed work; the ideal line falls linearly from 8 to 0.

| Day | Ideal | Sprint 1 actual | Sprint 2 actual | Sprint 3 actual |
| --- | --- | --- | --- | --- |
| 0 | 8.0 | 8.0 | 9.0 | 9.0 |
| 1 | 6.4 | 7.5 | 8.0 | 8.0 |
| 2 | 4.8 | 6.0 | 6.5 | 6.5 |
| 3 | 3.2 | 4.5 | 5.0 | 4.0 |
| 4 | 1.6 | 3.0 | 2.5 | 2.0 |
| 5 | 0.0 | 1.0 | 1.0 | 0.0 |

Sprint 2 carried one unplanned defect fix (invalid item ID error path), which is why the
actual line drifts above the ideal line until day 5.

## Retrospective — Sprint 3

* **Went well:** small increments kept `main` runnable; every story had a test.
* **Problem:** the return-validation rule (never return more units than purchased) was
  discovered during the sprint, not at analysis time.
* **Action:** write the extension flows of a use case together with its main success
  scenario in the next project; keep the failing test first (TDD).
