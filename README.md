# Barber AI Chatbot - POC

AI-gedreven agenda chatbot voor een kapperszaak. Klanten kunnen afspraken boeken via natuurlijke taal input.

## 🚀 Features

- **AI-powered NLP**: Groq AI (Llama3-70B) voor natuurlijke taal verwerking
- **Function Calling**: Spring AI functie integratie voor database operaties
- **Smart Scheduling**: Automatische beschikbaarheidscheck en alternatief suggesties
- **Business Rules**: Ma-Vr 9-18u, overlap preventie, barber werkschema's
- **RESTful API**: Clean API design met OpenAPI documentatie
- **H2 Database**: In-memory database met voorgevulde test data

## 📋 Vereisten

- Java 21
- Maven 3.8+
- Groq API Key (gratis op [groq.com](https://groq.com))

## 🛠️ Setup & Installatie

### 1. Clone/Download het project

```bash
cd barber-ai-chatbot
```

### 2. Configureer Groq API Key

Verkrijg een gratis API key op [https://console.groq.com/keys](https://console.groq.com/keys)

**Optie A: Environment Variable (aanbevolen)**
```bash
export GROQ_API_KEY=your-actual-groq-api-key-here
```

**Optie B: Direct in application.properties**
```properties
# src/main/resources/application.properties
spring.ai.openai.api-key=your-actual-groq-api-key-here
```

### 3. Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

De applicatie start op: `http://localhost:8080`

## 📚 Toegangspunten

| Service | URL | Beschrijving |
|---------|-----|--------------|
| **Chat API** | `POST http://localhost:8080/api/chat` | Hoofdendpoint voor chatbot |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` | Interactieve API documentatie |
| **H2 Console** | `http://localhost:8080/h2-console` | Database console (JDBC: `jdbc:h2:mem:kapperdb`) |
| **API Docs** | `http://localhost:8080/api-docs` | OpenAPI specificatie (JSON) |

### H2 Database Login
- **JDBC URL**: `jdbc:h2:mem:kapperdb`
- **Username**: `sa`
- **Password**: *(leeg)*

## 🧪 Testen met cURL

### 1. Greeting (test connectivity)
```bash
curl http://localhost:8080/api/chat/greeting
```

**Verwacht antwoord:**
```json
{
  "response": "Welcome to our barbershop! I can help you book an appointment...",
  "booked": false,
  "appointmentId": null
}
```

### 2. Afspraak boeken - Specifieke kapper
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Ik wil een afspraak met kapper John op woensdag om 14:00, 30 minuten"
  }'
```

**Verwacht**: AI checkt beschikbaarheid → John is BEZET op wo 14:00 → Alternatief aangeboden

### 3. Afspraak boeken - Any kapper
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Maakt niet uit welke kapper, vrijdag rond 10:00 voor 45 minuten"
  }'
```

**Verwacht**: AI vindt beschikbare kapper op vrijdag → Boekt (Alex werkt vrijdag)

### 4. Casual input - Natuurlijke taal
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Hey, kan ik morgen bij Marie terecht voor een knipbeurt?"
  }'
```

**Verwacht**: AI vraagt naar specifieke tijd (morgen is te vaag)

### 5. Succesvolle boeking scenario
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Boek een afspraak met Alex op donderdag 20 februari om 11:00, ik ben Lucas de Vries"
  }'
```

**Verwacht antwoord:**
```json
{
  "response": "Great! I've successfully booked your appointment with Alex on Thursday, February 20 at 11:00 for 30 minutes. Your appointment ID is 11.",
  "booked": true,
  "appointmentId": 11
}
```

### 6. Alle afspraken ophalen (admin endpoint)
```bash
curl http://localhost:8080/api/appointments
```

### 7. Afspraken van specifieke kapper
```bash
curl http://localhost:8080/api/appointments/barber/John
```

### 8. Afspraak annuleren
```bash
curl -X DELETE http://localhost:8080/api/appointments/1
```

## 🏗️ Projectstructuur

```
barber-ai-chatbot/
├── src/main/
│   ├── java/com/barber/chatbot/
│   │   ├── BarberChatbotApplication.java      # Main class
│   │   ├── entity/
│   │   │   ├── Appointment.java               # JPA Entity
│   │   │   └── AppointmentStatus.java         # Enum
│   │   ├── repository/
│   │   │   └── AppointmentRepository.java     # JPA Repository
│   │   ├── service/
│   │   │   ├── AppointmentService.java        # Business logic
│   │   │   └── ChatService.java               # AI integration
│   │   ├── function/
│   │   │   ├── AppointmentFunctions.java      # AI function calling
│   │   │   ├── CheckAvailabilityRequest.java
│   │   │   ├── AvailabilityResponse.java
│   │   │   ├── BookAppointmentRequest.java
│   │   │   └── BookingResponse.java
│   │   ├── controller/
│   │   │   ├── ChatController.java            # Chat API
│   │   │   └── AppointmentController.java     # Admin API
│   │   ├── dto/
│   │   │   ├── ChatRequest.java
│   │   │   ├── ChatResponse.java
│   │   │   └── AppointmentDTO.java
│   │   └── config/
│   │       └── OpenApiConfig.java             # Swagger config
│   └── resources/
│       ├── application.properties             # App config
│       └── data.sql                           # Initial data
└── pom.xml                                    # Maven dependencies
```

## 💼 Business Rules

### Werkschema's Kappers
- **John**: Maandag-Woensdag, 9:00-18:00
- **Marie**: Dinsdag-Donderdag, 10:00-17:00  
- **Alex**: Donderdag-Vrijdag, 9:00-18:00

### Beperkingen
- ✅ Alleen weekdagen (ma-vr)
- ✅ Werktijden: 9:00-18:00
- ✅ Minimale duur: 15 minuten
- ✅ Default duur: 30 minuten
- ✅ Geen overlappende afspraken
- ✅ Afspraak eindtijd moet voor 18:00 zijn

## 🧠 AI Function Calling Flow

1. **User input** → "Ik wil vrijdag om 14:00 bij Alex"
2. **AI parsing** → Extracteert: barber=Alex, date=2025-02-21T14:00:00, duration=30
3. **Function: checkAvailability** → Query database voor Alex op 21-2 om 14:00
4. **Response** → Available: true/false + alternatives
5. **AI beslissing**:
   - Als beschikbaar → Vraag klant naam → Call bookAppointment
   - Als niet beschikbaar → Suggereer alternatief (tijd/kapper)
6. **Function: bookAppointment** → Insert in database
7. **Confirmation** → "Geboekt! Afspraak ID: 123"

## 🗄️ Voorgevulde Data (data.sql)

De database start met 10 sample afspraken:

| ID | Kapper | Datum | Klant | Duur | Status |
|----|--------|-------|-------|------|--------|
| 1 | John | Wo 19-2 14:00 | Alice Johnson | 30 | BOOKED |
| 2 | John | Wo 19-2 10:30 | Bob Smith | 60 | BOOKED |
| 3 | John | Ma 17-2 15:00 | Charlie Brown | 45 | BOOKED |
| 4 | Marie | Di 18-2 11:00 | Diana Prince | 30 | BOOKED |
| 5 | Marie | Do 20-2 14:30 | Eva Green | 45 | BOOKED |
| 6 | Marie | Do 20-2 10:00 | Frank Castle | 30 | BOOKED |
| 7 | Alex | Do 20-2 09:00 | Grace Hopper | 30 | BOOKED |
| 8 | Alex | Vr 21-2 13:00 | Henry Ford | 60 | BOOKED |
| 9 | Alex | Vr 21-2 16:00 | Irene Adler | 30 | BOOKED |
| 10 | John | Ma 17-2 11:00 | Jack Sparrow | 30 | CANCELLED |

## 🔧 Troubleshooting

### Error: "Missing GROQ_API_KEY"
```bash
export GROQ_API_KEY=your-key-here
# Of zet direct in application.properties
```

### Error: "Port 8080 already in use"
```bash
# Verander port in application.properties
server.port=8081
```

### Error: "No available slots found"
AI kan geen vrije slots vinden binnen 7 dagen. Check data.sql of verhoog search window in `AppointmentService.findNextAvailableSlot()`.

### Database reset
Stop applicatie → Restart. H2 is in-memory dus reset automatisch.

## 🚀 Uitbreidingsmogelijkheden

### Vervang Groq door Fenstra AI
```properties
# application.properties
spring.ai.openai.base-url=https://api.fenstra.ai/v1
spring.ai.openai.api-key=${FENSTRA_API_KEY}
```

### Voeg Email Notifications toe
Implementeer `EmailService` in `AppointmentService.bookAppointment()`:
```java
@Autowired
private EmailService emailService;

// Na booking
emailService.sendConfirmation(appointment.getClientName(), 
                              appointment.getAppointmentDate());
```

### Persistent Database (PostgreSQL)
```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
```

```properties
# application.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/barberdb
spring.datasource.username=postgres
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
```

### Authenticatie toevoegen
Voeg Spring Security toe voor API protection:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

## 📖 API Response Voorbeelden

### Succesvolle Booking
```json
{
  "response": "Perfect! I've booked your appointment with Marie on Thursday, February 20 at 11:00 for 30 minutes. Appointment ID: 12. See you then!",
  "booked": true,
  "appointmentId": 12
}
```

### Niet Beschikbaar - Alternatief
```json
{
  "response": "I'm sorry, John is not available on Wednesday at 14:00. However, he has an opening at 16:00 on Wednesday, or I can book you with Alex at 14:00 on Thursday. Which would you prefer?",
  "booked": false,
  "appointmentId": null
}
```

### Missende Informatie
```json
{
  "response": "I'd be happy to book an appointment for you! To complete the booking, I'll need your full name. Could you please provide that?",
  "booked": false,
  "appointmentId": null
}
```

## 👨‍💻 Contact

Voor vragen of support: info@barbershop.nl

---
