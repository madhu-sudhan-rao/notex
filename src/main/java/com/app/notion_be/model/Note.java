package com.app.notion_be.model;


import com.app.notion_be.enums.Visibility;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@Document(collection = "notes")
public class Note {

    @Id
    private String id;

    private String title;

    private List<Block> blocks;

    private String ownerId;

    private List<Collaborator> collaborators;

    private Visibility visibility;

    private Long version;

    private String lastEditedBy;

    private String content;

    private String userId;

    private Date createdAt;

    private Date updatedAt;
}
