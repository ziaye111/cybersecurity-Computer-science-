package catalogue.core;

import catalogue.domain.Book;
import catalogue.domain.CatalogueProblem;
import catalogue.domain.Genre;
import catalogue.domain.Publisher;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class CatalogueService implements Catalogue {
    static final double MIN_CONFIDENCE = 0.80;
    private final BookRepository books;
    private final GenreRepository genres;
    private final PublisherRepository publishers;
    private final GenreClassifier classifier;

    public CatalogueService(BookRepository books, GenreRepository genres,
                            PublisherRepository publishers, GenreClassifier classifier) {
        this.books = books;
        this.genres = genres;
        this.publishers = publishers;
        this.classifier = classifier;
    }

    @Override
    public List<Book> books() {
        return books.books();
    }

    @Override
    public List<Genre> genres() {
        return genres.genres();
    }

    @Override
    public List<Publisher> publishers() {
        return publishers.publishers();
    }

    @Override
    public Book book(long id) {
        return books.book(id).orElseThrow(() -> new CatalogueProblem("Book no longer exists."));
    }

    @Override
    public Genre genre(String name) {
        return genres.genre(name).orElseThrow(() -> new CatalogueProblem("Unknown genre."));
    }

    @Override
    public Publisher publisher(long id) {
        return publishers.publisher(id).orElseThrow(() -> new CatalogueProblem("Unknown publisher."));
    }

    @Override
    public Book saveBook(Long id, String title, String author, String genreName, Long publisherId) {
        if (id != null) {
            book(id);
        }
        Genre genre = genreName == null || genreName.isBlank() ? null : genre(genreName);
        Publisher publisher = publisherId == null ? null : publisher(publisherId);
        return books.save(new Book(id, title, author, genre, publisher));
    }

    @Override
    public void deleteBook(long id) {
        book(id);
        books.deleteBook(id);
    }

    @Override
    public Publisher savePublisher(Long id, String name, String address) {
        if (id != null) {
            publisher(id);
        }
        return publishers.save(new Publisher(id, name, address));
    }

    @Override
    public void deletePublisher(long id) {
        publisher(id);
        if (books.usesPublisher(id)) {
            throw new CatalogueProblem("Reassign this publisher's books first.");
        }
        publishers.deletePublisher(id);
    }

    @Override
    public void saveGenre(String previous, String name) {
        Genre replacement = new Genre(name);
        Genre original = previous == null ? null : genre(previous);
        if (replacement.equals(original)) {
            return;
        }
        if (genres.genre(replacement.name()).isPresent()) {
            throw new CatalogueProblem("Genre already exists.");
        }
        // Genre cannot change in place, so replace it and update the books too.
        genres.add(replacement);
        if (original != null) {
            books.replaceGenre(original, replacement);
            genres.remove(original);
        }
    }

    @Override
    public void deleteGenre(String name) {
        Genre genre = genre(name);
        if (books.usesGenre(genre)) {
            throw new CatalogueProblem("Reassign books using this genre first.");
        }
        genres.remove(genre);
    }

    @Override
    public boolean applySuggestion(long bookId) {
        Book book = book(bookId);
        GenreSuggestion guess = classifier.classify(book.getTitle(), book.getAuthor());
        if (guess == null || guess.name() == null || guess.name().isBlank()) {
            return false;
        }
        double confidence = guess.confidence();
        if (!Double.isFinite(confidence) || confidence < MIN_CONFIDENCE || confidence > 1) {
            return false;
        }
        // Only use a genre we already have. A suggestion cannot add a new one.
        Genre accepted = genres.genre(guess.name().strip()).orElse(null);
        if (accepted == null) {
            return false;
        }
        books.save(new Book(book.getId(), book.getTitle(), book.getAuthor(), accepted, book.getPublisher()));
        return true;
    }
}
