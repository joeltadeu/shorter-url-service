package com.shorterurl.service.generation;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class HashIdGeneratorTest {

	@InjectMocks
	private HashIdGenerator generator;

	@Test
	public void test_IdGenerationForTheSameUrlIsUnique() {
		String id1 = generator.generate("https://www.google.com.br", 0);
		String id2 = generator.generate("https://www.google.com.br", 0);
		assertEquals(id1, id2);
	}
	
	@Test
	public void test_IdGenerationForDifferentUrlIsDifferent() {
		String id1 = generator.generate("https://www.google.com.br", 0);
		String id2 = generator.generate("https://www.go0gle.com.br", 0);
		assertNotEquals(id1, id2);
	}

	@Test
	public void test_NextAttemptGivesAnotherId() {
		assertNotEquals(generator.generate("https://a.com", 0), generator.generate("https://a.com", 1));
	}

	@Test
	public void test_SequentialUrlsGetDistinctSevenCharacterIds() {
		Set<String> ids = new HashSet<>();
		for (int i = 0; i < 10_000; i++) {
			String id = generator.generate("https://example.com/products/" + i, 0);
			assertTrue(id.matches("[0-9A-Za-z]{7}"), id);
			ids.add(id);
		}
		assertEquals(10_000, ids.size());
	}
}
