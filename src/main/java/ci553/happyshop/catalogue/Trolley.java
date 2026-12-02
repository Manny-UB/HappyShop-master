package ci553.happyshop.catalogue;

import java.util.ArrayList;

public class Trolley {

    // A list to hold products that the customer adds to their trolley
    private ArrayList<Product> products = new ArrayList<>();

    // Adds a product to the trolley
    // If the product already exists, it increments its ordered quantity by 1.
    public void addProduct(Product product) {
        boolean exists = false;

        for (Product p : products) {
            // We're checking if the product is already in the trolley
            if (p.getProductId().equals(product.getProductId())) {
                p.setOrderedQuantity(p.getOrderedQuantity() + 1);
                exists = true;
                break;
            }
        }

        // If the product doesn't exist in the trolley, we create a new entry with an initial ordered quantity of 1
        if (!exists) {
            Product newEntry = new Product(
                    product.getProductId(),
                    product.getProductDescription(),
                    product.getProductImageName(),
                    product.getUnitPrice(),
                    1,
                    product.getStockQuantity()
                );
                products.add(newEntry);
                // If it's a new product, then it adds a fresh entry with an initial quantity of 1
            }

        // This just sorts the products
        java.util.Collections.sort(products);
    }

    // Returns the list of products in the trolley
    public ArrayList<Product> getProducts() {
        return products;
    }

    public void clear() {
        products.clear();
    }
}
