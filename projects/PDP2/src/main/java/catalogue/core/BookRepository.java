package catalogue.core;

import catalogue.domain.Book;
import catalogue.domain.Genre;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> books();
    Optional<Book> book(long id);
    Book save(Book book);
    void deleteBook(long id);
    void replaceGenre(Genre previous, Genre replacement);
    boolean usesGenre(Genre genre);
    boolean usesPublisher(long id);
}
