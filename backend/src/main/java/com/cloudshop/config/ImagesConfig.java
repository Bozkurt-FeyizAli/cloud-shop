package com.cloudshop.config;

import com.cloudshop.images.AzureManagedIdentityToken;
import com.cloudshop.images.ImageStorage;
import com.cloudshop.images.S3ImageStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.auth.StsAssumeRoleWithWebIdentityCredentialsProvider;
import software.amazon.awssdk.services.sts.model.AssumeRoleWithWebIdentityRequest;

/**
 * Cross-cloud access without keys (docs/decisions.md D6):
 * Azure managed identity --(Entra token)--> AWS STS AssumeRoleWithWebIdentity --> temporary
 * credentials for the role, refreshed automatically before they expire (1 hour).
 */
@Configuration
public class ImagesConfig {

    @Bean
    ImageStorage imageStorage(@Value("${app.images.bucket}") String bucket,
                              @Value("${app.images.region}") String region,
                              @Value("${app.images.role-arn}") String roleArn,
                              @Value("${app.images.azure-client-id}") String azureClientId,
                              @Value("${app.images.federation-audience}") String audience) {
        if (bucket.isBlank() || roleArn.isBlank() || region.isBlank() || audience.isBlank()) {
            return ImageStorage.disabled();
        }
        StsClient sts = StsClient.builder()
                .region(Region.of(region))
                .httpClient(UrlConnectionHttpClient.create())
                .credentialsProvider(AnonymousCredentialsProvider.create()) // the call is authenticated by the token
                .build();
        var credentials = StsAssumeRoleWithWebIdentityCredentialsProvider.builder()
                .stsClient(sts)
                .asyncCredentialUpdateEnabled(false)
                .refreshRequest(() -> AssumeRoleWithWebIdentityRequest.builder()
                        .roleArn(roleArn)
                        .roleSessionName("cloudshop-api")
                        .webIdentityToken(AzureManagedIdentityToken.fetch(azureClientId, audience))
                        .build())
                .build();
        S3Presigner presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(credentials)
                .build();
        return new S3ImageStorage(presigner, bucket);
    }
}
