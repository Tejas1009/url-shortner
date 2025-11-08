package com.tejas.url_shortner.util;


/**
 * Small, dependency-free Base32 encoder/decoder using RFC4648 alphabet: A-Z2-7
 * This implementation encodes non-negative long values into a Base32 string and
 * decodes Base32 strings back into a long. It's intended for encoding DB ids.
 * <p>
 * Important: arithmetic is performed digit-by-digit to avoid precision loss.
 */
public final class Base32 {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final int BASE = ALPHABET.length();


    private Base32() {
    }


    /**
     * Encode a non-negative long to Base32. Returns uppercase string (no padding).
     */
    public static String encode(long value) {
        if (value < 0) throw new IllegalArgumentException("value must be non-negative");
        if (value == 0) return String.valueOf(ALPHABET.charAt(0)); // 'A' => 0


        StringBuilder sb = new StringBuilder();
        while (value > 0) {
            int digit = (int) (value % BASE);
            sb.append(ALPHABET.charAt(digit));
            value = value / BASE;
        }
        return sb.reverse().toString();
    }


    /**
     * Decode a Base32 string (RFC4648 alphabet, case-insensitive) into a long.
     * Throws IllegalArgumentException for invalid characters or overflow.
     */
    public static long decode(String encoded) {
        if (encoded == null || encoded.isEmpty()) throw new IllegalArgumentException("encoded must not be null/empty");
        long result = 0L;
        String s = encoded.trim().toUpperCase();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int digit = ALPHABET.indexOf(c);
            if (digit == -1) throw new IllegalArgumentException("Invalid Base32 character: " + c);


// multiply result by base then add digit, using long arithmetic
            if (result > (Long.MAX_VALUE - digit) / BASE) {
                throw new IllegalArgumentException("Base32 decode would overflow a long for input: " + encoded);
            }
            result = result * BASE + digit;
        }
        return result;
    }
}
