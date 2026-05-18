package com.app.notion_be.auth.dto;

import com.app.notion_be.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponseDTO {

    private String token;
    private User user;
}
