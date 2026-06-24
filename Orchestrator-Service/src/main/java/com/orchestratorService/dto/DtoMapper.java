package com.orchestratorService.dto;

import com.campaignCore.domain.Campaign;
import com.recipientcore.domain.Recipient;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static CampaignResponse toCampaignResponse(Campaign campaign) {
        return new CampaignResponse(
                campaign.getId(),
                campaign.getName(),
                campaign.getSubject(),
                campaign.getTemplateHtml(),
                campaign.getStatus(),
                campaign.getCreatedAt(),
                campaign.getUpdatedAt()
        );
    }

    public static RecipientResponse toRecipientResponse(Recipient recipient) {
        return new RecipientResponse(
                recipient.getId(),
                recipient.getCampaignId(),
                recipient.getName(),
                recipient.getEmail(),
                recipient.getDeliveryStatus(),
                recipient.getSentAt()
        );
    }
}
