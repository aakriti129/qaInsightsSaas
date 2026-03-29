package com.qainsight.mapper;

import com.qainsight.domain.model.TestCase;
import com.qainsight.dto.response.TestCaseResponse;
import org.springframework.stereotype.Component;

@Component
public class TestCaseMapper {

    public TestCaseResponse toResponse(TestCase testCase) {
        return TestCaseResponse.builder()
            .id(testCase.getId())
            .testRunId(testCase.getTestRunId())
            .projectId(testCase.getProjectId())
            .name(testCase.getName())
            .status(testCase.getStatus())
            .executionTime(testCase.getExecutionTime())
            .errorMessage(testCase.getErrorMessage())
            .stackTrace(testCase.getStackTrace())
            .tags(testCase.getTags())
            .build();
    }
}
