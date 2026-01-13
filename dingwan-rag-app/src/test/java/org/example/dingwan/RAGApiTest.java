package org.example.dingwan;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wangcai
 * @description
 * @date 2026/1/13
 */
@SpringBootTest
@Slf4j
public class RAGApiTest {

    @Resource
    private ChatClient xiaomiChatClient;

    @Resource
    private TokenTextSplitter  tokenTextSplitter;

    @Resource
    private SimpleVectorStore simpleVectorStore;

    @Resource
    private PgVectorStore pgVectorStore;

    @Test
    public void upload() {
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader("./data/file.txt");
        List<Document> documents = tikaDocumentReader.get();
        log.debug(documents.toString());
        // 切割
        List<Document> splitDocuments = tokenTextSplitter.split(documents);
        // 打标记
        splitDocuments.forEach(document -> {
            log.info("document: {}", document);
            document.getMetadata().put("knowledge", "通用库");
        });
        pgVectorStore.doAdd(splitDocuments);
        log.info("upload done");
    }

    @Test
    public void chat() {
        String message = "wangcai是谁啊？";

        String systemPrompt = """
                你是一个助手，需要根据给定的文档内容回答问题。
                下面是检索的文档内容：
                {documents}
                """;

        // 构造向量检索请求
        SearchRequest searchRequest = SearchRequest.builder()
                .query(message)
                .topK(5)
                .filterExpression("knowledge == '通用库'")
                .build();
        // 向量检索
        List<Document> searchResults = pgVectorStore.similaritySearch(searchRequest);
        String collect = searchResults.stream().map(Document::getText).collect(Collectors.joining());
        log.info("向量检索结果: {}", collect);

        SystemMessage systemMessage = SystemPromptTemplate.builder()
                .template(systemPrompt)
                .variables(Map.of("documents", collect))
                .build()
                .create()
                .getSystemMessage();
        log.info("systemMessage: {}", systemMessage);

        List<Message> messages = List.of(
                systemMessage,
                UserMessage.builder().text(message).build()
        );
        // 对话
        ChatResponse content = xiaomiChatClient.prompt()
                .messages(messages)
                .call()
                .chatResponse();
        log.info("ai response content: {}", content);
    }

}
