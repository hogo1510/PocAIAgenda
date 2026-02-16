#!/bin/bash

# Barber AI Chatbot - Test Script
# Voer verschillende test scenarios uit tegen de chatbot API

BASE_URL="http://localhost:8080"
CYAN='\033[0;36m'
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${CYAN}=== Barber AI Chatbot Test Script ===${NC}\n"

# Check if server is running
echo -e "${CYAN}[1/8] Checking server connectivity...${NC}"
if curl -s --fail "${BASE_URL}/api/chat/greeting" > /dev/null; then
    echo -e "${GREEN}✓ Server is running${NC}\n"
else
    echo -e "${RED}✗ Server is not running. Start with: mvn spring-boot:run${NC}"
    exit 1
fi

# Test 1: Greeting
echo -e "${CYAN}[2/8] Test: Greeting message${NC}"
curl -s -X GET "${BASE_URL}/api/chat/greeting" | jq '.'
echo -e "\n"

# Test 2: Specific barber - Available slot
echo -e "${CYAN}[3/8] Test: Book with Marie on Tuesday (should be available)${NC}"
curl -s -X POST "${BASE_URL}/api/chat" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "I want an appointment with Marie on Tuesday February 18 at 15:00, I am John Doe"
  }' | jq '.'
echo -e "\n"

# Test 3: Specific barber - Busy slot
echo -e "${CYAN}[4/8] Test: Book with John on Wednesday 14:00 (BUSY - should suggest alternative)${NC}"
curl -s -X POST "${BASE_URL}/api/chat" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "I would like to book John on Wednesday at 14:00"
  }' | jq '.'
echo -e "\n"

# Test 4: Any barber
echo -e "${CYAN}[5/8] Test: Any barber on Thursday at 15:00${NC}"
curl -s -X POST "${BASE_URL}/api/chat" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Any barber is fine, Thursday around 15:00 for 45 minutes please"
  }' | jq '.'
echo -e "\n"

# Test 5: Casual Dutch input
echo -e "${CYAN}[6/8] Test: Casual Dutch language input${NC}"
curl -s -X POST "${BASE_URL}/api/chat" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Hoi, kan ik vrijdag bij Alex terecht om 10:00?"
  }' | jq '.'
echo -e "\n"

# Test 6: Get all appointments (admin endpoint)
echo -e "${CYAN}[7/8] Test: Get all appointments (admin)${NC}"
curl -s -X GET "${BASE_URL}/api/appointments" | jq '. | length as $total | "Total appointments: \($total)"'
echo -e "\n"

# Test 7: Get John's appointments
echo -e "${CYAN}[8/8] Test: Get John's appointments${NC}"
curl -s -X GET "${BASE_URL}/api/appointments/barber/John" | jq '.'
echo -e "\n"

echo -e "${GREEN}=== All tests completed ===${NC}"
echo -e "\n${CYAN}Additional endpoints to try:${NC}"
echo -e "  • Swagger UI: ${BASE_URL}/swagger-ui.html"
echo -e "  • H2 Console: ${BASE_URL}/h2-console"
echo -e "  • API Docs:   ${BASE_URL}/api-docs"
