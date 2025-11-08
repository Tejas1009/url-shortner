package com.tejas.url_shortner.repository;


import com.tejas.url_shortner.model.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
    Optional<ShortUrl> findByCode(String code);

    Optional<ShortUrl> findByOriginalUrl(String originalUrl);

    boolean existsByCode(String code);
}
