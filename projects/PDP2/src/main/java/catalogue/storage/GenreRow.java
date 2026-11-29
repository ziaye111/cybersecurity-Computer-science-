package catalogue.storage;

import catalogue.domain.Genre;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;

@Entity
@Table(name = "genres")
class GenreRow {
    @Id
    String name;

    protected GenreRow() {
    }
    GenreRow(Genre genre) {
        name = genre.name();
    }
    Genre value() {
        return new Genre(name);
    }
}
