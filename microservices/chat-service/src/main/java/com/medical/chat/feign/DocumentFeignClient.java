package com.medical.chat.feign;

import com.medical.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "document-service", contextId = "documentRetrieval")
public interface DocumentFeignClient {
    
    @GetMapping("/document/retrieve")
    Result<List<String>> retrieveRelevantDocuments(@RequestParam("query") String query, 
                                                    @RequestParam("topK") int topK);
}
