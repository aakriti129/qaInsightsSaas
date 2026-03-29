package com.qainsight.service;

import com.qainsight.domain.enums.PlanType;
import com.qainsight.domain.model.Tenant;
import com.qainsight.exception.ResourceNotFoundException;
import com.qainsight.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    public Tenant createTenant(String name, PlanType planType) {
        Tenant tenant = Tenant.builder()
            .tenantId(UUID.randomUUID().toString())
            .name(name)
            .planType(planType)
            .build();
        return tenantRepository.save(tenant);
    }

    public Tenant getByTenantId(String tenantId) {
        return tenantRepository.findByTenantId(tenantId)
            .orElseThrow(() -> new ResourceNotFoundException("Tenant", "tenantId", tenantId));
    }
}
