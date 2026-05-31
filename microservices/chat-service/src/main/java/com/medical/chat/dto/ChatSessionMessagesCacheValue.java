package com.medical.chat.dto;

import com.medical.chat.entity.ChatMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatSessionMessagesCacheValue {

    private List<ChatMessage> messages = new ArrayList<>();

    private boolean complete;
}
