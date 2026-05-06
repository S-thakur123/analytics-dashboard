package com.developersarena.analytics;

import com.developersarena.analytics.model.AnalyticsEvent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.CollectionOptions;
import org.springframework.data.mongodb.core.ReactiveMongoOperations;
import org.springframework.scheduling.annotation.EnableScheduling;
import reactor.core.publisher.Mono;

@SpringBootApplication
@EnableScheduling
public class AnalyticsApplication {

    public static void main(String[] args) {
        // This starts the entire Spring Boot engine
        SpringApplication.run(AnalyticsApplication.class, args);
    }

    /**
     * This runs once the application starts.
     * It ensures the MongoDB collection is "Capped" so we can use @Tailable cursors.
     */
    @Bean
    CommandLineRunner init(ReactiveMongoOperations operations) {
        return args -> {
            operations.collectionExists(AnalyticsEvent.class)
                    .flatMap(exists -> exists ? Mono.empty() :
                            operations.createCollection(AnalyticsEvent.class,
                                    CollectionOptions.empty()
                                            .capped()
                                            .size(1024 * 1024) // 1 Megabyte
                                            .maxDocuments(5000))) // Keep the latest 5000 events
                    .subscribe(
                            success -> System.out.println("MongoDB Analytics collection initialized."),
                            error -> System.err.println("Failed to initialize MongoDB: " + error.getMessage())
                    );
        };
    }
}