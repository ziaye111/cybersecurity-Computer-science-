package catalogue.core;

import catalogue.domain.Genre;

import java.util.List;
import java.util.Optional;

public interface GenreRepository {
    List<Genre> genres();
    Optional<Genre> genre(String name);
    void add(Genre genre);
    void remove(Genre genre);
}
