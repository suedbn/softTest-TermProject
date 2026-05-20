package shopeasy;

import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Task 4 – Property-Based Testing (Chapter 5)
 *
 * <p>Target classes: {@link PriceCalculator}, {@link ShoppingCart}
 *
 * <p>Define and test at least 3 properties using jqwik.
 * Must use at least one custom @Provide method.
 */
class ShopEasyPropertyTest {

    private final PriceCalculator calculator = new PriceCalculator();

    /**
     * Property 1: Monotonicity.
     * Meaning: Increasing the discount rate while keeping base price and tax fixed
     * must never cause the final calculated price to increase.
     * Class of bugs caught: Arithmetic signs flipped or inverse percentage math.
     */
    @Property
    void discountMonotonicity(
            @ForAll @Positive double basePrice,
            @ForAll @DoubleRange(min = 0.0, max = 90.0) double lowerDiscount,
            @ForAll @DoubleRange(min = 0.0, max = 10.0) double discountDelta,
            @ForAll @DoubleRange(min = 0.0, max = 100.0) double taxRate) {

        double higherDiscount = lowerDiscount + discountDelta;

        double priceWithLowerDiscount = calculator.calculate(basePrice, lowerDiscount, taxRate);
        double priceWithHigherDiscount = calculator.calculate(basePrice, higherDiscount, taxRate);

        assertTrue(priceWithHigherDiscount <= priceWithLowerDiscount,
                "Monotonicity violated: higher discount increased the final price.");
    }

    /**
     * Property 2: Identity.
     * Meaning: A 0% discount and a 0% tax rate must output exactly the original base price.
     * Class of bugs caught: Static pricing offsets or flat fees added incorrectly.
     */
    @Property
    void identityStaysConstant(@ForAll @Positive double basePrice) {
        double result = calculator.calculate(basePrice, 0.0, 0.0);
        assertEquals(basePrice, result, 1e-6,
                "Identity violated: 0% discount and 0% tax altered the base price.");
    }

    /**
     * Property 3: Cart Commutativity (Order Independence).
     * Meaning: Sequential order of adding products must yield identical cart totals.
     * Class of bugs caught: State pollution, index corruption, or sorting failures in collection handling.
     */
    @Property
    void cartAdditionIsCommutative(@ForAll("arbitraryProductsList") List<Product> products) {
        ShoppingCart standardCart = new ShoppingCart();
        ShoppingCart reversedCart = new ShoppingCart();

        // Add items sequentially
        for (Product p : products) {
            standardCart.addItem(p, 1);
        }

        // Add items in reversed order
        for (int i = products.size() - 1; i >= 0; i--) {
            reversedCart.addItem(products.get(i), 1);
        }

        assertEquals(standardCart.total(), reversedCart.total(), 1e-6,
                "Commutativity violated: changing insertion order altered the cart total.");
    }

    /**
     * Custom @Provide data factory to supply collections of valid Product objects.
     * Ensures all generated products within a single list have unique IDs to prevent
     * price conflicts during sequential structural merges.
     */
    @Provide
    Arbitrary<List<Product>> arbitraryProductsList() {
        Arbitrary<String> names = Arbitraries.strings().alpha().ofLength(8);
        Arbitrary<Double> prices = Arbitraries.doubles().between(1.0, 500.0);

        // Benzersiz indeks üretimi için tam sayılar havuzu
        Arbitrary<Integer> uniqueIds = Arbitraries.integers().between(1, 100000);

        Arbitrary<Product> productArbitrary = Combinators.combine(uniqueIds, names, prices)
                .as((id, name, price) -> new Product("P-" + id, name, price, 100));

        // Üretilen listedeki tüm Product nesnelerinin ID'lerinin benzersiz olmasını şart koşuyoruz
        return productArbitrary.list()
                .ofMinSize(1)
                .ofMaxSize(5)
                .uniqueElements(Product::getId); // ID bazında eşsizliği garanti eder
    }
}