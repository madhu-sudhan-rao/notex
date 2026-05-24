package com.app.notion_be.model;

import com.app.notion_be.enums.CollaboratorRole;
import lombok.Data;

@Data
public class Collaborator {
    private String userId;

    private CollaboratorRole role;
}
