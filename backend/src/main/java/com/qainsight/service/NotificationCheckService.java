package com.qainsight.service;

import com.qainsight.domain.model.TestRun;
import com.qainsight.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationCheckService {

    private final NotificationService notificationService;

    private static final double HIGH_FAILURE_RATE_THRESHOLD = 50.0;

    public void checkAndNotify(TestRun testRun, String tenantId) {
        if (testRun.getTotalTests() == 0) return;

        double failureRate = (double) testRun.getFailed() / testRun.getTotalTests() * 100;

        if (failureRate >= HIGH_FAILURE_RATE_THRESHOLD) {
            String title = "High Failure Rate Alert";
            String message = String.format(
                "Build %s has %.1f%% failure rate (%d/%d tests failed) in %s environment.",
                testRun.getBuildId(),
                failureRate,
                testRun.getFailed(),
                testRun.getTotalTests(),
                testRun.getEnvironment());

            log.warn("High failure rate detected: {}", message);
            notificationService.notifyAll(title, message);
        }
    }
}
