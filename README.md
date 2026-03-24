## Step 1: Start the Services
```bash
# Navigate to the docker directory
cd bird-management-system/docker

# Start everything with Docker Compose
docker-compose up -d

# Wait for services to be ready (about 30 seconds)
docker-compose logs -f bird-service
# Press Ctrl+C when you see "Started BirdServiceApplication"
```

The REST API is now running at `http://localhost:8080`

## Step 2: Test the API

**Add your first bird:**
```bash
curl -X POST http://localhost:8080/api/birds \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Blue Jay",
    "color": "Blue",
    "weight": 85,
    "height": 30
  }'
```

**See all birds:**
```bash
curl http://localhost:8080/api/birds
```

**Record a sighting:**
```bash
curl -X POST http://localhost:8080/api/sightings \
  -H "Content-Type: application/json" \
  -d '{
    "birdId": 1,
    "location": "Central Park",
    "dateTime": "2026-02-14T10:30:00"
  }'
```

**View all sightings:**
```bash
curl http://localhost:8080/api/sightings
```

## Step 3: Try the Interactive API Docs

Open in your browser:
```
http://localhost:8080/swagger-ui.html
```

You can now:
- See all available endpoints
- Try API calls directly from the browser
- View request/response examples

## Step 4: Install Eclipse Plugin

1. **Build the plugin:**
   ```bash
   cd bird-eclipse-plugins
   mvn clean verify
   ```

2. **In Eclipse IDE:**
   - Go to `Help > Install New Software`
   - Click `Add > Local`
   - Browse to `bird-eclipse-plugin/target/repository`
   - Select "Bird Management Plugin"
   - Click `Next` and complete installation
   - Restart Eclipse

3. **Use the plugin:**
   - Look for "Bird Management" in the top menu
   - Try "Add Bird" to add a new bird
   - Try "Show All Birds" to see the table view

