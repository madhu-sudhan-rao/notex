package com.app.notion_be.dto;

import com.app.notion_be.enums.CollaboratorRole;
import lombok.Data;

@Data
public class AddCollaboratorsDTO {
    private String email;

    private CollaboratorRole role;

}
