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
        if (campaign.getStatus() == CampaignStatus.COMPLETED) {
            throw new IllegalStateException("Campaign " + id + " is already completed");
        }
        if (campaign.getStatus() == CampaignStatus.DRAFT) {
            campaign.setStatus(CampaignStatus.RUNNING);
            return campaignRepository.save(campaign);
        }
        return campaign;
    }

    @Transactional
    public Campaign update(Long id, String name, String subject, String templateHtml) {
        Campaign campaign = getById(id);
        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT campaigns can be edited");
        }
        campaign.setName(name);
        campaign.setSubject(subject);
        campaign.setTemplateHtml(templateHtml);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public void delete(Long id) {
        campaignRepository.delete(getById(id));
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
