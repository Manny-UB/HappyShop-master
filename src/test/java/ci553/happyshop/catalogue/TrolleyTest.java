package ci553.happyshop.catalogue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrolleyTest {

    private Trolley trolley;
    private Product apple;
    private Product watch;

    @BeforeEach
    void setUp() {
        trolley = new Trolley();
        apple = new Product("0001", "Apple", "0001.jpg", 1.50, 50);
        watch = new Product("0004", "Watch", "0004.jpg", 29.99, 10);
    }

    @Test
    void testDuplicateAndSortedItems() {
        // Watch is added before Apple, and Apple twice, to check merging and sorting by ID
        trolley.addProduct(watch);
        trolley.addProduct(apple);
        trolley.addProduct(apple);
        // Note to self: Trolley.addProduct() creates a new Product entry with orderedQuantity = 1 for first-time items

        assertEquals(2, trolley.getProducts().size());
        assertEquals("0001", trolley.getProducts().get(0).getProductId());
        assertEquals(2, trolley.getProducts().get(0).getOrderedQuantity());
        assertEquals("0004", trolley.getProducts().get(1).getProductId());
        assertEquals(1, trolley.getProducts().get(1).getOrderedQuantity());
    }

    @Test
    void testClearTrolley() {
        trolley.addProduct(apple);
        trolley.clear();
        assertTrue(trolley.getProducts().isEmpty());
    }
}