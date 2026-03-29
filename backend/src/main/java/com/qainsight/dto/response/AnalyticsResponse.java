package com.qainsight.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    private List<TrendPoint> passFailTrend;
    private Map<String, Double> failureRateByEnv;
    private List<TopFailingTest> topFailingTests;
    private List<TrendPoint> executionTimeTrend;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendPoint {
        private String date;
        private long passed;
        private long failed;
        private long skipped;
        private double avgExecutionTime;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopFailingTest {
        private String testName;
        private long failureCount;
        private String projectId;
    }
}
