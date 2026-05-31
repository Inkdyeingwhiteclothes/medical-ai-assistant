package com.medical.chat.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddSessionMessageRequest {
    private String role;
    private String content;
    private String reasoning;
}
