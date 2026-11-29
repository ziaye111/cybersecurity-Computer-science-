package catalogue.domain;

public record Genre(String name) {
    public Genre {
        name = CatalogueProblem.required(name, "Genre name");
    }
}
