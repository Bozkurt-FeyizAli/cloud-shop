package com.cloudshop;

import com.cloudshop.images.ImageKeys;
import com.cloudshop.images.S3ImageStorage;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Presigning is pure local signing math, so it can be tested with fake credentials, offline. */
class ImagesTest {

    @Test
    void keysFollowTheLayoutSharedWithTheLambda() {
        String key = ImageKeys.newUploadKey(7, "image/png");
        assertThat(key).matches("uploads/products/7/[0-9a-f-]{36}\\.png");
        assertThat(ImageKeys.isUploadKeyOf(7, key)).isTrue();
        assertThat(ImageKeys.isUploadKeyOf(8, key)).isFalse();
        assertThat(ImageKeys.isUploadKeyOf(7, "uploads/products/7/../../secret.png")).isFalse();
        assertThat(ImageKeys.thumbnailKey(key)).isEqualTo(key.replace("uploads/", "thumbs/").replace(".png", ".jpg"));
        assertThat(ImageKeys.thumbnailKey(null)).isNull();
        assertThatThrownBy(() -> ImageKeys.newUploadKey(7, "text/html")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void presignedUrlsPointToThePrivateBucketAndExpire() {
        S3Presigner presigner = S3Presigner.builder()
                .region(Region.EU_CENTRAL_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("AKIDEXAMPLE", "fake-secret")))
                .build();
        var storage = new S3ImageStorage(presigner, "cloudshop-images-test");

        var upload = storage.presignUpload("uploads/products/1/a.png", "image/png");
        assertThat(upload.url()).contains("cloudshop-images-test").contains("uploads/products/1/a.png")
                .contains("X-Amz-Expires=300").contains("X-Amz-Signature=");
        assertThat(upload.headers()).containsEntry("Content-Type", "image/png");
        // a browser cannot add SDK checksum headers, so the URL must not require them
        assertThat(upload.url()).doesNotContainIgnoringCase("checksum");
        // only host and content-type may be signed headers (the browser sends exactly these)
        assertThat(upload.url()).containsPattern("X-Amz-SignedHeaders=content-type%3Bhost(&|$)");

        assertThat(storage.presignGet("thumbs/products/1/a.jpg")).contains("X-Amz-Expires=3600");
        assertThat(storage.presignGet(null)).isNull();
    }
}
