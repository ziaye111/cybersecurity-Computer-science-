package catalogue.core;

import catalogue.domain.Book;
import catalogue.domain.Genre;
import catalogue.domain.Publisher;

import java.util.List;

public interface Catalogue {
    List<Book> books();
    Book book(long id);
    Book saveBook(Long id, String title, String author, String genre, Long publisher);
    void deleteBook(long id);
    List<Genre> genres();
    Genre genre(String name);
    void saveGenre(String previous, String name);
    void deleteGenre(String name);
    List<Publisher> publishers();
    Publisher publisher(long id);
    Publisher savePublisher(Long id, String name, String address);
    void deletePublisher(long id);
    boolean applySuggestion(long bookId);
}
