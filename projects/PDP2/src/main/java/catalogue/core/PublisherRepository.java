package catalogue.core;

import catalogue.domain.Publisher;

import java.util.List;
import java.util.Optional;

public interface PublisherRepository {
    List<Publisher> publishers();
    Optional<Publisher> publisher(long id);
    Publisher save(Publisher publisher);
    void deletePublisher(long id);
}
