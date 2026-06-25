package com.orchestratorService.integration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.ExecutorChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.messaging.MessageChannel;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableIntegration
@IntegrationComponentScan(basePackages = "com.orchestratorService.integration")
@RequiredArgsConstructor
public class EmailDeliveryFlowConfig {


    private final EmailDeliveryHandler emailDeliveryHandler;

    @Bean
    public MessageChannel recipientBatchChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel emailWorkerChannel(ThreadPoolTaskExecutor emailWorkerExecutor) {
        return new ExecutorChannel(emailWorkerExecutor);
    }

    @Bean
    public ThreadPoolTaskExecutor emailWorkerExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("email-worker-");
        executor.initialize();
        return executor;
    }

    @Bean
    public IntegrationFlow emailDeliveryFlow(MessageChannel emailWorkerChannel) {
        return IntegrationFlow.from(recipientBatchChannel())
                .split()
                .channel(emailWorkerChannel)
                .handle(emailDeliveryHandler, "deliver")
                .get();
    }
}
