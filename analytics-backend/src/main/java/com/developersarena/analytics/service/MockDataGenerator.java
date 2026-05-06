package com.developersarena.analytics.service;

import com.developersarena.analytics.model.AnalyticsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Random;

@Service
@Slf4j
@RequiredArgsConstructor
public class MockDataGenerator {

    private final AnalyticsService analyticsService;
    private final Random random = new Random();

    // Runs every 2 seconds (2000 milliseconds)
    @Scheduled(fixedRate = 2000)
    public void generateMockPurchase() {
        AnalyticsEvent mockEvent = AnalyticsEvent.builder()
                .eventType("PURCHASE")
                .userId("user_" + random.nextInt(1000))
                .value(10 + (random.nextDouble() * 90)) // Random price between 10 and 100
                .metadata(Map.of("region", "IN", "currency", "INR"))
                .timestamp(Instant.now())
                .build();

        // Push to the same service we built earlier
        analyticsService.processEvent(mockEvent).subscribe();

        log.info("Simulated Mock Purchase: {} units", String.format("%.2f", mockEvent.getValue()));
    }
}