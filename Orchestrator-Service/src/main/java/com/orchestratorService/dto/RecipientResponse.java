package com.orchestratorService.dto;

import com.recipientcore.domain.DeliveryStatus;

import java.time.Instant;

public record RecipientResponse(
        Long id,
        Long campaignId,
        String name,
        String email,
        DeliveryStatus deliveryStatus,
        Instant sentAt
) {
}
