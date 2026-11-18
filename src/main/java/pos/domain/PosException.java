package pos.domain;

/**
 * Business-rule violation raised by the domain layer (invalid item, insufficient
 * stock, over-refund, ...). The UI layer catches it and shows the message.
 */
public class PosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PosException(String message) {
        super(message);
    }
}
