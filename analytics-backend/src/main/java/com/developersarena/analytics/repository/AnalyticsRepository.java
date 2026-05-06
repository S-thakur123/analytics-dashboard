package com.developersarena.analytics.repository;

import com.developersarena.analytics.model.AnalyticsEvent;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Tailable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface AnalyticsRepository extends ReactiveMongoRepository<AnalyticsEvent, String> {

    // A reactive query to find events by type
    Flux<AnalyticsEvent> findByEventType(String eventType);

    // Advanced: This creates a continuous stream of new data hitting the DB
    // Essential for "Real-time" requirements
    @Tailable
    Flux<AnalyticsEvent> findWithTailableCursorByEventType(String eventType);
}