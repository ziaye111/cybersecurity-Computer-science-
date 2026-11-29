package catalogue.core;

import catalogue.domain.Book;
import catalogue.domain.CatalogueProblem;
import catalogue.domain.Genre;
import catalogue.domain.Publisher;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogueServiceTest {
    final BookRepository books = mock(BookRepository.class);
    final GenreRepository genres = mock(GenreRepository.class);
    final PublisherRepository publishers = mock(PublisherRepository.class);
    final CatalogueService catalogue = new CatalogueService(books, genres, publishers, (t, a) -> null);
    final Genre genre = new Genre("Mystery");
    final Publisher press = new Publisher(4L, "Birch Press", "Vienna");
    final Book book = new Book(2L, "Night train", "N. Lee", genre, press);

    @Test
    void listsAndLooksUpCatalogueEntries() {
        when(books.books()).thenReturn(List.of(book));
        when(genres.genres()).thenReturn(List.of(genre));
        when(publishers.publishers()).thenReturn(List.of(press));
        when(books.book(2)).thenReturn(Optional.of(book));
        when(genres.genre("Mystery")).thenReturn(Optional.of(genre));
        when(publishers.publisher(4)).thenReturn(Optional.of(press));
        assertEquals(List.of(book), catalogue.books());
        assertEquals(List.of(genre), catalogue.genres());
        assertEquals(List.of(press), catalogue.publishers());
        assertEquals(book, catalogue.book(2));
        assertEquals(genre, catalogue.genre("Mystery"));
        assertEquals(press, catalogue.publisher(4));
    }

    @Test
    void createsBookWithoutOptionalDetails() {
        catalogue.saveBook(null, " Night train ", "N. Lee", "", null);
        var saved = org.mockito.ArgumentCaptor.forClass(Book.class);
        verify(books).save(saved.capture());
        assertNull(saved.getValue().getId());
        assertEquals("Night train", saved.getValue().getTitle());
        assertEquals("N. Lee", saved.getValue().getAuthor());
        assertNull(saved.getValue().getGenre());
        assertNull(saved.getValue().getPublisher());
    }

    @Test
    void assignsExistingGenreAndPublisherOnEdit() {
        when(books.book(2)).thenReturn(Optional.of(book));
        when(genres.genre("Mystery")).thenReturn(Optional.of(genre));
        when(publishers.publisher(4)).thenReturn(Optional.of(press));
        catalogue.saveBook(2L, "Night train", "N. Lee", "Mystery", 4L);
        verify(books).save(argThat(saved -> book.getId().equals(saved.getId())
                && genre.equals(saved.getGenre()) && press.equals(saved.getPublisher())));
    }

    @Test
    void rejectsMissingReferences() {
        assertThrows(CatalogueProblem.class, () -> catalogue.saveBook(2L, "A", "B", "", null));
        assertThrows(CatalogueProblem.class, () -> catalogue.saveBook(null, "A", "B", "Missing", null));
        assertThrows(CatalogueProblem.class, () -> catalogue.saveBook(null, "A", "B", "", 4L));
        verify(books, never()).save(any());
    }

    @Test
    void removesExistingBook() {
        when(books.book(2)).thenReturn(Optional.of(book));
        catalogue.deleteBook(2);
        verify(books).deleteBook(2);
    }

    @Test
    void requiredFieldsAreCheckedInTheCore() {
        assertThrows(CatalogueProblem.class, () -> catalogue.saveBook(null, " ", "Lee", "", null));
        assertThrows(CatalogueProblem.class, () -> catalogue.saveBook(null, "Train", null, "", null));
        assertThrows(CatalogueProblem.class, () -> catalogue.saveGenre(null, ""));
        assertThrows(CatalogueProblem.class, () -> catalogue.savePublisher(null, " ", "Vienna"));
        assertThrows(CatalogueProblem.class, () -> catalogue.savePublisher(null, "Birch", " "));
        assertThrows(CatalogueProblem.class, () -> new Genre("a".repeat(256)));
    }

    @Test
    void addsUniqueGenre() {
        catalogue.saveGenre(null, " Mystery ");
        verify(genres).add(genre);
        when(genres.genre("Mystery")).thenReturn(Optional.of(genre));
        assertThrows(CatalogueProblem.class, () -> catalogue.saveGenre(null, "Mystery"));
        verify(genres, times(1)).add(any());
    }

    @Test
    void renamingMovesAllReferencesBeforeRemovingOldValue() {
        when(genres.genre("Mystery")).thenReturn(Optional.of(genre));
        Genre crime = new Genre("Crime");
        catalogue.saveGenre("Mystery", "Crime");
        var order = inOrder(genres, books);
        order.verify(genres).add(crime);
        order.verify(books).replaceGenre(genre, crime);
        order.verify(genres).remove(genre);
    }

    @Test
    void onlyUnusedGenreCanBeRemoved() {
        when(genres.genre("Mystery")).thenReturn(Optional.of(genre));
        when(books.usesGenre(genre)).thenReturn(true, false);
        assertThrows(CatalogueProblem.class, () -> catalogue.deleteGenre("Mystery"));
        verify(genres, never()).remove(any());
        catalogue.deleteGenre("Mystery");
        verify(genres).remove(genre);
    }

    @Test
    void createsAndUpdatesPublisher() {
        catalogue.savePublisher(null, "Birch Press", "Vienna");
        verify(publishers).save(new Publisher(null, "Birch Press", "Vienna"));
        when(publishers.publisher(4)).thenReturn(Optional.of(press));
        catalogue.savePublisher(4L, "Birch Press", "Graz");
        verify(publishers).save(new Publisher(4L, "Birch Press", "Graz"));
    }

    @Test
    void onlyUnusedPublisherCanBeDeleted() {
        when(publishers.publisher(4)).thenReturn(Optional.of(press));
        when(books.usesPublisher(4)).thenReturn(true, false);
        assertThrows(CatalogueProblem.class, () -> catalogue.deletePublisher(4));
        verify(publishers, never()).deletePublisher(anyLong());
        catalogue.deletePublisher(4);
        verify(publishers).deletePublisher(4);
    }
}
