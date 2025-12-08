package com.mymcp.azdevopsmcp.util;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.function.Consumer;

/**
 * Utility class for creating and configuring WebClient instances.
 */
public class WebClientUtil {

    /**
     * Creates a configured WebClient for Azure DevOps API requests.
     *
     * @param baseUrl The base URL for the Azure DevOps organization
     * @param pat The Personal Access Token for authentication
     * @return A configured WebClient instance
     */
    public static WebClient createWebClient(String baseUrl, String pat) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, createAuthHeader(pat))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Creates an authorization header value for Azure DevOps API requests.
     *
     * @param pat The Personal Access Token
     * @return The Base64 encoded authorization header value
     */
    private static String createAuthHeader(String pat) {
        String auth = ":" + pat;
        return "Basic " + java.util.Base64.getEncoder().encodeToString(auth.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
