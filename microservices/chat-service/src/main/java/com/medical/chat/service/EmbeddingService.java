package com.medical.chat.service;

import java.util.List;

/**
 * 向量嵌入服务接口
 */
public interface EmbeddingService {
    
    /**
     * 为文本生成向量
     * @param text 文本内容
     * @return 向量数组
     */
    List<Double> generateEmbedding(String text);
}
