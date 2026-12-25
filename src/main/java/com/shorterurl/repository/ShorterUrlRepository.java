package com.shorterurl.repository;

import com.shorterurl.domain.ShorterUrl;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Stores short links in Redis, under {@code ShorterUrl:{id}}. */
@Repository
public interface ShorterUrlRepository extends CrudRepository<ShorterUrl, String> {}
