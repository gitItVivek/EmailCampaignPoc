package com.orchestratorService.integration;

import com.campaignCore.domain.Campaign;
import com.recipientcore.domain.Recipient;

public record EmailDeliveryMessage(
        Campaign campaign,
        Recipient recipient
) {
}
