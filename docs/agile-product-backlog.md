# Product Backlog — ProjectPos_2026

Agile method: **Scrum**. Requirements are expressed as epics and user stories, estimated
in story points, and prioritised by business value.

Story points: 1 (trivial) – 2 (small) – 3 (medium) – 5 (large) – 8 (very large).

## Epic 1 — Process Sale

| ID | User story | Points | Priority |
| --- | --- | --- | --- |
| US1 | As a cashier, I want to start a new sale so that I can record the items a customer buys. | 1 | High |
| US2 | As a cashier, I want to enter each item by its ID and quantity so that the system shows the running total and line-item details. | 3 | High |
| US3 | As a cashier, I want to end the sale and see the total so that the customer knows the amount to pay. | 2 | High |
| US4 | As a cashier, I want to accept a cash payment so that the system records the payment and computes the change. | 3 | High |
| US5 | As a cashier, I want the system to update the inventory so that stock levels stay accurate. | 3 | High |
| US6 | As a cashier, I want a receipt to be produced so that the customer receives proof of purchase. | 2 | Medium |

## Epic 2 — Handle Returns

| ID | User story | Points | Priority |
| --- | --- | --- | --- |
| US7 | As a cashier, I want to start a return and record each returned item so that the return is logged. | 2 | High |
| US8 | As a cashier, I want the system to validate a returned item against the original sale so that returns are legitimate. | 5 | High |
| US9 | As a cashier, I want the system to compute and record the refund so that the return is completed. | 3 | High |
| US10 | As a cashier, I want the inventory to be restored for returned items so that stock stays accurate. | 2 | Medium |

Total committed scope: **26 story points** (Epic 1: 14, Epic 2: 12).

## Prioritisation rule

MoSCoW is applied at sprint planning:

* **Must** — the main success scenario of both use cases (US1–US5, US7–US9).
* **Should** — receipt printing, inventory restoration (US6, US10).
* **Could** — credit-card payment authorisation, discount handling (not scheduled).
* **Won't (this release)** — multi-register synchronisation, reporting, customer accounts.

## Definition of Done

A user story is done when: the code is on its feature branch, merged into `main`,
the corresponding JUnit test passes, the scenario has been demonstrated in the demo run,
and the event is written to `audit.log`.
