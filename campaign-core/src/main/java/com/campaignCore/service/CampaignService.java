package com.campaignCore.service;

import com.campaignCore.domain.Campaign;
import com.campaignCore.domain.CampaignStatus;
import com.campaignCore.repository.CampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CampaignService {

    private final CampaignRepository campaignRepository;

    @Transactional
    public Campaign create(String name, String subject, String templateHtml) {
        Campaign campaign = Campaign.builder()
                .name(name)
                .subject(subject)
                .templateHtml(templateHtml)
                .status(CampaignStatus.DRAFT)
                .build();
        return campaignRepository.save(campaign);
    }

    public Campaign getById(Long id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found: " + id));
    }

    public List<Campaign> findAll() {
        return campaignRepository.findAll();
    }

    @Transactional
    public Campaign markRunning(Long id) {
        Campaign campaign = getById(id);
        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new IllegalStateException("Campaign " + id + " is not in DRAFT state");
        }
        campaign.setStatus(CampaignStatus.RUNNING);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign markCompleted(Long id) {
        Campaign campaign = getById(id);
        campaign.setStatus(CampaignStatus.COMPLETED);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign markFailed(Long id) {
        Campaign campaign = getById(id);
        campaign.setStatus(CampaignStatus.FAILED);
        return campaignRepository.save(campaign);
    }
}
