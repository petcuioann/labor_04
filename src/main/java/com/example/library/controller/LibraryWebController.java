package com.example.library.controller;

import com.example.library.model.Library;
import com.example.library.service.LibraryService;
import jakarta.validation.Valid;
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
@RequestMapping("/libraries")
public class LibraryWebController {
    private final LibraryService libraryService;

    public LibraryWebController(LibraryService libraryService) { this.libraryService = libraryService; }

    @GetMapping
    public String listLibraries(Model model) {
        model.addAttribute("libraries", libraryService.findAllLibraries());
        return "library/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) { return populateFormModel(model, new Library(), false); }

    @PostMapping
    public String createLibrary(
            @Valid @ModelAttribute("library") Library library,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) return populateFormModel(model, library, false);
        try {
            libraryService.createLibrary(library);
            return "redirect:/libraries";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, library, false);
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Library library = libraryService.findLibrary(id);
        if (library == null) return "redirect:/libraries";
        model.addAttribute("library", library);
        return "library/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Library library = libraryService.findLibrary(id);
        if (library == null) return "redirect:/libraries";
        return populateFormModel(model, library, true);
    }

    @PostMapping("/{id}/edit")
    public String updateLibrary(
            @PathVariable String id,
            @Valid @ModelAttribute("library") Library library,
            BindingResult bindingResult,
            Model model) {
        library.setId(id);
        if (bindingResult.hasErrors()) return populateFormModel(model, library, true);
        try {
            libraryService.updateLibrary(id, library);
            return "redirect:/libraries";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, library, true);
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteLibrary(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            libraryService.deleteLibrary(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/libraries";
    }

    private String populateFormModel(Model model, Library library, boolean editMode) {
        model.addAttribute("library", library);
        model.addAttribute("editMode", editMode);
        return "library/form";
    }
}
