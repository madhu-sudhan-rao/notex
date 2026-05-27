package com.app.notion_be.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoteBlockDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String type;
    private String content;
    private Integer position;
}
