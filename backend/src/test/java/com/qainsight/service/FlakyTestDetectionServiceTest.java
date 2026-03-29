package com.qainsight.service;

import com.qainsight.domain.enums.TestStatus;
import com.qainsight.domain.model.FlakyTest;
import com.qainsight.domain.model.TestCase;
import com.qainsight.repository.FlakyTestRepository;
import com.qainsight.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlakyTestDetectionServiceTest {

    @Mock private TestCaseRepository testCaseRepository;
    @Mock private FlakyTestRepository flakyTestRepository;
    @InjectMocks private FlakyTestDetectionService service;

    @Test
    void detectFlakyTests_shouldIdentifyFlakyTest() {
        ReflectionTestUtils.setField(service, "flakyThreshold", 0.20);

        List<TestCase> cases = List.of(
            TestCase.builder().name("testLogin").status(TestStatus.PASS).build(),
            TestCase.builder().name("testLogin").status(TestStatus.FAIL).build(),
            TestCase.builder().name("testLogin").status(TestStatus.PASS).build(),
            TestCase.builder().name("testLogin").status(TestStatus.FAIL).build(),
            TestCase.builder().name("testLogin").status(TestStatus.PASS).build()
        );

        when(testCaseRepository.findByTenantIdAndProjectId(eq("t1"), eq("p1"), any(Pageable.class)))
            .thenReturn(new PageImpl<>(cases));
        when(flakyTestRepository.findByTenantIdAndProjectIdAndTestCaseName("t1", "p1", "testLogin"))
            .thenReturn(Optional.empty());
        when(flakyTestRepository.save(any(FlakyTest.class))).thenAnswer(inv -> inv.getArgument(0));

        service.detectFlakyTests("p1", "t1");

        verify(flakyTestRepository).save(argThat(ft ->
            ft.getTestCaseName().equals("testLogin") && ft.getFailureRate() == 40.0
        ));
    }

    @Test
    void detectFlakyTests_shouldNotFlagConsistentTest() {
        ReflectionTestUtils.setField(service, "flakyThreshold", 0.20);

        List<TestCase> cases = List.of(
            TestCase.builder().name("testStable").status(TestStatus.PASS).build(),
            TestCase.builder().name("testStable").status(TestStatus.PASS).build(),
            TestCase.builder().name("testStable").status(TestStatus.PASS).build()
        );

        when(testCaseRepository.findByTenantIdAndProjectId(eq("t1"), eq("p1"), any(Pageable.class)))
            .thenReturn(new PageImpl<>(cases));

        service.detectFlakyTests("p1", "t1");

        verify(flakyTestRepository, never()).save(any());
    }
}
