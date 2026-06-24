package com.orchestratorService.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCampaignRequest(
        @NotBlank String name,
        @NotBlank String subject,
        @NotBlank String templateHtml
) {
}
