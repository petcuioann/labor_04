package com.example.library.controller;

import com.example.library.model.Loan;
import com.example.library.model.ReadableItem;
import com.example.library.service.CatalogService;
import com.example.library.service.CirculationService;
import com.example.library.service.LibraryService;
import jakarta.validation.Valid;
import java.time.LocalDate;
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
@RequestMapping("/loans")
public class LoanWebController {
    private final CirculationService circulationService;
    private final LibraryService libraryService;
    private final CatalogService catalogService;

    public LoanWebController(
            CirculationService circulationService,
            LibraryService libraryService,
            CatalogService catalogService) {
        this.circulationService = circulationService;
        this.libraryService = libraryService;
        this.catalogService = catalogService;
    }

    @GetMapping
    public String listLoans(Model model) {
        model.addAttribute("loans", circulationService.findAllLoans());
        return "loan/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Loan loan = new Loan();
        loan.setDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        return populateFormModel(model, loan, false);
    }

    @PostMapping
    public String createLoan(
            @Valid @ModelAttribute("loan") Loan loan,
            BindingResult bindingResult,
            @RequestParam(required = false) List<String> itemIds,
            Model model) {
        if (bindingResult.hasErrors()) return populateFormModel(model, loan, false);
        try {
            circulationService.borrow(loan.getMemberId(), itemIds, loan.getDueDate());
            return "redirect:/loans";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, loan, false);
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Loan loan = circulationService.findLoan(id);
        if (loan == null) return "redirect:/loans";
        model.addAttribute("loan", loan);
        model.addAttribute("member", libraryService.findMember(loan.getMemberId()));
        return "loan/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Loan loan = circulationService.findLoan(id);
        if (loan == null) return "redirect:/loans";
        return populateFormModel(model, loan, true);
    }

    @PostMapping("/{id}/edit")
    public String updateLoan(
            @PathVariable String id,
            @Valid @ModelAttribute("loan") Loan loan,
            BindingResult bindingResult,
            Model model) {
        loan.setId(id);
        if (bindingResult.hasErrors()) return populateFormModel(model, loan, true);
        try {
            circulationService.updateLoan(id, loan.getMemberId(), loan.getDate(), loan.getDueDate(), loan.getReturnDate());
            return "redirect:/loans";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, loan, true);
        }
    }

    @PostMapping("/{id}/return")
    public String returnLoan(@PathVariable String id) {
        circulationService.returnLoan(id);
        return "redirect:/loans";
    }

    @PostMapping("/{id}/delete")
    public String deleteLoan(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            circulationService.deleteLoan(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/loans";
    }

    private String populateFormModel(Model model, Loan loan, boolean editMode) {
        model.addAttribute("loan", loan);
        model.addAttribute("members", libraryService.findAllMembers());
        if (!editMode) {
            model.addAttribute("availableItems", catalogService.findItemsByStatus(ReadableItem.Status.AVAILABLE));
            model.addAttribute("defaultDueDate", LocalDate.now().plusDays(14));
        }
        model.addAttribute("editMode", editMode);
        return "loan/form";
    }
}
