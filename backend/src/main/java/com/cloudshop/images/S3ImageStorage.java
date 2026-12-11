package com.cloudshop.images;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Map;

public class S3ImageStorage implements ImageStorage {
    private static final Logger log = LoggerFactory.getLogger(S3ImageStorage.class);
    static final Duration UPLOAD_TTL = Duration.ofMinutes(5);
    static final Duration READ_TTL = Duration.ofHours(1);

    private final S3Presigner presigner;
    private final String bucket;

    public S3ImageStorage(S3Presigner presigner, String bucket) {
        this.presigner = presigner;
        this.bucket = bucket;
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    public Upload presignUpload(String key, String contentType) {
        var put = PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType).build();
        var signed = presigner.presignPutObject(PutObjectPresignRequest.builder()
                .signatureDuration(UPLOAD_TTL).putObjectRequest(put).build());
        return new Upload(signed.url().toString(), Map.of("Content-Type", contentType));
    }

    @Override
    public String presignGet(String key) {
        if (key == null) {
            return null;
        }
        try {
            var get = GetObjectRequest.builder().bucket(bucket).key(key).build();
            return presigner.presignGetObject(GetObjectPresignRequest.builder()
                    .signatureDuration(READ_TTL).getObjectRequest(get).build()).url().toString();
        } catch (RuntimeException e) {
            // e.g. AWS credentials not available: show the shop without images instead of failing
            log.warn("Could not presign {}: {}", key, e.toString());
            return null;
        }
    }
}
