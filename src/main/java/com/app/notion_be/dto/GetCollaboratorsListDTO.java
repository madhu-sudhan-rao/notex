package com.app.notion_be.dto;

import com.app.notion_be.enums.CollaboratorRole;
import lombok.Data;
import java.io.Serializable;

@Data
public class GetCollaboratorsListDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String email;

    private CollaboratorRole role;

    private String name;

}
