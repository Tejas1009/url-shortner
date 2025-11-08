package com.tejas.url_shortner.service;


import com.tejas.url_shortner.dto.ShortUrlDto;
import com.tejas.url_shortner.model.ShortUrl;
import com.tejas.url_shortner.repository.ShortUrlRepository;
import com.tejas.url_shortner.util.Base32;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;


import java.time.Instant;
import java.util.Optional;

@Service
@Qualifier("base32ShortUrlService")
public class Base32ShortUrlService implements ShortUrlService {
    private static final Logger log = LoggerFactory.getLogger(Base32ShortUrlService.class);
    private final ShortUrlRepository repository;
    private final String baseHost;

    public Base32ShortUrlService(ShortUrlRepository repository, @Value("${app.base-url:http://localhost:8080}") String baseHost) {
        this.repository = repository;
        this.baseHost = baseHost.endsWith("/") ? baseHost.substring(0, baseHost.length() - 1) : baseHost;
    }

    @Override
    @Transactional
    public ShortUrlDto create(String originalUrl, String customAlias, Integer expiryDays) {
        // Basic validation and normalization
        if (originalUrl == null || originalUrl.isBlank())
            throw new IllegalArgumentException("originalUrl must be provided");
        String normalized = originalUrl.trim();
        // If custom alias provided, attempt to use it (must be unique)
        Instant expiresAt = null;
        if (expiryDays != null && expiryDays > 0) {
            expiresAt = Instant.now().plusSeconds((long) expiryDays * 86400L);
        }

        if (customAlias != null && !customAlias.isBlank()) {
            if (repository.existsByCode(customAlias)) {
                throw new IllegalArgumentException("custom alias already taken");
            }
            ShortUrl entity = new ShortUrl(normalized, Instant.now(), expiresAt);
            entity.setCode(customAlias);
            try {
                ShortUrl saved = repository.save(entity);
                String shortUrl = buildShortUrl(saved.getCode());
                return new ShortUrlDto(saved.getCode(), shortUrl, saved.getOriginalUrl(), saved.getCreatedAt());
            } catch (DataIntegrityViolationException ex) {
                log.warn("DataIntegrityViolation when saving custom alias", ex);
                throw new IllegalArgumentException("custom alias already taken");
            }
        }

// Idempotency: if original URL already exists and is not expired, return existing
        Optional<ShortUrl> existing = repository.findByOriginalUrl(normalized);
        if (existing.isPresent()) {
            ShortUrl e = existing.get();
            if (e.getExpiresAt() == null || e.getExpiresAt().isAfter(Instant.now())) {
                String shortUrl = buildShortUrl(e.getCode());
                return new ShortUrlDto(e.getCode(), shortUrl, e.getOriginalUrl(), e.getCreatedAt());
            }
        }

// Create entity without code to obtain id
        ShortUrl toSave = new ShortUrl(normalized, Instant.now(), expiresAt);
        ShortUrl saved = repository.save(toSave); // gets id

// Encode id to Base32
        String code = Base32.encode(saved.getId());
        saved.setCode(code);
        try {
            ShortUrl updated = repository.save(saved);
            String shortUrl = buildShortUrl(updated.getCode());
            return new ShortUrlDto(updated.getCode(), shortUrl, updated.getOriginalUrl(), updated.getCreatedAt());
        } catch (DataIntegrityViolationException ex) {
// Extremely unlikely: code collision (e.g., custom alias used same as encoded id) — handle deterministically
            log.error("Collision when saving computed code for id={}", saved.getId(), ex);
// Fallback: try to append a suffix based on timestamp and re-save (simple deterministic fallback)
            String fallback = Base32.encode(saved.getId()) + "Z";
            saved.setCode(fallback);
            ShortUrl finalSaved = repository.save(saved);
            String shortUrl = buildShortUrl(finalSaved.getCode());
            return new ShortUrlDto(finalSaved.getCode(), shortUrl, finalSaved.getOriginalUrl(), finalSaved.getCreatedAt());
        }
    }

    private String buildShortUrl(String code) {
        return baseHost + "/" + code;
    }
}