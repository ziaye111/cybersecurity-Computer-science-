package catalogue.storage;

import catalogue.domain.Genre;

import catalogue.core.GenreRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaGenres implements GenreRepository {
    private final EntityManager db;
    JpaGenres(EntityManager db) {
        this.db = db;
    }

    @Override
    public List<Genre> genres() {
        return db.createQuery("select g from GenreRow g order by g.name", GenreRow.class)
                .getResultList().stream().map(GenreRow::value).toList();
    }

    @Override
    public Optional<Genre> genre(String name) {
        return Optional.ofNullable(db.find(GenreRow.class, name)).map(GenreRow::value);
    }

    @Override
    public void add(Genre genre) {
        db.persist(new GenreRow(genre));
    }

    @Override
    public void remove(Genre genre) {
        db.remove(db.getReference(GenreRow.class, genre.name()));
    }
}
