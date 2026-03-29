package com.qainsight.dto.response;

import com.qainsight.domain.enums.Environment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestRunResponse {
    private String id;
    private String projectId;
    private String buildId;
    private Environment environment;
    private String triggeredBy;
    private Instant startTime;
    private Instant endTime;
    private int totalTests;
    private int passed;
    private int failed;
    private int skipped;
}
