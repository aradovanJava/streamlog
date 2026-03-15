package hr.algebra.streamlog.dto;

import hr.algebra.streamlog.entity.ContentItem;
import hr.algebra.streamlog.enums.ContentStatus;
import hr.algebra.streamlog.enums.ContentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Schema(description = "Content item data transfer object")
public record ContentItemDto(

    @Schema(description = "Item ID", accessMode = Schema.AccessMode.READ_ONLY)
    Long id,

    @NotBlank @Size(max = 200)
    @Schema(description = "Title", example = "Attack on Titan")
    String title,

    @NotNull
    @Schema(description = "Content type")
    ContentType contentType,

    @Size(max = 100)
    @Schema(description = "Genre", example = "Action")
    String genre,

    @Min(1888) @Max(2100)
    @Schema(description = "Release year", example = "2013")
    Integer releaseYear,

    @DecimalMin("1.0") @DecimalMax("10.0")
    @Schema(description = "Rating from 1.0 to 10.0", example = "9.5")
    Double rating,

    @NotNull
    @Schema(description = "Watch/play status")
    ContentStatus status,

    @Size(max = 2000)
    @Schema(description = "Synopsis")
    String synopsis,

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    String createdBy,

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    LocalDateTime createdAt,

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    LocalDateTime updatedAt
) {
    public static ContentItemDto from(ContentItem item) {
        return new ContentItemDto(
            item.getId(),
            item.getTitle(),
            item.getContentType(),
            item.getGenre(),
            item.getReleaseYear(),
            item.getRating(),
            item.getStatus(),
            item.getSynopsis(),
            item.getCreatedBy() != null ? item.getCreatedBy().getUsername() : null,
            item.getCreatedAt(),
            item.getUpdatedAt()
        );
    }

    public void applyTo(ContentItem item) {
        item.setTitle(title);
        item.setContentType(contentType);
        item.setGenre(genre);
        item.setReleaseYear(releaseYear);
        item.setRating(rating);
        item.setStatus(status);
        item.setSynopsis(synopsis);
    }
}
