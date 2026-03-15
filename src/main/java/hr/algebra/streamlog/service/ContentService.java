package hr.algebra.streamlog.service;

import hr.algebra.streamlog.dto.ContentItemDto;
import hr.algebra.streamlog.entity.ContentItem;
import hr.algebra.streamlog.entity.User;
import hr.algebra.streamlog.enums.ContentStatus;
import hr.algebra.streamlog.enums.ContentType;
import hr.algebra.streamlog.repository.ContentItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ContentService {

    private final ContentItemRepository contentRepository;

    public ContentService(ContentItemRepository contentRepository) {
        this.contentRepository = contentRepository;
    }

    public List<ContentItemDto> findAll() {
        return contentRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(ContentItemDto::from)
            .toList();
    }

    public ContentItemDto findById(Long id) {
        return contentRepository.findById(id)
            .map(ContentItemDto::from)
            .orElseThrow(() -> new NoSuchElementException("Content item not found: " + id));
    }

    public List<ContentItemDto> search(String query, ContentType type, ContentStatus status, String genre) {
        String normalizedQuery = (query != null && query.isBlank()) ? null : query;
        String normalizedGenre = (genre != null && genre.isBlank()) ? null : genre;
        return contentRepository.search(normalizedQuery, type, status, normalizedGenre)
            .stream()
            .map(ContentItemDto::from)
            .toList();
    }

    @Transactional
    public ContentItemDto create(ContentItemDto dto, User creator) {
        ContentItem item = new ContentItem();
        dto.applyTo(item);
        item.setCreatedBy(creator);
        return ContentItemDto.from(contentRepository.save(item));
    }

    @Transactional
    public ContentItemDto update(Long id, ContentItemDto dto) {
        ContentItem item = contentRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Content item not found: " + id));
        dto.applyTo(item);
        return ContentItemDto.from(contentRepository.save(item));
    }

    @Transactional
    public void delete(Long id) {
        if (!contentRepository.existsById(id)) {
            throw new NoSuchElementException("Content item not found: " + id);
        }
        contentRepository.deleteById(id);
    }
}
