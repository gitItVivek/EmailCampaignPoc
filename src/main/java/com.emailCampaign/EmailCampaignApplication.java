package com.emailCampaign;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.campaignCore",
        "com.recipientcore",
        "com.orchestratorService"
})
@EntityScan(basePackages = {"com.campaignCore.domain", "com.recipientcore.domain"})
@EnableJpaRepositories(basePackages = {"com.campaignCore.repository", "com.recipientcore.repository"})
public class EmailCampaignApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmailCampaignApplication.class, args);
    }
}
