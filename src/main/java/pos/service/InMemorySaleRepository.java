package pos.service;

import java.util.LinkedHashMap;
import java.util.Map;

import pos.domain.ReturnTransaction;
import pos.domain.Sale;

/** In-memory implementation of {@link SaleRepository} used by the demo and tests. */
public class InMemorySaleRepository implements SaleRepository {

    private final Map<String, Sale> sales = new LinkedHashMap<>();
    private final Map<String, ReturnTransaction> returns = new LinkedHashMap<>();

    @Override
    public void saveSale(Sale sale) {
        sales.put(sale.getId(), sale);
    }

    @Override
    public Sale findSale(String saleID) {
        return sales.get(saleID);
    }

    @Override
    public void saveReturn(ReturnTransaction returnTransaction) {
        returns.put(returnTransaction.getId(), returnTransaction);
    }

    @Override
    public ReturnTransaction findReturn(String returnID) {
        return returns.get(returnID);
    }

    @Override
    public int saleCount() {
        return sales.size();
    }
}
