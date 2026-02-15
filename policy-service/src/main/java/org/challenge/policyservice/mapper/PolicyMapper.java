package org.challenge.policyservice.mapper;

import org.challenge.policyservice.domain.PolicyEntity;
import org.challenge.policyservice.dto.response.PolicyResponse;

public class PolicyMapper {
    public static PolicyResponse toResponse(PolicyEntity policy) {
        return new PolicyResponse(
                policy.getId(),
                policy.getPolicyNumber(),
                policy.getDocumentNumber(),
                policy.getPolicyType(),
                policy.getStatus()
        );
    }
}
