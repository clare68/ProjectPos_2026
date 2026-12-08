# Architecture — ProjectPos_2026

## Layers

```
+-----------------------------------------------+
| UI layer          pos.ui                       |
|   ConsoleApp (menu, scripted demo)             |
+-----------------------------------------------+
| Application logic / domain   pos.domain        |
|   Store, Register, Sale, SalesLineItem,        |
|   Payment, ReturnTransaction, ReturnLineItem,  |
|   Inventory, ProductCatalog,                   |
|   ProductSpecification, PaymentResult          |
+-----------------------------------------------+
| Technical services   pos.service               |
|   SaleRepository (+ InMemorySaleRepository),    |
|   ReceiptPrinter, AuditLog                     |
+-----------------------------------------------+
```

Dependencies point downwards only: `pos.ui` → `pos.domain` → `pos.service`.
The domain depends on `SaleRepository` as an interface (dependency inversion), so the
storage mechanism can be replaced without touching business rules.

## GRASP assignment

| Pattern | Applied to | Why |
| --- | --- | --- |
| Controller | `Register` | Single entry point for the system operations of both use cases. |
| Creator | `Sale` creates `SalesLineItem`; `ReturnTransaction` creates `ReturnLineItem` | The container aggregates the parts and must know them at creation time. |
| Information Expert | `ProductCatalog` (specification look-up), `SalesLineItem` (`getSubtotal`), `Sale` (`getTotal`, `quantityOf`) | The class holding the data computes the result. |
| Low Coupling / High Cohesion | `pos.service` behind interfaces; `PosException` | UI and storage details stay outside the domain. |
| Indirection / Protected Variations | `SaleRepository` | Storage variation is hidden behind a stable interface. |
| Polymorphism / Pure Fabrication | `ReceiptPrinter`, `AuditLog` | Formatting and logging are artificial services that do not belong to a domain concept. |

## Key collaborations

**enterItem(itemID, quantity)** — `ConsoleApp` → `Register.enterItem` →
`ProductCatalog.getSpecification` (Information Expert) → `Inventory.has` (stock check) →
`Sale.makeLineItem` (Creator) → running total back to the UI.

**makePayment(cash)** — `Register` → `Sale.addPayment` → balance check →
`Inventory.decrement` per line item → `SaleRepository.saveSale` →
`ReceiptPrinter.format` → `AuditLog.log` → `PaymentResult(change, receipt)`.

**endReturn()** — `Register` → `ReturnTransaction.getRefundTotal` →
`Inventory.increment` per returned line → `SaleRepository.saveReturn` → refund to the UI.

## Error handling

Business-rule violations are raised as `pos.domain.PosException` with a cashier-readable
message; the UI catches it and prints `ERROR: <message>` without terminating the session.
This covers the extension flows of the use cases (invalid item ID, insufficient payment,
item not part of the sale, over-refund, insufficient stock).
