package ci553.happyshop.storageAccess;

import ci553.happyshop.catalogue.Product;
import java.util.ArrayList;
import java.util.List;

// The DatabaseRW interface defines the contract for interacting with the product database.
// It is currently implemented by the DerbyRW class, which provides the actual functionality.

// Responsibilities:
// - Searching for products by keyword or product ID.
// - Performing stock updates and validations during purchases.
// - Updating, deleting, or inserting products.
// - Checking whether a product exists.

// Why use this interface:
// Introducing this interface allows for better separation of specification and implementation,
// making the system more adaptable and maintainable.

// Ease of Substitution: If the application switches to a different database system
  // (e.g., from Derby to MySQL or SQLite), a new implementation can be provided without affecting other components
// Improved Testability**: During testing, mock implementations can simulate database behaviour,
  // enabling effective testing without requiring a live database connection.

public interface DatabaseRW {

    // Searches for products using a query string
    // First attempts to find a product by exact ID match
    // If no match is found, performs a keyword search on the product description
    // Returns a list of matching products (empty if none found)
    ArrayList<Product> searchProducts(String query);

    // Searches for a product by its unique product ID
    // Returns the matching product, or null if not found
    Product searchProductById(String id);

    // Searches for products whose description contains the given keyword
    // Returns a list of matching products (empty if none found)
    ArrayList<Product> searchProductByKeyword(String keyword);

    // Attempts to purchase (reduce stocks of) the given list of products
    // If all requested quantities are available, stocks are reduced and an empty list is returned
    // If any product does not have sufficient stock, no stock is updated and a list of
    // all insufficient products is returned
    ArrayList<Product> purchaseStocks(ArrayList<Product> proList);

    // This method is used to update product details and adjust stock quantity in the database
    // It returns a DbOperationResult indicating the outcome of the operation
    DbOperationResult updateProduct(String id, String des, double price, String imageName, int stockChangeBy);

    // This method is used to insert a new product into the database
    // It returns true if the insertion was successful, or false if a product with the same ID already exists or if the insertion failed
    boolean insertNewProduct(String id, String des, double price, String imageName, int stock);

    // This method is used to delete a product from the database based on its ID
    // It returns true if the deletion was successful, or false if the product was not found
    boolean deleteProduct(String id);

    // This method checks whether a product with the given ID exists in the database
    // It returns true if the product exists, or false if it does not
    boolean productExists(String productId);

}


