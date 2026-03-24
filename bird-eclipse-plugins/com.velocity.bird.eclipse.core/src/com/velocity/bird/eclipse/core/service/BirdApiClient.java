package com.velocity.bird.eclipse.core.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.velocity.bird.eclipse.core.model.Bird;
import com.velocity.bird.eclipse.core.model.Sighting;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class BirdApiClient {

    private static final String BASE_URL = "http://localhost:8080/api";

    private static volatile BirdApiClient instance;

    private final Gson gson;

    private BirdApiClient() {
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                    new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .registerTypeAdapter(LocalDateTime.class,
                (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                    LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME))
            .create();
    }

    public static BirdApiClient getInstance() {
        if (instance == null) {
            synchronized (BirdApiClient.class) {
                if (instance == null) {
                    instance = new BirdApiClient();
                }
            }
        }
        return instance;
    }

    /**
     * Retrieves all birds from the REST service.
     *
     * @return list of birds; never {@code null}
     * @throws Exception if the HTTP request fails
     */
    public List<Bird> getAllBirds() throws Exception {
        String response = sendGetRequest("/birds");
        Bird[] birds = gson.fromJson(response, Bird[].class);
        return birds != null ? Arrays.asList(birds) : new ArrayList<>();
    }

    /**
     * Retrieves a single bird by its ID.
     *
     * @param id the bird ID
     * @return the matching {@code Bird}
     * @throws Exception if the HTTP request fails or the bird is not found
     */
    public Bird getBirdById(Long id) throws Exception {
        String response = sendGetRequest("/birds/" + id);
        return gson.fromJson(response, Bird.class);
    }

    /**
     * Creates a new bird.
     *
     * @param bird the bird to create (ID must be {@code null})
     * @return the created bird with its assigned ID
     * @throws Exception if the HTTP request fails
     */
    public Bird createBird(Bird bird) throws Exception {
        String response = sendPostRequest("/birds", gson.toJson(bird));
        return gson.fromJson(response, Bird.class);
    }

    /**
     * Updates an existing bird.
     *
     * @param id   the ID of the bird to update
     * @param bird the updated bird data
     * @return the updated bird
     * @throws Exception if the HTTP request fails
     */
    public Bird updateBird(Long id, Bird bird) throws Exception {
        String response = sendPutRequest("/birds/" + id, gson.toJson(bird));
        return gson.fromJson(response, Bird.class);
    }

    /**
     * Deletes a bird by its ID.
     *
     * @param id the ID of the bird to delete
     * @throws Exception if the HTTP request fails
     */
    public void deleteBird(Long id) throws Exception {
        sendDeleteRequest("/birds/" + id);
    }

    /**
     * Retrieves all sightings from the REST service.
     *
     * @return list of sightings; never {@code null}
     * @throws Exception if the HTTP request fails
     */
    public List<Sighting> getAllSightings() throws Exception {
        String response = sendGetRequest("/sightings");
        Sighting[] sightings = gson.fromJson(response, Sighting[].class);
        return sightings != null ? Arrays.asList(sightings) : new ArrayList<>();
    }

    /**
     * Retrieves a single sighting by its ID.
     *
     * @param id the sighting ID
     * @return the matching {@code Sighting}
     * @throws Exception if the HTTP request fails or the sighting is not found
     */
    public Sighting getSightingById(Long id) throws Exception {
        String response = sendGetRequest("/sightings/" + id);
        return gson.fromJson(response, Sighting.class);
    }

    /**
     * Creates a new sighting.
     *
     * @param sighting the sighting to create
     * @return the created sighting with its assigned ID
     * @throws Exception if the HTTP request fails
     */
    public Sighting createSighting(Sighting sighting) throws Exception {
        SightingRequest request = new SightingRequest();
        request.birdId = sighting.getBirdId();
        request.location = sighting.getLocation();
        request.dateTime = sighting.getDateTime();

        String response = sendPostRequest("/sightings", gson.toJson(request));
        return gson.fromJson(response, Sighting.class);
    }

    /**
     * Deletes a sighting by its ID.
     *
     * @param id the ID of the sighting to delete
     * @throws Exception if the HTTP request fails
     */
    public void deleteSighting(Long id) throws Exception {
        sendDeleteRequest("/sightings/" + id);
    }

    private String sendGetRequest(String endpoint) throws Exception {
        HttpURLConnection conn = openConnection(endpoint, "GET");
        conn.setRequestProperty("Accept", "application/json");
        return readResponse(conn);
    }

    private String sendPostRequest(String endpoint, String jsonBody) throws Exception {
        HttpURLConnection conn = openConnection(endpoint, "POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        writeBody(conn, jsonBody);
        return readResponse(conn);
    }

    private String sendPutRequest(String endpoint, String jsonBody) throws Exception {
        HttpURLConnection conn = openConnection(endpoint, "PUT");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        writeBody(conn, jsonBody);
        return readResponse(conn);
    }

    private void sendDeleteRequest(String endpoint) throws Exception {  
        HttpURLConnection conn = openConnection(endpoint, "DELETE");
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new Exception("DELETE failed: HTTP " + code);
            }
        } finally {
        	conn.disconnect();
        }
    }

    private HttpURLConnection openConnection(String endpoint, String method) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        return conn;
    }

    private void writeBody(HttpURLConnection conn, String body) throws Exception {
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String readResponse(HttpURLConnection conn) throws Exception {
        int code = conn.getResponseCode();
        boolean success = code >= 200 && code < 300;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
            success ? conn.getInputStream() : conn.getErrorStream(),
            StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
            if (!success) {
                throw new Exception("HTTP " + code + ": " + sb);
            }
            return sb.toString();
        }
    }

    private static class SightingRequest {

        Long birdId;
        String location;
        LocalDateTime dateTime;
    }
}
