package com.qainsight.service;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.enums.TestTag;
import com.qainsight.domain.model.TestCase;
import com.qainsight.dto.response.PagedResponse;
import com.qainsight.dto.response.TestCaseResponse;
import com.qainsight.mapper.TestCaseMapper;
import com.qainsight.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final MongoTemplate mongoTemplate;
    private final TestCaseMapper testCaseMapper;

    public PagedResponse<TestCaseResponse> searchTestCases(
            String queryText,
            String projectId,
            TestStatus status,
            TestTag tag,
            Pageable pageable) {

        String tenantId = TenantContext.getCurrentTenant();

        Query query;
        if (StringUtils.hasText(queryText)) {
            TextCriteria textCriteria = TextCriteria.forDefaultLanguage().matchingAny(queryText);
            query = TextQuery.queryText(textCriteria).sortByScore();
        } else {
            query = new Query();
        }

        Criteria criteria = Criteria.where("tenantId").is(tenantId);
        if (StringUtils.hasText(projectId)) {
            criteria = criteria.and("projectId").is(projectId);
        }
        if (status != null) {
            criteria = criteria.and("status").is(status);
        }
        if (tag != null) {
            criteria = criteria.and("tags").is(tag);
        }

        query.addCriteria(criteria);

        long total = mongoTemplate.count(query, TestCase.class);

        query.with(pageable);
        List<TestCase> results = mongoTemplate.find(query, TestCase.class);

        Page<TestCaseResponse> page = new PageImpl<>(
            results.stream().map(testCaseMapper::toResponse).toList(),
            pageable, total);

        return PagedResponse.of(page);
    }
}
