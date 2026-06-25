package com.orchestratorService.web;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CampaignForm {

    @NotBlank
    private String name;

    @NotBlank
    private String subject;

    @NotBlank
    private String templateHtml;
}
