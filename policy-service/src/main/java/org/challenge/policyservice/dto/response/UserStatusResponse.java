package org.challenge.policyservice.dto.response;

import org.challenge.policyservice.domain.UserStatus;

public record UserStatusResponse(
        String documentNumber,
        UserStatus status

) {
}
