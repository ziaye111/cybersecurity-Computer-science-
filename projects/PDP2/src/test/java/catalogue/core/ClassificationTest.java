package catalogue.core;

import catalogue.domain.Book;
import catalogue.domain.Genre;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClassificationTest {
    final BookRepository books = mock(BookRepository.class);
    final GenreRepository genres = mock(GenreRepository.class);
    final Book original = new Book(5L, "Winter", "I. Reed", new Genre("Drama"), null);

    CatalogueService withSuggestion(GenreSuggestion answer) {
        when(books.book(5)).thenReturn(Optional.of(original));
        GenreClassifier stub = (title, author) -> {
            assertEquals(original.getTitle(), title);
            assertEquals(original.getAuthor(), author);
            return answer;
        };
        return new CatalogueService(books, genres, mock(PublisherRepository.class), stub);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.80, 1.00})
    void acceptsExistingGenreWithinTheAllowedRange(double confidence) {
        Genre canonical = new Genre("Mystery");
        when(genres.genre("Mystery")).thenReturn(Optional.of(canonical));
        assertTrue(withSuggestion(new GenreSuggestion(" Mystery ", confidence)).applySuggestion(5));
        verify(books).save(argThat(saved -> original.getId().equals(saved.getId())
                && saved.getGenre() == canonical && saved.getTitle().equals(original.getTitle())
                && saved.getAuthor().equals(original.getAuthor()) && saved.getPublisher() == null));
        verify(genres, never()).add(any());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.79, -1, 1.01, Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsUnusableConfidence(double confidence) {
        assertFalse(withSuggestion(new GenreSuggestion("Mystery", confidence)).applySuggestion(5));
        verifyNoInteractions(genres);
        verify(books, never()).save(any());
    }

    @Test
    void unknownButPlausibleGenreIsRejected() {
        when(genres.genre("Nordic noir")).thenReturn(Optional.empty());
        assertFalse(withSuggestion(new GenreSuggestion("Nordic noir", 0.99)).applySuggestion(5));
        verify(books, never()).save(any());
        verify(genres, never()).add(any());
    }

    @Test
    void rejectsMissingOutput() {
        assertFalse(withSuggestion(null).applySuggestion(5));
        assertFalse(withSuggestion(new GenreSuggestion(null, 0.99)).applySuggestion(5));
        assertFalse(withSuggestion(new GenreSuggestion(" ", 0.99)).applySuggestion(5));
        verifyNoInteractions(genres);
        verify(books, never()).save(any());
    }
}
