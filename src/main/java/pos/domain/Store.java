package pos.domain;

import pos.service.AuditLog;
import pos.service.ReceiptPrinter;
import pos.service.SaleRepository;

/**
 * A store owns its catalog, its inventory and one or more registers. This is
 * the small composition root used by the console UI and by the tests.
 */
public class Store {

    private final String name;
    private final ProductCatalog catalog;
    private final Inventory inventory;
    private final Register register;

    public Store(String name, ProductCatalog catalog, Inventory inventory,
                 SaleRepository repository, AuditLog auditLog) {
        this.name = name;
        this.catalog = catalog;
        this.inventory = inventory;
        this.register = new Register("REG-01", catalog, inventory, repository,
                new ReceiptPrinter(name), auditLog);
    }

    /** Demo data: a handful of supermarket items. */
    public static Store createDefault(SaleRepository repository, AuditLog auditLog) {
        ProductCatalog catalog = new ProductCatalog();
        addItem(catalog, "1001", "Apple 1kg", 6.50f);
        addItem(catalog, "1002", "Milk 1L", 12.80f);
        addItem(catalog, "1003", "Bread 500g", 8.50f);
        addItem(catalog, "1004", "Eggs (10)", 15.90f);
        addItem(catalog, "1005", "Rice 5kg", 45.00f);
        addItem(catalog, "1006", "Cola 330ml", 3.50f);

        Inventory inventory = new Inventory();
        //              itemID  stock
        inventory.setStock("1001", 120);
        inventory.setStock("1002", 60);
        inventory.setStock("1003", 40);
        inventory.setStock("1004", 30);
        inventory.setStock("1005", 25);
        inventory.setStock("1006", 200);

        return new Store("NUIST Mini Market", catalog, inventory, repository, auditLog);
    }

    private static void addItem(ProductCatalog catalog, String id, String description, float price) {
        catalog.addSpecification(new ProductSpecification(id, description, price));
    }

    public String getName() {
        return name;
    }

    public ProductCatalog getCatalog() {
        return catalog;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Register getRegister() {
        return register;
    }
}
