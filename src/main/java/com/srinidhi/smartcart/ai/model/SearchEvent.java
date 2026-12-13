package com.srinidhi.smartcart.ai.model;

import java.time.Instant;

public record SearchEvent(
        String userId,
        String sessionId,
        String abBucket,
        String rewrittenQuery,
        boolean cacheHit,
        long latencyMs,
        Instant timestamp
) {
}
