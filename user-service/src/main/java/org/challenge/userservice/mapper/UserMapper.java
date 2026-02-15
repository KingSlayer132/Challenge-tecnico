package org.challenge.userservice.mapper;

import org.challenge.userservice.domain.UserEntity;
import org.challenge.userservice.dto.response.UserResponse;

public class UserMapper {


    public static UserResponse toResponse(UserEntity u) {
        return new UserResponse(u.getId(), u.getDocumentNumber(), u.getFullName(), u.getStatus());
    }
}
