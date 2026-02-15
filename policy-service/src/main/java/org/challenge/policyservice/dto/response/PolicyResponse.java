package org.challenge.policyservice.dto.response;

import org.challenge.policyservice.domain.PolicyStatus;
import org.challenge.policyservice.domain.PolicyType;

public record PolicyResponse(
        Long id,
        String policyNumber,
        String documentNumber,
        PolicyType policyType,
        PolicyStatus status) {
}
