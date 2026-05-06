package com.developersarena.analytics.controller;

import com.developersarena.analytics.model.AnalyticsSearchDoc;
import com.developersarena.analytics.repository.AnalyticsSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.ReactiveElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import org.springframework.data.elasticsearch.core.query.Query; // Add this import


@RestController
@RequestMapping("/api/analytics/search")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnalyticsSearchController {

    private final ReactiveElasticsearchOperations elasticsearchOperations;
    private final AnalyticsSearchRepository searchRepository;
    /**
     * Test Connectivity: Fetch all records from Elasticsearch.
     */

    @GetMapping("/range")
    public Flux<AnalyticsSearchDoc> getByRange(@RequestParam Double min, @RequestParam Double max) {
        return searchRepository.findByValueBetween(min, max);
    }

    @GetMapping("/user-search")
    public Flux<AnalyticsSearchDoc> getByUser(@RequestParam String userId) {
        return searchRepository.findByUserIdContaining(userId);
    }

    @GetMapping("/all")
    public Flux<AnalyticsSearchDoc> getAllFromSearch() {
        Query query = Query.findAll();
        query.setPageable(org.springframework.data.domain.PageRequest.of(0, 50));
        return elasticsearchOperations.search(query, AnalyticsSearchDoc.class)
                .map(SearchHit::getContent);
    }

    /**
     * Basic Filtering: Find events by User ID.
     * This is the foundation for your "User Activity" view.
     */
    @GetMapping("/user/{userId}")
    public Flux<AnalyticsSearchDoc> searchByUser(@PathVariable String userId) {
        Criteria criteria = new Criteria("userId").is(userId);
        return elasticsearchOperations.search(new CriteriaQuery(criteria), AnalyticsSearchDoc.class)
                .map(SearchHit::getContent);
    }
}