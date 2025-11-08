package com.tejas.url_shortner.config;

import com.tejas.url_shortner.id.SnowflakeIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SnowflakeConfig {
    private static final Logger log = LoggerFactory.getLogger(SnowflakeConfig.class);

    /**
     * IMPORTANT: this must match the bit allocation used by SnowflakeIdGenerator.
     * SnowflakeIdGenerator uses 10 bits for machine id -> valid range: 0..1023
     */
    private static final long MIN_MACHINE_ID = 0L;
    private static final long MAX_MACHINE_ID = (1L << 10) - 1; // 1023

    /**
     * Creates a SnowflakeIdGenerator bean.
     * <p>
     * Properties:
     * - app.snowflake.epoch-ms: (optional) epoch in milliseconds for Snowflake timestamp.
     * Default: 1609459200000 (2021-01-01T00:00:00Z)
     * - app.snowflake.machine-id: (required) unique machine/node id in range [0..1023]
     * <p>
     */
    @Bean
    @ConditionalOnMissingBean
    public SnowflakeIdGenerator snowflakeIdGenerator(
            @Value("${app.snowflake.epoch-ms:1609459200000}") long epochMs,
            @Value("${app.snowflake.machine-id:-1}") long machineId) {

        if (machineId < MIN_MACHINE_ID || machineId > MAX_MACHINE_ID) {
            String msg = String.format("app.snowflake.machine-id must be set and in range [%d..%d]; provided=%d",
                    MIN_MACHINE_ID, MAX_MACHINE_ID, machineId);
            log.error(msg);
            throw new IllegalArgumentException(msg);
        }
        log.info("Creating SnowflakeIdGenerator with epochMs={} and machineId={}", epochMs, machineId);
        return new SnowflakeIdGenerator(epochMs, machineId);
    }
}
