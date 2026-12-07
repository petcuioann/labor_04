package com.example.library.controller;

import com.example.library.model.Author;
import com.example.library.model.BookAuthor;
import com.example.library.model.BookDetails;
import com.example.library.model.Publication;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/books")
public class BookWebController {
    private final CatalogService catalogService;

    public BookWebController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", catalogService.findAllBooks());
        return "book/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) { return populateFormModel(model, new BookDetails(), "", false); }

    @PostMapping
    public String createBook(
            @Valid @ModelAttribute("book") BookDetails book,
            BindingResult bindingResult,
            @RequestParam(required = false) String authorId,
            Model model) {
        if (bindingResult.hasErrors()) return populateFormModel(model, book, authorId != null ? authorId : "", false);
        try {
            BookDetails saved = catalogService.createBook(book);
            if (authorId != null && !authorId.isEmpty()) catalogService.linkAuthor(saved.getId(), authorId);
            return "redirect:/books";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, book, authorId != null ? authorId : "", false);
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Publication pub = catalogService.findPublication(id);
        if (!(pub instanceof BookDetails book)) return "redirect:/books";
        model.addAttribute("book", book);
        model.addAttribute("authors", resolveBookAuthors(book));
        return "book/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Publication pub = catalogService.findPublication(id);
        if (!(pub instanceof BookDetails book)) return "redirect:/books";
        String selectedAuthorId = book.getBookAuthors().isEmpty() ? "" : book.getBookAuthors().get(0).getAuthorId();
        return populateFormModel(model, book, selectedAuthorId, true);
    }

    @PostMapping("/{id}/edit")
    public String updateBook(
            @PathVariable String id,
            @Valid @ModelAttribute("book") BookDetails book,
            BindingResult bindingResult,
            @RequestParam(required = false) String authorId,
            Model model) {
        book.setId(id);
        if (bindingResult.hasErrors()) return populateFormModel(model, book, authorId != null ? authorId : "", true);
        try {
            catalogService.updateBook(id, book);
            catalogService.updateBookPrimaryAuthor(id, authorId);
            return "redirect:/books";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, book, authorId != null ? authorId : "", true);
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteBook(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            catalogService.deletePublication(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    private String populateFormModel(Model model, BookDetails book, String selectedAuthorId, boolean editMode) {
        model.addAttribute("book", book);
        model.addAttribute("authors", catalogService.findAllAuthors());
        model.addAttribute("selectedAuthorId", selectedAuthorId);
        model.addAttribute("editMode", editMode);
        return "book/form";
    }

    private List<Author> resolveBookAuthors(BookDetails book) {
        List<Author> authors = new ArrayList<>();
        for (BookAuthor link : book.getBookAuthors()) {
            Author author = catalogService.findAuthor(link.getAuthorId());
            if (author != null) authors.add(author);
        }
        return authors;
    }
}
