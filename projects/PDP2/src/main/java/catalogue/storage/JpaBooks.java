package catalogue.storage;

import catalogue.domain.Book;
import catalogue.domain.Genre;

import catalogue.core.BookRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaBooks implements BookRepository {
    private final EntityManager db;
    JpaBooks(EntityManager db) {
        this.db = db;
    }

    @Override
    public List<Book> books() {
        return db.createQuery("select b from BookRow b left join fetch b.genre left join fetch b.publisher order by b.title, b.id", BookRow.class)
                .getResultList().stream().map(BookRow::value).toList();
    }

    @Override
    public Optional<Book> book(long id) {
        return Optional.ofNullable(db.find(BookRow.class, id)).map(BookRow::value);
    }

    @Override
    public Book save(Book book) {
        BookRow row = book.getId() == null ? new BookRow() : db.find(BookRow.class, book.getId());
        row.title = book.getTitle();
        row.author = book.getAuthor();
        row.genre = book.getGenre() == null ? null : db.getReference(GenreRow.class, book.getGenre().name());
        row.publisher = book.getPublisher() == null ? null : db.getReference(PublisherRow.class, book.getPublisher().id());
        if (row.id == null) {
            db.persist(row);
        }
        return row.value();
    }

    @Override
    public void deleteBook(long id) {
        db.remove(db.getReference(BookRow.class, id));
    }

    @Override
    public void replaceGenre(Genre previous, Genre replacement) {
        // Save the new genre first, then point the books to it.
        db.flush();
        db.createQuery("update BookRow b set b.genre = :replacement, b.version = b.version + 1 where b.genre.name = :old")
                .setParameter("replacement", db.getReference(GenreRow.class, replacement.name()))
                .setParameter("old", previous.name()).executeUpdate();
    }

    @Override
    public boolean usesGenre(Genre genre) {
        return db.createQuery("select count(b) from BookRow b where b.genre.name = :name", Long.class)
                .setParameter("name", genre.name()).getSingleResult() > 0;
    }

    @Override
    public boolean usesPublisher(long id) {
        return db.createQuery("select count(b) from BookRow b where b.publisher.id = :id", Long.class)
                .setParameter("id", id).getSingleResult() > 0;
    }
}

