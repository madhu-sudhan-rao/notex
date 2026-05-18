package com.app.notion_be.model;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "notes")
public class Note {

    @Id
    private String id;

    private String title;

    private String content;

    private String userId;

    private Date createdAt;

    private Date updatedAt;
}
