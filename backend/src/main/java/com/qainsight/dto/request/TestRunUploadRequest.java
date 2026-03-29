package com.qainsight.dto.request;

import com.qainsight.domain.enums.Environment;
import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.enums.TestTag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestRunUploadRequest {

    @NotBlank(message = "Project ID is required")
    private String projectId;

    @NotBlank(message = "Build ID is required")
    private String buildId;

    @NotNull(message = "Environment is required")
    private Environment environment;

    private String triggeredBy;

    @NotNull(message = "Start time is required")
    private Instant startTime;

    private Instant endTime;

    @NotEmpty(message = "Test cases must not be empty")
    @Valid
    private List<TestCasePayload> testCases;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCasePayload {

        @NotBlank(message = "Test case name is required")
        private String name;

        @NotNull(message = "Status is required")
        private TestStatus status;

        private long executionTime;

        private String errorMessage;

        private String stackTrace;

        private List<TestTag> tags;
    }
}
