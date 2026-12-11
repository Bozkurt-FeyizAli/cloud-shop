package com.cloudshop.images;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Object key layout shared with the thumbnail Lambda (functions/thumbnail/handler.py):
 *   uploads/products/{productId}/{uuid}.{ext}   original, uploaded by the browser
 *   thumbs/products/{productId}/{uuid}.jpg      thumbnail, written by the Lambda
 */
public final class ImageKeys {
    private ImageKeys() {}

    public static final Map<String, String> EXTENSIONS =
            Map.of("image/jpeg", "jpg", "image/png", "png", "image/webp", "webp");

    public static String newUploadKey(long productId, String contentType) {
        String ext = EXTENSIONS.get(contentType);
        if (ext == null) {
            throw new IllegalArgumentException("unsupported content type " + contentType);
        }
        return "uploads/products/" + productId + "/" + UUID.randomUUID() + "." + ext;
    }

    /** True only for keys this API could have issued for this product. */
    public static boolean isUploadKeyOf(long productId, String key) {
        return key != null && Pattern.matches(
                "uploads/products/" + productId + "/[0-9a-f-]{36}\\.(jpg|png|webp)", key);
    }

    public static String thumbnailKey(String uploadKey) {
        if (uploadKey == null || !uploadKey.startsWith("uploads/")) {
            return null;
        }
        String rest = uploadKey.substring("uploads/".length());
        int dot = rest.lastIndexOf('.');
        return "thumbs/" + (dot >= 0 ? rest.substring(0, dot) : rest) + ".jpg";
    }
}
