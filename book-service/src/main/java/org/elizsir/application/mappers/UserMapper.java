package org.elizsir.application.mappers;

import org.elizsir.application.dto.request.UserRequestDto;
import org.elizsir.application.dto.response.UserResponseDto;
import org.elizsir.domain.entities.User;
import org.elizsir.domain.enums.UserRole;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toModel(UserRequestDto userRequestDto, UserRole userRole, String passwordHash){
        return new User(userRequestDto.name(), userRole, passwordHash);
    }

    public UserResponseDto toDto(User user){
        return new UserResponseDto(user.getName(), user.getId(), user.getUserRole().name(), user.getCreatedAt(), user.isDeleted());
    }
}
