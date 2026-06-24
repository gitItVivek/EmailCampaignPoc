package com.orchestratorService.integration;

import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.messaging.MessageChannel;

import java.util.List;

@MessagingGateway
public interface EmailDeliveryGateway {

    @Gateway(requestChannel = "recipientBatchChannel")
    void submitBatch(List<EmailDeliveryMessage> messages);
}
