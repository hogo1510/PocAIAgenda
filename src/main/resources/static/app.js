// API Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// DOM Elements
const chatMessages = document.getElementById('chatMessages');
const userInput = document.getElementById('userInput');
const sendButton = document.getElementById('sendButton');
const typingIndicator = document.getElementById('typingIndicator');
const appointmentsList = document.getElementById('appointmentsList');
const refreshButton = document.getElementById('refreshButton');

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    setupEventListeners();
    loadAppointments();

    // Auto-resize textarea
    userInput.addEventListener('input', () => {
        userInput.style.height = 'auto';
        userInput.style.height = userInput.scrollHeight + 'px';
    });
});

// Event Listeners
function setupEventListeners() {
    sendButton.addEventListener('click', sendMessage);

    userInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    });

    refreshButton.addEventListener('click', loadAppointments);
}

// Send Message to Chatbot
async function sendMessage() {
    const message = userInput.value.trim();

    if (!message) return;

    // Add user message to chat
    addMessage(message, 'user');

    // Clear input
    userInput.value = '';
    userInput.style.height = 'auto';

    // Disable input while processing
    setInputEnabled(false);
    showTypingIndicator();

    try {
        const response = await fetch(`${API_BASE_URL}/chat`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ message }),
        });

        if (!response.ok) {
            throw new Error('Network response was not ok');
        }

        const data = await response.json();

        // Add bot response to chat
        hideTypingIndicator();
        addMessage(data.response, 'bot');

        // Refresh appointments if the response suggests an action was taken
        if (isAppointmentAction(data.response)) {
            setTimeout(loadAppointments, 500);
        }

    } catch (error) {
        console.error('Error:', error);
        hideTypingIndicator();
        addMessage('Sorry, er is een fout opgetreden. Probeer het later opnieuw.', 'bot');
    } finally {
        setInputEnabled(true);
        userInput.focus();
    }
}

// Add Message to Chat
function addMessage(text, sender) {
    const messageDiv = document.createElement('div');
    messageDiv.className = `message ${sender}-message`;

    const avatar = document.createElement('div');
    avatar.className = 'message-avatar';
    avatar.textContent = sender === 'bot' ? '🤖' : '👤';

    const content = document.createElement('div');
    content.className = 'message-content';

    // Convert newlines to paragraphs
    const paragraphs = text.split('\n').filter(p => p.trim());
    paragraphs.forEach(paragraph => {
        const p = document.createElement('p');
        p.textContent = paragraph;
        content.appendChild(p);
    });

    messageDiv.appendChild(avatar);
    messageDiv.appendChild(content);
    chatMessages.appendChild(messageDiv);

    // Scroll to bottom
    chatMessages.scrollTop = chatMessages.scrollHeight;
}

// Check if response indicates an appointment action
function isAppointmentAction(response) {
    const keywords = ['geboekt', 'afspraak', 'bevestigd', 'geannuleerd', 'verwijderd', 'gemaakt'];
    return keywords.some(keyword => response.toLowerCase().includes(keyword));
}

// Show/Hide Typing Indicator
function showTypingIndicator() {
    typingIndicator.style.display = 'flex';
}

function hideTypingIndicator() {
    typingIndicator.style.display = 'none';
}

// Enable/Disable Input
function setInputEnabled(enabled) {
    userInput.disabled = !enabled;
    sendButton.disabled = !enabled;
}

// Load Appointments
async function loadAppointments() {
    try {
        const response = await fetch(`${API_BASE_URL}/appointments`);

        if (!response.ok) {
            throw new Error('Failed to load appointments');
        }

        const appointments = await response.json();
        displayAppointments(appointments);

    } catch (error) {
        console.error('Error loading appointments:', error);
        appointmentsList.innerHTML = '<p class="no-appointments">Kon afspraken niet laden</p>';
    }
}

// Display Appointments
function displayAppointments(appointments) {
    if (!appointments || appointments.length === 0) {
        appointmentsList.innerHTML = '<p class="no-appointments">Geen afspraken gevonden</p>';
        return;
    }

    // Sort appointments by date (newest first)
    appointments.sort((a, b) => new Date(b.appointmentDate) - new Date(a.appointmentDate));

    // Filter only booked appointments for display
    const bookedAppointments = appointments.filter(apt => apt.status === 'BOOKED');

    if (bookedAppointments.length === 0) {
        appointmentsList.innerHTML = '<p class="no-appointments">Geen actieve afspraken</p>';
        return;
    }

    appointmentsList.innerHTML = '';

    bookedAppointments.forEach(appointment => {
        const card = createAppointmentCard(appointment);
        appointmentsList.appendChild(card);
    });
}

// Create Appointment Card
function createAppointmentCard(appointment) {
    const card = document.createElement('div');
    card.className = 'appointment-card';

    const header = document.createElement('div');
    header.className = 'appointment-header';

    const barber = document.createElement('div');
    barber.className = 'appointment-barber';
    barber.textContent = appointment.barberName;

    const status = document.createElement('div');
    status.className = `appointment-status status-${appointment.status.toLowerCase()}`;
    status.textContent = getStatusText(appointment.status);

    header.appendChild(barber);
    header.appendChild(status);

    const time = document.createElement('div');
    time.className = 'appointment-time';
    time.textContent = formatDateTime(appointment.appointmentDate);

    const client = document.createElement('div');
    client.className = 'appointment-client';
    client.textContent = `Klant: ${appointment.clientName}`;

    const duration = document.createElement('div');
    duration.className = 'appointment-time';
    duration.textContent = `Duur: ${appointment.durationMinutes} minuten`;

    card.appendChild(header);
    card.appendChild(time);
    card.appendChild(client);
    card.appendChild(duration);

    return card;
}

// Format DateTime
function formatDateTime(dateTimeString) {
    const date = new Date(dateTimeString);
    const options = {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    };
    return date.toLocaleDateString('nl-NL', options);
}

// Get Status Text
function getStatusText(status) {
    const statusMap = {
        'BOOKED': 'Geboekt',
        'COMPLETED': 'Voltooid',
        'CANCELLED': 'Geannuleerd',
        'NO_SHOW': 'Niet verschenen'
    };
    return statusMap[status] || status;
}

// API Helper Functions
async function getAppointmentsByBarber(barberName) {
    try {
        const response = await fetch(`${API_BASE_URL}/appointments/barber/${barberName}`);
        if (!response.ok) throw new Error('Failed to fetch appointments');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}

async function getAppointmentsByDate(date) {
    try {
        const response = await fetch(`${API_BASE_URL}/appointments/date/${date}`);
        if (!response.ok) throw new Error('Failed to fetch appointments');
        return await response.json();
    } catch (error) {
        console.error('Error:', error);
        return [];
    }
}
