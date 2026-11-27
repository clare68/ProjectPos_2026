package pos.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pos.service.AuditLog;
import pos.service.InMemorySaleRepository;
import pos.service.SaleRepository;

/** Tests for the Process Sale use case. */
class SaleTest {

    private Store store;
    private Register register;
    private SaleRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemorySaleRepository();
        store = Store.createDefault(repository, new AuditLog());
        register = store.getRegister();
    }

    @Test
    void runningTotalMatchesLineItems() {
        Sale sale = register.makeNewSale();
        register.enterItem("1001", 2);   // 6.50 x 2
        register.enterItem("1002", 1);   // 12.80
        assertEquals(25.80f, sale.getTotal(), 0.001f);
        assertEquals(2, sale.getLineItems().size());
    }

    @Test
    void paymentRecordsSaleUpdatesInventoryAndReturnsChange() {
        register.makeNewSale();
        register.enterItem("1001", 2);
        register.endSale();

        int stockBefore = store.getInventory().getStock("1001");
        PaymentResult result = register.makePayment(20.00f);

        assertEquals(7.00f, result.getChange(), 0.001f);
        assertEquals(1, repository.saleCount());
        assertEquals(stockBefore - 2, store.getInventory().getStock("1001"));
        assertTrue(result.getReceipt().contains("TOTAL"));
    }

    @Test
    void insufficientPaymentIsRejected() {
        register.makeNewSale();
        register.enterItem("1005", 1);
        register.endSale();
        PosException e = assertThrows(PosException.class, () -> register.makePayment(10.00f));
        assertTrue(e.getMessage().contains("still owed"));
    }

    @Test
    void invalidItemIDIsRejected() {
        register.makeNewSale();
        assertThrows(PosException.class, () -> register.enterItem("9999", 1));
    }

    @Test
    void saleCannotBeEndedWithoutLineItems() {
        register.makeNewSale();
        assertThrows(PosException.class, () -> register.endSale());
    }

    @Test
    void saleIsNotCompleteBeforeEndSale() {
        Sale sale = register.makeNewSale();
        register.enterItem("1003", 1);
        assertFalse(sale.isComplete());
        register.endSale();
        assertTrue(sale.isComplete());
    }
}
