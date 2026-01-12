package org.example.dingwan.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wangcai
 * @description
 * @date 2026/1/12
 */
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient deepSeekChatClient(DeepSeekChatModel deepSeekChatModel) {
        DeepSeekChatOptions deepSeekChatOptions = DeepSeekChatOptions.builder()
                .maxTokens(8192)
                .temperature(0.85)
                .model("deepseek-chat")
                .build();
        return ChatClient.builder(deepSeekChatModel)
                .defaultOptions(deepSeekChatOptions)
                .build();
    }

    @Bean
    public ChatClient xiaomiChatClient(OpenAiChatModel openAiChatModel) {
        OpenAiChatOptions xiaomiChatOptions = OpenAiChatOptions.builder()
                .maxTokens(8192)
                .temperature(0.85)
                .model("mimo-v2-flash")
                .build();
        return ChatClient.builder(openAiChatModel)
                .defaultOptions(xiaomiChatOptions)
                .build();
    }

}
