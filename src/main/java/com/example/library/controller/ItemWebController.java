package com.example.library.controller;

import com.example.library.model.Loan;
import com.example.library.model.ReadableItem;
import com.example.library.model.Reservation;
import com.example.library.service.CatalogService;
import com.example.library.service.CirculationService;
import com.example.library.service.LibraryService;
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
@RequestMapping("/items")
public class ItemWebController {
    private final CatalogService catalogService;
    private final LibraryService libraryService;
    private final CirculationService circulationService;

    public ItemWebController(CatalogService catalogService, LibraryService libraryService, CirculationService circulationService) {
        this.catalogService = catalogService;
        this.libraryService = libraryService;
        this.circulationService = circulationService;
    }

    @GetMapping
    public String listItems(Model model) {
        model.addAttribute("items", catalogService.findAllItems());
        return "item/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) { return populateFormModel(model, new ReadableItem(), "", false); }

    @PostMapping
    public String createItem(
            @Valid @ModelAttribute("item") ReadableItem item,
            BindingResult bindingResult,
            @RequestParam String libraryId,
            Model model) {
        if (bindingResult.hasErrors()) return populateFormModel(model, item, libraryId, false);
        try {
            catalogService.addCopy(item, libraryId);
            return "redirect:/items";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, item, libraryId, false);
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        ReadableItem item = catalogService.findItem(id);
        if (item == null) return "redirect:/items";
        String libraryId = catalogService.findLibraryIdForItem(id);
        model.addAttribute("item", item);
        model.addAttribute("library", libraryId != null ? libraryService.findLibrary(libraryId) : null);
        model.addAttribute("publication", catalogService.findPublication(item.getPublicationId()));
        model.addAttribute("loans", findLoansForItem(id));
        model.addAttribute("reservations", findReservationsForItem(id));
        return "item/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        ReadableItem item = catalogService.findItem(id);
        if (item == null) return "redirect:/items";
        return populateFormModel(model, item, catalogService.findLibraryIdForItem(id), true);
    }

    @PostMapping("/{id}/edit")
    public String updateItem(
            @PathVariable String id,
            @Valid @ModelAttribute("item") ReadableItem item,
            BindingResult bindingResult,
            @RequestParam String libraryId,
            Model model) {
        item.setId(id);
        if (bindingResult.hasErrors()) return populateFormModel(model, item, libraryId, true);
        try {
            catalogService.updateCopy(item, libraryId);
            return "redirect:/items";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, item, libraryId, true);
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteItem(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            catalogService.deleteItem(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/items";
    }

    private String populateFormModel(Model model, ReadableItem item, String selectedLibraryId, boolean editMode) {
        model.addAttribute("item", item);
        model.addAttribute("publications", catalogService.findAllPublications());
        model.addAttribute("libraries", libraryService.findAllLibraries());
        model.addAttribute("selectedLibraryId", selectedLibraryId);
        model.addAttribute("statuses", ReadableItem.Status.values());
        model.addAttribute("editMode", editMode);
        return "item/form";
    }

    private List<Loan> findLoansForItem(String itemId) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : circulationService.findAllLoans())
            if (loan.getItems().stream().anyMatch(i -> itemId.equals(i.getId()))) result.add(loan);
        return result;
    }

    private List<Reservation> findReservationsForItem(String itemId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation res : circulationService.findAllReservations())
            if (itemId.equals(res.getReadableItemId())) result.add(res);
        return result;
    }
}
