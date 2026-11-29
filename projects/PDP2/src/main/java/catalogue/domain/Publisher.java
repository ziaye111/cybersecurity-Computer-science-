package catalogue.domain;

public record Publisher(Long id, String name, String address) {
    public Publisher {
        name = CatalogueProblem.required(name, "Publisher name");
        address = CatalogueProblem.required(address, "Address");
    }
}
