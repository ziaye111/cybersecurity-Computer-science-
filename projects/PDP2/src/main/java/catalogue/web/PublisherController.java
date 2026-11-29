package catalogue.web;

import catalogue.core.Catalogue;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/publishers")
class PublisherController {
    private final Catalogue catalogue;
    PublisherController(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    String list(Model model) {
        model.addAttribute("items", catalogue.publishers());
        return "publishers/list";
    }

    @GetMapping("/form")
    String form(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("item", id == null ? null : catalogue.publisher(id));
        return "publishers/form";
    }

    @PostMapping("/save")
    String save(@RequestParam(required = false) Long id, @RequestParam String name, @RequestParam String address) {
        catalogue.savePublisher(id, name, address);
        return "redirect:/publishers";
    }

    @PostMapping("/delete")
    String delete(@RequestParam Long id) {
        catalogue.deletePublisher(id);
        return "redirect:/publishers";
    }
}
