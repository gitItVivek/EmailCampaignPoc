package com.orchestratorService.dto;

import com.campaignCore.domain.CampaignStatus;

public record CampaignStatusResponse(
        Long campaignId,
        CampaignStatus status,
        long totalRecipients,
        long pending,
        long sent,
        long failed
) {
}
