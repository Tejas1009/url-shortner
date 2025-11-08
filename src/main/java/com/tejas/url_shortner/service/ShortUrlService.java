package com.tejas.url_shortner.service;


import com.tejas.url_shortner.dto.ShortUrlDto;


/**
 * Service interface for short URL operations. Implementation will perform
 * persistence (JPA) and Base32 encoding of the generated id. Keep interface
 * small so we can swap different implementations (Base32, Base64, Snowflake).
 */
public interface ShortUrlService {
    /**
     * Create a short URL mapping and return DTO with computed short URL and code.
     *
     * @param originalUrl the target long URL
     * @param customAlias optional custom alias
     * @param expiryDays  optional expiry in days
     */
    ShortUrlDto create(String originalUrl, String customAlias, Integer expiryDays);
}