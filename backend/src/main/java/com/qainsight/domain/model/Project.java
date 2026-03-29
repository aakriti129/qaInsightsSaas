package com.qainsight.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "projects")
@CompoundIndex(name = "tenant_idx", def = "{'tenantId': 1}")
public class Project {

    @Id
    private String id;

    private String tenantId;

    private String name;

    private String description;

    @Builder.Default
    private Instant createdAt = Instant.now();
}
