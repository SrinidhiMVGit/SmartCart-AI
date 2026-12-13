package com.srinidhi.smartcart.ai.model;

import java.util.List;

public record ParsedQueryIntent(
        String intent,
        String rewrittenQuery,
        List<String> expandedSynonyms,
        List<String> excludeTags,
        Double maxPrice
) {
}
