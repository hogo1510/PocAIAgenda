# Kapper AI Chatbot - Frontend

Deze frontend applicatie biedt een gebruiksvriendelijke interface voor de AI-gestuurde kapperszaak afspraak chatbot.

## Features

- 💬 **AI Chatbot Interface** - Natuurlijke gesprekken voor het maken van afspraken
- 📅 **Afspraken Overzicht** - Bekijk alle aankomende afspraken in real-time
- 🎨 **Modern Design** - Responsive en gebruiksvriendelijk ontwerp
- ⚡ **Real-time Updates** - Automatische verversing van afspraken
- 📱 **Responsive** - Werkt op desktop, tablet en mobiel

## Hoe te gebruiken

### Stap 1: Start de Backend
Zorg ervoor dat de Spring Boot backend draait op `http://localhost:8080`

### Stap 2: Open de Frontend
Open `index.html` in je webbrowser:

**Optie A - Direct in browser:**
- Dubbelklik op `index.html`
- Of sleep het bestand naar je browser

**Optie B - Met een lokale server (aanbevolen):**

**Python 3:**
```bash
cd frontend
python -m http.server 3000
```
Ga dan naar: `http://localhost:3000`

**PHP:**
```bash
cd frontend
php -S localhost:3000
```

**Node.js (als geïnstalleerd):**
```bash
cd frontend
npx http-server -p 3000
```

## Gebruik van de Chatbot

### Voorbeelden van wat je kunt vragen:

**Afspraak maken:**
- "Ik wil een afspraak maken voor morgen om 14:00 bij Jan"
- "Boek een knipbeurt voor vrijdag om 10:00"
- "Plan een afspraak voor 25-02-2026 om 15:30"

**Afspraken bekijken:**
- "Toon mijn afspraken"
- "Wat zijn de afspraken voor Jan vandaag?"
- "Welke tijden zijn beschikbaar morgen?"

**Afspraken annuleren:**
- "Annuleer de afspraak van morgen om 14:00"
- "Verwijder afspraak nummer 5"

## Technische Details

### Architectuur
- **Pure HTML/CSS/JavaScript** - Geen framework vereist
- **Vanilla JavaScript** - Geen dependencies
- **RESTful API** - Communiceert met Spring Boot backend
- **Responsive Design** - CSS Grid en Flexbox

### API Endpoints Gebruikt
- `POST /api/chat` - Verstuur berichten naar de chatbot
- `GET /api/appointments` - Haal alle afspraken op
- `GET /api/appointments/barber/{name}` - Haal afspraken per kapper op
- `GET /api/appointments/date/{date}` - Haal afspraken per datum op

### Browser Compatibiliteit
- Chrome/Edge (aanbevolen)
- Firefox
- Safari
- Opera

**Minimale versies:**
- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## Configuratie

De API URL kan aangepast worden in `app.js`:

```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

Als je backend op een andere poort draait, pas dit dan aan.

## Probleemoplossing

### "Failed to fetch" error
- Controleer of de backend draait op `http://localhost:8080`
- Controleer de browser console voor CORS errors
- Zorg dat de CorsConfig in de backend correct is ingesteld

### Afspraken laden niet
- Open de browser developer tools (F12)
- Controleer de Network tab voor API calls
- Verifieer dat de API endpoints correct zijn

### Chatbot reageert niet
- Controleer of de Groq API key correct is ingesteld in `application.properties`
- Bekijk de backend logs voor errors
- Test de `/api/chat` endpoint met Postman of curl

## Aanpassingen

### Kleuren aanpassen
Bewerk de CSS variabelen in `styles.css`:

```css
:root {
    --primary-color: #2563eb;
    --primary-hover: #1d4ed8;
    /* ... meer kleuren */
}
```

### Openingstijden wijzigen
Bewerk de informatie sectie in `index.html`:

```html
<div class="info-card">
    <p><strong>Openingstijden:</strong></p>
    <p>Ma-Vr: 09:00 - 18:00</p>
    <!-- Pas aan naar wens -->
</div>
```

## Licentie

Dit is een demo/POC project voor educatieve doeleinden.
