package catalogue.domain;

public class CatalogueProblem extends RuntimeException {
    public CatalogueProblem(String message) {
        super(message);
    }

    static String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new CatalogueProblem(label + " is required.");
        }
        String cleaned = value.strip();
        if (cleaned.length() > 255) {
            throw new CatalogueProblem(label + " exceeds 255 characters.");
        }
        return cleaned;
    }
}
