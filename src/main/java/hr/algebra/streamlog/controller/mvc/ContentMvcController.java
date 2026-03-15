package hr.algebra.streamlog.controller.mvc;

import hr.algebra.streamlog.dto.ContentItemDto;
import hr.algebra.streamlog.entity.User;
import hr.algebra.streamlog.enums.ContentStatus;
import hr.algebra.streamlog.enums.ContentType;
import hr.algebra.streamlog.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/content")
public class ContentMvcController {

    private final ContentService contentService;

    public ContentMvcController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    public String list(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) ContentType type,
        @RequestParam(required = false) ContentStatus status,
        @RequestParam(required = false) String genre,
        Model model
    ) {
        boolean searching = query != null || type != null || status != null || genre != null;
        model.addAttribute("items", searching
            ? contentService.search(query, type, status, genre)
            : contentService.findAll());
        model.addAttribute("contentTypes", ContentType.values());
        model.addAttribute("contentStatuses", ContentStatus.values());
        model.addAttribute("query", query);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("genre", genre);
        return "content/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("item", contentService.findById(id));
            return "content/detail";
        } catch (NoSuchElementException e) {
            return "redirect:/content";
        }
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newForm(Model model) {
        model.addAttribute("item", new ContentItemDto(null, "", null, "", null, null, null, "", null, null, null));
        model.addAttribute("contentTypes", ContentType.values());
        model.addAttribute("contentStatuses", ContentStatus.values());
        model.addAttribute("editMode", false);
        return "content/form";
    }

    @PostMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String create(
        @Valid @ModelAttribute("item") ContentItemDto dto,
        BindingResult result,
        @AuthenticationPrincipal User currentUser,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("contentTypes", ContentType.values());
            model.addAttribute("contentStatuses", ContentStatus.values());
            model.addAttribute("editMode", false);
            return "content/form";
        }
        contentService.create(dto, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Entry added to your log.");
        return "redirect:/content";
    }

    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        try {
            model.addAttribute("item", contentService.findById(id));
            model.addAttribute("contentTypes", ContentType.values());
            model.addAttribute("contentStatuses", ContentStatus.values());
            model.addAttribute("editMode", true);
            return "content/form";
        } catch (NoSuchElementException e) {
            return "redirect:/content";
        }
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("item") ContentItemDto dto,
        BindingResult result,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("contentTypes", ContentType.values());
            model.addAttribute("contentStatuses", ContentStatus.values());
            model.addAttribute("editMode", true);
            return "content/form";
        }
        contentService.update(id, dto);
        redirectAttributes.addFlashAttribute("successMessage", "Entry updated.");
        return "redirect:/content";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        contentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Entry removed.");
        return "redirect:/content";
    }
}
