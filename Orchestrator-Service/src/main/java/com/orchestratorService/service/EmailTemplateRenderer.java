package com.orchestratorService.service;

import org.springframework.stereotype.Component;

/**
 * Replaces {@code [[${name}]]} in email subject/body with each recipient's name.
 * Uses simple substitution (no Thymeleaf OGNL) so it works reliably in all environments.
 */
@Component
public class EmailTemplateRenderer {

    public static final String NAME_PLACEHOLDER = "[[${name}]]";

    public String render(String template, String recipientName) {
        if (template == null) {
            return "";
        }
        String name = recipientName != null ? recipientName : "";
        return template.replace(NAME_PLACEHOLDER, name);
    }
}
