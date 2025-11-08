package com.tejas.url_shortner.service;


import com.tejas.url_shortner.dto.ShortUrlDto;
import com.tejas.url_shortner.model.ShortUrl;
import com.tejas.url_shortner.repository.ShortUrlRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;


/**
 * Implementation of ShortUrlService using Base64 encoding strategy.
 *
 * <p>Approach:
 * 1. Save the ShortUrl entity to obtain the sequential database ID.
 * 2. Encode the numeric ID (as string bytes) using Base64 URL-safe encoding.
 * 3. Store the resulting Base64 string as the code, ensuring URL-safe format.
 * 4. Supports optional custom aliases and idempotent creation based on originalUrl.
 *
 * <p>Base64 provides a compact encoding using characters [A-Za-z0-9-_], safe for URLs.
 * Unlike Base32, Base64 codes are case-sensitive and slightly shorter.
 */

@Service
@Qualifier("base64ShortUrlService")
public class Base64ShortUrlService implements ShortUrlService {

    private static final Logger log = LoggerFactory.getLogger(Base64ShortUrlService.class);
    private final ShortUrlRepository repository;
    private final String baseHost;

    public Base64ShortUrlService(ShortUrlRepository repository,
                                 @Value("${app.base-url:http://localhost:8080}") String baseHost) {
        this.repository = repository;
        this.baseHost = baseHost.endsWith("/") ? baseHost.substring(0, baseHost.length() - 1) : baseHost;
    }

    /**
     * Creates and persists a short URL mapping.
     * - If a custom alias is provided, ensures uniqueness.
     * - If original URL already exists, returns the existing mapping.
     * - Otherwise, saves a new mapping and encodes the DB ID using Base64.
     */
    @Override
    @Transactional
    public ShortUrlDto create(String originalUrl, String customAlias, Integer expiryDays) {
        if (originalUrl == null || originalUrl.isBlank()) {
            throw new IllegalArgumentException("originalUrl must be provided");
        }
        String normalized = originalUrl.trim();
        Instant expiresAt = null;
        if (expiryDays != null && expiryDays > 0) {
            expiresAt = Instant.now().plusSeconds((long) expiryDays * 86400L);
        }
// Handle custom alias scenario first
        if (customAlias != null && !customAlias.isBlank()) {
            if (repository.existsByCode(customAlias)) {
                throw new IllegalArgumentException("custom alias already taken");
            }
            ShortUrl entity = new ShortUrl(normalized, Instant.now(), expiresAt);
            entity.setCode(customAlias);
            ShortUrl saved = repository.save(entity);
            return buildResponse(saved);
        }
// Idempotency check: if URL already exists, return existing mapping
        Optional<ShortUrl> existing = repository.findByOriginalUrl(normalized);
        if (existing.isPresent()) {
            ShortUrl e = existing.get();
            if (e.getExpiresAt() == null || e.getExpiresAt().isAfter(Instant.now())) {
                return buildResponse(e);
            }
        }
// Persist new record to generate ID
        ShortUrl toSave = new ShortUrl(normalized, Instant.now(), expiresAt);
        ShortUrl saved = repository.save(toSave);
// Encode ID -> Base64 (URL-safe, no padding)
        String code = encodeBase64Id(saved.getId());
        saved.setCode(code);
        try {
            ShortUrl updated = repository.save(saved);
            return buildResponse(updated);
        } catch (DataIntegrityViolationException ex) {
            log.error("Base64 code collision for id={}, retrying with suffix", saved.getId(), ex);
            String fallback = encodeBase64Id(saved.getId()) + "_";
            saved.setCode(fallback);
            ShortUrl retried = repository.save(saved);
            return buildResponse(retried);
        }
    }

    /**
     * Converts numeric ID to Base64 URL-safe string.
     * Removes padding characters (=) to ensure URL-friendly codes.
     */
    private String encodeBase64Id(Long id) {
        byte[] bytes = String.valueOf(id).getBytes(StandardCharsets.UTF_8);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Helper to build a DTO from persisted entity.
     */
    private ShortUrlDto buildResponse(ShortUrl entity) {
        String shortUrl = baseHost + "/" + entity.getCode();
        return new ShortUrlDto(entity.getCode(), shortUrl, entity.getOriginalUrl(), entity.getCreatedAt());
    }
}
