package com.buy01.media_service.constants;

import java.util.Set;

public final class MediaConstants {
    public static final long MAX_IMAGE_SIZE = 2 * 1024 * 1024; // 2 MB
    public static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            "image/bmp");
}