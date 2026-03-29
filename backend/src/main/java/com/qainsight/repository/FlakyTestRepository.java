package com.qainsight.repository;

import com.qainsight.domain.model.FlakyTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface FlakyTestRepository extends MongoRepository<FlakyTest, String> {

    Page<FlakyTest> findByTenantIdAndProjectId(String tenantId, String projectId, Pageable pageable);

    Page<FlakyTest> findByTenantIdAndProjectIdOrderByFailureRateDesc(
        String tenantId, String projectId, Pageable pageable);

    Optional<FlakyTest> findByTenantIdAndProjectIdAndTestCaseName(
        String tenantId, String projectId, String testCaseName);
}
