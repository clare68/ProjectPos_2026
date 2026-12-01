package pos.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A return transaction against a previous sale. It validates every returned
 * item against the original sale so that a customer cannot return more units
 * than were bought.
 */
public class ReturnTransaction {

    private final String id;
    private final Sale originalSale;
    private final LocalDateTime createdAt;
    private final List<ReturnLineItem> lineItems = new ArrayList<>();
    private boolean complete;

    public ReturnTransaction(String id, Sale originalSale) {
        if (originalSale == null) {
            throw new PosException("A return must reference an existing sale");
        }
        this.id = id;
        this.originalSale = originalSale;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Sale getOriginalSale() {
        return originalSale;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void addReturnItem(ProductSpecification spec, int quantity) {
        if (complete) {
            throw new PosException("Return " + id + " is already complete");
        }
        if (quantity <= 0) {
            throw new PosException("Return quantity must be greater than zero: " + quantity);
        }
        int purchased = originalSale.quantityOf(spec.getItemID());
        if (purchased == 0) {
            throw new PosException("Item " + spec.getItemID()
                    + " was not part of sale " + originalSale.getId());
        }
        int alreadyReturned = returnedQuantityOf(spec.getItemID());
        if (alreadyReturned + quantity > purchased) {
            throw new PosException("Cannot return " + (alreadyReturned + quantity) + " unit(s) of "
                    + spec.getItemID() + "; only " + purchased + " were purchased");
        }
        lineItems.add(new ReturnLineItem(spec, quantity));
    }

    public int returnedQuantityOf(String itemID) {
        int qty = 0;
        for (ReturnLineItem line : lineItems) {
            if (line.getItemID().equals(itemID)) {
                qty += line.getQuantity();
            }
        }
        return qty;
    }

    public float getRefundTotal() {
        float total = 0;
        for (ReturnLineItem line : lineItems) {
            total += line.getRefund();
        }
        return total;
    }

    public void becomeComplete() {
        this.complete = true;
    }

    public boolean isComplete() {
        return complete;
    }

    public List<ReturnLineItem> getLineItems() {
        return Collections.unmodifiableList(lineItems);
    }
}
