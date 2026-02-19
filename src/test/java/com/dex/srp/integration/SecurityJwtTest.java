package com.dex.srp.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureTestRestTemplate
//@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("security")
@Sql(value = {"/sql/user/insert_test_users.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class SecurityJwtTest extends BaseIntegrationTest {

    static final String MAIN_TOKEN_KEY = "X-Authentication-Token";
    static final String REFRESH_TOKEN_KEY = "X-Refresh-Token";
    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private TestRestTemplate testRestTemplate;

    private HttpHeaders getTokenHeaders(Long id) {
        HttpHeaders headers = new HttpHeaders();
        ResponseEntity<Void> tokenEntity = testRestTemplate.getForEntity("/login/" + id.toString(), Void.class);
        headers.put("Authorization", tokenEntity.getHeaders().get(MAIN_TOKEN_KEY));
        headers.put(REFRESH_TOKEN_KEY, tokenEntity.getHeaders().get(REFRESH_TOKEN_KEY));
        return headers;
    }

    @Test
    void requestWithNoAuthenticationTokens() {
        ResponseEntity<Object> response = restTemplate.exchange("/users", HttpMethod.GET, null, Object.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void requestWithNotValidToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "123");
        RequestEntity<Void> request = new RequestEntity<Void>(null, headers, HttpMethod.GET, URI.create("/users"));
        ResponseEntity<Object> response = restTemplate.exchange(request, Object.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void getValidTokens() {
        ResponseEntity<Void> tokenEntity = testRestTemplate.getForEntity("/login/1", Void.class);
        assertThat(tokenEntity.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
        assertThat(tokenEntity.getHeaders().get(MAIN_TOKEN_KEY)).isNotNull();
        assertThat(tokenEntity.getHeaders().get(REFRESH_TOKEN_KEY)).isNotNull();
    }

    @Test
    void requestWithTokens() {
        HttpHeaders headers = getTokenHeaders(1L);
        RequestEntity<Void> request = RequestEntity.get(URI.create("/users")).headers(headers).build();
        ResponseEntity<Void> response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Request have good refresh token and bad main token, expect to have 200 response code and new tokens pair")
    void requestWithTokens_WrongMainToken() {
        HttpHeaders headers = getTokenHeaders(1L);
        headers.remove("Authorization");
        RequestEntity<Void> request = RequestEntity.get(URI.create("/users")).headers(headers).build();
        ResponseEntity<Void> response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
        assertThat(response.getHeaders().get(MAIN_TOKEN_KEY)).isNotNull();
        assertThat(response.getHeaders().get(REFRESH_TOKEN_KEY)).isNotNull();
        assertThat(response.getHeaders().get(REFRESH_TOKEN_KEY)).isNotSameAs(headers.get(REFRESH_TOKEN_KEY));
    }

    @Test
    void requestWithTokens_SameIdOrAdminRole() {
        // User access, different user
        HttpHeaders headers = getTokenHeaders(1L);
        RequestEntity<String> request = RequestEntity.post(URI.create("/users/2/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        ResponseEntity<Void> response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.FORBIDDEN.value());
        // User access, same user
        request = RequestEntity.post(URI.create("/users/1/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
        // Admin access, different user
        headers = getTokenHeaders(2L);
        request = RequestEntity.post(URI.create("/users/1/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
        // AdminAccess, same user
        headers = getTokenHeaders(2L);
        request = RequestEntity.post(URI.create("/users/2/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());

    }
}
