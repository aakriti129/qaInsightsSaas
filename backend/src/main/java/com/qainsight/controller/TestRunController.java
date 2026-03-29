package com.qainsight.controller;

import com.qainsight.domain.enums.Environment;
import com.qainsight.dto.request.TestRunUploadRequest;
import com.qainsight.dto.response.PagedResponse;
import com.qainsight.dto.response.TestCaseResponse;
import com.qainsight.dto.response.TestRunResponse;
import com.qainsight.exception.ResourceNotFoundException;
import com.qainsight.mapper.TestRunMapper;
import com.qainsight.repository.TestRunRepository;
import com.qainsight.security.TenantContext;
import com.qainsight.service.TestCaseService;
import com.qainsight.service.TestRunIngestionService;
import com.qainsight.util.Constants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Constants.API_V1 + "/test-runs")
@RequiredArgsConstructor
public class TestRunController {

    private final TestRunIngestionService ingestionService;
    private final TestRunRepository testRunRepository;
    private final TestRunMapper testRunMapper;
    private final TestCaseService testCaseService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'QA_MANAGER')")
    public ResponseEntity<Void> upload(@Valid @RequestBody TestRunUploadRequest request) {
        String tenantId = TenantContext.getCurrentTenant();
        ingestionService.processAsync(request, tenantId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @GetMapping
    public ResponseEntity<PagedResponse<TestRunResponse>> list(
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) Environment environment,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        String tenantId = TenantContext.getCurrentTenant();
        var pageable = PageRequest.of(page, Math.min(size, Constants.MAX_PAGE_SIZE),
            Sort.by(Sort.Direction.DESC, "startTime"));

        var result = (projectId != null && environment != null)
            ? testRunRepository.findByTenantIdAndProjectIdAndEnvironment(tenantId, projectId, environment, pageable)
            : (projectId != null)
                ? testRunRepository.findByTenantIdAndProjectId(tenantId, projectId, pageable)
                : testRunRepository.findByTenantId(tenantId, pageable);

        var response = result.map(testRunMapper::toResponse);
        return ResponseEntity.ok(PagedResponse.of(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestRunResponse> getById(@PathVariable String id) {
        String tenantId = TenantContext.getCurrentTenant();
        var testRun = testRunRepository.findByIdAndTenantId(id, tenantId)
            .orElseThrow(() -> new ResourceNotFoundException("TestRun", "id", id));
        return ResponseEntity.ok(testRunMapper.toResponse(testRun));
    }

    @GetMapping("/{id}/test-cases")
    public ResponseEntity<PagedResponse<TestCaseResponse>> getTestCases(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(page, Math.min(size, Constants.MAX_PAGE_SIZE));
        return ResponseEntity.ok(testCaseService.getByTestRun(id, pageable));
    }
}
