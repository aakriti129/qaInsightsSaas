package com.qainsight.controller;

import com.qainsight.dto.response.AnalyticsResponse;
import com.qainsight.service.AnalyticsService;
import com.qainsight.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(Constants.API_V1 + "/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/pass-fail-trend")
    public ResponseEntity<List<AnalyticsResponse.TrendPoint>> getPassFailTrend(
            @RequestParam String projectId,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(analyticsService.getPassFailTrend(projectId, days));
    }

    @GetMapping("/failure-rate-by-env")
    public ResponseEntity<Map<String, Double>> getFailureRateByEnv(
            @RequestParam String projectId) {
        return ResponseEntity.ok(analyticsService.getFailureRateByEnvironment(projectId));
    }

    @GetMapping("/top-failing-tests")
    public ResponseEntity<List<AnalyticsResponse.TopFailingTest>> getTopFailingTests(
            @RequestParam String projectId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopFailingTests(projectId, limit));
    }

    @GetMapping("/execution-time-trend")
    public ResponseEntity<List<AnalyticsResponse.TrendPoint>> getExecutionTimeTrend(
            @RequestParam String projectId,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(analyticsService.getExecutionTimeTrend(projectId, days));
    }
}
