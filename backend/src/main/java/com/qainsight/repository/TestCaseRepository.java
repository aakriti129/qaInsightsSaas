package com.qainsight.repository;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.model.TestCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TestCaseRepository extends MongoRepository<TestCase, String> {

    Page<TestCase> findByTenantIdAndTestRunId(String tenantId, String testRunId, Pageable pageable);

    Page<TestCase> findByTenantIdAndProjectIdAndStatus(
        String tenantId, String projectId, TestStatus status, Pageable pageable);

    List<TestCase> findByTenantIdAndProjectIdAndName(
        String tenantId, String projectId, String name);

    Page<TestCase> findByTenantIdAndProjectId(String tenantId, String projectId, Pageable pageable);
}
