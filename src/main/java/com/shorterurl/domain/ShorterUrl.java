package com.shorterurl.domain;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

/** A short link as stored in Redis, which deletes it after {@link #TTL_SECONDS}. */
@RedisHash(value = "ShorterUrl", timeToLive = ShorterUrl.TTL_SECONDS)
public class ShorterUrl implements Serializable {

  /** How long a link works: 365 days. */
  static final long TTL_SECONDS = 365L * 24 * 60 * 60;

  @Serial private static final long serialVersionUID = -6572972326868097075L;

  @Id
  private String id;

  private String url;

  private LocalDateTime createdAt;

  private LocalDateTime expiredAt;

  /**
   * Creates a short link that expires 365 days from now.
   *
   * @param id the ID of the short link
   * @param url the URL the link opens
   */
  public ShorterUrl(String id, String url) {
    this.id = id;
    this.url = url;
    this.createdAt = LocalDateTime.now();
    this.expiredAt = createdAt.plusSeconds(TTL_SECONDS);
  }

  public String getId() {
    return id;
  }

  public String getUrl() {
    return url;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getExpiredAt() {
    return expiredAt;
  }

  @Override
  public int hashCode() {
    final int prime = 31;
    int result = 1;
    result = prime * result + ((id == null) ? 0 : id.hashCode());
    return result;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null) return false;
    if (getClass() != obj.getClass()) return false;
    ShorterUrl other = (ShorterUrl) obj;
    if (id == null) {
      return other.id == null;
    } else return id.equals(other.id);
  }
}
