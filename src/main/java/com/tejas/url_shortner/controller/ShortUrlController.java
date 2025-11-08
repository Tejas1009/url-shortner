package com.tejas.url_shortner.controller;


import com.tejas.url_shortner.dto.CreateShortUrlRequest;
import com.tejas.url_shortner.dto.CreateShortUrlResponse;
import com.tejas.url_shortner.dto.ShortUrlDto;
import com.tejas.url_shortner.service.ShortUrlService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.net.URI;


/**
 * Controller responsible for short URL creation and basic metadata endpoints.
 * Keep this controller thin: validation + request/response mapping only.
 */
@RestController
@RequestMapping("/api/v1")
@Validated
public class ShortUrlController {
    private static final Logger log = LoggerFactory.getLogger(ShortUrlController.class);

    private final ShortUrlService shortUrlService;

    public ShortUrlController(@Qualifier("snowflakeShortUrlService") ShortUrlService shortUrlService) {
        this.shortUrlService = shortUrlService;
    }


    /**
     * Create a short URL from a long URL. Uses the sequential-id -> Base32 implementation
     * in the service layer (selected via configuration / bean wiring).
     */
    @PostMapping("/shorten")
    public ResponseEntity<CreateShortUrlResponse> createShortUrl(@Valid @RequestBody CreateShortUrlRequest request) {
        log.debug("CreateShortUrl request received for url={}", request.getOriginalUrl());
        ShortUrlDto created = shortUrlService.create(request.getOriginalUrl(), request.getCustomAlias(), request.getExpiryDays());

        // Best practice: return 201 Created with Location header pointing to the short URL redirect endpoint.
        URI location = URI.create(created.getShortUrl());
        CreateShortUrlResponse response = new CreateShortUrlResponse(created.getShortUrl(), created.getCode());
        return ResponseEntity.created(location).body(response);
    }
}