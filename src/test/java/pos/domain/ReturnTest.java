package pos.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pos.service.AuditLog;
import pos.service.InMemorySaleRepository;
import pos.service.SaleRepository;

/** Tests for the Handle Returns use case. */
class ReturnTest {

    private Store store;
    private Register register;
    private SaleRepository repository;
    private String saleID;

    @BeforeEach
    void setUp() {
        repository = new InMemorySaleRepository();
        store = Store.createDefault(repository, new AuditLog());
        register = store.getRegister();

        register.makeNewSale();
        register.enterItem("1002", 2);   // 12.80 x 2
        register.enterItem("1006", 1);   // 3.50
        register.endSale();
        saleID = register.makePayment(50.00f).getSaleID();
    }

    @Test
    void refundEqualsPricePaidAndStockIsRestored() {
        int stockBefore = store.getInventory().getStock("1002");
        register.startReturn(saleID);
        register.enterReturnItem("1002", 1);
        float refund = register.endReturn();

        assertEquals(12.80f, refund, 0.001f);
        assertEquals(stockBefore + 1, store.getInventory().getStock("1002"));
        assertTrue(repository.findReturn("R-0001") != null);
    }

    @Test
    void cannotReturnItemThatWasNotPurchased() {
        register.startReturn(saleID);
        PosException e = assertThrows(PosException.class, () -> register.enterReturnItem("1005", 1));
        assertTrue(e.getMessage().contains("was not part of sale"));
    }

    @Test
    void cannotReturnMoreUnitsThanPurchased() {
        register.startReturn(saleID);
        register.enterReturnItem("1002", 2);
        assertThrows(PosException.class, () -> register.enterReturnItem("1002", 1));
    }

    @Test
    void returnRequiresAnExistingSale() {
        assertThrows(PosException.class, () -> register.startReturn("S-9999"));
    }
}
