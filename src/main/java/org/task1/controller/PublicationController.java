package org.task1.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.task1.dto.CreatePublicationRequest;
import org.task1.dto.PublicationResponse;
import org.task1.dto.SearchRequest;
import org.task1.service.PublicationService;

import java.util.List;

@RestController
@RequestMapping("/api/publications")
@RequiredArgsConstructor
public class PublicationController {
    private final PublicationService publicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PublicationResponse create(
            @Valid @RequestBody CreatePublicationRequest request,
            Authentication authentication
    ) {
        return publicationService.create(request, authentication);
    }

    @GetMapping
    public List<PublicationResponse> getAll() {
        return publicationService.getAll();
    }

    @GetMapping("/search")
    public List<PublicationResponse> search(@Valid @RequestBody SearchRequest request) {
        return publicationService.search(request);
    }
}
