package com.recipientcore.repository;

import com.recipientcore.domain.DeliveryStatus;
import com.recipientcore.domain.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipientRepository extends JpaRepository<Recipient, Long> {

    List<Recipient> findByCampaignId(Long campaignId);

    List<Recipient> findByCampaignIdAndDeliveryStatus(Long campaignId, DeliveryStatus deliveryStatus);

    long countByCampaignIdAndDeliveryStatus(Long campaignId, DeliveryStatus deliveryStatus);

    void deleteByCampaignId(Long campaignId);
}
