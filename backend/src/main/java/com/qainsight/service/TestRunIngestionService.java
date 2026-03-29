package com.qainsight.service;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.model.TestCase;
import com.qainsight.domain.model.TestRun;
import com.qainsight.dto.request.TestRunUploadRequest;
import com.qainsight.repository.TestCaseRepository;
import com.qainsight.repository.TestRunRepository;
import com.qainsight.security.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestRunIngestionService {

    private final TestRunRepository testRunRepository;
    private final TestCaseRepository testCaseRepository;
    private final FlakyTestDetectionService flakyTestDetectionService;
    private final NotificationCheckService notificationCheckService;

    @Async("testResultExecutor")
    @CacheEvict(value = {
        "analyticsPassFail", "analyticsFailureByEnv",
        "analyticsTopFailing", "analyticsExecTime", "flakyTests"
    }, allEntries = true)
    public void processAsync(TestRunUploadRequest request, String tenantId) {
        log.info("Processing test run for project: {} tenant: {}", request.getProjectId(), tenantId);

        try {
            int passed = 0, failed = 0, skipped = 0;
            for (TestRunUploadRequest.TestCasePayload tc : request.getTestCases()) {
                switch (tc.getStatus()) {
                    case PASS -> passed++;
                    case FAIL -> failed++;
                    case SKIPPED -> skipped++;
                }
            }

            TestRun testRun = TestRun.builder()
                .projectId(request.getProjectId())
                .tenantId(tenantId)
                .buildId(request.getBuildId())
                .environment(request.getEnvironment())
                .triggeredBy(request.getTriggeredBy())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .totalTests(request.getTestCases().size())
                .passed(passed)
                .failed(failed)
                .skipped(skipped)
                .build();

            TestRun savedRun = testRunRepository.save(testRun);
            log.info("TestRun persisted: {}", savedRun.getId());

            List<TestCase> testCases = request.getTestCases().stream()
                .map(tc -> TestCase.builder()
                    .testRunId(savedRun.getId())
                    .projectId(request.getProjectId())
                    .tenantId(tenantId)
                    .name(tc.getName())
                    .status(tc.getStatus())
                    .executionTime(tc.getExecutionTime())
                    .errorMessage(tc.getErrorMessage())
                    .stackTrace(tc.getStackTrace())
                    .tags(tc.getTags())
                    .build())
                .toList();

            testCaseRepository.saveAll(testCases);
            log.info("Persisted {} test cases for run: {}", testCases.size(), savedRun.getId());

            flakyTestDetectionService.detectFlakyTests(request.getProjectId(), tenantId);
            notificationCheckService.checkAndNotify(savedRun, tenantId);

        } catch (Exception e) {
            log.error("Error processing test run for project: {} tenant: {}", request.getProjectId(), tenantId, e);
        }
    }
}
