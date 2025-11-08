package com.tejas.url_shortner.id;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


import java.util.HashSet;
import java.util.Set;

class SnowflakeIdGeneratorTest {
    @Test
    public void testMonotonicityAndUniqueness() {
        long epoch = System.currentTimeMillis() - 24 * 3600 * 1000L; // yesterday
        SnowflakeIdGenerator gen = new SnowflakeIdGenerator(epoch, 1);

        long prev = -1L;
        Set<Long> seen = new HashSet<>();
        for (int i = 0; i < 10000; i++) {
            long id = gen.nextId();
            assertFalse(seen.contains(id), "duplicate id");
            seen.add(id);
            assertTrue(id > prev, "ids should be roughly monotonic");
            prev = id;
        }
    }

    @Test
    public void testMachineIdBounds() {
        long epoch = 0L;
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(epoch, -1));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(epoch, 2048)); // >1023
    }
}
