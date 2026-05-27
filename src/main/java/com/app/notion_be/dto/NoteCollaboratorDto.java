package com.app.notion_be.dto;

import com.app.notion_be.enums.CollaboratorRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoteCollaboratorDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private CollaboratorRole role;
}
