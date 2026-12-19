package services;

/** The operation is undefined for a zero-length vector. */
public class ZeroVectorException extends MathDomainException {
    private static final long serialVersionUID = 1L;

    public ZeroVectorException(String message) {
        super(message);
    }
}
