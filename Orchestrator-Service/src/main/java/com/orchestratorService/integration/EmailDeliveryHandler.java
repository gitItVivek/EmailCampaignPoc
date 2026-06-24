package com.orchestratorService.integration;

import com.campaignCore.service.CampaignService;
import com.recipientcore.domain.DeliveryStatus;
import com.recipientcore.service.RecipientService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailDeliveryHandler {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final RecipientService recipientService;
    private final CampaignService campaignService;

    @Value("${email.campaign.from}")
    private String fromAddress;

    public void deliver(EmailDeliveryMessage message) {
        var campaign = message.campaign();
        var recipient = message.recipient();

        try {
            String htmlBody = renderTemplate(campaign.getTemplateHtml(), recipient.getName());
            String subject = renderTemplate(campaign.getSubject(), recipient.getName());

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(recipient.getEmail());
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(mimeMessage);
            recipientService.markSent(recipient.getId());
            log.info("Email sent to {} for campaign {}", recipient.getEmail(), campaign.getId());
        } catch (MessagingException ex) {
            recipientService.markFailed(recipient.getId());
            log.error("Failed to send email to {} for campaign {}", recipient.getEmail(), campaign.getId(), ex);
        } finally {
            maybeCompleteCampaign(campaign.getId());
        }
    }

    private void maybeCompleteCampaign(Long campaignId) {
        if (recipientService.countByStatus(campaignId, DeliveryStatus.PENDING) == 0) {
            campaignService.markCompleted(campaignId);
            log.info("Campaign {} completed", campaignId);
        }
    }

    private String renderTemplate(String template, String recipientName) {
        Context context = new Context();
        context.setVariable("name", recipientName);
        return templateEngine.process(template, context);
    }
}
