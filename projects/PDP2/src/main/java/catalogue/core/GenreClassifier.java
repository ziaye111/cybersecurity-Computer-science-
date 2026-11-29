package catalogue.core;

public interface GenreClassifier {
    GenreSuggestion classify(String title, String author);
}
