package com.tejas.url_shortner.dto;


/**
 * Response DTO for creation. Keep fields explicit and minimal.
 */
public class CreateShortUrlResponse {
    private final String shortUrl;
    private final String code;

    public CreateShortUrlResponse(String shortUrl, String code) {
        this.shortUrl = shortUrl;
        this.code = code;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public String getCode() {
        return code;
    }
}