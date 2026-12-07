package com.example.library.controller;

import com.example.library.model.ReadableItem;
import com.example.library.model.Reservation;
import com.example.library.service.CatalogService;
import com.example.library.service.CirculationService;
import com.example.library.service.LibraryService;
import jakarta.validation.Valid;
import java.time.LocalDate;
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
@RequestMapping("/reservations")
public class ReservationWebController {
    private final CirculationService circulationService;
    private final LibraryService libraryService;
    private final CatalogService catalogService;

    public ReservationWebController(
            CirculationService circulationService,
            LibraryService libraryService,
            CatalogService catalogService) {
        this.circulationService = circulationService;
        this.libraryService = libraryService;
        this.catalogService = catalogService;
    }

    @GetMapping
    public String listReservations(Model model) {
        model.addAttribute("reservations", circulationService.findAllReservations());
        return "reservation/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Reservation reservation = new Reservation();
        reservation.setDate(LocalDate.now());
        return populateFormModel(model, reservation, false);
    }

    @PostMapping
    public String createReservation(
            @Valid @ModelAttribute("reservation") Reservation reservation,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) return populateFormModel(model, reservation, false);
        try {
            circulationService.reserve(reservation.getMemberId(), reservation.getReadableItemId());
            return "redirect:/reservations";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, reservation, false);
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Reservation reservation = circulationService.findReservation(id);
        if (reservation == null) return "redirect:/reservations";
        ReadableItem item = catalogService.findItem(reservation.getReadableItemId());
        model.addAttribute("reservation", reservation);
        model.addAttribute("member", libraryService.findMember(reservation.getMemberId()));
        model.addAttribute("item", item);
        model.addAttribute("publication", item != null ? catalogService.findPublication(item.getPublicationId()) : null);
        return "reservation/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Reservation reservation = circulationService.findReservation(id);
        if (reservation == null) return "redirect:/reservations";
        return populateFormModel(model, reservation, true);
    }

    @PostMapping("/{id}/edit")
    public String updateReservation(
            @PathVariable String id,
            @Valid @ModelAttribute("reservation") Reservation reservation,
            BindingResult bindingResult,
            Model model) {
        reservation.setId(id);
        if (bindingResult.hasErrors()) return populateFormModel(model, reservation, true);
        try {
            circulationService.updateReservation(reservation);
            return "redirect:/reservations";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, reservation, true);
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelReservation(@PathVariable String id) {
        circulationService.cancelReservation(id);
        return "redirect:/reservations";
    }

    @PostMapping("/{id}/delete")
    public String deleteReservation(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            circulationService.deleteReservation(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/reservations";
    }

    private String populateFormModel(Model model, Reservation reservation, boolean editMode) {
        model.addAttribute("reservation", reservation);
        model.addAttribute("members", libraryService.findAllMembers());
        model.addAttribute("availableItems", editMode
                ? catalogService.findAllItems()
                : catalogService.findItemsByStatus(ReadableItem.Status.AVAILABLE));
        model.addAttribute("statuses", Reservation.Status.values());
        model.addAttribute("editMode", editMode);
        return "reservation/form";
    }
}
