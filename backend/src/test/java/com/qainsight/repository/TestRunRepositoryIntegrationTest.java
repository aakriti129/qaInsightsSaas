package com.qainsight.repository;

import com.qainsight.domain.enums.Environment;
import com.qainsight.domain.model.TestRun;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@Testcontainers
class TestRunRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0");

    @Autowired
    private TestRunRepository testRunRepository;

    @BeforeEach
    void setUp() {
        testRunRepository.deleteAll();
    }

    @Test
    void shouldSaveAndFindByTenantAndProject() {
        TestRun run = TestRun.builder()
            .tenantId("t1")
            .projectId("p1")
            .buildId("build-1")
            .environment(Environment.QA)
            .triggeredBy("ci")
            .startTime(Instant.now())
            .totalTests(10)
            .passed(8)
            .failed(1)
            .skipped(1)
            .build();

        testRunRepository.save(run);

        Page<TestRun> results = testRunRepository.findByTenantIdAndProjectId("t1", "p1", PageRequest.of(0, 10));

        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getBuildId()).isEqualTo("build-1");
        assertThat(results.getContent().get(0).getPassed()).isEqualTo(8);
    }

    @Test
    void shouldIsolateByTenant() {
        testRunRepository.save(TestRun.builder().tenantId("t1").projectId("p1").buildId("b1")
            .environment(Environment.QA).startTime(Instant.now()).totalTests(5).passed(5).build());
        testRunRepository.save(TestRun.builder().tenantId("t2").projectId("p1").buildId("b2")
            .environment(Environment.QA).startTime(Instant.now()).totalTests(3).passed(3).build());

        Page<TestRun> t1Results = testRunRepository.findByTenantIdAndProjectId("t1", "p1", PageRequest.of(0, 10));
        Page<TestRun> t2Results = testRunRepository.findByTenantIdAndProjectId("t2", "p1", PageRequest.of(0, 10));

        assertThat(t1Results.getContent()).hasSize(1);
        assertThat(t2Results.getContent()).hasSize(1);
        assertThat(t1Results.getContent().get(0).getBuildId()).isEqualTo("b1");
        assertThat(t2Results.getContent().get(0).getBuildId()).isEqualTo("b2");
    }

    @Test
    void shouldFilterByEnvironment() {
        testRunRepository.save(TestRun.builder().tenantId("t1").projectId("p1").buildId("b1")
            .environment(Environment.QA).startTime(Instant.now()).totalTests(5).passed(5).build());
        testRunRepository.save(TestRun.builder().tenantId("t1").projectId("p1").buildId("b2")
            .environment(Environment.PROD).startTime(Instant.now()).totalTests(3).passed(1).failed(2).build());

        Page<TestRun> qaRuns = testRunRepository.findByTenantIdAndProjectIdAndEnvironment(
            "t1", "p1", Environment.QA, PageRequest.of(0, 10));

        assertThat(qaRuns.getContent()).hasSize(1);
        assertThat(qaRuns.getContent().get(0).getEnvironment()).isEqualTo(Environment.QA);
    }
}
