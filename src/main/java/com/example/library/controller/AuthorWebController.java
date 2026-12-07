package com.example.library.controller;

import com.example.library.model.Author;
import com.example.library.model.BookAuthor;
import com.example.library.model.BookDetails;
import com.example.library.service.CatalogService;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/authors")
public class AuthorWebController {
    private final CatalogService catalogService;

    public AuthorWebController(CatalogService catalogService) { this.catalogService = catalogService; }

    @GetMapping
    public String listAuthors(Model model) {
        model.addAttribute("authors", catalogService.findAllAuthors());
        return "author/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) { return populateFormModel(model, new Author(), false); }

    @PostMapping
    public String createAuthor(
            @Valid @ModelAttribute("author") Author author,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) return populateFormModel(model, author, false);
        try {
            catalogService.createAuthor(author);
            return "redirect:/authors";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, author, false);
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Author author = catalogService.findAuthor(id);
        if (author == null) return "redirect:/authors";
        List<BookDetails> books = new ArrayList<>();
        for (BookAuthor link : author.getBooks())
            if (catalogService.findPublication(link.getBookId()) instanceof BookDetails book) books.add(book);
        model.addAttribute("author", author);
        model.addAttribute("books", books);
        return "author/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Author author = catalogService.findAuthor(id);
        if (author == null) return "redirect:/authors";
        return populateFormModel(model, author, true);
    }

    @PostMapping("/{id}/edit")
    public String updateAuthor(
            @PathVariable String id,
            @Valid @ModelAttribute("author") Author author,
            BindingResult bindingResult,
            Model model) {
        author.setId(id);
        if (bindingResult.hasErrors()) return populateFormModel(model, author, true);
        try {
            catalogService.updateAuthor(id, author);
            return "redirect:/authors";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, author, true);
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteAuthor(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            catalogService.deleteAuthor(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/authors";
    }

    private String populateFormModel(Model model, Author author, boolean editMode) {
        model.addAttribute("author", author);
        model.addAttribute("editMode", editMode);
        return "author/form";
    }
}
