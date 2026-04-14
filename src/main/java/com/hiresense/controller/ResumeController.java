package com.hiresense.controller;

import com.hiresense.dto.Dtos;
import com.hiresense.service.ResumeAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ResumeController {

    private final ResumeAnalysisService analysisService;

    /**
     * POST /api/resume/upload
     * Upload and analyze a resume file.
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadAndAnalyze(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Resume upload received: {}", file.getOriginalFilename());
            Dtos.ResumeAnalysisResponse result = analysisService.analyzeResume(file);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new Dtos.ApiError(e.getMessage(), "", 400));
        } catch (Exception e) {
            log.error("Resume analysis failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(new Dtos.ApiError("Analysis failed. Please try again.", e.getMessage(), 500));
        }
    }

    /**
     * GET /api/resume/{id}
     * Fetch existing analysis result by resume ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getAnalysis(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(analysisService.getAnalysis(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
