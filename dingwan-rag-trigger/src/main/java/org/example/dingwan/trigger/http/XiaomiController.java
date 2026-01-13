package org.example.dingwan.trigger.http;

import org.example.dingwan.api.IAiService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * @author wangcai
 * @description mimo模型
 * @date 2026/1/12
 */
@RestController
@RequestMapping("/xiaomi")
public class XiaomiController implements IAiService {

    private final ChatClient chatClient;

    public XiaomiController(ChatClient xiaomiChatClient) {
        this.chatClient = xiaomiChatClient;
    }

    @Override
    @GetMapping("/generate")
    public ChatResponse generate(@RequestParam String model, @RequestParam String userMessage) {
        return chatClient.prompt(
                Prompt.builder()
                        .content(userMessage)
                        .chatOptions(ChatOptions.builder().model(model).build())
                        .build())
                .call()
                .chatResponse();
    }

    @Override
    @GetMapping(value = "/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam String model, @RequestParam String userMessage) {
        return chatClient.prompt(
                        Prompt.builder()
                                .content(userMessage)
                                .chatOptions(ChatOptions.builder().model(model).build())
                                .build())
                .stream()
                .chatResponse();
    }

}
