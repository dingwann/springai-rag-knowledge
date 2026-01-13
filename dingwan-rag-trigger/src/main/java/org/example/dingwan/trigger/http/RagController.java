package org.example.dingwan.trigger.http;

import lombok.extern.slf4j.Slf4j;
import org.example.dingwan.api.IRAGService;
import org.example.dingwan.api.response.Response;
import org.redisson.api.RBucket;
import org.redisson.api.RList;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wangcai
 * @description rag
 * @date 2026/1/13
 */
@Slf4j
@RestController
@RequestMapping("/rag")
public class RagController implements IRAGService {

    private final TokenTextSplitter tokenTextSplitter;
    private final PgVectorStore pgVectorStore;
    private final RedissonClient redissonClient;

    public RagController(TokenTextSplitter tokenTextSplitter, PgVectorStore pgVectorStore, RedissonClient redissonClient) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.pgVectorStore = pgVectorStore;
        this.redissonClient = redissonClient;
    }

    @Override
    @GetMapping("/queryRagTagList")
    public Response<List<String>> queryRagTagList() {
        RList<String> elements = redissonClient.getList("ragTag");
        return Response.success(elements);
    }

    @Override
    @PostMapping(value = "/uploadFile", headers = "Content-Type=multipart/form-data")
    public Response<List<String>> uploadFile(@RequestParam String ragTag, @RequestParam List<MultipartFile> files) {
        log.info("知识库上传开始 ragTag: {}", ragTag);
        List<String> uploadedFiles = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                // 计算文件哈希值作为唯一标识
                String fileHash = calculateFileHash(file);
                String redisKey = "file_hash:" + fileHash;
                
                RBucket<String> bucket = redissonClient.getBucket(redisKey);
                
                // 检查Redis中是否已存在该文件的哈希值
                if (bucket.isExists()) {
                    String storedFileName = bucket.get();
                    log.info("检测到重复文件，跳过上传: {} (已存在: {})", file.getOriginalFilename(), storedFileName);
                    continue; // 跳过当前文件处理，继续处理下一个文件
                }
                
                TikaDocumentReader documentReader = new TikaDocumentReader(file.getResource());
                List<Document> documents = documentReader.get();
                // 切分文档
                List<Document> splitDocuments = tokenTextSplitter.split(documents);
                // 打标记
                splitDocuments.forEach(document -> {
                    log.info("document{}: {}", document.getId(), document);
                    document.getMetadata().put("knowledge", ragTag);
                });
                // 存储到向量库
                pgVectorStore.add(splitDocuments);
                
                // 将文件信息（包含原始文件名）存入Redis，避免重复上传
                bucket.set(file.getOriginalFilename());

                RList<String> elements = redissonClient.getList("ragTag");
                if (!elements.contains(ragTag)) {
                    elements.add(ragTag);
                }

                log.info("文件上传完成: {}", file.getOriginalFilename());
                uploadedFiles.add(file.getOriginalFilename());

            } catch (IOException | NoSuchAlgorithmException e) {
                log.error("处理文件时发生错误: {}", file.getOriginalFilename(), e);
                // 可以考虑返回错误信息，而不是跳过
                uploadedFiles.add("Error processing: " + file.getOriginalFilename());
            }
        }
        
        return Response.success(uploadedFiles);
    }
    
    /**
     * 计算文件的哈希值
     *
     * @param file 文件
     * @return 文件的SHA-256哈希值
     */
    private String calculateFileHash(MultipartFile file) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (var inputStream = file.getInputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        
        byte[] hashBytes = digest.digest();
        
        // 将字节数组转换为十六进制字符串
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        
        return hexString.toString();
    }

}
