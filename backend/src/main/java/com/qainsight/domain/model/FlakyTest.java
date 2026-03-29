package com.qainsight.domain.model;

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
@Document(collection = "flaky_tests")
@CompoundIndexes({
    @CompoundIndex(name = "tenant_project_idx", def = "{'tenantId': 1, 'projectId': 1}"),
    @CompoundIndex(name = "tenant_failure_rate_idx", def = "{'tenantId': 1, 'failureRate': -1}")
})
public class FlakyTest {

    @Id
    private String id;

    private String testCaseName;

    private String projectId;

    private String tenantId;

    private double failureRate;

    private Instant lastObservedAt;
}
