package com.qainsight.controller;

import com.qainsight.dto.response.FlakyTestResponse;
import com.qainsight.dto.response.PagedResponse;
import com.qainsight.service.FlakyTestDetectionService;
import com.qainsight.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Constants.API_V1 + "/flaky-tests")
@RequiredArgsConstructor
public class FlakyTestController {

    private final FlakyTestDetectionService flakyTestDetectionService;

    @GetMapping
    public ResponseEntity<PagedResponse<FlakyTestResponse>> list(
            @RequestParam String projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
            flakyTestDetectionService.getFlakyTests(projectId,
                PageRequest.of(page, Math.min(size, Constants.MAX_PAGE_SIZE))));
    }
}
