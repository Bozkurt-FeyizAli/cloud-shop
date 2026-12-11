package com.cloudshop.images;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

/**
 * Gets a Microsoft Entra token for the Container App's user-assigned managed identity from the
 * local identity endpoint that Azure Container Apps provides (IDENTITY_ENDPOINT/IDENTITY_HEADER).
 * AWS STS accepts this token through the IAM OIDC provider for Entra (infra/aws/federation.tf).
 * Nothing secret is stored anywhere; the token itself is never logged.
 */
public final class AzureManagedIdentityToken {
    private static final Logger log = LoggerFactory.getLogger(AzureManagedIdentityToken.class);
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final ObjectMapper JSON = new ObjectMapper();

    private AzureManagedIdentityToken() {}

    public static String fetch(String clientId, String audience) {
        String endpoint = System.getenv("IDENTITY_ENDPOINT");
        String header = System.getenv("IDENTITY_HEADER");
        if (endpoint == null || header == null) {
            throw new IllegalStateException("Not running with an Azure managed identity (IDENTITY_ENDPOINT missing)");
        }
        String url = endpoint + "?api-version=2019-08-01"
                + "&resource=" + URLEncoder.encode(audience, StandardCharsets.UTF_8)
                + "&client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8);
        try {
            HttpResponse<String> res = HTTP.send(
                    HttpRequest.newBuilder(URI.create(url)).header("X-IDENTITY-HEADER", header)
                            .timeout(Duration.ofSeconds(10)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                throw new IllegalStateException("Managed identity endpoint returned " + res.statusCode());
            }
            String token = JSON.readTree(res.body()).get("access_token").asText();
            logClaims(token);
            return token;
        } catch (IOException e) {
            throw new IllegalStateException("Managed identity token request failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while getting managed identity token", e);
        }
    }

    /** Logs only non-secret claims (issuer, audience, version, key id) to debug federation. */
    static void logClaims(String jwt) {
        try {
            String[] parts = jwt.split("\\.");
            Base64.Decoder b64 = Base64.getUrlDecoder();
            JsonNode head = JSON.readTree(b64.decode(parts[0]));
            JsonNode body = JSON.readTree(b64.decode(parts[1]));
            log.info("Entra token for AWS: iss={} aud={} ver={} kid={} sub={}",
                    body.path("iss").asText(), body.path("aud").asText(), body.path("ver").asText(),
                    head.path("kid").asText(), body.path("sub").asText());
        } catch (RuntimeException | IOException e) {
            log.warn("Could not read token claims: {}", e.toString());
        }
    }
}
