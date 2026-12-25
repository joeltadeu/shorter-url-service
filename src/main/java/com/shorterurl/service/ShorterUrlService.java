package com.shorterurl.service;

import com.shorterurl.domain.ShorterUrl;
import com.shorterurl.repository.ShorterUrlRepository;
import com.shorterurl.service.exception.ObjectNotFoundException;
import com.shorterurl.service.generation.HashIdGenerator;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Creates short links and finds the URL behind them. */
@Service
public class ShorterUrlService {

  private final HashIdGenerator generator;

  private final ShorterUrlRepository repository;

  public ShorterUrlService(ShorterUrlRepository repository, HashIdGenerator generator) {
    this.repository = repository;
    this.generator = generator;
  }

  /**
   * Finds the URL behind a short link.
   *
   * @param id the ID of the short link
   * @return the original URL
   * @throws ObjectNotFoundException if the ID is unknown or has expired
   */
  public String getOriginalURL(String id) {
    Optional<ShorterUrl> opt = repository.findById(id);
    opt.orElseThrow(
        () -> new ObjectNotFoundException(String.format("URL not found for {id: %s}", id)));
    return opt.get().getUrl();
  }

  /**
   * Creates the short link for a URL. A URL that already has one keeps its ID and gets a new expiry.
   *
   * @param url the URL to shorten
   * @return the saved short link
   */
  public ShorterUrl shorterUrl(String url) {
    ShorterUrl shorterUrl = new ShorterUrl(findIdFor(url), url);
    repository.save(shorterUrl);
    return shorterUrl;
  }

  // shortcut: check and save are not atomic, use SETNX if two new URLs clashing at once matters
  private String findIdFor(String url) {
    for (int attempt = 0; ; attempt++) {
      String id = generator.generate(url, attempt);
      Optional<ShorterUrl> existing = repository.findById(id);
      if (existing.isEmpty() || existing.get().getUrl().equals(url)) {
        return id;
      }
    }
  }
}
