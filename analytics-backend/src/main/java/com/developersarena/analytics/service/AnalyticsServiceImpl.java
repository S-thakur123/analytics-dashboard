package com.developersarena.analytics.service;

import com.developersarena.analytics.config.RabbitConfig;
import com.developersarena.analytics.model.AnalyticsSearchDoc;
import com.developersarena.analytics.model.AnalyticsEvent;
import com.developersarena.analytics.model.AnalyticsSearchDoc;
import com.developersarena.analytics.model.Transaction;
import com.developersarena.analytics.repository.AnalyticsRepository;
import com.developersarena.analytics.repository.AnalyticsSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.pulsar.PulsarProperties;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.core.ReactiveElasticsearchOperations;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final AnalyticsRepository repository;
    private final AnalyticsSearchRepository searchRepository;
    private final ReactiveElasticsearchOperations elasticsearchOperations;
    private final WebClient mlClient;
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void processTransaction(Transaction tx) {
        // 1. Save to DB (as you already do)
        repository.save(tx);

        // 2. Push to Data Pipeline
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE,
                "transaction.created",
                tx
        );
        System.out.println("Transaction sent to Data Pipeline!");
    }
    @Override
    public Mono<AnalyticsEvent> processEvent(AnalyticsEvent event) {
        /*return Mono.just(event)
                .map(e -> {
                    if (e.getTimestamp() == null) e.setTimestamp(Instant.now());
                    return e;
                })
                .flatMap(repository::save) // 1. Save to MongoDB
                .flatMap(this::syncToElasticsearch); // 2. Sync to Elasticsearch*/
        return repository.save(event)
                .flatMap(savedEvent -> {
                    // Map AnalyticsEvent (Mongo) to AnalyticsSearchDoc (Elastic)
                    AnalyticsSearchDoc searchDoc = new AnalyticsSearchDoc();
                    searchDoc.setId(savedEvent.getId());
                    searchDoc.setUserId(savedEvent.getUserId());
                    searchDoc.setEventType(savedEvent.getEventType());
                    searchDoc.setValue(savedEvent.getValue());
                    searchDoc.setTimestamp(savedEvent.getTimestamp());

                    return searchRepository.save(searchDoc).thenReturn(savedEvent);
                });
    }

    private Mono<AnalyticsEvent> syncToElasticsearch(AnalyticsEvent savedEvent) {
        AnalyticsSearchDoc searchDoc = AnalyticsSearchDoc.builder()
                .id(savedEvent.getId())
                .eventType(savedEvent.getEventType())
                .userId(savedEvent.getUserId())
                .value(savedEvent.getValue())
                .timestamp(savedEvent.getTimestamp())
                .build();

        return elasticsearchOperations.save(searchDoc)
                .doOnSuccess(doc -> log.info("Synced to Elasticsearch: {}", doc.getId()))
                .thenReturn(savedEvent); // Return original event to keep the chain going
    }

    public Flux<AnalyticsSearchDoc> searchByValueRange(Double min, Double max) {
        return searchRepository.findByValueBetween(min, max);
    }

    @Override
    public Flux<AnalyticsEvent> getLiveEventStream(String type) {
        // Using the Tailable Cursor for real-time updates
        return repository.findWithTailableCursorByEventType(type)
                .log("LiveStream");
    }

    @Override
    public Flux<AnalyticsEvent> getEventHistory(String type) {
        return repository.findByEventType(type);
    }

    public Mono<Map> getAiInsight(List<Double> historicalData) {
        return mlClient.post()
                .uri("/predict")
                .bodyValue(Map.of("values", historicalData))
                .retrieve()
                .bodyToMono(Map.class);
    }
}