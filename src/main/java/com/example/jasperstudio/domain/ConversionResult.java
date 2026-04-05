package com.example.jasperstudio.domain;

import java.time.Instant;

public record ConversionResult(
        String sourcePath,
        String outputPath,
        boolean success,
        String message,
        Instant processedAt
) {
}
