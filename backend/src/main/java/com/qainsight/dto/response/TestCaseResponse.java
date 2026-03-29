package com.qainsight.dto.response;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.enums.TestTag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCaseResponse {
    private String id;
    private String testRunId;
    private String projectId;
    private String name;
    private TestStatus status;
    private long executionTime;
    private String errorMessage;
    private String stackTrace;
    private List<TestTag> tags;
}
