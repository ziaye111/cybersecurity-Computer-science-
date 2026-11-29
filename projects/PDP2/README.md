# PDP2 - Book management system

This is a small book catalogue for a librarian. You can add, edit, list and
delete books, genres and publishers. A book does not need a genre or publisher
right away, these can be added later. There is also a genre suggestion button.
It uses an offline stub, so no API key or external model is needed.

The app uses Spring MVC, Thymeleaf and JPA with PostgreSQL. On a new database
the catalogue is empty. Once entries are saved they stay there after restarting.

## How to run it

You need **JDK 25**, **Maven 3.6.3 or newer** and a running **PostgreSQL** server.
Run the commands in the folder where `pom.xml` is.

First create the app account and database. This only needs to be done once.
Use `psql` as a PostgreSQL administrator and choose a password when asked:

```sql
CREATE ROLE pdp2_app LOGIN;
\password pdp2_app
CREATE DATABASE pdp2_catalogue OWNER pdp2_app;
```

Then set the connection in PowerShell and enter the same password. The example
works in Windows PowerShell and PowerShell 7:

```powershell
$env:DB_URL = 'jdbc:postgresql://127.0.0.1:5432/pdp2_catalogue'
$env:DB_USER = 'pdp2_app'
$password = Read-Host 'Database password' -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $password).Password
mvn clean verify
mvn spring-boot:run
```

Open **http://localhost:8080/books** in the browser. Keep the terminal open while
using the app. Press Ctrl+C to stop it, then clear the password from the terminal:

```powershell
Remove-Item Env:DB_PASSWORD
```

If your PostgreSQL uses another port, change it in `DB_URL`. The first build
will download the dependencies so it can take a little longer. The tests use
a separate H2 database and do not need the PostgreSQL password. Hibernate creates
or updates the app tables when it starts.

## A small example to try

1. Open **Genres** and add `Mystery`. Then open **Publishers** and add
   `Birch Press` with the address `Vienna`.
2. Add `Night train` by `Agatha Christie`. Choose Birch Press but leave genre
   empty for now. The book list should show `None` for the genre.
3. Click **Apply suggested genre**. The stub returns Mystery with 0.92.
   Mystery already exists and the score is at least 0.80, so it is applied.
4. Rename Mystery to `Crime` and look at the book again. It should now show
   Crime. Try the suggestion again. Mystery is no longer saved as a genre,
   so the book keeps Crime.
5. Change the book to `Island notes` by `N. Lee`. Now the stub returns Fiction
   with 0.40. Even if Fiction exists, this score is too low and nothing changes.
6. Try deleting Crime or Birch Press while the book still uses them. The app
   asks you to reassign the book first. Set both selections to `None` in the
   book form and save. Now the unused genre and publisher can be deleted.
7. You can delete the book too. To check that saving works across restarts,
   leave a book there, stop the app and start it again with the same database.

## Why it is organised this way

The classes in `catalogue.domain` describe the books, genres and publishers.
They also check required text. Book and Publisher have database-generated IDs,
so editing their details does not make them a new entry. Genre is an immutable
value object. Its name defines equality, with spaces removed at the start and
end. Letter case matters: `Mystery` and `mystery` are different genres here.

The controllers call `Catalogue`, the inbound port. `CatalogueService` handles
the rules through the repository interfaces and `GenreClassifier`. These are
the outbound ports. The JPA adapters use `EntityManager` and map the database
rows to domain objects inside the transaction. Thymeleaf renders the pages and
Spring connects the parts. The service still uses Spring transaction annotations,
so it is not completely independent of the framework.

For a genre rename, the service adds the new value, changes the books that use
the old one and removes the old value. This runs in one transaction. A genre or
publisher cannot be deleted while a book uses it. There is a check in service
and foreign keys in the database also protect the references.

The classifier gives a name and score, it does not decide what gets saved.
The service accepts only a finite score between **0.80 and 1.00 inclusive**,
and the name has to match a genre already in the catalogue. Missing or rejected
answers leave the book as it was. The cutoff is a fixed choice for the exercise,
not a measured accuracy result. Another adapter can implement `GenreClassifier`
later without changing these rules.

## Tests and files

Run `mvn clean verify` to compile the project, run the tests and build the JAR.
The tests cover validation, adding and editing entries, deletion rules, genre
renaming, classifier checks and the MVC workflow. The results of the checks are
in [VERIFICATION.md](docs/VERIFICATION.md).

| File or folder | What is there |
| --- | --- |
| `src/main/java/catalogue/domain` | Book, Genre, Publisher and text validation |
| `src/main/java/catalogue/core` | Service and the inbound/outbound ports |
| `src/main/java/catalogue/storage` | JPA rows and database adapters |
| `src/main/java/catalogue/adapter` | Offline genre classifier |
| `src/main/java/catalogue/web` | Controllers and error handling |
| `src/main/resources` | Pages, CSS and database settings |
| `src/test/java` | Unit tests and MVC/JPA tests |
| `design` | PlantUML sources and PNG/SVG diagrams |
| `docs/Design-Report.pdf` | Domain model, architecture and design choices |
| `docs/VERIFICATION.md` | Build, test and runtime results |
| `docs/MANIFEST.sha256` | Hashes for checking the package files |
| `pom.xml` | Java version, dependencies and build settings |

The ZIP contains the project files above. Compiled files, local databases,
passwords and editor settings are left out.

The required classifier works offline. The optional adapter for a real model
is not included. For this assignment Hibernate creates or updates the tables.
There is no login or database migration system.

The worksheet says to submit to GitLab following Moodle's instructions. This
ZIP is a local copy of the project, preparing it does not upload it to GitLab.
