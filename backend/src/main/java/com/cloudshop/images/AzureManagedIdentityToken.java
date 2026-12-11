package com.cloudshop.images;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Gets a Microsoft Entra token for the Container App's user-assigned managed identity from the
 * local identity endpoint that Azure Container Apps provides (IDENTITY_ENDPOINT/IDENTITY_HEADER).
 * The token (audience api://AzureADTokenExchange) is what AWS STS accepts through the IAM OIDC
 * provider for Entra (infra/aws/federation.tf). Nothing secret is stored anywhere.
 */
public final class AzureManagedIdentityToken {
    private static final String AUDIENCE = "api://AzureADTokenExchange";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final ObjectMapper JSON = new ObjectMapper();

    private AzureManagedIdentityToken() {}

    public static String fetch(String clientId) {
        String endpoint = System.getenv("IDENTITY_ENDPOINT");
        String header = System.getenv("IDENTITY_HEADER");
        if (endpoint == null || header == null) {
            throw new IllegalStateException("Not running with an Azure managed identity (IDENTITY_ENDPOINT missing)");
        }
        String url = endpoint + "?api-version=2019-08-01"
                + "&resource=" + URLEncoder.encode(AUDIENCE, StandardCharsets.UTF_8)
                + "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8);
        try {
            HttpResponse<String> res = HTTP.send(
                    HttpRequest.newBuilder(URI.create(url)).header("X-IDENTITY-HEADER", header)
                            .timeout(Duration.ofSeconds(10)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                throw new IllegalStateException("Managed identity endpoint returned " + res.statusCode());
            }
            return JSON.readTree(res.body()).get("access_token").asText();
        } catch (IOException e) {
            throw new IllegalStateException("Managed identity token request failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while getting managed identity token", e);
        }
    }
}
