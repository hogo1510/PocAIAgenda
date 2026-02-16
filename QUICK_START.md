# 🚀 Quick Start Guide

Krijg de Barber AI Chatbot binnen 2 minuten werkend!

## Stap 1: API Key

Haal een gratis Groq API key op: [https://console.groq.com/keys](https://console.groq.com/keys)

## Stap 2: Configureer

```bash
export GROQ_API_KEY=gsk_your_actual_key_here
```

## Stap 3: Start

```bash
mvn spring-boot:run
```

Wacht tot je ziet: `Started BarberChatbotApplication in X seconds`

## Stap 4: Test

Open je browser:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **H2 Console**: http://localhost:8080/h2-console (JDBC: `jdbc:h2:mem:kapperdb`, user: `sa`, password: leeg)

Of gebruik cURL:

```bash
# Test connectivity
curl http://localhost:8080/api/chat/greeting

# Book appointment
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "I want to book Alex on Friday at 11:00, I am Lucas de Vries"
  }'
```

## Stap 5: Test Script (optioneel)

```bash
./test-api.sh
```

## 🎯 Klaar!

Bekijk [README.md](README.md) voor:
- Volledige API documentatie
- Meer test voorbeelden
- Business rules
- Uitbreidingsmogelijkheden

## ⚠️ Troubleshooting

### "Connection refused"
Server is niet gestart. Check console output voor errors.

### "Invalid API key"
```bash
# Check je key
echo $GROQ_API_KEY

# Of zet direct in application.properties
spring.ai.openai.api-key=your-key-here
```

### "Port 8080 in use"
```bash
# Check welk proces port 8080 gebruikt
lsof -i :8080

# Of verander port in application.properties
server.port=8081
```

## 📚 Meer Info

- **Swagger**: Interactieve API tester op `/swagger-ui.html`
- **H2 Console**: Live database viewer op `/h2-console`
- **Logs**: Check console voor AI function calls en database queries

**Veel plezier met de chatbot! 💈**
