package com.re.bookmanager.repository;

import com.re.bookmanager.model.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class BookRepository {
    private final List<Book> books;
    private static int id = 6;

    public BookRepository() {
        books = new ArrayList<>();
        books.add(new Book(1, "Sách 1", "TG1", "1234567891234", 1995, 50000.0));
        books.add(new Book(2, "Sách 2", "TG2", "2234567891234", 1996, 10000.0));
        books.add(new Book(3, "Sách 3", "TG3", "3234567891234", 1995, 100000.0));
        books.add(new Book(4, "Sách 4", "TG4", "4234567891234", 1997, 25000.0));
        books.add(new Book(5, "Sách 5", "TG5", "5234567891234", 2000, 50000.0));
    }


    public List<Book> findAll() {
        return new ArrayList<>(books);
    }

    public Optional<Book> findById(Long id) {
        return books.stream().filter(book -> Objects.equals(book.getId(), id)).findFirst();
    }

    public Book save(Book book) {
        book.setId(id);
        id++;
        books.add(book);
        return book;
    }

    public void update(Book book) {
        for (int i = 0; i < books.size(); i++) {
            if (Objects.equals(books.get(i).getId(), book.getId())) {
                books.set(i, book);
                return;
            }
        }
    }

    public void deleteById(Long id) {
        books.removeIf(book -> Objects.equals(book.getId(), id));
    }

    public boolean existsByIsbn(String isbn) {
        return books.stream().anyMatch(book -> book.getIsbn().equals(isbn));
    }

    public boolean existsByIsbnAndIdNot(String isbn, Long id) {
        return books.stream()
                .anyMatch(book -> book.getIsbn().equals(isbn) && !Objects.equals(book.getId(), id));
    }
}
