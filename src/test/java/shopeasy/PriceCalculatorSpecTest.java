package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Task 1 – Specification-Based Testing (Chapter 2)
 *
 * <p>Target class: {@link PriceCalculator}
 *
 * <p>Your goal is to test {@code PriceCalculator.calculate(basePrice, discountRate, taxRate)}
 * using the domain testing technique from Chapter 2:
 * <ol>
 *   <li>Identify equivalence partitions for each input dimension.</li>
 *   <li>Identify boundary values between partitions (on-point / off-point).</li>
 *   <li>Write at least 10 meaningful test cases that cover both partitions and boundaries.</li>
 *   <li>Use {@code @ParameterizedTest} with {@code @CsvSource} for tests that share structure.</li>
 *   <li>Add a comment above each test method explaining which partition or boundary it covers.</li>
 * </ol>
 *
 * <h3>Input dimensions to consider</h3>
 * <ul>
 *   <li><b>basePrice</b>  – zero, positive, very large</li>
 *   <li><b>discountRate</b> – 0 (no discount), (0,100) typical, 100 (full discount)</li>
 *   <li><b>taxRate</b>    – 0 (no tax), (0,100) typical, 100 (100% tax)</li>
 * </ul>
 */
class PriceCalculatorSpecTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    /**
     * Covers Partition 1: Standard valid inputs (Equivalence Partitions).
     * Inside typical ranges: basePrice > 0, 0 < discount < 100, 0 < tax < 100.
     */
    @ParameterizedTest
    @CsvSource({
            "100.0, 10.0, 20.0, 108.0",  // Base 100 -> 10% disc = 90 -> 20% tax = 108.0
            "200.0, 25.0, 18.0, 177.0",  // Base 200 -> 25% disc = 150 -> 18% tax = 177.0
            "50.0,  50.0, 10.0, 27.5"    // Base 50  -> 50% disc = 25  -> 10% tax = 27.5
    })
    void calculate_StandardValidInputs_ReturnsExpectedPrice(double base, double discount, double tax, double expected) {
        assertEquals(expected, calculator.calculate(base, discount, tax), 0.001);
    }

    /**
     * Covers Boundary Values: On-points for minimum valid constraints (Zero boundaries).
     * Testing exact boundaries where lower bounds are active.
     */
    @ParameterizedTest
    @CsvSource({
            "0.0, 10.0, 10.0, 0.0",     // On-point: Base price is exactly 0
            "100.0, 0.0, 10.0, 110.0",  // On-point: Discount rate is exactly 0
            "100.0, 10.0, 0.0, 90.0",   // On-point: Tax rate is exactly 0
            "100.0, 0.0, 0.0, 100.0"    // On-point: Both discount and tax are exactly 0
    })
    void calculate_ZeroBoundariesOnPoints_ShouldCalculateCorrectly(double base, double discount, double tax, double expected) {
        assertEquals(expected, calculator.calculate(base, discount, tax), 0.001);
    }

    /**
     * Covers Boundary Values: On-points for maximum valid constraints.
     * Testing exact boundaries where upper bounds are active (100% discount, 100% tax).
     */
    @ParameterizedTest
    @CsvSource({
            "100.0, 100.0, 20.0, 0.0",   // On-point: Discount is exactly 100% (Price becomes 0)
            "100.0, 0.0, 100.0, 200.0",  // On-point: Tax is exactly 100% (Price doubles)
            "100000.0, 10.0, 20.0, 108000.0" // On-point / Large input: Very large base price
    })
    void calculate_MaxBoundariesOnPoints_ShouldCalculateCorrectly(double base, double discount, double tax, double expected) {
        assertEquals(expected, calculator.calculate(base, discount, tax), 0.001);
    }

    /**
     * Covers Exceptional/Invalid Inputs: Off-points that violate preconditions.
     * Testing values just outside the valid boundaries (e.g., negative values or values > 100).
     * Expected behavior: Depending on the implementation/Task 3 contracts, these should throw IllegalArgumentException or AssertionError.
     */
    @Test
    void calculate_NegativeBasePrice_ShouldThrowException() {
        // Off-point: base price < 0
        assertThrows(Throwable.class, () -> {
            calculator.calculate(-1.0, 10.0, 20.0);
        });
    }

    @Test
    void calculate_NegativeDiscountRate_ShouldThrowException() {
        // Off-point: discountRate < 0
        assertThrows(Throwable.class, () -> {
            calculator.calculate(100.0, -0.1, 20.0);
        });
    }

    @Test
    void calculate_DiscountRateGreaterThanHundred_ShouldThrowException() {
        // Off-point: discountRate > 100
        assertThrows(Throwable.class, () -> {
            calculator.calculate(100.0, 100.1, 20.0);
        });
    }

    @Test
    void calculate_NegativeTaxRate_ShouldThrowException() {
        // Off-point: taxRate < 0
        assertThrows(Throwable.class, () -> {
            calculator.calculate(100.0, 10.0, -1.0);
        });
    }

    @Test
    void calculate_TaxRateGreaterThanHundred_ShouldThrowException() {
        // Off-point: taxRate > 100
        assertThrows(Throwable.class, () -> {
            calculator.calculate(100.0, 10.0, 100.1);
        });
    }
}
