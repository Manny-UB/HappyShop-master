package ci553.happyshop.catalogue;

import ci553.happyshop.orderManagement.OrderState;
import ci553.happyshop.utility.ProductListFormatter;

import java.util.ArrayList;

public class Order {
    private int orderId;
    private OrderState state;
    private String orderedDateTime;
    private String progressingDateTime="";
    private String collectedDateTime="";
    private ArrayList<Product> productList; //Trolley

    // Constructor used by OrderHub to create a new order for a customer
    // Initialises the order with an ID, state, order date/time, and a list of ordered products
    public Order(int orderId,OrderState state, String orderedDateTime,ArrayList<Product> productList) {
        this.orderId = orderId;
        this.state = state;
        this.orderedDateTime =orderedDateTime;
        this.productList = new ArrayList<>(productList);
    }

    // Constructor used by OrderHub to create an order from database data
    // Getter methods for order ID, state, order date/time, and product list
    public int getOrderId() { return orderId;}
    public OrderState getState() { return state; }
    public String getOrderedDateTime(){ return orderedDateTime; }
    public ArrayList<Product> getProductList() {
        return productList;
    }

    // Setter methods for order state
    public void setState(OrderState state) { this.state = state; }

    // Returns a formatted string containing the order details such as order ID, state, date/time, and product list
    public String orderDetails() {
        return String.format("Order ID: %s \n" +
                        "State: %s \n" +
                        "OrderedDateTime: %s \n" +
                        "ProgressingDateTime: %s \n" +
                        "CollectedDateTime: %s\n" +
                        "Items:\n%s",
                orderId,
                state,
                orderedDateTime,
                progressingDateTime,
                collectedDateTime,
                ProductListFormatter.buildString(productList)
                );
    }
}


