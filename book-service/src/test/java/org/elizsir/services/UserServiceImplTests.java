package org.elizsir.services;

import org.elizsir.application.dto.request.UserRequestDto;
import org.elizsir.application.dto.response.UserResponseDto;
import org.elizsir.application.exceptions.UserNotFoundException;
import org.elizsir.application.exceptions.WrongSystemPasswordException;
import org.elizsir.application.mappers.UserMapper;
import org.elizsir.application.services.UserServiceImpl;
import org.elizsir.domain.entities.User;
import org.elizsir.domain.enums.UserRole;
import org.elizsir.domain.repositories.UserRepository;
import org.elizsir.enums.Action;
import org.elizsir.events.UserEvent;
import org.elizsir.infrastructure.rabbit.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl Unit Tests")
class UserServiceImplTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private UserServiceImpl userService;

    private UUID userId;
    private String rawPassword;
    private String hashedPassword;
    private User user;
    private UserRequestDto request;
    private UserResponseDto response;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        rawPassword = "password123";
        hashedPassword = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

        user = new User(
                "testuser",
                userId,
                UserRole.CLIENT,
                hashedPassword,
                Instant.now(),
                false
        );

        request = new UserRequestDto("testuser", rawPassword);

        response = new UserResponseDto(
                "testuser",
                userId,
                "CLIENT",
                Instant.now(),
                false
        );
    }

    @Nested
    @DisplayName("createClient() tests")
    class CreateClientTests {

        @Test
        @DisplayName("Should create client user and publish event")
        void createClient_shouldSaveUserAndPublishEvent() {
            // Arrange
            when(passwordEncoder.encode(rawPassword)).thenReturn(hashedPassword);
            when(userMapper.toModel(request, UserRole.CLIENT, hashedPassword)).thenReturn(user);
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toDto(user)).thenReturn(response);

            // Act
            UserResponseDto result = userService.createClient(request);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("testuser");
            assertThat(result.userRole()).isEqualTo("CLIENT");

            verify(passwordEncoder, times(1)).encode(rawPassword);
            verify(userMapper, times(1)).toModel(request, UserRole.CLIENT, hashedPassword);
            verify(userRepository, times(1)).save(user);
            verify(eventPublisher, times(1)).publishUserEvent(any(UserEvent.class));
        }

        @Test
        @DisplayName("Should publish UserEvent with CREATE action and CLIENT role")
        void createClient_shouldPublishUserEventWithCreateActionAndClientRole() {
            // Arrange
            when(passwordEncoder.encode(rawPassword)).thenReturn(hashedPassword);
            when(userMapper.toModel(request, UserRole.CLIENT, hashedPassword)).thenReturn(user);
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toDto(user)).thenReturn(response);

            // Act
            userService.createClient(request);

            // Assert
            verify(eventPublisher, times(1)).publishUserEvent(
                    argThat(event ->
                            event.id().equals(userId) &&
                                    event.name().equals("testuser") &&
                                    event.role() == org.elizsir.enums.UserRole.CLIENT &&
                                    event.action() == Action.CREATE
                    )
            );
        }

        @Test
        @DisplayName("Should throw exception when password is empty")
        void createClient_shouldThrowException_whenPasswordEmpty() {
            // Arrange
            UserRequestDto emptyPasswordRequest = new UserRequestDto("testuser", "");
            when(passwordEncoder.encode("")).thenThrow(new IllegalArgumentException("Password is required"));

            // Act & Assert
            assertThatThrownBy(() -> userService.createClient(emptyPasswordRequest))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Password is required");

            verify(userRepository, never()).save(any());
            verify(eventPublisher, never()).publishUserEvent(any());
        }
    }

    @Nested
    @DisplayName("createAdmin() tests")
    class CreateAdminTests {

        @Test
        @DisplayName("Should create admin user and publish event")
        void createAdmin_shouldSaveUserAndPublishEvent() {
            // Arrange
            ReflectionTestUtils.setField(userService, "adminSecretKey", "MySuperSecretAdminPassword123!");

            UserRequestDto adminRequest = new UserRequestDto("admin", "MySuperSecretAdminPassword123!");

            User adminUser = new User(
                    "admin",
                    UUID.randomUUID(),
                    UserRole.ADMIN,
                    hashedPassword,
                    Instant.now(),
                    false
            );

            UserResponseDto adminResponse = new UserResponseDto(
                    "admin",
                    adminUser.getId(),
                    "ADMIN",
                    Instant.now(),
                    false
            );

            when(passwordEncoder.encode(adminRequest.password())).thenReturn(hashedPassword);
            when(userMapper.toModel(adminRequest, UserRole.ADMIN, hashedPassword)).thenReturn(adminUser);
            when(userRepository.save(adminUser)).thenReturn(adminUser);
            when(userMapper.toDto(adminUser)).thenReturn(adminResponse);

            // Act
            UserResponseDto result = userService.createAdmin(adminRequest);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.userRole()).isEqualTo("ADMIN");

            verify(userMapper, times(1)).toModel(adminRequest, UserRole.ADMIN, hashedPassword);
            verify(eventPublisher, times(1)).publishUserEvent(
                    argThat(event ->
                            event.role() == org.elizsir.enums.UserRole.ADMIN &&
                                    event.action() == Action.CREATE
                    )
            );
        }

        @Test
        @DisplayName("Should throw WrongSystemPasswordException when password is wrong")
        void createAdmin_shouldThrowException_whenWrongPassword() {
            // Arrange
            ReflectionTestUtils.setField(userService, "adminSecretKey", "MySuperSecretAdminPassword123!");

            UserRequestDto adminRequest = new UserRequestDto("admin", "wrongpassword");

            // Act & Assert
            assertThatThrownBy(() -> userService.createAdmin(adminRequest))
                    .isInstanceOf(WrongSystemPasswordException.class)
                    .hasMessageContaining("password is wrong");

            verify(userRepository, never()).save(any());
            verify(eventPublisher, never()).publishUserEvent(any());
        }
    }

    @Nested
    @DisplayName("deleteById() tests")
    class DeleteTests {

        @Test
        @DisplayName("Should soft delete client user and publish event with CLIENT role")
        void deleteById_shouldSoftDeleteClientAndPublishEvent() {
            // Arrange
            User clientUser = new User(
                    "client",
                    UUID.randomUUID(),
                    UserRole.CLIENT,
                    hashedPassword,
                    Instant.now(),
                    false
            );

            when(userRepository.findById(clientUser.getId())).thenReturn(Optional.of(clientUser));

            // Act
            userService.deleteById(clientUser.getId());

            // Assert
            assertThat(clientUser.isDeleted()).isTrue();
            verify(userRepository, times(1)).save(clientUser);
            verify(eventPublisher, times(1)).publishUserEvent(
                    argThat(event ->
                            event.role() == org.elizsir.enums.UserRole.CLIENT &&
                                    event.action() == Action.DELETE
                    )
            );
        }

        @Test
        @DisplayName("Should soft delete admin user and publish event with ADMIN role")
        void deleteById_shouldSoftDeleteAdminAndPublishEvent() {
            // Arrange
            User adminUser = new User(
                    "admin",
                    UUID.randomUUID(),
                    UserRole.ADMIN,
                    hashedPassword,
                    Instant.now(),
                    false
            );

            when(userRepository.findById(adminUser.getId())).thenReturn(Optional.of(adminUser));

            // Act
            userService.deleteById(adminUser.getId());

            // Assert
            assertThat(adminUser.isDeleted()).isTrue();
            verify(eventPublisher, times(1)).publishUserEvent(
                    argThat(event ->
                            event.role() == org.elizsir.enums.UserRole.ADMIN &&
                                    event.action() == Action.DELETE
                    )
            );
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user not found")
        void deleteById_shouldThrowException_whenUserNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> userService.deleteById(nonExistentId))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("User with id :" + nonExistentId + "is not found");

            verify(userRepository, never()).save(any());
            verify(eventPublisher, never()).publishUserEvent(any());
        }
    }

    @Nested
    @DisplayName("findById() tests")
    class FindByIdTests {

        @Test
        @DisplayName("Should return user when found")
        void findById_shouldReturnUser_whenExists() {
            // Arrange
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            when(userMapper.toDto(user)).thenReturn(response);

            // Act
            UserResponseDto result = userService.findById(userId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(userId);
            assertThat(result.name()).isEqualTo("testuser");
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user not found")
        void findById_shouldThrowException_whenNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> userService.findById(nonExistentId))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("User with id :" + nonExistentId + "is not found");
        }
    }

    @Nested
    @DisplayName("findAll() tests")
    class FindAllTests {

        @Test
        @DisplayName("Should return list of users")
        void findAll_shouldReturnUsersList() {
            // Arrange
            UUID userId2 = UUID.randomUUID();
            User user2 = new User(
                    "user2",
                    userId2,
                    UserRole.ADMIN,
                    hashedPassword,
                    Instant.now(),
                    false
            );

            UserResponseDto response2 = new UserResponseDto(
                    "user2",
                    userId2,
                    "ADMIN",
                    Instant.now(),
                    false
            );

            when(userRepository.findAll()).thenReturn(List.of(user, user2));
            when(userMapper.toDto(user)).thenReturn(response);
            when(userMapper.toDto(user2)).thenReturn(response2);

            // Act
            List<UserResponseDto> results = userService.findAll();

            // Assert
            assertThat(results).hasSize(2);
            assertThat(results).extracting(UserResponseDto::name)
                    .containsExactly("testuser", "user2");
        }

        @Test
        @DisplayName("Should return empty list when no users")
        void findAll_shouldReturnEmptyList_whenNoUsers() {
            // Arrange
            when(userRepository.findAll()).thenReturn(List.of());

            // Act
            List<UserResponseDto> results = userService.findAll();

            // Assert
            assertThat(results).isEmpty();
        }
    }
}