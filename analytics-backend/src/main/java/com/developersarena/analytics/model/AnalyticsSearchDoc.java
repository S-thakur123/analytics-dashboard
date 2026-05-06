package com.developersarena.analytics.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.Instant;

@Document(indexName = "analytics_search") // This creates the index in Elasticsearch
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsSearchDoc {

    @Id
    private String id;

    @Field(type = FieldType.Keyword) // Keyword means exact match (faster for filtering)
    private String eventType;

    @Field(type = FieldType.Text) // Text means full-text searchable (can search "user" in "user_123")
    private String userId;

    private Double value;

    @Field(type = FieldType.Date)
    private Instant timestamp;
}