package com.medical.session.dto;

import lombok.Data;

@Data
public class AddSessionMessageRequest {
    private String role;
    private String content;
    private String reasoning;
}
