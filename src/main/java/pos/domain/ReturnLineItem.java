package pos.domain;

/** One line of a return: how many units of an item are given back. */
public class ReturnLineItem {

    private final ProductSpecification spec;
    private final int quantity;

    public ReturnLineItem(ProductSpecification spec, int quantity) {
        this.spec = spec;
        this.quantity = quantity;
    }

    public ProductSpecification getSpec() {
        return spec;
    }

    public String getItemID() {
        return spec.getItemID();
    }

    public int getQuantity() {
        return quantity;
    }

    /** Refund for this line: the same unit price the customer paid. */
    public float getRefund() {
        return spec.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-4s %-24s %3d x %6.2f = %7.2f (refund)",
                spec.getItemID(), spec.getDescription(), quantity, spec.getPrice(), getRefund());
    }
}
