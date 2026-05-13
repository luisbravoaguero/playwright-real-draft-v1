package com.mapfre.utils.testdata;

import java.time.Instant;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

public final class RandomData {
    private RandomData() {}

    private static Random rnd() {
        // reproducible per scenario if data.seed provided
        return new Random(SeedManager.seed());
    }

    public static String uniqueSuffix() {
        // good for parallel uniqueness
        long t = Instant.now().toEpochMilli();
        long r = Math.abs(rnd().nextInt(1_000_000));
        return t + "-" + r;
    }

    public static String email(String prefix) {
        return (prefix + "+" + uniqueSuffix() + "@example.com").toLowerCase(Locale.ROOT);
    }

    public static String numeric(int digits) {
        if (digits <= 0) throw new IllegalArgumentException("digits must be > 0");
        int min = (int) Math.pow(10, digits - 1);
        int max = (int) Math.pow(10, digits) - 1;
        int val = min + rnd().nextInt(max - min + 1);
        return String.valueOf(val);
    }

    /*public static String idDocumentPeru(int startDigit, int digits) {
        if (digits <= 1) throw new IllegalArgumentException("Digits debe ser mayor a 1");

        long min = (long) Math.pow(10, digits - 2);
        long max = (long) Math.pow(10, digits - 1) - 1;
        long randomPart = java.util.concurrent.ThreadLocalRandom.current().nextLong(min, max + 1);

        return startDigit + String.valueOf(randomPart);
    }*/

    public static String idDocumentPeru(Integer startDigit, int digits) {
        if (digits <= 0) {
            throw new IllegalArgumentException("Digits must be greater than 0");
        }

        // How many random digits we need
        int randomDigits = (startDigit == null) ? digits : digits - 1;

        if (randomDigits <= 0) {
            throw new IllegalArgumentException("Invalid digit configuration");
        }

        long min = (long) Math.pow(10, randomDigits - 1);
        long max = (long) Math.pow(10, randomDigits) - 1;

        long randomPart = java.util.concurrent.ThreadLocalRandom.current()
                .nextLong(min, max + 1);

        return (startDigit == null)
                ? String.valueOf(randomPart)
                : startDigit + String.valueOf(randomPart);
    }

    public static String uuidShort() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    public static String fullName() {
        String[] first = {"Luis","Ana","Marco","Sofia","Diego","Maria","Jorge","Lucia"};
        String[] last  = {"Rojas","Perez","Gomez","Vargas","Torres","Diaz","Castillo","Silva"};
        return first[rnd().nextInt(first.length)] + " " + last[rnd().nextInt(last.length)];
    }
}