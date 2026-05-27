package com.app.notion_be.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoteResponseDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private String content;
    private List<NoteBlockDto> blocks;
    private String ownerId;
    private String userId;
    private List<NoteCollaboratorDto> collaborators;
    private Instant updatedAt;
}
