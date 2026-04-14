package com.hiresense.controller;

import com.hiresense.dto.Dtos;
import com.hiresense.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    /**
     * POST /api/chat/send
     * Send a message to the AI assistant and get a reply.
     * Body: { sessionId, message, resumeId (optional) }
     */
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody Dtos.ChatRequest request) {
        try {
            if (request.getMessage() == null || request.getMessage().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(new Dtos.ApiError("Message cannot be empty.", "", 400));
            }
            if (request.getSessionId() == null || request.getSessionId().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(new Dtos.ApiError("Session ID is required.", "", 400));
            }
            Dtos.ChatResponse response = chatService.sendMessage(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Chat error: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(new Dtos.ApiError("AI assistant unavailable. Try again.", e.getMessage(), 500));
        }
    }

    /**
     * GET /api/chat/history/{sessionId}
     * Fetch all messages for a chat session.
     */
    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<Dtos.ChatResponse>> getHistory(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatService.getHistory(sessionId));
    }

    /**
     * DELETE /api/chat/clear/{sessionId}
     * Clear chat history for a session.
     */
    @DeleteMapping("/clear/{sessionId}")
    public ResponseEntity<Void> clearSession(@PathVariable String sessionId) {
        chatService.clearSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
