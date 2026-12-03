package pos.domain;

import pos.service.AuditLog;
import pos.service.ReceiptPrinter;
import pos.service.SaleRepository;

/**
 * Controller (GRASP) for the Process Sale and Handle Returns use cases.
 *
 * <p>The UI layer talks to this class only. All system operations of the two
 * use cases are implemented as methods: {@code makeNewSale}, {@code enterItem},
 * {@code endSale}, {@code makePayment}, {@code startReturn},
 * {@code enterReturnItem} and {@code endReturn}.</p>
 */
public class Register {

    private final String id;
    private final ProductCatalog catalog;
    private final Inventory inventory;
    private final SaleRepository repository;
    private final ReceiptPrinter printer;
    private final AuditLog auditLog;

    private Sale currentSale;
    private ReturnTransaction currentReturn;
    private int saleCounter;
    private int returnCounter;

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
        currentReturn = null;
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

    /** Use case Handle Returns, step "cashier starts a return for the referenced sale". */
    public ReturnTransaction startReturn(String saleID) {
        Sale original = repository.findSale(saleID);
        if (original == null) {
            throw new PosException("Unknown sale ID: " + saleID);
        }
        returnCounter++;
        currentSale = null;
        currentReturn = new ReturnTransaction(String.format("R-%04d", returnCounter), original);
        auditLog.log("startReturn " + currentReturn.getId() + " for sale " + saleID);
        return currentReturn;
    }

    /** Use case Handle Returns, step "cashier records a returned item". */
    public void enterReturnItem(String itemID, int quantity) {
        if (currentReturn == null) {
            throw new PosException("No return in progress; start a return first");
        }
        ProductSpecification spec = catalog.getSpecification(itemID);
        if (spec == null) {
            throw new PosException("Invalid item ID: " + itemID);
        }
        currentReturn.addReturnItem(spec, quantity);
        auditLog.log("enterReturnItem " + itemID + " x" + quantity
                + " -> refund so far " + String.format("%.2f", currentReturn.getRefundTotal()));
    }

    /** Use case Handle Returns, final step: compute the refund, restore stock, record the return. */
    public float endReturn() {
        if (currentReturn == null) {
            throw new PosException("No return in progress; start a return first");
        }
        if (currentReturn.getLineItems().isEmpty()) {
            throw new PosException("Cannot complete a return without returned items");
        }
        currentReturn.becomeComplete();
        float refund = currentReturn.getRefundTotal();
        for (ReturnLineItem line : currentReturn.getLineItems()) {
            inventory.increment(line.getItemID(), line.getQuantity());
        }
        repository.saveReturn(currentReturn);
        auditLog.log("endReturn " + currentReturn.getId()
                + " refund " + String.format("%.2f", refund) + " -> return saved, inventory restored");
        currentReturn = null;
        return refund;
    }

    public Sale getCurrentSale() {
        return currentSale;
    }

    public ReturnTransaction getCurrentReturn() {
        return currentReturn;
    }
}
