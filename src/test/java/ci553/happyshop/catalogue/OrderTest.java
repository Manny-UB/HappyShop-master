package ci553.happyshop.catalogue;

import ci553.happyshop.orderManagement.OrderState;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void testOrderKeepsOwnProductList() {
        // Clearing the original list afterwards checks that Order made its own copy
        ArrayList<Product> items = new ArrayList<>();
        items.add(new Product("0002", "DAB Radio", "0002.jpg", 29.99, 1, 5));

        Order order = new Order(10, OrderState.ORDERED, "2025-05-03 16:52:24", items);
        items.clear();

        assertEquals(10, order.getOrderId());
        assertEquals(OrderState.ORDERED, order.getState());
        assertEquals("2025-05-03 16:52:24", order.getOrderedDateTime());
        assertEquals(1, order.getProductList().size());
    }

    @Test
    void testOrderDetailsText() {
        // Basic check that the formatted order text includes order info and item details
        Product radio = new Product("0002", "DAB Radio", "0002.jpg", 29.99, 1, 5);
        Order order = new Order(10, OrderState.ORDERED, "2025-05-03 16:52:24", new ArrayList<>(List.of(radio)));

        String details = order.orderDetails();
        assertTrue(details.contains("Order ID: 10"));
        assertTrue(details.contains("State: ORDERED"));
        assertTrue(details.contains("2025-05-03 16:52:24"));
        assertTrue(details.contains("0002"));
        assertTrue(details.contains("29.99"));
    }
}