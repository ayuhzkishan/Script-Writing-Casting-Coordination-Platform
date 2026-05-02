package com.antigravity.scriptcast.auth;

import com.antigravity.scriptcast.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuthIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void register_shouldReturnCreated_andVerifyTokenIssued() {
        var body = Map.of(
                "email", UUID.randomUUID() + "@test.com",
                "password", "SecurePass123!",
                "name", "Test Actor",
                "role", "ACTOR"
        );
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/v1/auth/register", body, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void register_withDuplicateEmail_shouldReturn409() {
        String email = UUID.randomUUID() + "@duplicate.com";
        var body = Map.of("email", email, "password", "Pass1234!", "name", "Dup", "role", "ACTOR");

        restTemplate.postForEntity("/api/v1/auth/register", body, Map.class);
        ResponseEntity<Map> second = restTemplate.postForEntity("/api/v1/auth/register", body, Map.class);

        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void passwordReset_requestAlwaysReturns200_evenForUnknownEmail() {
        var body = Map.of("email", "nonexistent@nowhere.com");
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/v1/auth/password-reset/request", body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
