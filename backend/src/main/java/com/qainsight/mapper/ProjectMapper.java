package com.qainsight.mapper;

import com.qainsight.domain.model.Project;
import com.qainsight.dto.request.ProjectRequest;
import com.qainsight.dto.response.ProjectResponse;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public Project toEntity(ProjectRequest request, String tenantId) {
        return Project.builder()
            .tenantId(tenantId)
            .name(request.getName())
            .description(request.getDescription())
            .build();
    }

    public ProjectResponse toResponse(Project project) {
        return ProjectResponse.builder()
            .id(project.getId())
            .name(project.getName())
            .description(project.getDescription())
            .createdAt(project.getCreatedAt())
            .build();
    }
}
