package catalogue.web;

import catalogue.core.Catalogue;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/genres")
class GenreController {
    private final Catalogue catalogue;
    GenreController(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    String list(Model model) {
        model.addAttribute("items", catalogue.genres());
        return "genres/list";
    }

    @GetMapping("/form")
    String form(@RequestParam(required = false) String name, Model model) {
        model.addAttribute("item", name == null ? null : catalogue.genre(name));
        return "genres/form";
    }

    @PostMapping("/save")
    String save(@RequestParam(required = false) String previous, @RequestParam String name) {
        catalogue.saveGenre(previous, name);
        return "redirect:/genres";
    }

    @PostMapping("/delete")
    String delete(@RequestParam String name) {
        catalogue.deleteGenre(name);
        return "redirect:/genres";
    }
}
