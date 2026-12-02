package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.ProductListFormatter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import ci553.happyshop.catalogue.UnderMinimumPaymentException;
import ci553.happyshop.catalogue.ExcessiveOrderQuantityException;

public class CustomerModel {

    // Part of the MVC architecture
    public CustomerView cusView;
    // The model holds the data and business logic for the customer client
    private DatabaseRW databaseRW;
    // Product found from the search operation
    private Product searchResult =null;
    // Holds the products currently in the customer's trolley
    private Trolley trolley =  new Trolley();

    // Handles product removal notifications during checkout
    RemoveProductNotifier removeProductNotifier = new RemoveProductNotifier();
    private String searchResultImageName = "imageHolder.jpg";
                    // Image file name representing the current search result.
                    // - Product image if a product is found
                   // - Default placeholder image otherwise
    private String searchResultProductText = "No product has been searched yet";
                  // Textual representation of the product from the search result.
                  // - Shows product details (e.g. "0001, 40-inch TV, ...") if found
                 // - Otherwise shows a status message
    private String trolleyContentsText = "";
                 // Textual representation of current trolley contents,
                 // used for display in the Trolley page
    private String receiptContentsText = "";
                 // Textual representation of the generated receipt after checkout,
                // used for display in the Receipt page

    // Dependency Injection via constructor
    public CustomerModel(DatabaseRW databaseRW){
        this.databaseRW = databaseRW;
    }

    // Searches a product by ID or keyword, updates the search result and product text, and refreshes the view
    void search(){
        String productId = cusView.tfId.getText().trim();
        String keyword = cusView.tfKeyword.getText().trim();

        // If both productId and keyword are empty, prompts the user to enter a ProductID
        if(!productId.isEmpty()) {
            // Searches for a product by its ID
            searchResult = databaseRW.searchProductById(productId);
            // If a product is found and it has stock available, updates the search result text with product details
            if (searchResult != null && searchResult.getStockQuantity() > 0) {
                double unitPrice = searchResult.getUnitPrice();
                String description = searchResult.getProductDescription();
                int stock = searchResult.getStockQuantity();
                String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f", productId, description, unitPrice);
                String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";
                searchResultProductText = baseInfo + quantityInfo;
                System.out.println(searchResultProductText);
            // If the product is found but has no stock, informs the user that the product is out of stock
            } else if (searchResult != null && searchResult.getStockQuantity() <= 0) {
                searchResult = null;
                searchResultProductText = "Product " + productId + " is out of stock";
                System.out.println("Product " + productId + " is out of stock");
            // If no product is found with the given ID, informs the user accordingly
            } else {
                searchResult = null;
                searchResultProductText = "No Product was found with ID " + productId;
                System.out.println("No Product was found with ID " + productId);
            }
        // If the productId is empty but a keyword is provided, searches for products by keyword
        }else if(!keyword.isEmpty()) {
            ArrayList<Product> matches = databaseRW.searchProductByKeyword(keyword);
            // Falls back to keyword search if ID is empty but a keyword is provided
            ArrayList<Product> availableMatches = new ArrayList<>();
            for (Product p : matches) {
                if (p.getStockQuantity() > 0) {
                    availableMatches.add(p);
                }
            }

            // If available matches are found, picks the first match to show its image and details
            if (!availableMatches.isEmpty()) {
                searchResult = availableMatches.get(0);
                double unitPrice = searchResult.getUnitPrice();
                String description = searchResult.getProductDescription();
                int stock = searchResult.getStockQuantity();
                // Constructs the base information string and adds stock information if stock is less than 100
                String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f", searchResult.getProductId(), description, unitPrice);
                String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";

                // If available matches are found, adds a note about the number of matches to the search result text
                if (availableMatches.size() > 1) {
                    searchResultProductText = baseInfo + quantityInfo + "\n(Note: " + availableMatches.size() + " matches found for '" + keyword + "')";
                // If only one match is found, simply shows the product details without the note
                } else {
                    searchResultProductText = baseInfo + quantityInfo;
                }
                System.out.println(searchResultProductText);
            // If no available matches are found, informs the user that no products were found for the given keyword
            }else{
                searchResult = null;
                searchResultProductText = "No products found matching keyword: " + keyword;
                System.out.println("No products found for keyword: " + keyword);
            }
        // If both productId and keyword are empty, prompts the user to enter a ProductID
        }else{
            searchResult =null;
            searchResultProductText = "Please type ProductID";
            System.out.println("Please type ProductID.");
        }
        updateView();
    }

    // Adds the currently searched product to the trolley, updates the trolley contents text, and refreshes the view
    void addToTrolley(){
        // If a product was found in the search, adds it to the trolley and updates the trolley contents text
        if(searchResult != null){
            trolley.addProduct(searchResult);
            makeOrganizedTrolley();
            trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
        }
        // If no product was found in the search, prompts the user to search for an available product before adding it to the trolley
        else{
            searchResultProductText = "Please search and get an available product before adding to trolley";
            System.out.println("must search and get an available product before add to trolley");
        }
        // Clear receipt to switch back to trolleyPage (receipt shows only when not empty)
        receiptContentsText ="";
        updateView();
    }

    // Sorts the products in the trolley by their product IDs to maintain an organised display
    void makeOrganizedTrolley(){
        java.util.Collections.sort(trolley.getProducts());
    }

    // Displays order history from OrderHub, updates the receipt contents text, and refreshes the view
    void showOrderHistory() {
        OrderHub orderHub = OrderHub.getOrderHub();
        ArrayList<Order> history = orderHub.getOrderHistory();

        // If the order history is empty, informs the user that no orders have been placed yet during this session
        if (history.isEmpty()) {
            receiptContentsText = "ORDER HISTORY:\n\nNo orders have been placed yet during this session.";
        // If there are orders in the history, constructs a detailed string of each order and its products
        } else {
            StringBuilder sb = new StringBuilder("PAST ORDER HISTORY:\n\n");
            for (Order o : history) {
                sb.append(String.format("Order ID: %d\nDate/Time: %s\n%s\n-----------------------------------\n",
                        o.getOrderId(),
                        o.getOrderedDateTime(),
                        ProductListFormatter.buildString(o.getProductList())
                ));
            }
            // Sets the receipt contents text to the constructed order history string
            receiptContentsText = sb.toString();
        }
        // Automatically switches the view to the receipt page and displays the text
        updateView();

    }

    // Handles the checkout process
    public void checkOut()  {
        // If the trolley is not empty, proceeds with the checkout process
        if(!trolley.getProducts().isEmpty()) {
            // Calculates the total payment of the trolley
            double totalPayment = 0.0;
            for (Product p : trolley.getProducts()) {
                totalPayment += p.getUnitPrice() * p.getOrderedQuantity();
            }

            // Try-catch for custom exceptions
            try {
                // Checks for excessive quantity (has to be below 50)
                for (Product p : trolley.getProducts()) {
                    // If any product quantity exceeds 50, throws an ExcessiveOrderQuantityException with a detailed message
                    if (p.getOrderedQuantity() > 50) {
                        throw new ExcessiveOrderQuantityException(
                                String.format("Product %s (%s) has quantity %d. Maximum allowed order quantity is 50.",
                                        p.getProductId(), p.getProductDescription(), p.getOrderedQuantity())
                        );
                    }
                }

                // Checks for minimum payment (can't be below £5)
                if (totalPayment < 5.0) {
                    throw new UnderMinimumPaymentException(
                            String.format("Total payment is £%.2f. Minimum required checkout amount is £5.00.", totalPayment)
                    );
                }

                // Groups products by their productId to optimize database queries and updates
                ArrayList<Product> groupedProducts = groupProductsById(trolley.getProducts());
                ArrayList<Product> insufficientProducts = databaseRW.purchaseStocks(groupedProducts);

                if (insufficientProducts.isEmpty()) {
                    // If stock is sufficient for all products, get OrderHub and tell it to make a new Order
                    OrderHub orderHub = OrderHub.getOrderHub();
                    Order theOrder = orderHub.newOrder(trolley.getProducts());
                    trolley.clear();
                    removeProductNotifier.closeNotifierWindow();
                    // Closes any stock warning popups
                    trolleyContentsText = "";
                    searchResult = null;
                    searchResultProductText = "Thank you for shopping with us.";
                    receiptContentsText = String.format(
                            "Order_ID: %s\nOrdered_Date_Time: %s\n%s",
                            theOrder.getOrderId(),
                            theOrder.getOrderedDateTime(),
                            ProductListFormatter.buildString(theOrder.getProductList())
                    );
                    System.out.println(receiptContentsText);
                // If there are products with insufficient stock, sends an error message and removes those products from the trolley
                } else {
                    StringBuilder errorMsg = new StringBuilder();
                    // Sends an error message to the RemoveProductNotifier window, listing the products with insufficient stock
                    for (Product p : insufficientProducts) {
                        errorMsg.append("\u2022 " + p.getProductId()).append(", ")
                                .append(p.getProductDescription()).append(" (Only ")
                                .append(p.getStockQuantity()).append(" available, ")
                                .append(p.getOrderedQuantity()).append(" requested)\n");
                    }
                    searchResult = null;

                    // Removes products with insufficient stock from the trolley and updates the trolley contents text
                    for (Product insProd : insufficientProducts) {
                        trolley.getProducts().removeIf(p -> p.getProductId().equals(insProd.getProductId()));
                    }

                    // Refreshes the trolley text display
                    trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
                    // Displays the error message in the RemoveProductNotifier window
                    removeProductNotifier.cusView = cusView;
                    removeProductNotifier.showRemovalMsg(errorMsg.toString());
                    // Triggers the RemoveProductNotifier window
                    searchResultProductText = "Checkout failed due to insufficient stock for the following products:";
                    System.out.println("stock is not enough");
                }
            // Catches the ExcessiveOrderQuantityException and UnderMinimumPaymentException,
            // displaying appropriate messages in the RemoveProductNotifier window
            } catch (ExcessiveOrderQuantityException e) {
                removeProductNotifier.cusView = cusView;
                removeProductNotifier.showRemovalMsg("\u26A0 " + e.getMessage());
                searchResultProductText = "Checkout failed: Order quantity exceeds maximum limit of 50.";
                System.out.println(e.getMessage());
            // Catches the UnderMinimumPaymentException and displays an appropriate message in the RemoveProductNotifier window
            } catch (UnderMinimumPaymentException e) {
                removeProductNotifier.cusView = cusView;
                removeProductNotifier.showRemovalMsg("\u26A0 " + e.getMessage());
                searchResultProductText = "Checkout failed: Minimum payment £5.00 not met.";
                System.out.println(e.getMessage());
            }
        }
        // If the trolley is empty, informs the user that they cannot proceed with checkout and prompts them to add products first
        else{
            trolleyContentsText = "Your trolley is empty";
            System.out.println("Your trolley is empty");
        }
        updateView();
    }

    // Groups products in the trolley by their productId, summing their ordered quantities to avoid duplicate entries
    private ArrayList<Product> groupProductsById(ArrayList<Product> proList) {
        Map<String, Product> grouped = new HashMap<>();
        for (Product p : proList) {
            String id = p.getProductId();
            // If the productId already exists in the grouped map, it increments the ordered quantity of the existing product
            if (grouped.containsKey(id)) {
                Product existing = grouped.get(id);
                existing.setOrderedQuantity(existing.getOrderedQuantity() + p.getOrderedQuantity());
            // If the productId does not exist in the grouped map, it adds a new entry with the current product
            } else {
                // Make a shallow copy to avoid modifying the original
                grouped.put(id,new Product(p.getProductId(),p.getProductDescription(),
                        p.getProductImageName(),p.getUnitPrice(),p.getOrderedQuantity(),p.getStockQuantity()));
            }
        }
        // Returns a new ArrayList containing the grouped products, which can be used for further processing (e.g., checkout)
        return new ArrayList<>(grouped.values());
    }

    // Clears the trolley, closes the RemoveProductNotifier window, resets the trolley contents text, and refreshes the view
    void cancel(){
        trolley.clear();
        removeProductNotifier.closeNotifierWindow();
        trolleyContentsText ="";
        updateView();
    }
    // Clears the receipt contents text, effectively closing the receipt view
    void closeReceipt(){
        receiptContentsText ="";
    }

    // Updates the view with the current search result image, product text, trolley contents, and receipt contents
    void updateView() {
        if(searchResult != null){
            searchResultImageName = searchResult.getProductImageName();
            String relativeImageUrl = StorageLocation.imageFolder + searchResultImageName;
            Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
            searchResultImageName = imageFullPath.toUri().toString();
            System.out.println("Image absolute path: " + imageFullPath);
        }
        // If no product is found in the search, sets the search result image to a default placeholder image
        else{
            searchResultImageName = "imageHolder.jpg";
        }
        // Updates the view with the current state of the model, including search result image, product text, trolley contents, and receipt contents
        cusView.update(searchResultImageName, searchResultProductText, trolleyContentsText, receiptContentsText);
    }
     // Extra notes:
     //Path.toUri(): Converts a Path object (a file or a directory path) to a URI object
     //File.toURI(): Converts a File object (a file on the filesystem) to a URI object

    // A getter method to retrieve the current trolley object, allowing other components (e.g., the view or controller)
    // to access the trolley's contents and perform operations on it
    public Trolley getTrolley() {
        return trolley;
    }
}
