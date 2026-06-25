package com.orchestratorService.web;

import com.campaignCore.domain.Campaign;
import com.campaignCore.domain.CampaignStatus;
import com.campaignCore.service.CampaignService;
import com.orchestratorService.service.CampaignOrchestrator;
import com.orchestratorService.service.EmailTemplateRenderer;
import com.recipientcore.domain.Recipient;
import com.recipientcore.service.RecipientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/campaigns")
@RequiredArgsConstructor
public class CampaignPageController {

    private static final String SAMPLE_RECIPIENT = "Alex";

    private final CampaignService campaignService;
    private final RecipientService recipientService;
    private final CampaignOrchestrator campaignOrchestrator;
    private final EmailTemplateRenderer emailTemplateRenderer;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("campaigns", campaignService.findAll());
        return "campaigns/index";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", defaultForm());
        model.addAttribute("editing", false);
        return "campaigns/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CampaignForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("editing", false);
            return "campaigns/form";
        }
        Campaign campaign = campaignService.create(form.getName(), form.getSubject(), form.getTemplateHtml());
        redirectAttributes.addFlashAttribute("message", "Campaign created successfully.");
        return "redirect:/campaigns/" + campaign.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @RequestParam(defaultValue = "false") boolean edit,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Campaign campaign = campaignService.getById(id);
        List<Recipient> recipients = recipientService.findByCampaign(id);

        boolean canEdit = campaign.getStatus() == CampaignStatus.DRAFT;
        if (edit && !canEdit) {
            redirectAttributes.addFlashAttribute("error",
                    "Only DRAFT campaigns can be edited. This campaign is " + campaign.getStatus() + ".");
            return "redirect:/campaigns/" + id;
        }

        model.addAttribute("campaign", campaign);
        model.addAttribute("recipients", recipients);
        model.addAttribute("total", recipients.size());
        model.addAttribute("pending", campaignOrchestrator.countPending(id));
        model.addAttribute("sent", campaignOrchestrator.countSent(id));
        model.addAttribute("failed", campaignOrchestrator.countFailed(id));
        model.addAttribute("sampleRecipient", SAMPLE_RECIPIENT);
        model.addAttribute("previewSubject",
                emailTemplateRenderer.render(campaign.getSubject(), SAMPLE_RECIPIENT));
        model.addAttribute("previewHtml",
                emailTemplateRenderer.render(campaign.getTemplateHtml(), SAMPLE_RECIPIENT));
        model.addAttribute("canEdit", canEdit);
        model.addAttribute("editMode", edit && canEdit);
        if (edit && canEdit) {
            model.addAttribute("form", toForm(campaign));
        }
        return "campaigns/detail";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") CampaignForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please fix the form errors.");
            return "redirect:/campaigns/" + id + "?edit=true";
        }
        try {
            campaignService.update(id, form.getName(), form.getSubject(), form.getTemplateHtml());
            redirectAttributes.addFlashAttribute("message", "Campaign updated successfully.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        recipientService.deleteByCampaign(id);
        campaignService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Campaign deleted.");
        return "redirect:/campaigns";
    }

    @PostMapping("/{id}/recipients")
    public String uploadRecipients(@PathVariable Long id,
                                   @RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) throws IOException {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please choose a CSV file.");
            return "redirect:/campaigns/" + id;
        }
        campaignService.getById(id);
        int count = recipientService.ingestFromCsv(id, file.getInputStream()).size();
        redirectAttributes.addFlashAttribute("message", count + " recipient(s) imported from CSV.");
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/{id}/send")
    public String send(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            campaignOrchestrator.launchCampaign(id);
            redirectAttributes.addFlashAttribute("message",
                    "Campaign dispatched to email workers. Refresh in a few seconds to see delivery status.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/campaigns/" + id;
    }

    private CampaignForm defaultForm() {
        CampaignForm form = new CampaignForm();
        form.setName("");
        form.setSubject("Hello, [[${name}]]!");
        form.setTemplateHtml("""
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                  <h1>Hello, [[${name}]]!</h1>
                  <p>Thanks for subscribing to our email campaign.</p>
                </body>
                </html>
                """);
        return form;
    }

    private CampaignForm toForm(Campaign campaign) {
        CampaignForm form = new CampaignForm();
        form.setName(campaign.getName());
        form.setSubject(campaign.getSubject());
        form.setTemplateHtml(campaign.getTemplateHtml());
        return form;
    }
}
