package pos.domain;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Information Expert for product descriptions: it owns every
 * ProductSpecification and answers look-ups by item ID.
 */
public class ProductCatalog {

    private final Map<String, ProductSpecification> specifications = new LinkedHashMap<>();

    public void addSpecification(ProductSpecification spec) {
        specifications.put(spec.getItemID(), spec);
    }

    /** @return the matching specification, or {@code null} when the ID is unknown. */
    public ProductSpecification getSpecification(String itemID) {
        return specifications.get(itemID);
    }

    public Collection<ProductSpecification> getAll() {
        return specifications.values();
    }

    public int size() {
        return specifications.size();
    }
}
