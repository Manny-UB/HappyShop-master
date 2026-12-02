package ci553.happyshop.catalogue;

public class Product implements Comparable<Product> {
    private String proId;
    private String proDescription;
    private String proImageName;
    private double unitPrice;
    private int orderedQuantity =1; //The quantity of this product in the customer's order.
    private int stockQuantity;//

    // Constructor used to create a new product with ID, description, image name, price, and stock quantity
    public Product(String id, String des, String image, double aPrice, int stockQuantity) {
        proId = id;
        proDescription = des;
        proImageName = image;
        unitPrice = aPrice;
        this.stockQuantity = stockQuantity;
    }

    // Constructor used to create a new product with ID, description, image name, price, ordered quantity, and stock quantity
    // This constructor is useful when creating a product that is already *part* of an order where we already know what the ordered quantity is
    public Product(String id, String des, String image, double aPrice, int orderedQuantity, int stockQuantity) {
        proId = id;
        proDescription = des;
        proImageName = image;
        unitPrice = aPrice;
        this.orderedQuantity = orderedQuantity;
        this.stockQuantity = stockQuantity;
    }

    // Getter methods for product ID, description, image name, price, ordered quantity, and stock quantity
    public String getProductId() { return proId;}
    public String getProductDescription() { return proDescription;}
    public String getProductImageName() { return proImageName;}
    public double getUnitPrice() { return unitPrice;}
    public int getOrderedQuantity() { return orderedQuantity;}
    public int getStockQuantity() { return stockQuantity;}

    // Setter methods for ordered quantity and stock quantity
    public void setOrderedQuantity(int orderedQuantity) {
        this.orderedQuantity = orderedQuantity;
    }
    public void setStockQuantity(int stockQuantity){
        this.stockQuantity = stockQuantity;
    }

    // Compares this product with another product based on their IDs for sorting purposes
    @Override
    public int compareTo(Product otherProduct) {
        // Compare by product ID or any other attribute you want to sort by
        // For instance, if you want to sort by product ID (proId):
        return this.proId.compareTo(otherProduct.proId);
    }

    // Creates a formatted string containing ID, price (with 2 decimal places), stock amount, and description
    // Used in the Warehouse search page to display searched product information
    @Override
    public String toString() {
        String productInfo = String.format("Id: %s, £%.2f/unit, %s, \nstock: %d (last known)",
                          proId, unitPrice,proDescription, stockQuantity);
        return productInfo;
    }
}

