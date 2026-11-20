package pos.domain;

import java.util.LinkedHashMap;
import java.util.Map;

/** Stock levels per item ID. */
public class Inventory {

    private final Map<String, Integer> stock = new LinkedHashMap<>();

    public void setStock(String itemID, int quantity) {
        stock.put(itemID, quantity);
    }

    public int getStock(String itemID) {
        Integer qty = stock.get(itemID);
        return qty == null ? 0 : qty;
    }

    public boolean has(String itemID, int quantity) {
        return getStock(itemID) >= quantity;
    }

    /** Called when items leave the store (a sale). */
    public void decrement(String itemID, int quantity) {
        if (!has(itemID, quantity)) {
            throw new PosException("Insufficient stock for item " + itemID
                    + " (requested " + quantity + ", available " + getStock(itemID) + ")");
        }
        stock.put(itemID, getStock(itemID) - quantity);
    }

    /** Called when items come back to the store (a return). */
    public void increment(String itemID, int quantity) {
        stock.put(itemID, getStock(itemID) + quantity);
    }

    public Map<String, Integer> snapshot() {
        return new LinkedHashMap<>(stock);
    }
}
