package com.example.library.controller;

import com.example.library.model.Member;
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
@RequestMapping("/members")
public class MemberWebController {
    private final LibraryService libraryService;

    public MemberWebController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public String listMembers(Model model) {
        model.addAttribute("members", libraryService.findAllMembers());
        return "member/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) { return populateFormModel(model, new Member(), false); }

    @PostMapping
    public String createMember(
            @Valid @ModelAttribute("member") Member member,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) return populateFormModel(model, member, false);
        try {
            libraryService.registerMember(member);
            return "redirect:/members";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, member, false);
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Member member = libraryService.findMember(id);
        if (member == null) return "redirect:/members";
        model.addAttribute("member", member);
        model.addAttribute("library", libraryService.findLibrary(member.getLibraryId()));
        return "member/details";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable String id, Model model) {
        Member member = libraryService.findMember(id);
        if (member == null) return "redirect:/members";
        return populateFormModel(model, member, true);
    }

    @PostMapping("/{id}/edit")
    public String updateMember(
            @PathVariable String id,
            @Valid @ModelAttribute("member") Member member,
            BindingResult bindingResult,
            Model model) {
        member.setId(id);
        if (bindingResult.hasErrors()) return populateFormModel(model, member, true);
        try {
            libraryService.updateMember(id, member);
            return "redirect:/members";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateFormModel(model, member, true);
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteMember(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            libraryService.deleteMember(id);
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/members";
    }

    private String populateFormModel(Model model, Member member, boolean editMode) {
        model.addAttribute("member", member);
        model.addAttribute("libraries", libraryService.findAllLibraries());
        model.addAttribute("editMode", editMode);
        return "member/form";
    }
}
