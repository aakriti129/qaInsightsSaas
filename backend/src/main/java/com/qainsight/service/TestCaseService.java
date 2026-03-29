package com.qainsight.service;

import com.qainsight.dto.response.PagedResponse;
import com.qainsight.dto.response.TestCaseResponse;
import com.qainsight.mapper.TestCaseMapper;
import com.qainsight.repository.TestCaseRepository;
import com.qainsight.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TestCaseService {

    private final TestCaseRepository testCaseRepository;
    private final TestCaseMapper testCaseMapper;

    public PagedResponse<TestCaseResponse> getByTestRun(String testRunId, Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        var page = testCaseRepository.findByTenantIdAndTestRunId(tenantId, testRunId, pageable)
            .map(testCaseMapper::toResponse);
        return PagedResponse.of(page);
    }

    public PagedResponse<TestCaseResponse> getByProject(String projectId, Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        var page = testCaseRepository.findByTenantIdAndProjectId(tenantId, projectId, pageable)
            .map(testCaseMapper::toResponse);
        return PagedResponse.of(page);
    }
}
