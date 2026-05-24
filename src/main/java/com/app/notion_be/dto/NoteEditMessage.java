package com.app.notion_be.dto;


import lombok.Data;

@Data
public class NoteEditMessage {
    private String noteId;

    private String blockId;

    private String content;

    private String userId;
}
