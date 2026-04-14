package com.hiresense.controller;

import com.hiresense.dto.Dtos;
import com.hiresense.service.SuggestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suggestions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class SuggestionController {

    private final SuggestionService suggestionService;

    /**
     * POST /api/suggestions/generate/{resumeId}
     * Calls Groq AI to generate new suggestions and saves to DB.
     */
    @PostMapping("/generate/{resumeId}")
    public ResponseEntity<?> generateSuggestions(@PathVariable Long resumeId) {
        try {
            List<Dtos.SuggestionResponse> suggestions = suggestionService.generateSuggestions(resumeId);
            return ResponseEntity.ok(suggestions);
        } catch (Exception e) {
            log.error("Suggestion generation failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(new Dtos.ApiError("Failed to generate suggestions.", e.getMessage(), 500));
        }
    }

    /**
     * GET /api/suggestions/{resumeId}
     * Fetch saved suggestions for a resume.
     */
    @GetMapping("/{resumeId}")
    public ResponseEntity<List<Dtos.SuggestionResponse>> getSuggestions(@PathVariable Long resumeId) {
        return ResponseEntity.ok(suggestionService.getSuggestions(resumeId));
    }

    /**
     * PATCH /api/suggestions/{id}/resolve
     * Mark a suggestion as resolved/done.
     */
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<?> resolve(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(suggestionService.resolveSuggestion(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
