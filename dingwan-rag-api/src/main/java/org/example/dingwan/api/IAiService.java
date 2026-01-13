package org.example.dingwan.api;

import org.springframework.ai.chat.model.ChatResponse;
import reactor.core.publisher.Flux;

public interface IAiService {

    ChatResponse generate(String model, String userMessage);

    Flux<ChatResponse> generateStream(String model, String userMessage);

}
