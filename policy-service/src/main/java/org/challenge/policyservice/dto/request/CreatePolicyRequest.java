package org.challenge.policyservice.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreatePolicyRequest(
        @NotBlank String documentNumber,
        @NotBlank String policyType
) {
}
