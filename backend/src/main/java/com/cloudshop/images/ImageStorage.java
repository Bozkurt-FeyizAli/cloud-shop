package com.cloudshop.images;

import java.util.Map;

/** Creates short-lived URLs for product images in a private bucket. */
public interface ImageStorage {

    record Upload(String url, Map<String, String> headers) {}

    boolean enabled();

    /** URL the browser can PUT the file to (expires after a few minutes). */
    Upload presignUpload(String key, String contentType);

    /** URL the browser can GET the object from, or null when there is no image / no storage. */
    String presignGet(String key);

    /** Used when no bucket is configured (local runs, tests). */
    static ImageStorage disabled() {
        return new ImageStorage() {
            public boolean enabled() { return false; }
            public Upload presignUpload(String key, String contentType) {
                throw new IllegalStateException("image storage is not configured");
            }
            public String presignGet(String key) { return null; }
        };
    }
}
