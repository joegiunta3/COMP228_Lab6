package com.example.lab6;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;

public class LottoGenerator {

    private final SecureRandom random = new SecureRandom();

    public List<Integer> generateUnique(int min, int max, int quantity) {
        if (min > max) {
            throw new IllegalArgumentException("Minimum cannot be greater than maximum.");
        }

        int rangeSize = max - min + 1;
        if (quantity > rangeSize) {
            throw new IllegalArgumentException("Quantity cannot exceed range size.");
        }
        
        Hashtable<Integer, Boolean> picked = new Hashtable<>();

        while (picked.size() < quantity) {
            int num = random.nextInt(rangeSize) + min;
            picked.putIfAbsent(num, Boolean.TRUE);
        }

        List<Integer> results = new ArrayList<>(picked.keySet());
        Collections.sort(results);
        return results;
    }
}
