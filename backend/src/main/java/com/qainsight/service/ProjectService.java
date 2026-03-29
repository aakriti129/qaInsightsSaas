package com.qainsight.service;

import com.qainsight.domain.model.Project;
import com.qainsight.dto.request.ProjectRequest;
import com.qainsight.dto.response.PagedResponse;
import com.qainsight.dto.response.ProjectResponse;
import com.qainsight.exception.ResourceNotFoundException;
import com.qainsight.mapper.ProjectMapper;
import com.qainsight.security.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final com.qainsight.repository.ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    public ProjectResponse create(ProjectRequest request) {
        String tenantId = TenantContext.getCurrentTenant();
        Project project = projectMapper.toEntity(request, tenantId);
        project = projectRepository.save(project);
        log.info("Project created: {} for tenant: {}", project.getId(), tenantId);
        return projectMapper.toResponse(project);
    }

    public PagedResponse<ProjectResponse> list(Pageable pageable) {
        String tenantId = TenantContext.getCurrentTenant();
        Page<ProjectResponse> page = projectRepository.findByTenantId(tenantId, pageable)
            .map(projectMapper::toResponse);
        return PagedResponse.of(page);
    }

    public ProjectResponse getById(String id) {
        String tenantId = TenantContext.getCurrentTenant();
        Project project = projectRepository.findByIdAndTenantId(id, tenantId)
            .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        return projectMapper.toResponse(project);
    }

    public ProjectResponse update(String id, ProjectRequest request) {
        String tenantId = TenantContext.getCurrentTenant();
        Project project = projectRepository.findByIdAndTenantId(id, tenantId)
            .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project = projectRepository.save(project);
        log.info("Project updated: {} for tenant: {}", project.getId(), tenantId);
        return projectMapper.toResponse(project);
    }

    public void delete(String id) {
        String tenantId = TenantContext.getCurrentTenant();
        projectRepository.deleteByIdAndTenantId(id, tenantId);
        log.info("Project deleted: {} for tenant: {}", id, tenantId);
    }
}
