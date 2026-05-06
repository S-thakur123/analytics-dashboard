package com.developersarena.analytics.controller;

import com.developersarena.analytics.model.AnalyticsEvent;
import com.developersarena.analytics.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allows your React/Mobile apps to connect without CORS issues
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * POST endpoint to receive data from Frontend or IoT sensors.
     */
    @PostMapping("/events")
    public Mono<AnalyticsEvent> createEvent(@RequestBody AnalyticsEvent event) {
        return analyticsService.processEvent(event);
    }

    /**
     * Standard GET for historical data.
     */
    @GetMapping("/history/{type}")
    public Flux<AnalyticsEvent> getHistory(@PathVariable String type) {
        return analyticsService.getEventHistory(type);
    }

    /**
     * THE LIVE STREAM: This is what makes it "Enterprise."
     * Use produces = text/event-stream so the browser/mobile app keeps the connection open.
     */
    @GetMapping(value = "/stream/{type}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AnalyticsEvent> streamEvents(@PathVariable String type) {
        return analyticsService.getLiveEventStream(type);
    }
}