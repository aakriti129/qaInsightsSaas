package com.qainsight.controller;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.enums.TestTag;
import com.qainsight.dto.response.PagedResponse;
import com.qainsight.dto.response.TestCaseResponse;
import com.qainsight.service.SearchService;
import com.qainsight.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Constants.API_V1 + "/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/test-cases")
    public ResponseEntity<PagedResponse<TestCaseResponse>> searchTestCases(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) TestStatus status,
            @RequestParam(required = false) TestTag tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(searchService.searchTestCases(
            q, projectId, status, tag,
            PageRequest.of(page, Math.min(size, Constants.MAX_PAGE_SIZE))));
    }
}
