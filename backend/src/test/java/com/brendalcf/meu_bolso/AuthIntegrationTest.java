package com.brendalcf.meu_bolso;

import com.brendalcf.meu_bolso.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    private final HttpClient client = HttpClient.newHttpClient();

    private final String email =
            UUID.randomUUID() + "@example.com";

    private final String password = "TestPassword2026!";

    @AfterEach
    void cleanup() {
        userRepository.findByEmailIgnoreCase(email)
                .ifPresent(userRepository::delete);
    }

    @Test
    void shouldRegisterUser() throws Exception {
        var response = register();

        assertEquals(201, response.statusCode());
        assertEquals(email, JsonPath.read(response.body(), "$.email"));
        assertFalse(response.body().contains("password"));
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {
        assertEquals(201, register().statusCode());
        assertEquals(409, register().statusCode());
    }

    @Test
    void shouldAuthenticateWithValidCredentials() throws Exception {
        assertEquals(201, register().statusCode());

        var loginResponse = login(password);

        assertEquals(200, loginResponse.statusCode());

        String token = JsonPath.read(
                loginResponse.body(),
                "$.accessToken"
        );

        assertNotNull(token);

        var request = HttpRequest.newBuilder()
                .uri(uri("/api/v1/auth/me"))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        var response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(200, response.statusCode());
        assertEquals(email, JsonPath.read(response.body(), "$.email"));
    }

    @Test
    void shouldRejectInvalidPassword() throws Exception {
        assertEquals(201, register().statusCode());
        assertEquals(401, login("WrongPassword123!").statusCode());
    }

    @Test
    void shouldRejectMissingToken() throws Exception {
        var request = HttpRequest.newBuilder()
                .uri(uri("/api/v1/auth/me"))
                .GET()
                .build();

        var response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(401, response.statusCode());
    }

    @Test
    void shouldRejectInvalidToken() throws Exception {
        var request = HttpRequest.newBuilder()
                .uri(uri("/api/v1/auth/me"))
                .header("Authorization", "Bearer invalid-token")
                .GET()
                .build();

        var response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(401, response.statusCode());
    }

    private HttpResponse<String> register() throws Exception {
        String body = """
                {
                    "name": "Integration Test",
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        return post("/api/v1/auth/register", body);
    }

    private HttpResponse<String> login(String suppliedPassword)
            throws Exception {

        String body = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, suppliedPassword);

        return post("/api/v1/auth/login", body);
    }

    private HttpResponse<String> post(String path, String body)
            throws Exception {

        var request = HttpRequest.newBuilder()
                .uri(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        return client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
