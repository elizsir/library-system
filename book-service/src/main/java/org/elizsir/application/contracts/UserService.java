package org.elizsir.application.contracts;

import org.elizsir.application.dto.request.UserRequestDto;
import org.elizsir.application.dto.response.UserResponseDto;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserResponseDto createClient(UserRequestDto userRequestDto);
    UserResponseDto createAdmin(UserRequestDto userRequestDto);
    void deleteById(UUID id);
    UserResponseDto findById(UUID id);
    List<UserResponseDto> findAll();
}
