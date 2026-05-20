package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Task 3 – Design by Contract (Chapter 4)
 *
 * <p>This task has two parts:
 *
 * <h3>Part A – Add contracts to production code</h3>
 * Open {@link ShoppingCart} and {@link PriceCalculator} and add {@code assert}
 * statements for the pre-conditions and post-conditions described in their Javadoc.
 * Note: assertions are enabled via {@code -ea} in Maven Surefire (already configured
 * in {@code pom.xml}).
 *
 * <p>Contracts to implement:
 * <ul>
 *   <li><b>ShoppingCart.addItem</b>: pre — {@code product != null}, {@code quantity > 0};
 *       post — {@code itemCount()} increased or product quantity updated.</li>
 *   <li><b>ShoppingCart.applyDiscount</b>: pre — {@code 0 <= discountRate <= 100};
 *       post — result &lt;= {@code total()} when {@code discountRate > 0}.</li>
 *   <li><b>PriceCalculator.calculate</b>: pre — {@code basePrice >= 0},
 *       {@code 0 <= discountRate <= 100}, {@code 0 <= taxRate <= 100};
 *       post — result {@code >= 0}.</li>
 *   <li><b>ShoppingCart invariant</b>: {@code total() >= 0} after any operation.</li>
 * </ul>
 *
 * <h3>Part B – Write contract tests</h3>
 * Write tests below that:
 * <ol>
 *   <li>Verify contracts hold for valid inputs (positive tests).</li>
 *   <li>Verify contracts are violated ({@code AssertionError}) for invalid inputs (negative tests).</li>
 * </ol>
 *
 * <p>Use {@code assertThatThrownBy(...).isInstanceOf(AssertionError.class)} to test violations.
 */
class ContractTest {

    private ShoppingCart cart;
    private PriceCalculator calculator;
    private Product product;

    @BeforeEach
    void setUp() {
        cart       = new ShoppingCart();
        calculator = new PriceCalculator();
        product    = new Product("P001", "Widget", 10.0, 50);
    }


    @Test
    void addItem_NullProduct_ShouldViolatePreCondition() {
        // Pre-condition: product != null
        assertThrows(AssertionError.class, () -> {
            cart.addItem(null, 1);
        }, "Contract Violation: product reference cannot be null");
    }

    @Test
    void addItem_InvalidQuantity_ShouldViolatePreCondition() {
        // Pre-condition: quantity > 0
        assertThrows(AssertionError.class, () -> {
            cart.addItem(product, 0);
        }, "Contract Violation: addition quantity must be > 0");

        assertThrows(AssertionError.class, () -> {
            cart.addItem(product, -5);
        }, "Contract Violation: addition quantity must be > 0");
    }

    @Test
    void addItem_ValidInput_ShouldSatisfyPostConditionAndInvariant() {
        // Positive Test: Valid input should not throw and must satisfy post-condition
        assertDoesNotThrow(() -> cart.addItem(product, 3));
        assertEquals(1, cart.itemCount(), "Post-condition: cart size should increase");
        assertTrue(cart.total() >= 0, "Invariant: total must be >= 0");
    }


    @Test
    void applyDiscount_InvalidLowerRate_ShouldViolatePreCondition() {
        // Pre-condition: 0 <= discountRate
        assertThrows(AssertionError.class, () -> {
            cart.applyDiscount(-0.1);
        });
    }

    @Test
    void applyDiscount_InvalidUpperRate_ShouldViolatePreCondition() {
        // Pre-condition: discountRate <= 100
        assertThrows(AssertionError.class, () -> {
            cart.applyDiscount(100.01);
        });
    }

    @Test
    void applyDiscount_ValidPositiveDiscount_ShouldSatisfyPostCondition() {
        // Positive Test: valid rate > 0 should yield discounted <= rawTotal
        cart.addItem(product, 2); // Total = 20.0
        double rawTotal = cart.total();

        double discountedTotal = cart.applyDiscount(10.0); // 10% discount
        assertTrue(discountedTotal < rawTotal, "Post-condition: total should decrease when rate > 0");
        assertTrue(discountedTotal >= 0, "Invariant: total must be >= 0");
    }


    @Test
    void calculate_InvalidBasePrice_ShouldViolatePreCondition() {
        // Pre-condition: basePrice >= 0
        assertThrows(AssertionError.class, () -> {
            calculator.calculate(-1.0, 10.0, 20.0);
        });
    }

    @Test
    void calculate_InvalidDiscountRate_ShouldViolatePreCondition() {
        // Pre-condition: 0 <= discountRate <= 100
        assertThrows(AssertionError.class, () -> {
            calculator.calculate(100.0, -5.0, 20.0);
        });
        assertThrows(AssertionError.class, () -> {
            calculator.calculate(100.0, 105.0, 20.0);
        });
    }

    @Test
    void calculate_InvalidTaxRate_ShouldViolatePreCondition() {
        // Pre-condition: 0 <= taxRate <= 100
        assertThrows(AssertionError.class, () -> {
            calculator.calculate(100.0, 10.0, -1.0);
        });
        assertThrows(AssertionError.class, () -> {
            calculator.calculate(100.0, 10.0, 150.0);
        });
    }

    @Test
    void calculate_ValidConstraints_ShouldSatisfyPostCondition() {
        // Positive Test: valid inputs must yield result >= 0
        double result = calculator.calculate(100.0, 20.0, 18.0);
        assertTrue(result >= 0, "Post-condition: final calculated price cannot be negative");
        assertEquals(94.4, result, 0.001);
    }
}
