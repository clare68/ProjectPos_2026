# ProjectPos_2026

Point-of-Sale (POS) system for a small supermarket.
Coursework for **Software Engineering Practice** (NUIST / SETU), developed with an agile
process (Scrum) and object-oriented analysis and design (Larman, *Applying UML and Patterns*).

The system implements the two required business functions:

| Use case | System operations |
| --- | --- |
| **Process Sale** | `makeNewSale`, `enterItem`, `endSale`, `makePayment` |
| **Handle Returns** | `startReturn`, `enterReturnItem`, `endReturn` |

## Technology

* Java 11+ (developed and tested with OpenJDK 17)
* Maven project layout (`pom.xml`, optional — the code also compiles with plain `javac`)
* JUnit 5 for the unit tests
* Console UI; no external runtime dependencies

## Architecture

Three relaxed layers, dependencies point downwards:

```
pos.ui        UI layer              ProcessSaleFrame (Swing), ConsoleApp (menu + scripted demo)
pos.domain    Application logic     Store, Register, Sale, SalesLineItem, Payment,
                                    ReturnTransaction, ReturnLineItem, Inventory,
                                    ProductCatalog, ProductSpecification
pos.service   Technical services    SaleRepository (+ in-memory implementation),
                                    ReceiptPrinter, AuditLog
```

The `Register` class is the GRASP **Controller** for both use cases; the product
look-up is delegated to `ProductCatalog` (Information Expert); `Sale` creates its own
`SalesLineItem`s (Creator). See `docs/architecture.md` for the mapping to the report.

## Build and run

With Maven:

```bash
mvn test                 # run the unit tests
mvn -q package           # build target/ProjectPos_2026.jar
```

With plain JDK (no Maven required):

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out pos.ui.ConsoleApp          # interactive menu
java -cp out pos.ui.ConsoleApp --demo   # scripted Process Sale + Handle Returns run
java -cp out pos.ui.ProcessSaleFrame    # Swing window for Process Sale
```

A demo run appends its events to `audit.log`.

## Interactive menu

```
[1] New sale            [2] Enter item
[3] End sale            [4] Make payment
[5] Start return        [6] Enter returned item
[7] End return          [8] Show catalog
[9] Show stock          [0] Exit
```

## Seeded demo data

| Item ID | Description | Price |
| --- | --- | --- |
| 1001 | Apple 1kg | 6.50 |
| 1002 | Milk 1L | 12.80 |
| 1003 | Bread 500g | 8.50 |
| 1004 | Eggs (10) | 15.90 |
| 1005 | Rice 5kg | 45.00 |
| 1006 | Cola 330ml | 3.50 |

## Branching model

Every member codes on a dedicated branch; finished work is merged into `main` and the
branch is kept (assignment requirement — do not delete branches).

| Branch | Scope |
| --- | --- |
| `main` | integration branch, always runnable |
| `feature/process-sale` | Sale / SalesLineItem / Payment / Register sale operations, receipt |
| `feature/handle-returns` | ReturnTransaction / ReturnLineItem / Register return operations |
| `feature/persistence-audit` | repository, audit log, docs |

Commit messages follow the `feat: / fix: / test: / docs: / chore:` convention.

## Documentation

* `docs/agile-product-backlog.md` — epics and user stories (Part 1 of the report)
* `docs/sprint-plan.md` — sprint goals, time-boxes, burndown data
* `docs/architecture.md` — layers, key classes and GRASP pattern assignment

## Author

Cao Lixing — NUIST ID 202383890003
