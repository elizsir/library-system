package org.elizsir.domain.repositories;

import org.elizsir.domain.entities.Book;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookRepository{
    Book save(Book book);
    Optional<Book> findById(UUID id);
    List<Book> findAll();
}