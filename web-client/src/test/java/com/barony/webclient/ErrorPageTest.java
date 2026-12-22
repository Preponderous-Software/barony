package com.barony.webclient;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A bad address gets Barony's own page in a browser, and JSON for the game's own requests. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ErrorPageTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private ResponseEntity<String> get(String path, String accept) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.ACCEPT, accept);
        return restTemplate.exchange(path, HttpMethod.GET, new HttpEntity<>(headers), String.class);
    }

    @Test
    void aMissingPageLinksBackToTheGame() {
        ResponseEntity<String> response = get("/no-such-page", "text/html,*/*;q=0.8");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("Page not found"), response.getBody());
        assertTrue(response.getBody().contains("href=\"/login\""));
        assertTrue(response.getBody().contains("<footer class=\"site-footer\">"));
        assertFalse(response.getBody().contains("Whitelabel"));
    }

    @Test
    void otherErrorsDoNotClaimThePageIsMissing() {
        // /error itself, asked for directly, reports status 999.
        ResponseEntity<String> response = get("/error", "text/html");

        assertTrue(response.getBody().contains("Something went wrong"), response.getBody());
        assertFalse(response.getBody().contains("Page not found"));
    }

    @Test
    void theGamesOwnRequestsStillGetJson() {
        ResponseEntity<String> response = get("/api/no-such-thing", "application/json");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("\"status\":404"), response.getBody());
    }
}
