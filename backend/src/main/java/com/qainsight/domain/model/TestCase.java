package com.qainsight.domain.model;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.enums.TestTag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "test_cases")
@CompoundIndexes({
    @CompoundIndex(name = "tenant_testrun_idx", def = "{'tenantId': 1, 'testRunId': 1}"),
    @CompoundIndex(name = "tenant_project_status_idx", def = "{'tenantId': 1, 'projectId': 1, 'status': 1}")
})
public class TestCase {

    @Id
    private String id;

    private String testRunId;

    private String projectId;

    private String tenantId;

    @TextIndexed(weight = 3)
    private String name;

    private TestStatus status;

    private long executionTime;

    @TextIndexed
    private String errorMessage;

    @TextIndexed
    private String stackTrace;

    private List<TestTag> tags;
}
