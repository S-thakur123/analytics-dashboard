package com.developersarena.analytics.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document(collection = "analytics_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsEvent {

    @Id
    private String id;

    @Indexed // This speeds up searching by type
    private String eventType; // e.g., "USER_LOGIN", "PAGE_VIEW", "PURCHASE"

    private String userId;

    private Double value; // Metric value (e.g., price or time spent)

    private Map<String, Object> metadata; // For flexible enterprise data

    private Instant timestamp;
}