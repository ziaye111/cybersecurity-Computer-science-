package catalogue.web;

import catalogue.domain.CatalogueProblem;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
class CatalogueErrors {
    @ExceptionHandler(CatalogueProblem.class)
    @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST)
    String invalid(CatalogueProblem problem, Model model) {
        model.addAttribute("message", problem.getMessage());
        return "problem";
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    @ResponseStatus(org.springframework.http.HttpStatus.CONFLICT)
    String conflict(Model model) {
        model.addAttribute("message", "The catalogue changed. Reopen the form and try again.");
        return "problem";
    }
}
