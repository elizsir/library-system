package org.elizsir.services;

import org.elizsir.application.dto.request.BookRequestDto;
import org.elizsir.application.dto.response.BookResponseDto;
import org.elizsir.application.exceptions.BookNotFoundException;
import org.elizsir.application.mappers.BookMapper;
import org.elizsir.application.services.BookServiceImpl;
import org.elizsir.domain.entities.Book;
import org.elizsir.domain.entities.Reservation;
import org.elizsir.domain.repositories.BookRepository;
import org.elizsir.domain.repositories.ReservationRepository;
import org.elizsir.enums.Action;
import org.elizsir.events.BookEvent;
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
@DisplayName("BookServiceImpl Unit Tests")
class BookServiceImplTests {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private UUID bookId;
    private Book book;
    private BookRequestDto request;
    private BookResponseDto response;
    private List<Reservation> reservations;

    @BeforeEach
    void setUp() {
        bookId = UUID.randomUUID();
        reservations = new ArrayList<>();

        book = new Book(
                "Clean Code",
                "Robert Martin",
                bookId,
                reservations,
                Instant.now(),
                false
        );

        request = new BookRequestDto("Clean Code", "Robert Martin");

        response = new BookResponseDto(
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
        @DisplayName("Should create book and publish event")
        void create_shouldSaveBookAndPublishEvent() {
            // Arrange
            when(bookMapper.toModel(request)).thenReturn(book);
            when(bookRepository.save(book)).thenReturn(book);
            when(bookMapper.toDto(book)).thenReturn(response);

            // Act
            BookResponseDto result = bookService.create(request);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("Clean Code");
            assertThat(result.author()).isEqualTo("Robert Martin");

            verify(bookRepository, times(1)).save(book);
            verify(bookMapper, times(1)).toModel(request);
            verify(bookMapper, times(1)).toDto(book);
            verify(eventPublisher, times(1)).publishBookEvent(any(BookEvent.class));
        }

        @Test
        @DisplayName("Should publish BookEvent with CREATE action")
        void create_shouldPublishBookEventWithCreateAction() {
            // Arrange
            when(bookMapper.toModel(request)).thenReturn(book);
            when(bookRepository.save(book)).thenReturn(book);
            when(bookMapper.toDto(book)).thenReturn(response);

            // Act
            bookService.create(request);

            // Assert
            verify(eventPublisher, times(1)).publishBookEvent(
                    argThat(event ->
                            event.id().equals(bookId) &&
                                    event.name().equals("Clean Code") &&
                                    event.action() == Action.CREATE
                    )
            );
        }

        @Test
        @DisplayName("Should throw exception when book name is empty")
        void create_shouldThrowException_whenBookNameEmpty() {
            // Arrange
            BookRequestDto emptyRequest = new BookRequestDto("", "Robert Martin");
            Book emptyBook = new Book(
                    "",
                    "Robert Martin",
                    UUID.randomUUID(),
                    new ArrayList<>(),
                    Instant.now(),
                    false
            );

            when(bookMapper.toModel(emptyRequest)).thenReturn(emptyBook);
            when(bookRepository.save(emptyBook)).thenThrow(new IllegalArgumentException("Book name is required"));

            // Act & Assert
            assertThatThrownBy(() -> bookService.create(emptyRequest))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Book name is required");
        }
    }

    @Nested
    @DisplayName("deleteById() tests")
    class DeleteTests {

        @Test
        @DisplayName("Should soft delete book and publish event")
        void deleteById_shouldSoftDeleteAndPublishEvent() {
            // Arrange
            when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

            // Act
            bookService.deleteById(bookId);

            // Assert
            assertThat(book.isDeleted()).isTrue();
            verify(bookRepository, times(1)).save(book);
            verify(eventPublisher, times(1)).publishBookEvent(
                    argThat(event ->
                            event.id().equals(bookId) &&
                                    event.action() == Action.DELETE
                    )
            );
        }

        @Test
        @DisplayName("Should throw BookNotFoundException when book not found")
        void deleteById_shouldThrowException_whenBookNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            when(bookRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> bookService.deleteById(nonExistentId))
                    .isInstanceOf(BookNotFoundException.class)
                    .hasMessageContaining("Book with id : " + nonExistentId + "is not found");

            verify(bookRepository, never()).save(any());
            verify(eventPublisher, never()).publishBookEvent(any());
        }
    }

    @Nested
    @DisplayName("findById() tests")
    class FindByIdTests {

        @Test
        @DisplayName("Should return book when found")
        void findById_shouldReturnBook_whenExists() {
            // Arrange
            when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
            when(reservationRepository.findByBookId(bookId)).thenReturn(List.of());
            when(bookMapper.toDtoWithReservations(book, List.of())).thenReturn(response);

            // Act
            BookResponseDto result = bookService.findById(bookId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(bookId);
            assertThat(result.name()).isEqualTo("Clean Code");
        }

        @Test
        @DisplayName("Should throw BookNotFoundException when book not found")
        void findById_shouldThrowException_whenNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            when(bookRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> bookService.findById(nonExistentId))
                    .isInstanceOf(BookNotFoundException.class)
                    .hasMessageContaining("Book with id : " + nonExistentId + "is not found");
        }
    }

    @Nested
    @DisplayName("findAll() tests")
    class FindAllTests {

        @Test
        @DisplayName("Should return list of books")
        void findAll_shouldReturnBooksList() {
            // Arrange
            UUID bookId2 = UUID.randomUUID();
            Book book2 = new Book(
                    "Effective Java",
                    "Joshua Bloch",
                    bookId2,
                    new ArrayList<>(),
                    Instant.now(),
                    false
            );

            BookResponseDto response2 = new BookResponseDto(
                    "Effective Java",
                    "Joshua Bloch",
                    bookId2,
                    new ArrayList<>(),
                    Instant.now(),
                    false
            );

            when(bookRepository.findAll()).thenReturn(List.of(book, book2));
            when(reservationRepository.findByBookId(bookId)).thenReturn(List.of());
            when(reservationRepository.findByBookId(bookId2)).thenReturn(List.of());
            when(bookMapper.toDtoWithReservations(book, List.of())).thenReturn(response);
            when(bookMapper.toDtoWithReservations(book2, List.of())).thenReturn(response2);

            // Act
            List<BookResponseDto> results = bookService.findAll();

            // Assert
            assertThat(results).hasSize(2);
            assertThat(results).extracting(BookResponseDto::name)
                    .containsExactly("Clean Code", "Effective Java");
        }

        @Test
        @DisplayName("Should return empty list when no books")
        void findAll_shouldReturnEmptyList_whenNoBooks() {
            // Arrange
            when(bookRepository.findAll()).thenReturn(List.of());

            // Act
            List<BookResponseDto> results = bookService.findAll();

            // Assert
            assertThat(results).isEmpty();
        }
    }

    @Nested
    @DisplayName("addReservation() tests")
    class AddReservationTests {

        @Test
        @DisplayName("Should add reservation to book and update book")
        void addReservation_shouldAddReservationToBook() {
            // Arrange
            UUID userId = UUID.randomUUID();
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = LocalDate.now().plusDays(3);

            Reservation reservation = new Reservation(
                    UUID.randomUUID(),
                    userId,
                    bookId,
                    startDate,
                    endDate,
                    Instant.now(),
                    false
            );

            when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
            when(bookMapper.toDto(book)).thenReturn(response);

            // Act
            BookResponseDto result = bookService.addReservation(reservation);

            // Assert
            assertThat(result).isNotNull();
            assertThat(book.getReservations())
                    .isNotEmpty()
                    .contains(reservation);
            verify(bookRepository, times(1)).findById(bookId);
            verify(bookMapper, times(1)).toDto(book);
        }

        @Test
        @DisplayName("Should throw BookNotFoundException when book not found")
        void addReservation_shouldThrowException_whenBookNotFound() {
            // Arrange
            UUID invalidBookId = UUID.randomUUID();
            Reservation reservation = new Reservation(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    invalidBookId,
                    LocalDate.now(),
                    LocalDate.now().plusDays(3),
                    Instant.now(),
                    false
            );

            when(bookRepository.findById(invalidBookId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> bookService.addReservation(reservation))
                    .isInstanceOf(BookNotFoundException.class)
                    .hasMessageContaining("Book with id : " + invalidBookId + "is not found");

            verify(bookRepository, never()).save(any());
            verify(eventPublisher, never()).publishBookEvent(any());
        }
    }
}