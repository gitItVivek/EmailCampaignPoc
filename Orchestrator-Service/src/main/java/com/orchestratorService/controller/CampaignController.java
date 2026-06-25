package com.orchestratorService.controller;

import com.campaignCore.domain.Campaign;
import com.campaignCore.service.CampaignService;
import com.orchestratorService.dto.CampaignResponse;
import com.orchestratorService.dto.CampaignStatusResponse;
import com.orchestratorService.dto.CreateCampaignRequest;
import com.orchestratorService.dto.DtoMapper;
import com.orchestratorService.dto.RecipientResponse;
import com.orchestratorService.service.CampaignOrchestrator;
import com.recipientcore.domain.Recipient;
import com.recipientcore.service.RecipientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;
    private final RecipientService recipientService;
    private final CampaignOrchestrator campaignOrchestrator;

    @PostMapping
    public ResponseEntity<CampaignResponse> createCampaign(@Valid @RequestBody CreateCampaignRequest request) {
        Campaign campaign = campaignService.create(
                request.name(),
                request.subject(),
                request.templateHtml()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(DtoMapper.toCampaignResponse(campaign));
    }

    @GetMapping
    public List<CampaignResponse> listCampaigns() {
        return campaignService.findAll().stream()
                .map(DtoMapper::toCampaignResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public CampaignResponse getCampaign(@PathVariable Long id) {
        return DtoMapper.toCampaignResponse(campaignService.getById(id));
    }

    @PutMapping("/{id}")
    public CampaignResponse updateCampaign(@PathVariable Long id,
                                           @Valid @RequestBody CreateCampaignRequest request) {
        Campaign campaign = campaignService.update(
                id, request.name(), request.subject(), request.templateHtml());
        return DtoMapper.toCampaignResponse(campaign);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable Long id) {
        recipientService.deleteByCampaign(id);
        campaignService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/recipients", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<RecipientResponse>> uploadRecipients(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) throws IOException {

        campaignService.getById(id);
        List<Recipient> recipients = recipientService.ingestFromCsv(id, file.getInputStream());
        List<RecipientResponse> response = recipients.stream()
                .map(DtoMapper::toRecipientResponse)
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/recipients")
    public List<RecipientResponse> listRecipients(@PathVariable Long id) {
        campaignService.getById(id);
        return recipientService.findByCampaign(id).stream()
                .map(DtoMapper::toRecipientResponse)
                .toList();
    }

    @PostMapping("/{id}/send")
    public ResponseEntity<CampaignStatusResponse> sendCampaign(@PathVariable Long id) {
        campaignOrchestrator.launchCampaign(id);
        Campaign campaign = campaignService.getById(id);
        return ResponseEntity.accepted().body(new CampaignStatusResponse(
                id,
                campaign.getStatus(),
                recipientService.findByCampaign(id).size(),
                campaignOrchestrator.countPending(id),
                campaignOrchestrator.countSent(id),
                campaignOrchestrator.countFailed(id)
        ));
    }

    @GetMapping("/{id}/status")
    public CampaignStatusResponse getStatus(@PathVariable Long id) {
        Campaign campaign = campaignService.getById(id);
        return new CampaignStatusResponse(
                id,
                campaign.getStatus(),
                recipientService.findByCampaign(id).size(),
                campaignOrchestrator.countPending(id),
                campaignOrchestrator.countSent(id),
                campaignOrchestrator.countFailed(id)
        );
    }
}
