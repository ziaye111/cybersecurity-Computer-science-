package catalogue.storage;

import catalogue.domain.Publisher;

import catalogue.core.PublisherRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaPublishers implements PublisherRepository {
    private final EntityManager db;
    JpaPublishers(EntityManager db) {
        this.db = db;
    }

    @Override
    public List<Publisher> publishers() {
        return db.createQuery("select p from PublisherRow p order by p.name, p.id", PublisherRow.class)
                .getResultList().stream().map(PublisherRow::value).toList();
    }

    @Override
    public Optional<Publisher> publisher(long id) {
        return Optional.ofNullable(db.find(PublisherRow.class, id)).map(PublisherRow::value);
    }

    @Override
    public Publisher save(Publisher publisher) {
        PublisherRow row = publisher.id() == null ? new PublisherRow() : db.find(PublisherRow.class, publisher.id());
        row.name = publisher.name();
        row.address = publisher.address();
        if (row.id == null) {
            db.persist(row);
        }
        return row.value();
    }

    @Override
    public void deletePublisher(long id) {
        db.remove(db.getReference(PublisherRow.class, id));
    }
}
