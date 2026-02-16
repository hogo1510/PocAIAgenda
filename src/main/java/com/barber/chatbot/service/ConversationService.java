package com.barber.chatbot.service;

import lombok.Data;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service to manage conversation history for chat sessions
 */
@Service
public class ConversationService {

    private final Map<String, ConversationSession> sessions = new ConcurrentHashMap<>();
    private static final int MAX_HISTORY = 10; // Keep last 10 messages

    /**
     * Get or create a conversation session
     */
    public ConversationSession getOrCreateSession(String sessionId) {
        return sessions.computeIfAbsent(sessionId, k -> new ConversationSession());
    }

    /**
     * Add a user message to the conversation history
     */
    public void addUserMessage(String sessionId, String message) {
        ConversationSession session = getOrCreateSession(sessionId);
        session.addMessage(new UserMessage(message));
        trimHistory(session);
    }

    /**
     * Add an assistant message to the conversation history
     */
    public void addAssistantMessage(String sessionId, String message) {
        ConversationSession session = getOrCreateSession(sessionId);
        session.addMessage(new AssistantMessage(message));
        trimHistory(session);
    }

    /**
     * Get all messages in the conversation
     */
    public List<Message> getMessages(String sessionId) {
        return getOrCreateSession(sessionId).getMessages();
    }

    /**
     * Clear conversation history
     */
    public void clearSession(String sessionId) {
        sessions.remove(sessionId);
    }

    /**
     * Trim conversation history to max size
     */
    private void trimHistory(ConversationSession session) {
        List<Message> messages = session.getMessages();
        if (messages.size() > MAX_HISTORY) {
            // Keep only the most recent messages
            List<Message> trimmed = new ArrayList<>(
                messages.subList(messages.size() - MAX_HISTORY, messages.size())
            );
            session.setMessages(trimmed);
        }
    }

    /**
     * Conversation session data
     */
    @Data
    public static class ConversationSession {
        private List<Message> messages = new ArrayList<>();
        private Map<String, Object> context = new HashMap<>();

        public void addMessage(Message message) {
            messages.add(message);
        }
    }
}
