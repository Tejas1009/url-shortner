package com.tejas.url_shortner.id;

import org.springframework.stereotype.Component;

/**
 * A simple, thread-safe Snowflake ID generator implementation for Java.
 * <p>
 * Layout (64 bits total):
 * 0 - 41 bits timestamp (ms since custom epoch)
 * 41 - 51 bits datacenter id + worker id (combined as machineId)
 * 51 - 63 bits sequence (12 bits)
 * <p>
 * This implementation packs: 41 bits timestamp, 10 bits machine id, 12 bits sequence
 * giving: 2^41 ms (~69 years) of time space, 1024 unique machine ids, 4096 sequence values per ms.
 * <p>
 * Configuration options (constructor): epoch (ms), machineId (0..1023)
 * <p>
 * Notes:
 * - This is a single-process generator; in multi-instance deployments ensure unique machineId per node.
 * - Thread-safe and will wait for next millisecond if sequence overflows within the same millisecond.
 */
public class SnowflakeIdGenerator {
    private final long epoch;
    private final long machineId;


    private static final int MACHINE_ID_BITS = 10; // supports 0..1023 machines
    private static final int SEQUENCE_BITS = 12; // supports 0..4095 sequence per ms


    private static final long MAX_MACHINE_ID = (1L << MACHINE_ID_BITS) - 1;
    private static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;


    private static final int MACHINE_ID_SHIFT = SEQUENCE_BITS;
    private static final int TIMESTAMP_SHIFT = SEQUENCE_BITS + MACHINE_ID_BITS;


    private long lastTimestamp = -1L;
    private long sequence = 0L;


    public SnowflakeIdGenerator(long epoch, long machineId) {
        if (machineId < 0 || machineId > MAX_MACHINE_ID) {
            throw new IllegalArgumentException("machineId must be between 0 and " + MAX_MACHINE_ID);
        }
        this.epoch = epoch;
        this.machineId = machineId;
    }

    public synchronized long nextId() {
        long now = currentTimeMillis();
        if (now < lastTimestamp) {
// Clock moved backwards — this is problematic. We can wait until lastTimestamp.
            long diff = lastTimestamp - now;
            try {
                Thread.sleep(diff);
                now = currentTimeMillis();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Thread interrupted while waiting for clock to catch up", e);
            }
            if (now < lastTimestamp) {
                throw new IllegalStateException("Clock moved backwards. Refusing to generate id for " + (lastTimestamp - now) + "ms");
            }
        }


        if (now == lastTimestamp) {
// same millisecond: increment sequence
            sequence = (sequence + 1) & MAX_SEQUENCE;
            if (sequence == 0) {
// sequence overflow, wait for next millisecond
                now = tilNextMillis(lastTimestamp);
            }
        } else {
// new millisecond
            sequence = 0L;
        }


        lastTimestamp = now;


        return ((now - epoch) << TIMESTAMP_SHIFT) | (machineId << MACHINE_ID_SHIFT) | sequence;
    }

    private long tilNextMillis(long lastTs) {
        long ts = currentTimeMillis();
        while (ts <= lastTs) {
            ts = currentTimeMillis();
        }
        return ts;
    }


    private long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}
