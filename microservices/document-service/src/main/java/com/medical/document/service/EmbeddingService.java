package com.medical.document.service;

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
    
    /**
     * 批量生成向量
     * @param texts 文本列表
     * @return 向量列表
     */
    List<List<Double>> generateEmbeddings(List<String> texts);
    
    /**
     * 计算两个向量的余弦相似度
     * @param vec1 向量1
     * @param vec2 向量2
     * @return 相似度 (0-1)
     */
    double cosineSimilarity(List<Double> vec1, List<Double> vec2);
}
