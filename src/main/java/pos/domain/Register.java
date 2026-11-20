package pos.domain;

import pos.service.AuditLog;
import pos.service.ReceiptPrinter;
import pos.service.SaleRepository;

/**
 * Controller (GRASP) for the Process Sale and Handle Returns use cases.
 *
 * <p>The UI layer talks to this class only. The Process Sale system operations
 * are implemented as methods: {@code makeNewSale}, {@code enterItem},
 * {@code endSale} and {@code makePayment}.</p>
 */
public class Register {

    private final String id;
    private final ProductCatalog catalog;
    private final Inventory inventory;
    private final SaleRepository repository;
    private final ReceiptPrinter printer;
    private final AuditLog auditLog;

    private Sale currentSale;
    private int saleCounter;

    public Register(String id, ProductCatalog catalog, Inventory inventory,
                    SaleRepository repository, ReceiptPrinter printer, AuditLog auditLog) {
        this.id = id;
        this.catalog = catalog;
        this.inventory = inventory;
        this.repository = repository;
        this.printer = printer;
        this.auditLog = auditLog;
    }

    public String getId() {
        return id;
    }

    public ProductCatalog getCatalog() {
        return catalog;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public SaleRepository getRepository() {
        return repository;
    }

    /** Use case Process Sale, step "cashier starts a new sale". */
    public Sale makeNewSale() {
        saleCounter++;
        currentSale = new Sale(String.format("S-%04d", saleCounter));
        auditLog.log("makeNewSale -> " + currentSale.getId());
        return currentSale;
    }

    /** Use case Process Sale, step "cashier enters item id and quantity". */
    public void enterItem(String itemID, int quantity) {
        if (currentSale == null) {
            throw new PosException("No sale in progress; start a new sale first");
        }
        if (quantity <= 0) {
            throw new PosException("Quantity must be greater than zero: " + quantity);
        }
        ProductSpecification spec = catalog.getSpecification(itemID);
        if (spec == null) {
            throw new PosException("Invalid item ID: " + itemID);
        }
        if (!inventory.has(itemID, quantity)) {
            throw new PosException("Insufficient stock for item " + itemID
                    + " (requested " + quantity + ", available " + inventory.getStock(itemID) + ")");
        }
        currentSale.makeLineItem(spec, quantity);
        auditLog.log("enterItem " + itemID + " x" + quantity
                + " -> running total " + String.format("%.2f", currentSale.getTotal()));
    }

    /** Use case Process Sale, step "cashier ends the sale"; returns the total due. */
    public float endSale() {
        if (currentSale == null) {
            throw new PosException("No sale in progress; start a new sale first");
        }
        if (currentSale.getLineItems().isEmpty()) {
            throw new PosException("Cannot end a sale without line items");
        }
        currentSale.becomeComplete();
        auditLog.log("endSale " + currentSale.getId()
                + " total " + String.format("%.2f", currentSale.getTotal()));
        return currentSale.getTotal();
    }

    /**
     * Use case Process Sale, step "cashier enters the cash tendered".
     *
     * @return the change due and the formatted receipt
     * @throws PosException when the cash tendered does not cover the total
     */
    public PaymentResult makePayment(float cashTendered) {
        if (currentSale == null) {
            throw new PosException("No sale in progress; start a new sale first");
        }
        if (!currentSale.isComplete()) {
            throw new PosException("Sale " + currentSale.getId() + " has not been ended yet");
        }
        currentSale.addPayment(new Payment(cashTendered));
        float balance = currentSale.getBalance();
        if (balance > 0.005f) {
            throw new PosException(String.format("Insufficient payment; still owed %.2f", balance));
        }
        float change = -balance;

        for (SalesLineItem line : currentSale.getLineItems()) {
            inventory.decrement(line.getItemID(), line.getQuantity());
        }
        repository.saveSale(currentSale);

        String receipt = printer.format(currentSale, change);
        String saleID = currentSale.getId();
        auditLog.log("makePayment " + saleID + " tendered " + String.format("%.2f", cashTendered)
                + " change " + String.format("%.2f", change) + " -> sale saved, inventory updated");

        currentSale = null;
        return new PaymentResult(saleID, change, receipt);
    }

    public Sale getCurrentSale() {
        return currentSale;
    }

}
