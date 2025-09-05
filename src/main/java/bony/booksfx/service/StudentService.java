package bony.booksfx.service;

import bony.booksfx.dto.StudentDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class StudentService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public StudentService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        // Register JavaTimeModule for LocalDate support
        this.objectMapper.registerModule(new JavaTimeModule());
        this.baseUrl = "http://localhost:8080/api/v1/students";
    }

    public List<StudentDto> getAllStudents() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<List<StudentDto>>() {});
        } else {
            throw new RuntimeException("Failed to get students. Status: " + response.statusCode() +
                    ", Response: " + response.body());
        }
    }

    public StudentDto getStudentById(String id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), StudentDto.class);
        } else {
            throw new RuntimeException("Failed to get student. Status: " + response.statusCode());
        }
    }

    // Create Student
    public StudentDto createStudent(StudentDto student) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(student);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201 || response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), StudentDto.class);
        } else {
            throw new RuntimeException("Failed to create student. Status: " + response.statusCode() +
                    ", Response: " + response.body());
        }
    }
}