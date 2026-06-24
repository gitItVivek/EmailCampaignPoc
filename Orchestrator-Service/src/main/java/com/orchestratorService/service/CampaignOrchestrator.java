package com.orchestratorService.service;

import com.campaignCore.domain.Campaign;
import com.campaignCore.service.CampaignService;
import com.orchestratorService.integration.EmailDeliveryGateway;
import com.orchestratorService.integration.EmailDeliveryMessage;
import com.recipientcore.domain.DeliveryStatus;
import com.recipientcore.domain.Recipient;
import com.recipientcore.service.RecipientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CampaignOrchestrator {

    private final CampaignService campaignService;
    private final RecipientService recipientService;
    private final EmailDeliveryGateway emailDeliveryGateway;

    @Transactional
    public void launchCampaign(Long campaignId) {
        Campaign campaign = campaignService.getById(campaignId);
        List<Recipient> pending = recipientService.findPendingByCampaign(campaignId);

        if (pending.isEmpty()) {
            throw new IllegalStateException("No pending recipients for campaign " + campaignId);
        }

        campaignService.markRunning(campaignId);
        log.info("Launching campaign {} with {} recipients", campaignId, pending.size());

        List<EmailDeliveryMessage> messages = pending.stream()
                .map(recipient -> new EmailDeliveryMessage(campaign, recipient))
                .toList();

        emailDeliveryGateway.submitBatch(messages);
        log.info("Campaign {} dispatched to email workers", campaignId);
    }

    public long countSent(Long campaignId) {
        return recipientService.countByStatus(campaignId, DeliveryStatus.SENT);
    }

    public long countFailed(Long campaignId) {
        return recipientService.countByStatus(campaignId, DeliveryStatus.FAILED);
    }

    public long countPending(Long campaignId) {
        return recipientService.countByStatus(campaignId, DeliveryStatus.PENDING);
    }
}
