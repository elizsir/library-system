package org.elizsir.application.services;

import lombok.RequiredArgsConstructor;
import org.elizsir.application.contracts.UserService;
import org.elizsir.application.dto.request.UserRequestDto;
import org.elizsir.application.dto.response.UserResponseDto;
import org.elizsir.application.exceptions.UserNotFoundException;
import org.elizsir.application.exceptions.WrongSystemPasswordException;
import org.elizsir.application.mappers.UserMapper;
import org.elizsir.domain.enums.UserRole;
import org.elizsir.domain.repositories.UserRepository;
import org.elizsir.enums.Action;
import org.elizsir.events.UserEvent;
import org.elizsir.infrastructure.rabbit.EventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final EventPublisher eventPublisher;

    @Value("${ADMIN_PASSWORD}")
    private String adminSecretKey;

    @Override
    @Transactional
    public UserResponseDto createClient(UserRequestDto userRequestDto) {
        String hashPassword = passwordEncoder.encode(userRequestDto.password());
        var user = userRepository.save(userMapper.toModel(userRequestDto, UserRole.CLIENT, hashPassword));

        eventPublisher.publishUserEvent(new UserEvent(user.getId(), user.getName(), org.elizsir.enums.UserRole.CLIENT, Action.CREATE));

        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserResponseDto createAdmin(UserRequestDto userRequestDto) {
        if (!userRequestDto.password().equals(adminSecretKey)) {
            throw new WrongSystemPasswordException("password is wrong");
        }

        String hashPassword = passwordEncoder.encode(userRequestDto.password());
        var user = userRepository.save(userMapper.toModel(userRequestDto, UserRole.ADMIN, hashPassword));

        eventPublisher.publishUserEvent(new UserEvent(user.getId(), user.getName(), org.elizsir.enums.UserRole.ADMIN, Action.CREATE));

        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        var userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()){
            throw new UserNotFoundException("User with id :" + id + "is not found");
        }
        var user = userOptional.get();

        user.deleteUser();

        if (user.getUserRole().equals(UserRole.ADMIN)){
            eventPublisher.publishUserEvent(new UserEvent(user.getId(), user.getName(), org.elizsir.enums.UserRole.ADMIN, Action.DELETE));
        } else {
            eventPublisher.publishUserEvent(new UserEvent(user.getId(), user.getName(), org.elizsir.enums.UserRole.CLIENT, Action.DELETE));

        }

        userRepository.save(user);
    }

    @Override
    public UserResponseDto findById(UUID id) {
        var userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()){
            throw new UserNotFoundException("User with id :" + id + "is not found");
        }
        var user = userOptional.get();

        return userMapper.toDto(user);
    }

    @Override
    public List<UserResponseDto> findAll() {
        var users = userRepository.findAll();
        return users.stream().map(userMapper::toDto).toList();
    }
}
