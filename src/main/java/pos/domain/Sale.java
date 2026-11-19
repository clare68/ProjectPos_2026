package pos.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A sale transaction: the set of line items a customer buys in one visit,
 * plus the payment(s) tendered for it.
 */
public class Sale {

    private final String id;
    private final LocalDateTime createdAt;
    private final List<SalesLineItem> lineItems = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private boolean complete;

    public Sale(String id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Creator: a Sale creates the SalesLineItems that record its own content. */
    public void makeLineItem(ProductSpecification spec, int quantity) {
        if (complete) {
            throw new PosException("Sale " + id + " is already complete");
        }
        lineItems.add(new SalesLineItem(spec, quantity));
    }

    public float getTotal() {
        float total = 0;
        for (SalesLineItem line : lineItems) {
            total += line.getSubtotal();
        }
        return total;
    }

    public void becomeComplete() {
        this.complete = true;
    }

    public boolean isComplete() {
        return complete;
    }

    public void addPayment(Payment payment) {
        payments.add(payment);
    }

    public float getTendered() {
        float sum = 0;
        for (Payment p : payments) {
            sum += p.getAmountTendered();
        }
        return sum;
    }

    /** Amount still owed; negative means the customer overpaid (change due). */
    public float getBalance() {
        return getTotal() - getTendered();
    }

    /** How many units of an item appear on this sale. */
    public int quantityOf(String itemID) {
        int qty = 0;
        for (SalesLineItem line : lineItems) {
            if (line.getItemID().equals(itemID)) {
                qty += line.getQuantity();
            }
        }
        return qty;
    }

    public List<SalesLineItem> getLineItems() {
        return Collections.unmodifiableList(lineItems);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
}
