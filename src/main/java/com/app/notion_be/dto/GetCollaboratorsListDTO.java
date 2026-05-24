package com.app.notion_be.dto;

import com.app.notion_be.enums.CollaboratorRole;
import lombok.Data;

@Data
public class GetCollaboratorsListDTO {
    private String email;

    private CollaboratorRole role;

    private String name;

}
