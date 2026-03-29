package com.qainsight.repository;

import com.qainsight.domain.enums.Environment;
import com.qainsight.domain.model.TestRun;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TestRunRepository extends MongoRepository<TestRun, String> {

    Page<TestRun> findByTenantIdAndProjectId(String tenantId, String projectId, Pageable pageable);

    Page<TestRun> findByTenantIdAndProjectIdAndEnvironment(
        String tenantId, String projectId, Environment environment, Pageable pageable);

    Optional<TestRun> findByIdAndTenantId(String id, String tenantId);

    List<TestRun> findByTenantIdAndProjectIdAndStartTimeAfter(
        String tenantId, String projectId, Instant since);

    Page<TestRun> findByTenantId(String tenantId, Pageable pageable);
}
