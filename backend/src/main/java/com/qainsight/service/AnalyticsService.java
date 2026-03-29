package com.qainsight.service;

import com.qainsight.dto.response.AnalyticsResponse;
import com.qainsight.security.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final MongoTemplate mongoTemplate;

    @Cacheable(value = "analyticsPassFail", key = "#projectId + '-' + #days")
    public List<AnalyticsResponse.TrendPoint> getPassFailTrend(String projectId, int days) {
        String tenantId = TenantContext.getCurrentTenant();
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        Aggregation aggregation = Aggregation.newAggregation(
            Aggregation.match(Criteria.where("tenantId").is(tenantId)
                .and("projectId").is(projectId)
                .and("startTime").gte(since)),
            Aggregation.project()
                .andExpression("dateToString('%Y-%m-%d', startTime)").as("date")
                .and("passed").as("passed")
                .and("failed").as("failed")
                .and("skipped").as("skipped"),
            Aggregation.group("date")
                .sum("passed").as("passed")
                .sum("failed").as("failed")
                .sum("skipped").as("skipped"),
            Aggregation.sort(org.springframework.data.domain.Sort.Direction.ASC, "_id")
        );

        var results = mongoTemplate.aggregate(aggregation, "test_runs", Document.class);

        return results.getMappedResults().stream()
            .map(doc -> AnalyticsResponse.TrendPoint.builder()
                .date(doc.getString("_id"))
                .passed(doc.getInteger("passed", 0))
                .failed(doc.getInteger("failed", 0))
                .skipped(doc.getInteger("skipped", 0))
                .build())
            .toList();
    }

    @Cacheable(value = "analyticsFailureByEnv", key = "#projectId")
    public Map<String, Double> getFailureRateByEnvironment(String projectId) {
        String tenantId = TenantContext.getCurrentTenant();

        Aggregation aggregation = Aggregation.newAggregation(
            Aggregation.match(Criteria.where("tenantId").is(tenantId)
                .and("projectId").is(projectId)),
            Aggregation.group("environment")
                .sum("totalTests").as("total")
                .sum("failed").as("failed"),
            Aggregation.project()
                .and("_id").as("environment")
                .andExpression("failed / total * 100").as("failureRate")
        );

        var results = mongoTemplate.aggregate(aggregation, "test_runs", Document.class);

        Map<String, Double> rateByEnv = new LinkedHashMap<>();
        for (Document doc : results.getMappedResults()) {
            String env = doc.get("environment") != null ? doc.get("environment").toString() : "UNKNOWN";
            double rate = doc.get("failureRate") instanceof Number n ? n.doubleValue() : 0.0;
            rateByEnv.put(env, Math.round(rate * 100.0) / 100.0);
        }
        return rateByEnv;
    }

    @Cacheable(value = "analyticsTopFailing", key = "#projectId + '-' + #limit")
    public List<AnalyticsResponse.TopFailingTest> getTopFailingTests(String projectId, int limit) {
        String tenantId = TenantContext.getCurrentTenant();

        Aggregation aggregation = Aggregation.newAggregation(
            Aggregation.match(Criteria.where("tenantId").is(tenantId)
                .and("projectId").is(projectId)
                .and("status").is("FAIL")),
            Aggregation.group("name").count().as("failureCount"),
            Aggregation.sort(org.springframework.data.domain.Sort.Direction.DESC, "failureCount"),
            Aggregation.limit(limit)
        );

        var results = mongoTemplate.aggregate(aggregation, "test_cases", Document.class);

        return results.getMappedResults().stream()
            .map(doc -> AnalyticsResponse.TopFailingTest.builder()
                .testName(doc.getString("_id"))
                .failureCount(doc.getInteger("failureCount", 0))
                .projectId(projectId)
                .build())
            .toList();
    }

    @Cacheable(value = "analyticsExecTime", key = "#projectId + '-' + #days")
    public List<AnalyticsResponse.TrendPoint> getExecutionTimeTrend(String projectId, int days) {
        String tenantId = TenantContext.getCurrentTenant();
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        Aggregation aggregation = Aggregation.newAggregation(
            Aggregation.match(Criteria.where("tenantId").is(tenantId)
                .and("projectId").is(projectId)),
            Aggregation.lookup("test_cases", "_id", "testRunId", "cases"),
            Aggregation.match(Criteria.where("startTime").gte(since)),
            Aggregation.project()
                .andExpression("dateToString('%Y-%m-%d', startTime)").as("date")
                .and("cases").as("cases"),
            Aggregation.unwind("cases"),
            Aggregation.group("date")
                .avg("cases.executionTime").as("avgExecutionTime"),
            Aggregation.sort(org.springframework.data.domain.Sort.Direction.ASC, "_id")
        );

        var results = mongoTemplate.aggregate(aggregation, "test_runs", Document.class);

        return results.getMappedResults().stream()
            .map(doc -> AnalyticsResponse.TrendPoint.builder()
                .date(doc.getString("_id"))
                .avgExecutionTime(doc.get("avgExecutionTime") instanceof Number n ? n.doubleValue() : 0.0)
                .build())
            .toList();
    }
}
