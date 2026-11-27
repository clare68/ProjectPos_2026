package pos.domain;

/** A cash payment made against a sale. */
public class Payment {

    private final float amountTendered;

    public Payment(float amountTendered) {
        if (amountTendered < 0) {
            throw new PosException("Payment amount cannot be negative");
        }
        this.amountTendered = amountTendered;
    }

    public float getAmountTendered() {
        return amountTendered;
    }
}
