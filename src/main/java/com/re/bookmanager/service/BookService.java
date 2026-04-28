package com.re.bookmanager.service;

import com.re.bookmanager.model.Book;
import com.re.bookmanager.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getBooks(String keyword, String sortBy, String sortDir) {
        return filterAndSort(keyword, sortBy, sortDir);
    }

    public String checkSort(String sortBy) {
        if ("title".equals(sortBy) || "publicationYear".equals(sortBy) || "price".equals(sortBy)) {
            return sortBy;
        }
        return "title";
    }

    public String checkDir(String sortDir) {
        return "desc".equalsIgnoreCase(sortDir) ? "desc" : "asc";
    }

    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    public void create(Book book) {
        normalizeBookData(book);
        bookRepository.save(book);
    }

    public void update(Book book) {
        normalizeBookData(book);
        bookRepository.update(book);
    }

    public void delete(Long id) {
        bookRepository.deleteById(id);
    }

    public boolean isDuplicateIsbnForCreate(String isbn) {
        return bookRepository.existsByIsbn(isbn == null ? "" : isbn.trim());
    }

    public boolean isDuplicateIsbnForUpdate(Long id, String isbn) {
        return bookRepository.existsByIsbnAndIdNot(isbn == null ? "" : isbn.trim(), id);
    }

    public boolean isPublicationYearGreaterThanCurrentYear(Integer publicationYear) {
        return publicationYear != null && publicationYear > Year.now().getValue();
    }

    private void normalizeBookData(Book book) {
        if (book.getTitle() != null) {
            book.setTitle(book.getTitle().trim());
        }
        if (book.getAuthor() != null) {
            book.setAuthor(book.getAuthor().trim());
        }
        if (book.getIsbn() != null) {
            book.setIsbn(book.getIsbn().trim());
        }
    }

    private List<Book> filterAndSort(String keyword, String sortBy, String sortDir) {
        String normalizedKeyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);

        List<Book> result = bookRepository.findAll().stream()
                .filter(book -> normalizedKeyword.isEmpty()
                        || book.getTitle().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                        || book.getAuthor().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                .toList();

        Comparator<Book> comparator = switch (checkSort(sortBy)) {
            case "publicationYear" -> Comparator.comparing(
                    Book::getPublicationYear,
                    Comparator.nullsLast(Integer::compareTo)
            );
            case "price" -> Comparator.comparing(
                    Book::getPrice,
                    Comparator.nullsLast(Double::compareTo)
            );
            default -> Comparator.comparing(
                    Book::getTitle,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            );
        };

        if ("desc".equals(checkDir(sortDir))) {
            comparator = comparator.reversed();
        }

        return result.stream().sorted(comparator).toList();
    }
}
