package pos.domain;

/** One line of a sale: a product specification plus the quantity sold. */
public class SalesLineItem {

    private final ProductSpecification spec;
    private final int quantity;

    public SalesLineItem(ProductSpecification spec, int quantity) {
        if (quantity <= 0) {
            throw new PosException("Quantity must be greater than zero: " + quantity);
        }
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

    /** Expert: the line knows its own specification and quantity, so it computes its subtotal. */
    public float getSubtotal() {
        return spec.getPrice() * quantity;
    }

    public String getDescription() {
        return spec.getDescription();
    }

    @Override
    public String toString() {
        return String.format("%-4s %-24s %3d x %6.2f = %7.2f",
                spec.getItemID(), spec.getDescription(), quantity, spec.getPrice(), getSubtotal());
    }
}
