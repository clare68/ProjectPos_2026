package pos.domain;

/** Description of a product (item) sold in the store. */
public class ProductSpecification {

    private final String itemID;
    private final String description;
    private final float price;

    public ProductSpecification(String itemID, String description, float price) {
        this.itemID = itemID;
        this.description = description;
        this.price = price;
    }

    public String getItemID() {
        return itemID;
    }

    public String getDescription() {
        return description;
    }

    public float getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return itemID + " " + description + " " + String.format("%.2f", price);
    }
}
