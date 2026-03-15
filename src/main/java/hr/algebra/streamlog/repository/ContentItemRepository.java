package hr.algebra.streamlog.repository;

import hr.algebra.streamlog.entity.ContentItem;
import hr.algebra.streamlog.enums.ContentStatus;
import hr.algebra.streamlog.enums.ContentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ContentItemRepository extends JpaRepository<ContentItem, Long> {

    @Query("""
        SELECT c FROM ContentItem c
        WHERE (:query IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :query, '%')))
          AND (:type IS NULL OR c.contentType = :type)
          AND (:status IS NULL OR c.status = :status)
          AND (:genre IS NULL OR LOWER(c.genre) LIKE LOWER(CONCAT('%', :genre, '%')))
        ORDER BY c.createdAt DESC
        """)
    List<ContentItem> search(
        @Param("query") String query,
        @Param("type") ContentType type,
        @Param("status") ContentStatus status,
        @Param("genre") String genre
    );

    List<ContentItem> findAllByOrderByCreatedAtDesc();
}
