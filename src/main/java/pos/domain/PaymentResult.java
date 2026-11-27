package pos.domain;

/** Outcome of a completed payment: the change handed back and the receipt text. */
public class PaymentResult {

    private final String saleID;
    private final float change;
    private final String receipt;

    public PaymentResult(String saleID, float change, String receipt) {
        this.saleID = saleID;
        this.change = change;
        this.receipt = receipt;
    }

    public String getSaleID() {
        return saleID;
    }

    public float getChange() {
        return change;
    }

    public String getReceipt() {
        return receipt;
    }
}
