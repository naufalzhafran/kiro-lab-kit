package com.labbank.va.service;

import java.util.Random;
import org.springframework.stereotype.Component;

/** A VA number is the biller prefix plus 11 digits, 16 digits in total. */
@Component
public class VaNumberGenerator {

    private final Random random = new Random();

    public String next(String prefix) {
        long n = Math.abs(random.nextLong()) % 100_000_000_000L;
        return prefix + String.format("%011d", n);
    }
}
