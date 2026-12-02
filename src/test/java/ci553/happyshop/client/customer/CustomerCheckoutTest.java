package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CustomerCheckoutTest {

    private DatabaseRW mockDb;
    private CustomerView mockView;
    private RemoveProductNotifier mockNotifier;
    private CustomerModel model;

    @BeforeEach
    void setUp() {
        mockDb = mock(DatabaseRW.class);
        mockView = mock(CustomerView.class);
        mockNotifier = mock(RemoveProductNotifier.class);

        model = new CustomerModel(mockDb);
        model.cusView = mockView;
        model.removeProductNotifier = mockNotifier;
        // ^^^ avoids opening JavaFX windows in unit tests
    }

    @Test
    void testUnderMinimumPaymentBlocksStockPurchase() {
        // £1.50 is under the £5.00 limit, so checkout should warn and not call purchaseStocks
        Product cheapItem = new Product("0001", "Apple", "0001.jpg", 1.50, 1, 20);
        model.getTrolley().getProducts().add(cheapItem);

        model.checkOut();

        verify(mockNotifier).showRemovalMsg(any());
        verify(mockDb, never()).purchaseStocks(any());
    }

    @Test
    void testQuantityOverFiftyBlocksStockPurchase() {
        // 51 items is over the 50-item limit, even though total price is well above £5
        Product bulkItem = new Product("0002", "USB drive", "0002.jpg", 6.99, 51, 100);
        model.getTrolley().getProducts().add(bulkItem);

        model.checkOut();

        verify(mockNotifier).showRemovalMsg(any());
        verify(mockDb, never()).purchaseStocks(any());
    }
}