package hr.algebra.streamlog.controller.rest;

import hr.algebra.streamlog.dto.ContentItemDto;
import hr.algebra.streamlog.entity.User;
import hr.algebra.streamlog.enums.ContentStatus;
import hr.algebra.streamlog.enums.ContentType;
import hr.algebra.streamlog.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/content")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Content", description = "Content item CRUD and search operations")
public class ContentRestController {

    private final ContentService contentService;

    public ContentRestController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping
    @Operation(summary = "Get all content items")
    public ResponseEntity<List<ContentItemDto>> getAll() {
        return ResponseEntity.ok(contentService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single content item by ID")
    public ResponseEntity<ContentItemDto> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(contentService.findById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    @Operation(summary = "Search content items by title, type, status or genre")
    public ResponseEntity<List<ContentItemDto>> search(
        @RequestParam(required = false) String query,
        @RequestParam(required = false) ContentType type,
        @RequestParam(required = false) ContentStatus status,
        @RequestParam(required = false) String genre
    ) {
        return ResponseEntity.ok(contentService.search(query, type, status, genre));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new content item (admin only)")
    public ResponseEntity<ContentItemDto> create(
        @Valid @RequestBody ContentItemDto dto,
        @AuthenticationPrincipal User currentUser
    ) {
        ContentItemDto created = contentService.create(dto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an existing content item (admin only)")
    public ResponseEntity<ContentItemDto> update(
        @PathVariable Long id,
        @Valid @RequestBody ContentItemDto dto
    ) {
        try {
            return ResponseEntity.ok(contentService.update(id, dto));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a content item (admin only)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            contentService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
