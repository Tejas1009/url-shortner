package com.tejas.url_shortner.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;


/**
 * Request DTO for creating short URLs. Keep fields minimal and validated.
 */
public class CreateShortUrlRequest {

    @NotBlank(message = "originalUrl must be provided")
    private String originalUrl;

    // optional custom alias: allow only a-zA-Z0-9 and few punctuation if desired; length limited
    @Pattern(regexp = "^[A-Za-z0-9_-]{0,50}$", message = "customAlias contains invalid characters")
    private String customAlias;

    // expiry in days; nullable (null => no expiry)
    private Integer expiryDays;

    public CreateShortUrlRequest() {
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }


    public String getCustomAlias() {
        return customAlias;
    }

    public void setCustomAlias(String customAlias) {
        this.customAlias = customAlias;
    }


    public Integer getExpiryDays() {
        return expiryDays;
    }

    public void setExpiryDays(Integer expiryDays) {
        this.expiryDays = expiryDays;
    }
}
