package org.challenge.userservice.dto.response;

import org.challenge.userservice.domain.UserStatus;

public record UserStatusResponse(
        String documentNumber,
        UserStatus status

) {
}
