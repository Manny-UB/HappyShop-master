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

// This class includes TODO comments in addToTrolley() and checkout()
// indicating possible extension ideas to explore.
public class CustomerModel {
    public CustomerView cusView; //part of MVC
    private DatabaseRW databaseRW; //Interface type, not specific implementation
                                  //Benefits: Flexibility: Easily change the database implementation.

    private Product searchResult =null; // product found from search
    private Trolley trolley =  new Trolley(); // holds the products currently in the customer's trolley

    private RemoveProductNotifier removeProductNotifier = new RemoveProductNotifier();
    // Data passed to CustomerView for UI updates (including search, trolley and receipt page)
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

    //SELECT productID, description, image, unitPrice,inStock quantity
    void search(){
        String productId = cusView.tfId.getText().trim();
        String keyword = cusView.tfKeyword.getText().trim();
        // Added for flexible search options

        if(!productId.isEmpty()) {
            searchResult = databaseRW.searchProductById(productId); //search database
            if (searchResult != null && searchResult.getStockQuantity() > 0) {
                double unitPrice = searchResult.getUnitPrice();
                String description = searchResult.getProductDescription();
                int stock = searchResult.getStockQuantity();

                String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f", productId, description, unitPrice);
                String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";
                searchResultProductText = baseInfo + quantityInfo;
                System.out.println(searchResultProductText);
            } else {
                searchResult = null;
                searchResultProductText = "No Product was found with ID " + productId;
                System.out.println("No Product was found with ID " + productId);
            }
        }else if(!keyword.isEmpty()) {
            ArrayList<Product> matches = databaseRW.searchProductByKeyword(keyword);
            // Falls back to keyword search if ID is empty but a keyword is provided
            ArrayList<Product> availableMatches = new ArrayList<>();
            for (Product p : matches) {
                if (p.getStockQuantity() > 0) {
                    availableMatches.add(p);
                }
            }

            if (!availableMatches.isEmpty()) {
                searchResult = availableMatches.get(0);
                // Pick the first match to show its image and details
                double unitPrice = searchResult.getUnitPrice();
                String description = searchResult.getProductDescription();
                int stock = searchResult.getStockQuantity();

                String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f", searchResult.getProductId(), description, unitPrice);
                String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";

                if (availableMatches.size() > 1) {
                    searchResultProductText = baseInfo + quantityInfo + "\n(Note: " + availableMatches.size() + " matches found for '" + keyword + "')";
                } else {
                    searchResultProductText = baseInfo + quantityInfo;
                }
                System.out.println(searchResultProductText);
            }else{
                searchResult = null;
                searchResultProductText = "No products found matching keyword: " + keyword;
                System.out.println("No products found for keyword: " + keyword);
            }
        }else{
            searchResult =null;
            searchResultProductText = "Please type ProductID";
            System.out.println("Please type ProductID.");
        }
        updateView();
    }

    void addToTrolley(){
        if(searchResult != null){
            trolley.addProduct(searchResult);
            makeOrganizedTrolley();
            trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
        }
        else{
            searchResultProductText = "Please search and get an available product before adding to trolley";
            System.out.println("must search and get an available product before add to trolley");
        }
        receiptContentsText =""; // Clear receipt to switch back to trolleyPage (receipt shows only when not empty)
        updateView();
    }

    void makeOrganizedTrolley(){
        java.util.Collections.sort(trolley.getProducts());
    }

    void showOrderHistory() {
        OrderHub orderHub = OrderHub.getOrderHub();
        ArrayList<Order> history = orderHub.getOrderHistory();

        if (history.isEmpty()) {
            receiptContentsText = "ORDER HISTORY:\n\nNo orders have been placed yet during this session.";
        } else {
            StringBuilder sb = new StringBuilder("PAST ORDER HISTORY:\n\n");
            for (Order o : history) {
                sb.append(String.format("Order ID: %d\nDate/Time: %s\n%s\n-----------------------------------\n",
                        o.getOrderId(),
                        o.getOrderedDateTime(),
                        ProductListFormatter.buildString(o.getProductList())
                ));
            }
            receiptContentsText = sb.toString();
        }
        updateView();
        // Automatically switches the view to the receipt page and displays the text
    }

    public void checkOut()  {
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

                // Group the products in the trolley by productId to optimize stock checking
                // Check the database for sufficient stock for all products in the trolley.
                // If any products are insufficient, the update will be rolled back.
                // If all products are sufficient, the database will be updated, and insufficientProducts will be empty.
                ArrayList<Product> groupedProducts = groupProductsById(trolley.getProducts());
                ArrayList<Product> insufficientProducts = databaseRW.purchaseStocks(groupedProducts);

                if (insufficientProducts.isEmpty()) {
                    // If stock is sufficient for all products
                    // get OrderHub and tell it to make a new Order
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
                } else {
                    StringBuilder errorMsg = new StringBuilder();
                    for (Product p : insufficientProducts) {
                        errorMsg.append("\u2022 " + p.getProductId()).append(", ")
                                .append(p.getProductDescription()).append(" (Only ")
                                .append(p.getStockQuantity()).append(" available, ")
                                .append(p.getOrderedQuantity()).append(" requested)\n");
                    }
                    searchResult = null;

                    for (Product insProd : insufficientProducts) {
                        trolley.getProducts().removeIf(p -> p.getProductId().equals(insProd.getProductId()));
                        // Removes products with insufficient stock from the trolley
                    }

                    trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
                    // Refreshes the trolley text display
                    removeProductNotifier.cusView = cusView;
                    removeProductNotifier.showRemovalMsg(errorMsg.toString());
                    // Triggers the RemoveProductNotifier window
                    searchResultProductText = "Checkout failed due to insufficient stock for the following products:";
                    System.out.println("stock is not enough");
                }
            } catch (ExcessiveOrderQuantityException e) {
                removeProductNotifier.cusView = cusView;
                removeProductNotifier.showRemovalMsg("\u26A0 " + e.getMessage());
                searchResultProductText = "Checkout failed: Order quantity exceeds maximum limit of 50.";
                System.out.println(e.getMessage());
            } catch (UnderMinimumPaymentException e) {
                // This handles the exception using the RemoveProductNotifier window
                removeProductNotifier.cusView = cusView;
                removeProductNotifier.showRemovalMsg("\u26A0 " + e.getMessage());
                searchResultProductText = "Checkout failed: Minimum payment £5.00 not met.";
                System.out.println(e.getMessage());
            }
        }
        else{
            trolleyContentsText = "Your trolley is empty";
            System.out.println("Your trolley is empty");
        }
        updateView();
    }

    /**
     * Groups products by their productId to optimize database queries and updates.
     * By grouping products, we can check the stock for a given `productId` once, rather than repeatedly
     */
    private ArrayList<Product> groupProductsById(ArrayList<Product> proList) {
        Map<String, Product> grouped = new HashMap<>();
        for (Product p : proList) {
            String id = p.getProductId();
            if (grouped.containsKey(id)) {
                Product existing = grouped.get(id);
                existing.setOrderedQuantity(existing.getOrderedQuantity() + p.getOrderedQuantity());
            } else {
                // Make a shallow copy to avoid modifying the original
                grouped.put(id,new Product(p.getProductId(),p.getProductDescription(),
                        p.getProductImageName(),p.getUnitPrice(),p.getOrderedQuantity(),p.getStockQuantity()));
            }
        }
        return new ArrayList<>(grouped.values());
    }

    void cancel(){
        trolley.clear();
        removeProductNotifier.closeNotifierWindow();
        // Closes the notification window if the user cancels their trolley
        trolleyContentsText ="";
        updateView();
    }
    void closeReceipt(){
        receiptContentsText ="";
    }

    void updateView() {
        if(searchResult != null){
            searchResultImageName = searchResult.getProductImageName();
            String relativeImageUrl = StorageLocation.imageFolder + searchResultImageName; //relative file path, eg images/0001.jpg
            // Get the full absolute path to the image
            Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
            searchResultImageName = imageFullPath.toUri().toString(); //get the image full Uri then convert to String
            System.out.println("Image absolute path: " + imageFullPath); // Debugging to ensure path is correct
        }
        else{
            searchResultImageName = "imageHolder.jpg";
        }
        cusView.update(searchResultImageName, searchResultProductText, trolleyContentsText, receiptContentsText);
    }
     // extra notes:
     //Path.toUri(): Converts a Path object (a file or a directory path) to a URI object.
     //File.toURI(): Converts a File object (a file on the filesystem) to a URI object

    //for test
    public Trolley getTrolley() {
        return trolley;
    }
}
