package org.challenge.userservice.dto.response;

import org.challenge.userservice.domain.UserStatus;

public record UserResponse(
        Long id,
        String documentNumber,
        String fullName,
        UserStatus status
) {
}
