package com.orchestratorService.dto;

import com.campaignCore.domain.CampaignStatus;

import java.time.Instant;

public record CampaignResponse(
        Long id,
        String name,
        String subject,
        String templateHtml,
        CampaignStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
