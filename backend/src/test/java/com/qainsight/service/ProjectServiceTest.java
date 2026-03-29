package com.qainsight.service;

import com.qainsight.domain.model.Project;
import com.qainsight.dto.request.ProjectRequest;
import com.qainsight.dto.response.PagedResponse;
import com.qainsight.dto.response.ProjectResponse;
import com.qainsight.exception.ResourceNotFoundException;
import com.qainsight.mapper.ProjectMapper;
import com.qainsight.repository.ProjectRepository;
import com.qainsight.security.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private ProjectMapper projectMapper;
    @InjectMocks private ProjectService projectService;

    private static final String TENANT_ID = "tenant-123";

    @BeforeEach
    void setUp() {
        TenantContext.setCurrentTenant(TENANT_ID);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void create_shouldSaveAndReturnProject() {
        ProjectRequest request = new ProjectRequest("My Project", "Description");
        Project entity = Project.builder().id("p1").tenantId(TENANT_ID).name("My Project").build();
        ProjectResponse response = ProjectResponse.builder().id("p1").name("My Project").build();

        when(projectMapper.toEntity(request, TENANT_ID)).thenReturn(entity);
        when(projectRepository.save(entity)).thenReturn(entity);
        when(projectMapper.toResponse(entity)).thenReturn(response);

        ProjectResponse result = projectService.create(request);

        assertThat(result.getId()).isEqualTo("p1");
        assertThat(result.getName()).isEqualTo("My Project");
    }

    @Test
    void list_shouldReturnPagedProjects() {
        Project project = Project.builder().id("p1").tenantId(TENANT_ID).name("Proj").build();
        Page<Project> page = new PageImpl<>(List.of(project));
        ProjectResponse response = ProjectResponse.builder().id("p1").name("Proj").build();

        when(projectRepository.findByTenantId(eq(TENANT_ID), any(PageRequest.class))).thenReturn(page);
        when(projectMapper.toResponse(project)).thenReturn(response);

        PagedResponse<ProjectResponse> result = projectService.list(PageRequest.of(0, 20));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Proj");
    }

    @Test
    void getById_shouldThrowWhenNotFound() {
        when(projectRepository.findByIdAndTenantId("p1", TENANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getById("p1"))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_shouldCallRepository() {
        projectService.delete("p1");
        verify(projectRepository).deleteByIdAndTenantId("p1", TENANT_ID);
    }
}
