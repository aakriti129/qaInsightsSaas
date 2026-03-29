package com.qainsight.service;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.model.FlakyTest;
import com.qainsight.domain.model.TestCase;
import com.qainsight.dto.response.FlakyTestResponse;
import com.qainsight.dto.response.PagedResponse;
import com.qainsight.repository.FlakyTestRepository;
import com.qainsight.repository.TestCaseRepository;
import com.qainsight.security.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlakyTestDetectionService {

    private final TestCaseRepository testCaseRepository;
    private final FlakyTestRepository flakyTestRepository;

    @Value("${app.flaky.threshold:0.20}")
    private double flakyThreshold;

    public void detectFlakyTests(String projectId, String tenantId) {
        log.info("Running flaky test detection for project: {} tenant: {}", projectId, tenantId);

        var allCases = testCaseRepository.findByTenantIdAndProjectId(
            tenantId, projectId, Pageable.unpaged());

        Map<String, List<TestCase>> byName = allCases.getContent().stream()
            .collect(Collectors.groupingBy(TestCase::getName));

        for (Map.Entry<String, List<TestCase>> entry : byName.entrySet()) {
            String testName = entry.getKey();
            List<TestCase> runs = entry.getValue();

            if (runs.size() < 2) continue;

            long totalRuns = runs.size();
            long failures = runs.stream().filter(tc -> tc.getStatus() == TestStatus.FAIL).count();
            double failureRate = (double) failures / totalRuns;

            boolean hasVariance = runs.stream().map(TestCase::getStatus).distinct().count() > 1;

            if (failureRate >= flakyThreshold && hasVariance) {
                Optional<FlakyTest> existing = flakyTestRepository
                    .findByTenantIdAndProjectIdAndTestCaseName(tenantId, projectId, testName);

                FlakyTest flaky = existing.orElse(FlakyTest.builder()
                    .tenantId(tenantId)
                    .projectId(projectId)
                    .testCaseName(testName)
                    .build());

                flaky.setFailureRate(Math.round(failureRate * 10000.0) / 100.0);
                flaky.setLastObservedAt(Instant.now());

                flakyTestRepository.save(flaky);
                log.debug("Flaky test detected: {} with rate: {}%", testName, flaky.getFailureRate());
            }
        }
    }

    @Cacheable(value = "flakyTests", key = "#projectId")
    public PagedResponse<FlakyTestResponse> getFlakyTests(String projectId, Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        var page = flakyTestRepository
            .findByTenantIdAndProjectIdOrderByFailureRateDesc(tenantId, projectId, pageable)
            .map(ft -> FlakyTestResponse.builder()
                .id(ft.getId())
                .testCaseName(ft.getTestCaseName())
                .projectId(ft.getProjectId())
                .failureRate(ft.getFailureRate())
                .lastObservedAt(ft.getLastObservedAt())
                .build());
        return PagedResponse.of(page);
    }
}
