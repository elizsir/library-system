package org.elizsir.services;

import org.elizsir.application.contracts.BookService;
import org.elizsir.application.dto.request.ReservationRequestDto;
import org.elizsir.application.dto.response.BookResponseDto;
import org.elizsir.application.dto.response.ReservationResponseDto;
import org.elizsir.application.exceptions.ReservationNotFoundException;
import org.elizsir.application.mappers.ReservationMapper;
import org.elizsir.application.services.ReservationServiceImpl;
import org.elizsir.domain.entities.Reservation;
import org.elizsir.domain.repositories.ReservationRepository;
import org.elizsir.enums.Action;
import org.elizsir.events.ReservationEvent;
import org.elizsir.infrastructure.rabbit.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationServiceImpl Unit Tests")
class ReservationServiceImplTests {

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private BookService bookService;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private UUID reservationId;
    private UUID bookId;
    private UUID userId;
    private Reservation reservation;
    private ReservationRequestDto request;
    private ReservationResponseDto response;
    private BookResponseDto bookResponse;

    @BeforeEach
    void setUp() {
        reservationId = UUID.randomUUID();
        bookId = UUID.randomUUID();
        userId = UUID.randomUUID();

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(3);

        reservation = new Reservation(
                reservationId,
                userId,
                bookId,
                startDate,
                endDate,
                Instant.now(),
                false
        );

        request = new ReservationRequestDto(bookId, startDate, endDate);

        response = new ReservationResponseDto(
                reservationId,
                userId,
                bookId,
                startDate,
                endDate,
                Instant.now(),
                false
        );

        bookResponse = new BookResponseDto(
                "Clean Code",
                "Robert Martin",
                bookId,
                new ArrayList<>(),
                Instant.now(),
                false
        );
    }

    @Nested
    @DisplayName("create() tests")
    class CreateTests {

        @Test
        @DisplayName("Should create reservation, add to book and publish event")
        void create_shouldSaveReservationAndPublishEvent() {
            // Arrange
            when(reservationMapper.toModel(request, userId)).thenReturn(reservation);
            when(bookService.addReservation(reservation)).thenReturn(bookResponse);
            when(reservationRepository.save(reservation)).thenReturn(reservation);
            when(reservationMapper.toDto(reservation)).thenReturn(response);

            // Act
            ReservationResponseDto result = reservationService.create(request, userId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.bookId()).isEqualTo(bookId);
            assertThat(result.userId()).isEqualTo(userId);

            verify(bookService, times(1)).addReservation(reservation);
            verify(reservationRepository, times(1)).save(reservation);
            verify(eventPublisher, times(1)).publishReservationEvent(any(ReservationEvent.class));
        }

        @Test
        @DisplayName("Should publish ReservationEvent with CREATE action")
        void create_shouldPublishReservationEventWithCreateAction() {
            // Arrange
            when(reservationMapper.toModel(request, userId)).thenReturn(reservation);
            when(bookService.addReservation(reservation)).thenReturn(bookResponse);
            when(reservationRepository.save(reservation)).thenReturn(reservation);
            when(reservationMapper.toDto(reservation)).thenReturn(response);

            // Act
            reservationService.create(request, userId);

            // Assert
            verify(eventPublisher, times(1)).publishReservationEvent(
                    argThat(event ->
                            event.id().equals(reservationId) &&
                                    event.bookId().equals(bookId) &&
                                    event.userId().equals(userId) &&
                                    event.action() == Action.CREATE
                    )
            );
        }

        @Test
        @DisplayName("Should throw exception when book is not available")
        void create_shouldThrowException_whenBookNotAvailable() {
            // Arrange
            when(reservationMapper.toModel(request, userId)).thenReturn(reservation);
            when(bookService.addReservation(reservation))
                    .thenThrow(new RuntimeException("Book is not available"));

            // Act & Assert
            assertThatThrownBy(() -> reservationService.create(request, userId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Book is not available");

            verify(reservationRepository, never()).save(any());
            verify(eventPublisher, never()).publishReservationEvent(any());
        }
    }

    @Nested
    @DisplayName("deleteById() tests")
    class DeleteTests {

        @Test
        @DisplayName("Should soft delete reservation and publish event")
        void deleteById_shouldSoftDeleteAndPublishEvent() {
            // Arrange
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(bookService.findById(bookId)).thenReturn(bookResponse);

            // Act
            reservationService.deleteById(reservationId);

            // Assert
            assertThat(reservation.isDeleted()).isTrue();
            verify(reservationRepository, times(1)).save(reservation);
            verify(eventPublisher, times(1)).publishReservationEvent(
                    argThat(event ->
                            event.id().equals(reservationId) &&
                                    event.bookId().equals(bookId) &&
                                    event.userId().equals(userId) &&
                                    event.action() == Action.DELETE
                    )
            );
        }

        @Test
        @DisplayName("Should throw ReservationNotFoundException when reservation not found")
        void deleteById_shouldThrowException_whenReservationNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            when(reservationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> reservationService.deleteById(nonExistentId))
                    .isInstanceOf(ReservationNotFoundException.class)
                    .hasMessageContaining("Reservation with id :" + nonExistentId + "is not found");

            verify(reservationRepository, never()).save(any());
            verify(eventPublisher, never()).publishReservationEvent(any());
        }
    }

    @Nested
    @DisplayName("findById() tests")
    class FindByIdTests {

        @Test
        @DisplayName("Should return reservation when found")
        void findById_shouldReturnReservation_whenExists() {
            // Arrange
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationMapper.toDto(reservation)).thenReturn(response);

            // Act
            ReservationResponseDto result = reservationService.findById(reservationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(reservationId);
            assertThat(result.bookId()).isEqualTo(bookId);
            assertThat(result.userId()).isEqualTo(userId);
        }

        @Test
        @DisplayName("Should throw ReservationNotFoundException when reservation not found")
        void findById_shouldThrowException_whenNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            when(reservationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> reservationService.findById(nonExistentId))
                    .isInstanceOf(ReservationNotFoundException.class)
                    .hasMessageContaining("Reservation with id :" + nonExistentId + "is not found");
        }
    }

    @Nested
    @DisplayName("findByUserId() tests")
    class FindByUserIdTests {

        @Test
        @DisplayName("Should return reservations for user")
        void findByUserId_shouldReturnReservationsList() {
            // Arrange
            UUID anotherUserId = userId; // используем тот же userId
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = LocalDate.now().plusDays(5);

            Reservation reservation2 = new Reservation(
                    UUID.randomUUID(),
                    anotherUserId,
                    UUID.randomUUID(),
                    startDate,
                    endDate,
                    Instant.now(),
                    false
            );

            ReservationResponseDto response2 = new ReservationResponseDto(
                    reservation2.getId(),
                    anotherUserId,
                    reservation2.getBookId(),
                    startDate,
                    endDate,
                    Instant.now(),
                    false
            );

            when(reservationRepository.findByUserId(anotherUserId))
                    .thenReturn(List.of(reservation, reservation2));
            when(reservationMapper.toDto(reservation)).thenReturn(response);
            when(reservationMapper.toDto(reservation2)).thenReturn(response2);

            // Act
            List<ReservationResponseDto> results = reservationService.findByUserId(anotherUserId);

            // Assert
            assertThat(results).hasSize(2);
            assertThat(results).extracting(ReservationResponseDto::userId)
                    .containsExactly(anotherUserId, anotherUserId);
        }

        @Test
        @DisplayName("Should return empty list when user has no reservations")
        void findByUserId_shouldReturnEmptyList_whenNoReservations() {
            // Arrange
            when(reservationRepository.findByUserId(userId)).thenReturn(List.of());

            // Act
            List<ReservationResponseDto> results = reservationService.findByUserId(userId);

            // Assert
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByBookId() tests")
    class FindByBookIdTests {

        @Test
        @DisplayName("Should return reservations for book")
        void findByBookId_shouldReturnReservationsList() {
            // Arrange
            UUID anotherUserId = UUID.randomUUID();
            UUID anotherBookId = bookId;
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = LocalDate.now().plusDays(5);

            Reservation reservation2 = new Reservation(
                    UUID.randomUUID(),
                    anotherUserId,
                    anotherBookId,
                    startDate,
                    endDate,
                    Instant.now(),
                    false
            );

            ReservationResponseDto response2 = new ReservationResponseDto(
                    reservation2.getId(),
                    anotherUserId,
                    anotherBookId,
                    startDate,
                    endDate,
                    Instant.now(),
                    false
            );

            when(reservationRepository.findByBookId(anotherBookId))
                    .thenReturn(List.of(reservation, reservation2));
            when(reservationMapper.toDto(reservation)).thenReturn(response);
            when(reservationMapper.toDto(reservation2)).thenReturn(response2);

            // Act
            List<ReservationResponseDto> results = reservationService.findByBookId(anotherBookId);

            // Assert
            assertThat(results).hasSize(2);
            assertThat(results).extracting(ReservationResponseDto::bookId)
                    .containsExactly(anotherBookId, anotherBookId);
        }

        @Test
        @DisplayName("Should return empty list when book has no reservations")
        void findByBookId_shouldReturnEmptyList_whenNoReservations() {
            // Arrange
            when(reservationRepository.findByBookId(bookId)).thenReturn(List.of());

            // Act
            List<ReservationResponseDto> results = reservationService.findByBookId(bookId);

            // Assert
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("findAll() tests")
    class FindAllTests {

        @Test
        @DisplayName("Should return all reservations")
        void findAll_shouldReturnAllReservations() {
            // Arrange
            UUID anotherUserId = UUID.randomUUID();
            UUID anotherBookId = UUID.randomUUID();
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = LocalDate.now().plusDays(5);

            Reservation reservation2 = new Reservation(
                    UUID.randomUUID(),
                    anotherUserId,
                    anotherBookId,
                    startDate,
                    endDate,
                    Instant.now(),
                    false
            );

            ReservationResponseDto response2 = new ReservationResponseDto(
                    reservation2.getId(),
                    anotherUserId,
                    anotherBookId,
                    startDate,
                    endDate,
                    Instant.now(),
                    false
            );

            when(reservationRepository.findAll()).thenReturn(List.of(reservation, reservation2));
            when(reservationMapper.toDto(reservation)).thenReturn(response);
            when(reservationMapper.toDto(reservation2)).thenReturn(response2);

            // Act
            List<ReservationResponseDto> results = reservationService.findAll();

            // Assert
            assertThat(results).hasSize(2);
        }

        @Test
        @DisplayName("Should return empty list when no reservations")
        void findAll_shouldReturnEmptyList_whenNoReservations() {
            // Arrange
            when(reservationRepository.findAll()).thenReturn(List.of());

            // Act
            List<ReservationResponseDto> results = reservationService.findAll();

            // Assert
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("isOwner() tests")
    class IsOwnerTests {

        @Test
        @DisplayName("Should return true when user is owner of reservation")
        void isOwner_shouldReturnTrue_whenUserIsOwner() {
            // Arrange
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationMapper.toDto(reservation)).thenReturn(response);

            // Act
            boolean result = reservationService.isOwner(reservationId, userId);

            // Assert
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when user is not owner of reservation")
        void isOwner_shouldReturnFalse_whenUserIsNotOwner() {
            // Arrange
            UUID anotherUserId = UUID.randomUUID();
            when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
            when(reservationMapper.toDto(reservation)).thenReturn(response);

            // Act
            boolean result = reservationService.isOwner(reservationId, anotherUserId);

            // Assert
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should throw ReservationNotFoundException when reservation not found")
        void isOwner_shouldThrowException_whenReservationNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            when(reservationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> reservationService.isOwner(nonExistentId, userId))
                    .isInstanceOf(ReservationNotFoundException.class)
                    .hasMessageContaining("Reservation with id :" + nonExistentId + "is not found");
        }
    }
}