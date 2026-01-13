package org.example.dingwan.api;

import org.example.dingwan.api.response.Response;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IRAGService {

    Response<List<String>> queryRagTagList();

    Response<List<String>> uploadFile(String ragTag, List<MultipartFile> files);

}
