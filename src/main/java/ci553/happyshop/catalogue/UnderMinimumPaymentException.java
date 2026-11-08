package ci553.happyshop.catalogue;

// Thrown when a customer attempts to check out with a total payment less than £5
public class UnderMinimumPaymentException extends Exception {
    public UnderMinimumPaymentException(String message) {
        super(message);
    }
}