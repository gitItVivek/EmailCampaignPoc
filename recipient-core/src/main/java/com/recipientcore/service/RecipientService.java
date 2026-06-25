package com.recipientcore.service;

import com.recipientcore.domain.DeliveryStatus;
import com.recipientcore.domain.Recipient;
import com.recipientcore.dto.RecipientRecord;
import com.recipientcore.repository.RecipientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecipientService {

    private final RecipientRepository recipientRepository;
    private final CsvRecipientLoader csvRecipientLoader;

    @Transactional
    public List<Recipient> ingestFromCsv(Long campaignId, java.io.InputStream csvStream) throws java.io.IOException {
        List<RecipientRecord> records = csvRecipientLoader.load(csvStream);
        List<Recipient> recipients = records.stream()
                .map(record -> Recipient.builder()
                        .campaignId(campaignId)
                        .name(record.name())
                        .email(record.email())
                        .deliveryStatus(DeliveryStatus.PENDING)
                        .build())
                .toList();
        return recipientRepository.saveAll(recipients);
    }

    public List<Recipient> findPendingByCampaign(Long campaignId) {
        return recipientRepository.findByCampaignIdAndDeliveryStatus(campaignId, DeliveryStatus.PENDING);
    }

    public List<Recipient> findByCampaign(Long campaignId) {
        return recipientRepository.findByCampaignId(campaignId);
    }

    public long countByStatus(Long campaignId, DeliveryStatus status) {
        return recipientRepository.countByCampaignIdAndDeliveryStatus(campaignId, status);
    }

    @Transactional
    public void markSent(Long recipientId) {
        Recipient recipient = recipientRepository.findById(recipientId)
                .orElseThrow(() -> new IllegalArgumentException("Recipient not found: " + recipientId));
        recipient.setDeliveryStatus(DeliveryStatus.SENT);
        recipient.setSentAt(Instant.now());
        recipientRepository.save(recipient);
    }

    @Transactional
    public void markFailed(Long recipientId) {
        Recipient recipient = recipientRepository.findById(recipientId)
                .orElseThrow(() -> new IllegalArgumentException("Recipient not found: " + recipientId));
        recipient.setDeliveryStatus(DeliveryStatus.FAILED);
        recipientRepository.save(recipient);
    }

    @Transactional
    public void deleteByCampaign(Long campaignId) {
        recipientRepository.deleteByCampaignId(campaignId);
    }
}
