package catalogue.domain;

public final class Book {
    private final Long id;
    private String title;
    private String author;

    private final Genre genre;
    private final Publisher publisher;

    public Book(long id, String title, String author) {
        this(id, title, author, null, null);
    }

    public Book(Long id, String title, String author, Genre genre, Publisher publisher) {
        this.id = id;
        this.genre = genre;
        this.publisher = publisher;
        rename(title);
        changeAuthor(author);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public void rename(String title) {
        this.title = CatalogueProblem.required(title, "Title");
    }

    public void changeAuthor(String author) {
        this.author = CatalogueProblem.required(author, "Author");
    }

    public Genre getGenre() {
        return genre;
    }

    public Publisher getPublisher() {
        return publisher;
    }
}
