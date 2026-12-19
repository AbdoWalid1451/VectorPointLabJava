package services;

/** An input is outside the mathematical domain (e.g. negative radius). */
public class MathDomainException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public MathDomainException(String message) {
        super(message);
    }
}
