package com.tejas.url_shortner.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class Base32Test {

    @Test
    public void testEncodeDecodeSymmetrySmallNumbers() {
        long[] values = {0L, 1L, 5L, 31L, 32L, 1234L, 1000000L};
        for (long v : values) {
            String enc = Base32.encode(v);
            long dec = Base32.decode(enc);
            assertEquals(v, dec, "encode->decode should return original value for " + v);
        }
    }

    @Test
    public void testEncodeDecodeLargeValues() {
        long v = Long.MAX_VALUE / 127; // a large but safe value
        String enc = Base32.encode(v);
        long dec = Base32.decode(enc);
        assertEquals(v, dec);
    }

    @Test
    public void testDecodeInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> Base32.decode(null));
        assertThrows(IllegalArgumentException.class, () -> Base32.decode(""));
        assertThrows(IllegalArgumentException.class, () -> Base32.decode("!@#"));
    }

    @Test
    public void testEncodeZeroReturnsA() {
        assertEquals("A", Base32.encode(0L));
    }
}
