package com.shorterurl.domain;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(SpringExtension.class)
public class ShorterUrlTest {

	@Test
	public void test_IdWasFilled() {
		ShorterUrl shorterUrl = new ShorterUrl("50328aa4", "http://www.google.com.br");
		assertEquals("50328aa4", shorterUrl.getId());
	}
	
	@Test
	public void test_UrlWasFilled() {
		ShorterUrl shorterUrl = new ShorterUrl("50328aa4", "http://www.google.com.br");
		assertEquals("http://www.google.com.br", shorterUrl.getUrl());
	}
	
	@Test
	public void test_CreatedAtWasFilled() {
		ShorterUrl shorterUrl = new ShorterUrl("50328aa4", "http://www.google.com.br");
		assertNotNull(shorterUrl.getCreatedAt());
	}
	
	@Test
	public void test_ExpiredAtWasFilled() {
		ShorterUrl shorterUrl = new ShorterUrl("50328aa4", "http://www.google.com.br");
		assertNotNull(shorterUrl.getExpiredAt());
	}
	
	@Test
	public void test_RedisExpiryMatchesExpiredAt() {
		ShorterUrl shorterUrl = new ShorterUrl("50328aa4", "http://www.google.com.br");
		long ttl = ShorterUrl.class.getAnnotation(RedisHash.class).timeToLive();
		assertEquals(Duration.ofDays(365).toSeconds(), ttl);
		assertEquals(shorterUrl.getCreatedAt().plusSeconds(ttl), shorterUrl.getExpiredAt());
	}
}
