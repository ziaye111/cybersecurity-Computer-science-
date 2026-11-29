package catalogue.storage;

import catalogue.domain.Book;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Version;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

@Entity
@Table(name = "books")
class BookRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Version
    long version;

    @Column(nullable = false)
    String title;

    @Column(nullable = false)
    String author;

    @ManyToOne
    @JoinColumn(name = "genre_name")
    GenreRow genre;

    @ManyToOne
    @JoinColumn(name = "publisher_id")
    PublisherRow publisher;

    protected BookRow() {
    }

    Book value() {
        return new Book(id, title, author, genre == null ? null : genre.value(),
                publisher == null ? null : publisher.value());
    }
}
