package com.app.notion_be.dto;

import lombok.Data;

@Data
public class UpdateUserRequestDTO {
    private String name;
    private String email;
    private String profilePic;
}
