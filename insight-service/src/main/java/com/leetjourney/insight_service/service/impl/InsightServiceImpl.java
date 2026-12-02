package com.leetjourney.insight_service.service.impl;

import com.leetjourney.insight_service.client.UsageClient;
import com.leetjourney.insight_service.dto.DeviceDto;
import com.leetjourney.insight_service.dto.InsightDto;
import com.leetjourney.insight_service.dto.UsageDto;
import com.leetjourney.insight_service.model.InsightType;
import com.leetjourney.insight_service.service.InsightService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class InsightServiceImpl implements InsightService {
    private final UsageClient usageClient;
    private final OllamaChatModel ollamaChatModel;

    public InsightServiceImpl(UsageClient usageClient,
                              OllamaChatModel ollamaChatModel) {
        this.usageClient = usageClient;
        this.ollamaChatModel = ollamaChatModel;
    }

    private String getPrompt(InsightType type, double totalUsage, UsageDto usageData) {
        String prompt = "";

        if (type == InsightType.SAVING_TIPS) {
            prompt = "This is my total consumption over the past 3 days. "
                    + "How can I reduce my energy consumption? "
                    + "How does it compare to average households? "
                    + "Total energy used: \n" + totalUsage;
        } else if (type == InsightType.OVERVIEW) {
            prompt = "Analyze the following energy usage data "
                    + "and provide a concise overview with actionable insights. "
                    + "This data is the aggregate data for the past 3 days. "
                    + "Usage Data: \n" + usageData.devices();
        }

        return prompt;
    }

    private InsightDto promptOllama(Long userId, InsightType type) {
        // Fetch data from Usage Service
        final UsageDto usageData = usageClient.getXDaysUsageForUser(userId, 3);

        double totalUsage = usageData.devices().stream()
                .mapToDouble(DeviceDto::energyConsumed)
                .sum();

        log.info("Calling Ollama for user ID {} with total usage {}", userId, totalUsage);

        String prompt = getPrompt(type, totalUsage, usageData);

        ChatResponse response = ollamaChatModel.call(
                Prompt.builder()
                        .content(prompt)
                        .build()
        );

        // Send back to client
        return InsightDto.builder()
                .userId(userId)
                .tips(response.getResult().getOutput().getText())
                .energyUsage(totalUsage).build();
    }

    @Override
    public InsightDto getSavingTips(Long userId) {
        return promptOllama(userId, InsightType.SAVING_TIPS);
    }

    @Override
    public InsightDto getOverview(Long userId) {
        return promptOllama(userId, InsightType.OVERVIEW);
    }
}
