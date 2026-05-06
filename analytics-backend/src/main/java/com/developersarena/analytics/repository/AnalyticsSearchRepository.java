package com.developersarena.analytics.repository;

import com.developersarena.analytics.model.AnalyticsSearchDoc;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.time.Instant;

@Repository
public interface AnalyticsSearchRepository extends ReactiveElasticsearchRepository<AnalyticsSearchDoc, String> {

    // 1. Exact match for Event Type
    Flux<AnalyticsSearchDoc> findByEventType(String eventType);

    // 2. Full-text search for User ID (matches partial strings)
    Flux<AnalyticsSearchDoc> findByUserIdContaining(String userId);

    // 3. Range Query: Find events where the value is between min and max
    Flux<AnalyticsSearchDoc> findByValueBetween(Double min, Double max);

    // 4. Combined Filter: Events for a specific user within a time range
    Flux<AnalyticsSearchDoc> findByUserIdAndTimestampBetween(String userId, Instant start, Instant end);
}