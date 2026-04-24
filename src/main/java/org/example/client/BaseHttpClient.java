package org.example.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.example.Config;

/**
 * Base HTTP client for making REST API calls to the backend.
 * Uses Java's built-in HttpClient and Jackson for JSON serialization/deserialization.
 */
public abstract class BaseHttpClient {

    protected final HttpClient httpClient;
    protected final ObjectMapper objectMapper;
    protected final String baseUrl;

    public BaseHttpClient() {
        this(Config.BACKEND_URL);
    }
    
    /**
     * Constructor with custom base URL
     * @param baseUrl The base URL of the backend API
     */
    public BaseHttpClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    /**
     * Perform a GET request and deserialize response to a specific type
     * @param endpoint The API endpoint (relative to baseUrl)
     * @param responseType The class type to deserialize the response to
     * @return The deserialized response object
     */
    protected <T> T get(String endpoint, Class<T> responseType) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .GET()
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return objectMapper.readValue(response.body(), responseType);
        } else {
            throw new RuntimeException("HTTP request failed with status: " + response.statusCode() + ", body: " + response.body());
        }
    }
    
    /**
     * Perform a GET request and deserialize response to a list of specific type
     * @param endpoint The API endpoint (relative to baseUrl)
     * @param responseType The class type to deserialize list elements to
     * @return The list of deserialized response objects
     */
    protected <T> List<T> getList(String endpoint, Class<T> responseType) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .GET()
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return objectMapper.readValue(response.body(), 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, responseType));
        } else {
            throw new RuntimeException("HTTP request failed with status: " + response.statusCode() + ", body: " + response.body());
        }
    }
    
    /**
     * Perform an asynchronous GET request and deserialize response to a specific type
     * @param endpoint The API endpoint (relative to baseUrl)
     * @param responseType The class type to deserialize the response to
     * @return CompletableFuture containing the deserialized response object
     */
    protected <T> CompletableFuture<T> getAsync(String endpoint, Class<T> responseType) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .GET()
                .build();
        
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        try {
                            return objectMapper.readValue(response.body(), responseType);
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to deserialize response", e);
                        }
                    } else {
                        throw new RuntimeException("HTTP request failed with status: " + response.statusCode());
                    }
                });
    }
    
    /**
     * Perform a POST request with a request body
     * @param endpoint The API endpoint (relative to baseUrl)
     * @param requestBody The object to serialize and send as request body
     * @param responseType The class type to deserialize the response to
     * @return The deserialized response object
     */
    protected <T, R> R post(String endpoint, T requestBody, Class<R> responseType) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            if (response.body() == null || response.body().isEmpty()) {
                return null;
            }
            return objectMapper.readValue(response.body(), responseType);
        } else {
            throw new RuntimeException("HTTP request failed with status: " + response.statusCode() + ", body: " + response.body());
        }
    }
    
    /**
     * Perform a PUT request with a request body
     * @param endpoint The API endpoint (relative to baseUrl)
     * @param requestBody The object to serialize and send as request body
     * @param responseType The class type to deserialize the response to
     * @return The deserialized response object
     */
    protected <T, R> R put(String endpoint, T requestBody, Class<R> responseType) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            if (response.body() == null || response.body().isEmpty()) {
                return null;
            }
            return objectMapper.readValue(response.body(), responseType);
        } else {
            throw new RuntimeException("HTTP request failed with status: " + response.statusCode() + ", body: " + response.body());
        }
    }
    
    /**
     * Perform a multipart POST with a JSON part and an optional image file.
     * The JSON object is sent as part named "article"; the file as "image".
     */
    protected <T, R> R postMultipart(String endpoint, T requestBody, File imageFile, Class<R> responseType) throws Exception {
        String boundary = UUID.randomUUID().toString();
        String jsonPart = objectMapper.writeValueAsString(requestBody);

        List<byte[]> parts = new ArrayList<>();
        String jsonHeader = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"article\"\r\nContent-Type: application/json\r\n\r\n";
        parts.add(jsonHeader.getBytes());
        parts.add(jsonPart.getBytes());
        parts.add("\r\n".getBytes());

        if (imageFile != null && imageFile.exists()) {
            String fileHeader = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"image\"; filename=\"" + imageFile.getName() + "\"\r\nContent-Type: " + Files.probeContentType(imageFile.toPath()) + "\r\n\r\n";
            parts.add(fileHeader.getBytes());
            parts.add(Files.readAllBytes(imageFile.toPath()));
            parts.add("\r\n".getBytes());
        }

        parts.add(("--" + boundary + "--\r\n").getBytes());

        int totalLength = parts.stream().mapToInt(b -> b.length).sum();
        byte[] body = new byte[totalLength];
        int offset = 0;
        for (byte[] part : parts) {
            System.arraycopy(part, 0, body, offset, part.length);
            offset += part.length;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            if (response.body() == null || response.body().isEmpty()) return null;
            return objectMapper.readValue(response.body(), responseType);
        } else {
            throw new RuntimeException("HTTP request failed with status: " + response.statusCode() + ", body: " + response.body());
        }
    }

    /**
     * Perform a DELETE request
     * @param endpoint The API endpoint (relative to baseUrl)
     */
    protected void delete(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .header("Content-Type", "application/json")
                .DELETE()
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("HTTP request failed with status: " + response.statusCode() + ", body: " + response.body());
        }
    }
    
    /**
     * Get the base URL of this client
     * @return The base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }
}
