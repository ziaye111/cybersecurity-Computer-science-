package catalogue;

import catalogue.core.BookRepository;
import catalogue.core.CatalogueService;
import catalogue.core.GenreClassifier;
import catalogue.core.GenreRepository;
import catalogue.core.PublisherRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class Wiring {
    @Bean
    CatalogueService catalogue(BookRepository books, GenreRepository genres,
                               PublisherRepository publishers, GenreClassifier classifier) {
        return new CatalogueService(books, genres, publishers, classifier);
    }
}
