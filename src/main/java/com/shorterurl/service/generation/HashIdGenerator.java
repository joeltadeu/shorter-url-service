package com.shorterurl.service.generation;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Component;

/** Generates the seven-character Base62 IDs used in short links. */
@Component
public class HashIdGenerator {

  private static final String ALPHABET =
      "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
  private static final BigInteger BASE = BigInteger.valueOf(ALPHABET.length());
  private static final int ID_LENGTH = 7;

  /**
   * Generates an ID from the SHA-256 hash of a URL. The same URL and attempt always give the same ID.
   *
   * @param url the URL to generate an ID for
   * @param attempt 0 at first, then one more each time the ID is already used by another URL
   * @return the ID
   */
  public String generate(String url, int attempt) {
    BigInteger hash = new BigInteger(1, sha256(attempt + ":" + url));
    StringBuilder id = new StringBuilder(ID_LENGTH);
    for (int i = 0; i < ID_LENGTH; i++) {
      BigInteger[] parts = hash.divideAndRemainder(BASE);
      id.append(ALPHABET.charAt(parts[1].intValue()));
      hash = parts[0];
    }
    return id.toString();
  }

  private static byte[] sha256(String value) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 is required on every Java platform", e);
    }
  }
}
