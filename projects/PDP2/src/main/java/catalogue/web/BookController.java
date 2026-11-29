package catalogue.web;

import catalogue.core.Catalogue;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/books")
class BookController {
    private final Catalogue catalogue;
    BookController(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    String list(Model model) {
        model.addAttribute("items", catalogue.books());
        return "books/list";
    }

    @GetMapping("/form")
    String form(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("item", id == null ? null : catalogue.book(id));
        model.addAttribute("genres", catalogue.genres());
        model.addAttribute("publishers", catalogue.publishers());
        return "books/form";
    }

    @PostMapping("/save")
    String save(@RequestParam(required = false) Long id, @RequestParam String title, @RequestParam String author,
                       @RequestParam(required = false) String genre, @RequestParam(required = false) Long publisher) {
        catalogue.saveBook(id, title, author, genre, publisher);
        return "redirect:/books";
    }

    @PostMapping("/delete")
    String delete(@RequestParam Long id) {
        catalogue.deleteBook(id);
        return "redirect:/books";
    }

    @PostMapping("/suggest")
    String suggest(@RequestParam long id, RedirectAttributes redirect) {
        boolean accepted = catalogue.applySuggestion(id);
        redirect.addFlashAttribute("notice", accepted ? "Suggested genre applied."
                : "No suitable genre suggestion was found. The book's genre was left unchanged.");
        return "redirect:/books";
    }
}
