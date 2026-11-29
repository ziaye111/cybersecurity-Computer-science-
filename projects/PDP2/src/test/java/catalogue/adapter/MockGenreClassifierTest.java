package catalogue.adapter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MockGenreClassifierTest {
    @Test
    void recognisesTitleOrAuthorAndFallsBackForUnknownBooks() {
        var classifier = new MockGenreClassifier();
        assertEquals("Fantasy", classifier.classify("Dragon watch", "Lee").name());
        assertEquals("Mystery", classifier.classify("Night train", "Agatha Christie").name());
        assertTrue(classifier.classify("Night train", "Lee").confidence() < 0.8);
    }
}
