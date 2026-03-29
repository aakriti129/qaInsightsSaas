package com.qainsight.mapper;

import com.qainsight.domain.model.TestRun;
import com.qainsight.dto.response.TestRunResponse;
import org.springframework.stereotype.Component;

@Component
public class TestRunMapper {

    public TestRunResponse toResponse(TestRun testRun) {
        return TestRunResponse.builder()
            .id(testRun.getId())
            .projectId(testRun.getProjectId())
            .buildId(testRun.getBuildId())
            .environment(testRun.getEnvironment())
            .triggeredBy(testRun.getTriggeredBy())
            .startTime(testRun.getStartTime())
            .endTime(testRun.getEndTime())
            .totalTests(testRun.getTotalTests())
            .passed(testRun.getPassed())
            .failed(testRun.getFailed())
            .skipped(testRun.getSkipped())
            .build();
    }
}
