package catalogue.adapter;

import catalogue.core.GenreClassifier;
import catalogue.core.GenreSuggestion;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Simple keyword rules so the demo works offline with the same result. */
@Component
public class MockGenreClassifier implements GenreClassifier {
    @Override
    public GenreSuggestion classify(String title, String author) {
        String words = (title + " " + author).toLowerCase(Locale.ROOT);
        if (words.contains("murder") || words.contains("agatha christie")) {
            return new GenreSuggestion("Mystery", 0.92);
        }
        if (words.contains("dragon") || words.contains("tolkien")) {
            return new GenreSuggestion("Fantasy", 0.90);
        }
        return new GenreSuggestion("Fiction", 0.40);
    }
}
