// File: src/main/java/com/tejas/url_shortner/dto/ShortUrlDto.java
package com.tejas.url_shortner.dto;


import java.time.Instant;


/**
 * Service-facing DTO used to return created entity data without exposing JPA entity to controller.
 */
public class ShortUrlDto {
    private final String code;
    private final String shortUrl;
    private final String originalUrl;
    private final Instant createdAt;


    public ShortUrlDto(String code, String shortUrl, String originalUrl, Instant createdAt) {
        this.code = code;
        this.shortUrl = shortUrl;
        this.originalUrl = originalUrl;
        this.createdAt = createdAt;
    }


    public String getCode() {
        return code;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}