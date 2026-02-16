package com.barber.chatbot.controller;

import com.barber.chatbot.dto.ChatRequest;
import com.barber.chatbot.dto.ChatResponse;
import com.barber.chatbot.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for AI-powered chat interactions
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chat", description = "AI-powered chatbot for appointment booking")
public class ChatController {
    
    private final ChatService chatService;
    
    /**
     * Process a chat message from the user
     */
    @PostMapping
    @Operation(
        summary = "Send a chat message",
        description = "Send a natural language message to book an appointment. " +
                     "The AI will parse your request, check availability, and book if possible.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Message processed successfully",
                content = @Content(schema = @Schema(implementation = ChatResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request")
        }
    )
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("Received chat request: {}", request.getMessage());
        
        ChatResponse response = chatService.processMessage(request);
        
        log.info("Returning response - booked: {}, appointmentId: {}", 
                 response.isBooked(), response.getAppointmentId());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get a greeting message
     */
    @GetMapping("/greeting")
    @Operation(
        summary = "Get greeting message",
        description = "Get a welcome message from the chatbot"
    )
    public ResponseEntity<ChatResponse> getGreeting() {
        return ResponseEntity.ok(chatService.getGreeting());
    }
}
