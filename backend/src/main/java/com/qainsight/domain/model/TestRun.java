package com.qainsight.domain.model;

import com.qainsight.domain.enums.Environment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "test_runs")
@CompoundIndexes({
    @CompoundIndex(name = "tenant_project_idx", def = "{'tenantId': 1, 'projectId': 1}"),
    @CompoundIndex(name = "tenant_project_time_idx", def = "{'tenantId': 1, 'projectId': 1, 'startTime': -1}")
})
public class TestRun {

    @Id
    private String id;

    private String projectId;

    private String tenantId;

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
