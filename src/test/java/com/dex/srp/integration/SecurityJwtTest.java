package com.dex.srp.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureTestRestTemplate
@ActiveProfiles({"security", "dev"})
@Sql(value = {"/sql/user/insert_test_users.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class SecurityJwtTest extends BaseIntegrationTest {

    static final String MAIN_TOKEN_KEY = "X-Authentication-Token";
    static final String REFRESH_TOKEN_KEY = "X-Refresh-Token";
    private static final Logger log = LoggerFactory.getLogger(SecurityJwtTest.class);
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
        ResponseEntity<String> response = restTemplate.exchange("/users", HttpMethod.GET, null, String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat((String) JsonPath.read(response.getBody(), "$.error_code")).isEqualTo("AUTHENTICATION_FAILED");
    }

    @Test
    void requestWithNotValidToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "123");
        RequestEntity<Void> request = new RequestEntity<>(null, headers, HttpMethod.GET, URI.create("/users"));
        ResponseEntity<String> response = restTemplate.exchange(request, String.class);
        log.info(response.toString());
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat((String) JsonPath.read(response.getBody(), "$.error_code")).isEqualTo("AUTHENTICATION_FAILED");
    }

    @Test
    void getValidTokens() {
        ResponseEntity<Void> tokenEntity = testRestTemplate.getForEntity("/login/1", Void.class);
        assertThat(tokenEntity.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
        assertThat(tokenEntity.getHeaders().get(MAIN_TOKEN_KEY)).isNotNull();
        assertThat(tokenEntity.getHeaders().get(REFRESH_TOKEN_KEY)).isNotNull();
    }

    @Test
    void refreshTokens() {
        HttpHeaders headers = getTokenHeaders(1L);
        RequestEntity<Void> request = RequestEntity.post(URI.create("/login/refresh")).headers(headers).build();
        ResponseEntity<Void> response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getHeaders().get(MAIN_TOKEN_KEY)).isNotNull();
        assertThat(response.getHeaders().get(MAIN_TOKEN_KEY)).isNotEqualTo(request.getHeaders().get(MAIN_TOKEN_KEY));
        assertThat(response.getHeaders().get(REFRESH_TOKEN_KEY)).isNotNull();
        assertThat(response.getHeaders().get(REFRESH_TOKEN_KEY)).isNotEqualTo(request.getHeaders().get(REFRESH_TOKEN_KEY));
    }

    @Test
    void requestWithTokens() {
        HttpHeaders headers = getTokenHeaders(1L);
        RequestEntity<Void> request = RequestEntity.get(URI.create("/users")).headers(headers).build();
        ResponseEntity<Void> response = testRestTemplate.exchange(request, Void.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    void requestWithTokens_WrongMainToken() {
        HttpHeaders headers = getTokenHeaders(1L);
        headers.remove("Authorization");
        RequestEntity<Void> request = RequestEntity.get(URI.create("/users")).headers(headers).build();
        ResponseEntity<String> response = testRestTemplate.exchange(request, String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat((String) JsonPath.read(response.getBody(), "$.error_code")).isEqualTo("AUTHENTICATION_FAILED");
    }

    @Test
    void requestWithTokens_SameIdOrAdminRole() {
        // User access, different user
        HttpHeaders headers = getTokenHeaders(1L);
        RequestEntity<String> request = RequestEntity.post(URI.create("/users/2/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        ResponseEntity<String> response = testRestTemplate.exchange(request, String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.FORBIDDEN.value());
        assertThat((String) JsonPath.read(response.getBody(), "$.error_code")).isEqualTo("ACTION_FORBIDDEN");
        // User access, same user
        request = RequestEntity.post(URI.create("/users/1/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        response = testRestTemplate.exchange(request, String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
        // Admin access, different user
        headers = getTokenHeaders(2L);
        request = RequestEntity.post(URI.create("/users/1/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        response = testRestTemplate.exchange(request, String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());
        // AdminAccess, same user
        headers = getTokenHeaders(2L);
        request = RequestEntity.post(URI.create("/users/2/status")).headers(headers).contentType(MediaType.APPLICATION_JSON).body("{\"status\": \"DISABLED\"}");
        response = testRestTemplate.exchange(request, String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(HttpStatus.OK.value());

    }
}
