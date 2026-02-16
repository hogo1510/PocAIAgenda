package com.barber.chatbot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Basic integration test to verify application context loads successfully
 */
@SpringBootTest
class BarberChatbotApplicationTests {
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Test
    void contextLoads() {
        // Verify application context loads
        assertThat(applicationContext).isNotNull();
    }
    
    @Test
    void verifyBeansAreLoaded() {
        // Verify key beans are present
        assertThat(applicationContext.containsBean("appointmentService")).isTrue();
        assertThat(applicationContext.containsBean("chatService")).isTrue();
        assertThat(applicationContext.containsBean("appointmentRepository")).isTrue();
    }
}
