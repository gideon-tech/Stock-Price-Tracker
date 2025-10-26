package tryciti;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

/**
 * Generates mock DJIA stock prices for testing purposes.
 * Simulates realistic price movements around a base price.
 */
public class MockPriceGenerator {
    
    private static final BigDecimal BASE_PRICE = new BigDecimal("39250.00");
    private static final BigDecimal MAX_CHANGE_PERCENT = new BigDecimal("0.002"); // 0.2% max change per tick
    private final Random random;
    private BigDecimal currentPrice;
    
    public MockPriceGenerator() {
        this.random = new Random();
        this.currentPrice = BASE_PRICE;
    }
    
    /**
     * Generates the next mock price with realistic random walk behavior.
     * Prices fluctuate within a reasonable range of the base price.
     */
    public BigDecimal getNextPrice() {
        // Generate a random change between -0.2% and +0.2%
        double changePercent = (random.nextDouble() - 0.5) * 2 * MAX_CHANGE_PERCENT.doubleValue();
        BigDecimal change = currentPrice.multiply(new BigDecimal(changePercent));
        
        // Apply the change
        currentPrice = currentPrice.add(change);
        
        // Add some bounds to keep price realistic (within 5% of base)
        BigDecimal minPrice = BASE_PRICE.multiply(new BigDecimal("0.95"));
        BigDecimal maxPrice = BASE_PRICE.multiply(new BigDecimal("1.05"));
        
        if (currentPrice.compareTo(minPrice) < 0) {
            currentPrice = minPrice;
        } else if (currentPrice.compareTo(maxPrice) > 0) {
            currentPrice = maxPrice;
        }
        
        // Round to 2 decimal places
        return currentPrice.setScale(2, RoundingMode.HALF_UP);
    }
}
