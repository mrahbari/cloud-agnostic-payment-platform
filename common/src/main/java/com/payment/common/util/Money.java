package com.payment.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

/**
 * Utility class for monetary calculations.
 * Ensures proper handling of financial data with correct precision and rounding.
 */
public final class Money {

    private static final int DEFAULT_SCALE = 2;

    private Money() {
        // Utility class
    }

    /**
     * Creates a BigDecimal with proper scale for monetary values.
     * @param value The monetary value
     * @return BigDecimal with correct scale
     */
    public static BigDecimal of(long value) {
        return BigDecimal.valueOf(value).setScale(DEFAULT_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Creates a BigDecimal with proper scale for monetary values.
     * @param value The monetary value
     * @return BigDecimal with correct scale
     */
    public static BigDecimal of(double value) {
        return BigDecimal.valueOf(value).setScale(DEFAULT_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Creates a BigDecimal with proper scale for monetary values.
     * @param value The monetary value as string
     * @return BigDecimal with correct scale
     */
    public static BigDecimal of(String value) {
        return new BigDecimal(value).setScale(DEFAULT_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Adds two monetary values.
     * @param a First value
     * @param b Second value
     * @return Sum of a and b
     */
    public static BigDecimal add(BigDecimal a, BigDecimal b) {
        validate(a);
        validate(b);
        return a.add(b).setScale(DEFAULT_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Subtracts two monetary values.
     * @param a First value
     * @param b Second value
     * @return Difference of a and b
     */
    public static BigDecimal subtract(BigDecimal a, BigDecimal b) {
        validate(a);
        validate(b);
        return a.subtract(b).setScale(DEFAULT_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Multiplies a monetary value by a factor.
     * @param amount The monetary value
     * @param factor The multiplication factor
     * @return Product of amount and factor
     */
    public static BigDecimal multiply(BigDecimal amount, BigDecimal factor) {
        validate(amount);
        return amount.multiply(factor).setScale(DEFAULT_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Divides a monetary value by a divisor.
     * @param amount The monetary value
     * @param divisor The divisor
     * @return Quotient of amount and divisor
     */
    public static BigDecimal divide(BigDecimal amount, BigDecimal divisor) {
        validate(amount);
        validate(divisor);
        return amount.divide(divisor, DEFAULT_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Validates that a monetary value is not null and non-negative.
     * @param amount The amount to validate
     * @throws IllegalArgumentException if null or negative
     */
    public static void validate(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }

    /**
     * Validates that a monetary value is positive (greater than zero).
     * @param amount The amount to validate
     * @throws IllegalArgumentException if null or not positive
     */
    public static void validatePositive(BigDecimal amount) {
        validate(amount);
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    /**
     * Checks if an amount is zero.
     * @param amount The amount to check
     * @return true if zero, false otherwise
     */
    public static boolean isZero(BigDecimal amount) {
        return amount == null || amount.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Formats a monetary value with currency symbol.
     * @param amount The amount
     * @param currency The currency
     * @return Formatted string
     */
    public static String format(BigDecimal amount, Currency currency) {
        if (amount == null) {
            return "0.00 " + currency.getCurrencyCode();
        }
        return String.format("%s %s", amount.setScale(DEFAULT_SCALE, RoundingMode.HALF_EVEN), 
                            currency.getCurrencyCode());
    }

    /**
     * Returns the minimum of two monetary values.
     * @param a First value
     * @param b Second value
     * @return The smaller value
     */
    public static BigDecimal min(BigDecimal a, BigDecimal b) {
        validate(a);
        validate(b);
        return a.min(b);
    }

    /**
     * Returns the maximum of two monetary values.
     * @param a First value
     * @param b Second value
     * @return The larger value
     */
    public static BigDecimal max(BigDecimal a, BigDecimal b) {
        validate(a);
        validate(b);
        return a.max(b);
    }
}
