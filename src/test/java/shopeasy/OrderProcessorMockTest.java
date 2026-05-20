package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Task 5 – Mocks &amp; Stubs (Chapter 6)
 *
 * <p>Target class: {@link OrderProcessor}
 *
 * <p>Use Mockito to mock {@link InventoryService} and {@link PaymentGateway},
 * then test {@link OrderProcessor#process(String, ShoppingCart)} in isolation.
 *
 * <h3>Required scenarios (at least 4)</h3>
 * <ol>
 *   <li><b>Happy path</b> — inventory available, payment succeeds → non-null {@link Order} returned.</li>
 *   <li><b>Inventory failure</b> — {@code isAvailable()} returns {@code false} for at least one item
 *       → method returns {@code null} AND {@code charge()} is <em>never</em> called.</li>
 *   <li><b>Payment failure</b> — inventory OK, {@code charge()} returns {@code false}
 *       → method returns {@code null}.</li>
 *   <li><b>Partial quantity</b> — define the expected behaviour when only some items
 *       pass the inventory check, and write a test for it.</li>
 * </ol>
 *
 * <h3>Verification</h3>
 * Use {@code verify(paymentGateway, never()).charge(...)} to assert that
 * payment is never attempted when inventory is insufficient.
 *
 * <h3>Reflection (add to your report)</h3>
 * Answer: What does mocking allow you to test that you could not test otherwise?
 * What does it prevent you from testing? When is mocking a bad idea?
 */
@ExtendWith(MockitoExtension.class)
class OrderProcessorMockTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderProcessor orderProcessor;

    private ShoppingCart cart;
    private Product widget;
    private Product gadget;

    @BeforeEach
    void setUp() {
        cart   = new ShoppingCart();
        widget = new Product("P001", "Widget", 25.0, 100);
        gadget = new Product("P002", "Gadget", 10.0, 50);
    }

    /**
     * Scenario 1: Happy path — inventory available, payment succeeds -> non-null Order returned.
     */
    @Test
    void process_InventoryOkAndPaymentOk_ReturnsOrder() {
        cart.addItem(widget, 2);

        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 50.0)).thenReturn(true);

        Order order = orderProcessor.process("customer-1", cart);

        assertNotNull(order, "Order should not be null on successful checkout flow");
        assertNotNull(order.getOrderId(), "Generated Order ID should not be null");
        assertEquals("customer-1", order.getCustomerId());
        assertEquals(50.0, order.getTotal(), 0.001);

        verify(paymentGateway).charge("customer-1", 50.0);
    }

    /**
     * Scenario 2: Inventory failure — isAvailable() returns false for at least one item
     * -> method returns null AND charge() is never called.
     */
    @Test
    void process_InventoryFailure_ReturnsNullAndNeverCharges() {
        cart.addItem(widget, 5);

        when(inventoryService.isAvailable(widget, 5)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertNull(order, "Order processor should abort and return null upon stock failure");
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    /**
     * Scenario 3: Payment failure — inventory OK, charge() returns false
     * -> method returns null.
     */
    @Test
    void process_PaymentFailure_ReturnsNull() {
        cart.addItem(widget, 1);

        when(inventoryService.isAvailable(widget, 1)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 25.0)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertNull(order, "Order processor should abort and return null upon payment failure");
        verify(paymentGateway).charge("customer-1", 25.0);
    }

    /**
     * Scenario 4: Partial quantity — Define expected behavior when only some units pass inventory.
     * Behavior: Complete order checkout drops early and returns null on the first stock failure.
     */
    @Test
    void process_PartialInventoryFailure_ReturnsNullImmediately() {
        cart.addItem(widget, 2);
        cart.addItem(gadget, 10);

        // First item is available, but the second item is out of stock
        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(inventoryService.isAvailable(gadget, 10)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertNull(order, "Order processor should fail fast if any single item is missing stock");
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }
}
