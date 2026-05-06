package com.developersarena.analytics.service;

import com.developersarena.analytics.model.AnalyticsEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AnalyticsService {
    Mono<AnalyticsEvent> processEvent(AnalyticsEvent event);
    Flux<AnalyticsEvent> getLiveEventStream(String type);
    Flux<AnalyticsEvent> getEventHistory(String type);
}