package org.task1.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.task1.dto.CreatePublicationRequest;
import org.task1.dto.PublicationResponse;
import org.task1.dto.SearchRequest;
import org.task1.entity.Publication;
import org.task1.entity.User;
import org.task1.repository.PublicationRepository;
import org.task1.repository.UserRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublicationService {
    private final PublicationRepository publicationRepository;
    private final UserRepository userRepository;

    @Transactional
    public PublicationResponse create(
            CreatePublicationRequest request,
            Authentication authentication
    ) {
        String username = authentication.getName();
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        Publication publication = new Publication();
        publication.setTitle(request.getTitle());
        publication.setContent(request.getContent());
        publication.setAuthor(author);

        publication = publicationRepository.save(publication);

        return toResponse(publication);
    }

    public List<PublicationResponse> getAll() {
        return publicationRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<PublicationResponse> search(SearchRequest request) {
        return publicationRepository.searchByText(request.getQ().trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private PublicationResponse toResponse(Publication p) {
        return new PublicationResponse(
                p.getId(),
                p.getTitle(),
                p.getContent(),
                p.getAuthor().getUsername()
        );
    }
}
