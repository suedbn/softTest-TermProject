package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Task 2 – Structural Testing &amp; Code Coverage (Chapter 3)
 *
 * <p>Target class: {@link ShoppingCart}
 *
 * <h3>Workflow</h3>
 * <ol>
 *   <li>Write an initial test suite based on the specification (Javadoc of ShoppingCart).</li>
 *   <li>Run {@code mvn test} to generate the JaCoCo report:
 *       <pre>  target/site/jacoco/index.html</pre></li>
 *   <li>Open the report, navigate to {@code ShoppingCart}, and identify uncovered branches.</li>
 *   <li>Add tests specifically to cover those branches until branch coverage &gt;= 80%.</li>
 *   <li>Take a screenshot of the final JaCoCo summary and put it in {@code report/jacoco-screenshot.png}.</li>
 * </ol>
 *
 * <h3>Branches to think about</h3>
 * <ul>
 *   <li>{@code addItem}: product already in cart vs. new product</li>
 *   <li>{@code removeItem}: product found vs. not found in cart</li>
 *   <li>{@code updateQuantity}: product found vs. not found, quantity valid vs. invalid</li>
 *   <li>{@code applyDiscount}: zero discount, positive discount</li>
 *   <li>{@code total}: empty cart vs. non-empty cart</li>
 * </ul>
 *
 * <h3>Bonus (PIT Mutation Testing)</h3>
 * Run: {@code mvn org.pitest:pitest-maven:mutationCoverage}
 * <br>Examine the HTML report in {@code target/pit-reports/}. Find two surviving mutants,
 * explain why each survived, and describe a test that would kill it. Add this analysis
 * to your reflection report.
 */
class ShoppingCartStructuralTest {

    private ShoppingCart cart;
    private Product alphaProduct;
    private Product betaProduct;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
        alphaProduct = new Product("P001", "Alpha Item", 20.0, 10);
        betaProduct  = new Product("P002", "Beta Item", 15.0, 5);
    }

    /**
     * Tests the branch where an item is added to an empty cart,
     * forcing the ID matching loop to fail and jump to list insertion.
     */
    @Test
    void addItem_WhenCartIsEmpty_AddsNewCartItem() {
        cart.addItem(alphaProduct, 2);
        assertEquals(1, cart.itemCount());
        assertEquals(40.0, cart.total(), 0.001);
    }

    /**
     * Tests the branch where an item already exists in the cart,
     * forcing the loop to match IDs and merge quantities.
     */
    @Test
    void addItem_WhenProductAlreadyExists_CombinesQuantities() {
        cart.addItem(alphaProduct, 2);
        cart.addItem(alphaProduct, 3); // Same ID, should combine to 5 units

        assertEquals(1, cart.itemCount());
        assertEquals(5, cart.getItems().get(0).getQuantity());
        assertEquals(100.0, cart.total(), 0.001);
    }

    /**
     * Tests the branch where multiple different items exist, ensuring the matching
     * block handles mismatches and non-matching terminal points gracefully.
     */
    @Test
    void addItem_MultipleDistinctProducts_MaintainsSeparateLines() {
        cart.addItem(alphaProduct, 1);
        cart.addItem(betaProduct, 2);

        assertEquals(2, cart.itemCount());
        assertEquals(50.0, cart.total(), 0.001); // (20*1) + (15*2)
    }

    /**
     * Covers removeItem branches: removing existing vs non-existing entries.
     */
    @Test
    void removeItem_ExistingAndNonExisting_HandlesBranchesCorrectly() {
        cart.addItem(alphaProduct, 1);

        // Non-existent ID removal should do nothing
        cart.removeItem("NON-EXISTENT-ID");
        assertEquals(1, cart.itemCount());

        // Valid removal
        cart.removeItem("P001");
        assertEquals(0, cart.itemCount());
    }

    /**
     * Covers updateQuantity branches: matching code found vs throwing exception.
     */
    @Test
    void updateQuantity_ProductNotFound_ThrowsIllegalArgumentException() {
        cart.addItem(alphaProduct, 1);

        assertThrows(IllegalArgumentException.class, () -> {
            cart.updateQuantity("P999", 5);
        });
    }

    @Test
    void updateQuantity_ProductExists_ModifiesLineQuantity() {
        cart.addItem(alphaProduct, 1);
        cart.updateQuantity("P001", 4);

        assertEquals(4, cart.getItems().get(0).getQuantity());
        assertEquals(80.0, cart.total(), 0.001);
    }

    /**
     * NEW: Covers updateQuantity branch where the quantity is invalid (e.g., zero or negative).
     * Guides JaCoCo branch coverage for defensive input validation loops.
     */
    @Test
    void updateQuantity_InvalidQuantity_ThrowsIllegalArgumentException() {
        cart.addItem(alphaProduct, 2);

        assertThrows(IllegalArgumentException.class, () -> {
            cart.updateQuantity("P001", 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            cart.updateQuantity("P001", -5);
        });
    }

    /**
     * Covers applyDiscount logic paths, verifying boundary state multiplication.
     */
    @Test
    void applyDiscount_ZeroTotal_HandlesDiscountGracefully() {
        // Cart total is 0.0
        double finalTotal = cart.applyDiscount(20);
        assertEquals(0.0, finalTotal, 0.001);
    }

    /**
     * NEW: Covers applyDiscount branch when there are items in the cart and a 0% discount is applied.
     */
    @Test
    void applyDiscount_ZeroDiscountWithItems_ReturnsBaseTotal() {
        cart.addItem(alphaProduct, 2); // Total = 40.0
        double finalTotal = cart.applyDiscount(0);
        assertEquals(40.0, finalTotal, 0.001);
    }

    /**
     * NEW: Covers applyDiscount branch when there are items in the cart and a positive discount is applied.
     */
    @Test
    void applyDiscount_PositiveDiscountWithItems_AppliesReduction() {
        cart.addItem(alphaProduct, 2); // Total = 40.0
        double finalTotal = cart.applyDiscount(25); // 25% discount -> 30.0
        assertEquals(30.0, finalTotal, 0.001);
    }

    /**
     * NEW: Covers total branch explicitly when the cart is completely empty.
     */
    @Test
    void total_EmptyCart_ReturnsZero() {
        assertEquals(0.0, cart.total(), 0.001);
    }

    /**
     * Verification for clearing the internal state.
     */
    @Test
    void clear_ResetsCartState() {
        cart.addItem(alphaProduct, 2);
        cart.clear();
        assertEquals(0, cart.itemCount());
        assertEquals(0.0, cart.total(), 0.001);
    }
}
