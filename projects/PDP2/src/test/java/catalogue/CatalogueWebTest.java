package catalogue;

import catalogue.core.Catalogue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:webtest",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class CatalogueWebTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    Catalogue catalogue;

    @Test
    void librarianCanClassifyRenameAndRemoveABook() throws Exception {
        for (String area : new String[]{"books", "genres", "publishers"}) {
            mvc.perform(get("/" + area)).andExpect(status().isOk());
            mvc.perform(get("/" + area + "/form")).andExpect(status().isOk());
        }
        mvc.perform(post("/books/save").param("title", " ").param("author", "Lee"))
                .andExpect(status().isBadRequest()).andExpect(content().string(containsString("Title is required")));
        mvc.perform(post("/genres/save").param("name", "Mystery")).andExpect(redirectedUrl("/genres"));
        mvc.perform(post("/publishers/save").param("name", "Birch").param("address", "Vienna"))
                .andExpect(redirectedUrl("/publishers"));
        var publisher = catalogue.publishers().get(0);
        mvc.perform(post("/books/save").param("title", "Night train").param("author", "Agatha Christie")
                .param("publisher", publisher.id().toString())).andExpect(redirectedUrl("/books"));
        var book = catalogue.books().get(0);
        String id = book.getId().toString();
        mvc.perform(get("/books")).andExpect(content().string(containsString("None")));
        mvc.perform(get("/books/form").param("id", id)).andExpect(content().string(containsString("Night train")));
        mvc.perform(post("/books/suggest").param("id", id)).andExpect(redirectedUrl("/books"));
        assertEquals("Mystery", catalogue.book(book.getId()).getGenre().name());
        mvc.perform(post("/genres/save").param("previous", "Mystery").param("name", "Crime"))
                .andExpect(redirectedUrl("/genres"));
        mvc.perform(get("/books")).andExpect(content().string(containsString("Crime")));
        mvc.perform(post("/genres/delete").param("name", "Crime")).andExpect(status().isBadRequest());
        mvc.perform(post("/publishers/delete").param("id", publisher.id().toString())).andExpect(status().isBadRequest());
        mvc.perform(post("/books/delete").param("id", id)).andExpect(redirectedUrl("/books"));
        mvc.perform(post("/genres/delete").param("name", "Crime")).andExpect(redirectedUrl("/genres"));
        mvc.perform(post("/publishers/delete").param("id", publisher.id().toString())).andExpect(redirectedUrl("/publishers"));
        assertTrue(catalogue.books().isEmpty());
        assertTrue(catalogue.genres().isEmpty());
        assertTrue(catalogue.publishers().isEmpty());
    }

    @AfterEach
    void clearCatalogue() {
        catalogue.books().forEach(book -> catalogue.deleteBook(book.getId()));
        catalogue.genres().forEach(genre -> catalogue.deleteGenre(genre.name()));
        catalogue.publishers().forEach(publisher -> catalogue.deletePublisher(publisher.id()));
    }

    @Test
    void editingBookAndPublisherKeepsTheirIdsAndCanClearRelationships() throws Exception {
        catalogue.saveGenre(null, "Mystery");
        var publisher = catalogue.savePublisher(null, "Birch Press", "Vienna");
        var book = catalogue.saveBook(null, "Night train", "Agatha Christie", "Mystery", publisher.id());

        mvc.perform(post("/publishers/save")
                        .param("id", publisher.id().toString())
                        .param("name", "Birch Books")
                        .param("address", "Graz"))
                .andExpect(redirectedUrl("/publishers"));
        mvc.perform(post("/books/save")
                        .param("id", book.getId().toString())
                        .param("title", "Island notes")
                        .param("author", "N. Lee")
                        .param("genre", "")
                        .param("publisher", ""))
                .andExpect(redirectedUrl("/books"));

        var updated = catalogue.book(book.getId());
        assertEquals("Island notes", updated.getTitle());
        assertEquals("N. Lee", updated.getAuthor());
        assertNull(updated.getGenre());
        assertNull(updated.getPublisher());
        assertEquals("Birch Books", catalogue.publisher(publisher.id()).name());
        assertEquals("Graz", catalogue.publisher(publisher.id()).address());
        assertEquals(1, catalogue.books().size());
        assertEquals(1, catalogue.publishers().size());
        mvc.perform(get("/books"))
                .andExpect(content().string(containsString("Island notes")))
                .andExpect(content().string(containsString("None")));

        mvc.perform(post("/genres/delete").param("name", "Mystery"))
                .andExpect(redirectedUrl("/genres"));
        mvc.perform(post("/publishers/delete").param("id", publisher.id().toString()))
                .andExpect(redirectedUrl("/publishers"));
    }

    @Test
    void rejectedSuggestionsLeaveTheStoredGenreUnchanged() throws Exception {
        catalogue.saveGenre(null, "Crime");
        catalogue.saveGenre(null, "Fiction");
        var book = catalogue.saveBook(null, "Night train", "Agatha Christie", "Crime", null);

        // Mystery has a high score, but it is not in our catalogue.
        mvc.perform(post("/books/suggest").param("id", book.getId().toString()))
                .andExpect(redirectedUrl("/books"));
        assertEquals("Crime", catalogue.book(book.getId()).getGenre().name());

        catalogue.saveBook(book.getId(), "Island notes", "N. Lee", "Crime", null);
        // Fiction is there, but 0.40 is below the cutoff.
        mvc.perform(post("/books/suggest").param("id", book.getId().toString()))
                .andExpect(redirectedUrl("/books"));
        assertEquals("Crime", catalogue.book(book.getId()).getGenre().name());
    }
}
