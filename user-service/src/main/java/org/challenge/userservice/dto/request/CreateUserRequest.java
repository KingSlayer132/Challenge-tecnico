package org.challenge.userservice.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateUserRequest(
        String documentNumber,
        @NotBlank String fullName
) {
}
