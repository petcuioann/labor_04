package com.example.library.controller;

import com.example.library.model.Author;
import com.example.library.model.BookAuthor;
import com.example.library.model.BookDetails;
import com.example.library.service.CatalogService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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

    public AuthorWebController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public String listAuthors(Model model) {
        model.addAttribute("authors", catalogService.findAllAuthors());
        return "author/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("author", new Author());
        model.addAttribute("editMode", false);
        return "author/form";
    }

    @PostMapping
    public String createAuthor(@ModelAttribute("author") Author author) {
        catalogService.createAuthor(author);
        return "redirect:/authors";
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
        model.addAttribute("author", author);
        model.addAttribute("editMode", true);
        return "author/form";
    }

    @PostMapping("/{id}/edit")
    public String updateAuthor(@PathVariable String id, @ModelAttribute("author") Author author) {
        catalogService.updateAuthor(id, author);
        return "redirect:/authors";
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
}
