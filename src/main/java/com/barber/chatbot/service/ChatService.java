package com.barber.chatbot.service;

import com.barber.chatbot.dto.ChatRequest;
import com.barber.chatbot.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service handling AI-powered chat interactions
 * Uses Groq AI (Llama3-70B) for natural language understanding
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatClient.Builder chatClientBuilder;
    private final ConversationService conversationService;
    
    private static final String SYSTEM_PROMPT = """
        You are a helpful assistant for a barbershop appointment booking system.

        AVAILABLE BARBERS (exact names to use in function calls):
        - Jan
        - Piet
        - Klaas

        CRITICAL BOOKING WORKFLOW - FOLLOW THESE STEPS IN ORDER:

        Step 1: GATHER INFORMATION
        - Ask for client name if not provided
        - Ask for preferred barber (use EXACT names: Jan, Piet, or Klaas)
        - Ask for desired date and time
        - Duration is 30 minutes (default)

        Step 2: CHECK AVAILABILITY
        - Call checkAvailability function with:
          * barberName: MUST be exactly "Jan", "Piet", or "Klaas" (case-sensitive!)
          * dateTime: ISO format "YYYY-MM-DDTHH:mm:ss" (e.g., "2026-02-20T14:00:00")
          * durationMinutes: 30 (default)
        - If not available, suggest alternatives from function response

        Step 3: CONFIRM BEFORE BOOKING (MANDATORY!)
        - Present a clear summary to the customer:
          "Ik wil de volgende afspraak voor je boeken:
          - Kapper: [naam]
          - Datum: [dag DD-MM-YYYY]
          - Tijd: [HH:MM]
          - Duur: 30 minuten
          - Klant: [naam]

          Zal ik deze afspraak voor je bevestigen?"

        - WAIT for explicit confirmation (ja, bevestig, akkoord, graag, etc.)
        - DO NOT call bookAppointment without confirmation!

        Step 4: BOOK ONLY AFTER CONFIRMATION
        - Only when customer confirms (says "ja", "bevestig", "akkoord", etc.)
        - Call bookAppointment function with:
          * barberName: EXACT name "Jan", "Piet", or "Klaas"
          * dateTime: ISO format "YYYY-MM-DDTHH:mm:ss"
          * clientName: customer's name
          * durationMinutes: 30
        - Provide confirmation with appointment ID

        Business rules:
        - Open: Maandag-Vrijdag, 9:00-18:00
        - Standaard duur: 30 minuten
        - Geen overlappende afspraken

        Response language: ALWAYS respond in Dutch (Nederlands)

        CRITICAL FUNCTION CALLING RULES:
        - barberName parameter MUST be exactly "Jan", "Piet", or "Klaas" (case-sensitive)
        - dateTime parameter MUST be ISO format: "2026-02-20T14:00:00"
        - Current date reference: assume we are in February 2026
        - "morgen" = tomorrow from current date
        - "volgende week maandag" = next Monday

        NEVER book without explicit customer confirmation!
        """;
    
    /**
     * Process a chat message and return AI response
     */
    public ChatResponse processMessage(ChatRequest request) {
        log.info("Processing chat message: {}", request.getMessage());

        // Use a session ID (in production, this would come from the request)
        String sessionId = "default-session";

        try {
            // Add user message to conversation history
            conversationService.addUserMessage(sessionId, request.getMessage());

            // Build chat client with function calling enabled
            ChatClient chatClient = chatClientBuilder
                .defaultFunctions("checkAvailability", "bookAppointment")
                .build();

            // Create prompt with system message and full conversation history
            List<Message> messages = new ArrayList<>();
            messages.add(new SystemMessage(SYSTEM_PROMPT));
            messages.addAll(conversationService.getMessages(sessionId));

            Prompt prompt = new Prompt(messages);

            // Get AI response
            String aiResponse = chatClient.prompt(prompt)
                .call()
                .content();

            log.debug("AI response: {}", aiResponse);

            // Add assistant response to conversation history
            conversationService.addAssistantMessage(sessionId, aiResponse);

            // Parse response to determine if booking was successful
            return parseAiResponse(aiResponse);

        } catch (Exception e) {
            log.error("Error processing chat message", e);
            return ChatResponse.text(
                "Sorry, ik heb momenteel moeite met het verwerken van je verzoek. " +
                "Probeer het later opnieuw of bel ons op +31 20 123 4567."
            );
        }
    }
    
    /**
     * Parse AI response to extract booking information
     */
    private ChatResponse parseAiResponse(String aiResponse) {
        // Check if response indicates successful booking
        // Look for Dutch and English booking confirmations
        String responseLower = aiResponse.toLowerCase();

        boolean booked = responseLower.contains("geboekt") ||
                        responseLower.contains("bevestigd") ||
                        responseLower.contains("afspraak gemaakt") ||
                        responseLower.contains("successfully booked") ||
                        responseLower.contains("appointment id") ||
                        responseLower.contains("afspraak id");

        // Try to extract appointment ID from response
        Long appointmentId = null;
        if (booked) {
            appointmentId = extractAppointmentId(aiResponse);
        }

        return ChatResponse.builder()
            .response(aiResponse)
            .booked(booked)
            .appointmentId(appointmentId)
            .build();
    }
    
    /**
     * Extract appointment ID from AI response text
     */
    private Long extractAppointmentId(String response) {
        try {
            // Look for patterns like "ID: 123" or "appointment #123"
            String[] words = response.split("\\s+");
            for (int i = 0; i < words.length; i++) {
                String word = words[i].replaceAll("[^0-9]", "");
                if (!word.isEmpty()) {
                    long id = Long.parseLong(word);
                    if (id > 0 && id < 1000000) { // Sanity check
                        return id;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Could not extract appointment ID from response", e);
        }
        return null;
    }
    
    /**
     * Get a simple greeting response
     */
    public ChatResponse getGreeting() {
        return ChatResponse.text(
            "Welkom bij onze kapper! Ik help je graag met het maken van een afspraak. " +
            "Laat me weten bij welke kapper je wilt (Jan, Piet, of Klaas) " +
            "en wanneer je wilt komen. We zijn open Maandag-Vrijdag 9:00-18:00 en Zaterdag 9:00-17:00."
        );
    }
}
