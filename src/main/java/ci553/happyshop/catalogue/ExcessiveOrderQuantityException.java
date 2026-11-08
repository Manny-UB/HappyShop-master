package ci553.happyshop.catalogue;

// Thrown when a product's ordered quantity exceeds the maximum allowed limit of 50.
public class ExcessiveOrderQuantityException extends Exception {
    public ExcessiveOrderQuantityException(String message) {
        super(message);
    }
}