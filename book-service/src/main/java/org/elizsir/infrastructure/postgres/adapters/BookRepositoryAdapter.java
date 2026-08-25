package org.elizsir.infrastructure.postgres.adapters;

import lombok.RequiredArgsConstructor;
import org.elizsir.domain.entities.Book;
import org.elizsir.domain.repositories.BookRepository;
import org.elizsir.infrastructure.postgres.mappers.BookJPAMapper;
import org.elizsir.infrastructure.postgres.repositories.BookJPARepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Repository
public class BookRepositoryAdapter implements BookRepository {
    private final BookJPARepository bookJPARepository;
    private final BookJPAMapper bookJPAMapper;

    @Override
    public Book save(Book book) {
        var bookJPA = bookJPARepository.save(bookJPAMapper.toJPA(book));
        return bookJPAMapper.toModel(bookJPA);
    }

    @Override
    public Optional<Book> findById(UUID id) {
        var bookJPAOptions = bookJPARepository.findById(id);

        return bookJPAOptions.map(bookJPAMapper::toModel);
    }

    @Override
    public List<Book> findAll() {
        var booksJPA = bookJPARepository.findAll();

        return booksJPA.stream().map(bookJPAMapper::toModel).toList();
    }
}
