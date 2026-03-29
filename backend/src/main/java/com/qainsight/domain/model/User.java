package com.qainsight.domain.model;

import com.qainsight.domain.enums.Role;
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
@Document(collection = "users")
@CompoundIndex(name = "tenant_email_idx", def = "{'tenantId': 1, 'email': 1}", unique = true)
public class User {

    @Id
    private String id;

    private String tenantId;

    private String email;

    private String password;

    private String fullName;

    private Role role;

    @Builder.Default
    private Instant createdAt = Instant.now();
}
