# Fish Finder ? Montgomery County, PA
Full-stack Java Spring Boot + React + Mapbox web application providing live USGS stream telemetry, NWS weather forecasts, PFBC trout stocking parking/access pins, Google Maps directions, and a Gemini AI angling assistant.

**Team:** Anton Ruigrok ? Matt Ranieri ? Shaharia Nion (CIS 111B)

## Documentation
- Generated Javadoc HTML pages are located in docs/javadoc/index.html.

## Prerequisites
- Java JDK 25 or 26 + IntelliJ IDEA
- Node.js (LTS) & npm
- Mapbox Public Access Token (VITE_MAPBOX_TOKEN)
- Google Gemini API Key (GEMINI_API_KEY)

## Local Setup & Quick Start
1. **Backend (localhost:8080):**
   - Open ackend/ in IntelliJ IDEA.
   - Go to **Run -> Edit Configurations -> FishFinderApplication -> Environment variables** and add GEMINI_API_KEY=<your_key>.
   - Run FishFinderApplication.java and wait for Tomcat started on port 8080.
2. **Frontend (localhost:5173):**
   - Copy rontend/.env.example to rontend/.env and paste your VITE_MAPBOX_TOKEN.
   - Inside rontend/, run 
pm install then 
pm run dev.
   - Open http://localhost:5173 in your browser.
