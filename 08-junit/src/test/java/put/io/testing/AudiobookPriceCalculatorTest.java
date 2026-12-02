package put.io.testing;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class AudiobookPriceCalculatorTest {
    @ParameterizedTest
    @CsvSource({"4999, STANDARD, false", "5000, SILVER, false",
                "6000, GOLD, false", "6000, STANDARD, true"})
    void priceIsNonnegative(long basePrice, LoyaltyLevel level, boolean subscriber) {
        long result = new AudiobookPriceCalculator().calculate(basePrice, level, subscriber);
        assertTrue(result >= 0);
    }


    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({
            "4999, 4999",
            "5000, 4500",
            "5001, 4501"
    })
    void standardCustomerGetsFlatDiscountOnlyFromThreshold(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();

        long actual = calculator.calculate(basePrice, LoyaltyLevel.STANDARD, false);

        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, poziom = {1}, oczekiwana = {2}")
    @CsvSource({
            "4000, SILVER, 3600",
            "4000, GOLD, 3200"
    })
    void loyaltyLevelAppliesPercentageDiscount(long basePrice, LoyaltyLevel level, long expected) {
        var calculator = new AudiobookPriceCalculator();

        long actual = calculator.calculate(basePrice, level, false);

        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, poziom = {1}, abonent -> 0")
    @CsvSource({
            "4000, GOLD",
            "6000, STANDARD"
    })
    void subscriberPaysZeroRegardlessOfLevelAndPrice(long basePrice, LoyaltyLevel level) {
        var calculator = new AudiobookPriceCalculator();

        long actual = calculator.calculate(basePrice, level, true);

        assertEquals(0, actual);
    }

    @Test
    void thresholdIsComparedWithBasePriceNotWithDiscountedPrice() {
        var calculator = new AudiobookPriceCalculator();

        long actual = calculator.calculate(5500, LoyaltyLevel.SILVER, false);

        assertEquals(4450, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, oczekiwana = {1}")
    @CsvSource({
            "0, 0",
            "1000000, 999500"   // 1 000 000 >= 5000, więc 1 000 000 - 500
    })
    void acceptsBoundaryBasePrices(long basePrice, long expected) {
        var calculator = new AudiobookPriceCalculator();

        long actual = calculator.calculate(basePrice, LoyaltyLevel.STANDARD, false);

        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, poziom = {1}, oczekiwana = {2}")
    @CsvSource({
            "101, SILVER, 90",     // 90,9  -> 90
            "4999, GOLD, 3999",    // 3999,2 -> 3999
            "5001, SILVER, 4000"   // 4500,9 -> 4500, potem -500
    })
    void percentageDiscountIsRoundedDown(long basePrice, LoyaltyLevel level, long expected) {
        var calculator = new AudiobookPriceCalculator();

        long actual = calculator.calculate(basePrice, level, false);

        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "cena bazowa = {0}, abonent = {1} -> IllegalArgumentException")
    @CsvSource({
            "-1, false",
            "1000001, false",
            "-1, true",
            "1000001, true"
    })
    void rejectsBasePriceOutsideAllowedRange(long basePrice, boolean subscriber) {
        var calculator = new AudiobookPriceCalculator();

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(basePrice, LoyaltyLevel.STANDARD, subscriber));
    }
}
