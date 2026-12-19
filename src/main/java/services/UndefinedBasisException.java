package services;

/** The local orthonormal basis does not exist at the evaluation point. */
public class UndefinedBasisException extends MathDomainException {
    private static final long serialVersionUID = 1L;

    public UndefinedBasisException(String message) {
        super(message);
    }
}
