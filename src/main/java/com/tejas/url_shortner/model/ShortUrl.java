package com.tejas.url_shortner.model;


import jakarta.persistence.*;

import java.time.Instant;


@Entity
@Table(name = "short_url", indexes = {
        @Index(name = "idx_original_url", columnList = "originalUrl"),
        @Index(name = "idx_code", columnList = "code")
})
public class ShortUrl {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = true, unique = true, length = 100)
    private String code;


    @Column(nullable = false, columnDefinition = "TEXT")
    private String originalUrl;


    @Column(nullable = false)
    private Instant createdAt;


    @Column
    private Instant expiresAt;


    @Column(nullable = false)
    private Long clickCount = 0L;


    @Column
    private Instant lastAccessed;


    protected ShortUrl() { /* JPA */ }


    public ShortUrl(String originalUrl, Instant createdAt, Instant expiresAt) {
        this.originalUrl = originalUrl;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }


    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }


    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }


    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }


    public Long getClickCount() {
        return clickCount;
    }

    public void setClickCount(Long clickCount) {
        this.clickCount = clickCount;
    }


    public Instant getLastAccessed() {
        return lastAccessed;
    }

    public void setLastAccessed(Instant lastAccessed) {
        this.lastAccessed = lastAccessed;
    }
}