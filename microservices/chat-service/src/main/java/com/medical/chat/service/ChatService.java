package com.medical.chat.service;

public interface ChatService {

    String sendQuestion(String question);

    String sendQuestion(String question, String sessionId);

    String sendQuestion(String question, String sessionId, String modelKey);

    String sendQuestion(String question, String sessionId, String modelKey, String metadataFilter);
}
