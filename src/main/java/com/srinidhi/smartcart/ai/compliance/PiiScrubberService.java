package com.srinidhi.smartcart.ai.compliance;

import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class PiiScrubberService {
    private static final Pattern EMAIL = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern PHONE = Pattern.compile("\\b(?:\\+?\\d{1,3}[-.\\s]?)?(?:\\(?\\d{3}\\)?[-.\\s]?)?\\d{3}[-.\\s]?\\d{4}\\b");

    public String sanitize(String input) {
        if(input == null) return "";
        String scrubbed = EMAIL.matcher(input).replaceAll("REDACTED_EMAIL");
        return PHONE.matcher(scrubbed).replaceAll("REDACTED_PHONE");
    }
}
