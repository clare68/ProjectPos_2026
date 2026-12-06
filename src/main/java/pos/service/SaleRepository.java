package pos.service;

import pos.domain.ReturnTransaction;
import pos.domain.Sale;

/**
 * Technical-services boundary used by the domain layer to store and look up
 * completed sales and returns. The domain depends on this interface only, so
 * the storage mechanism (memory, file, database) can be replaced.
 */
public interface SaleRepository {

    void saveSale(Sale sale);

    Sale findSale(String saleID);

    void saveReturn(ReturnTransaction returnTransaction);

    ReturnTransaction findReturn(String returnID);

    int saleCount();
}
