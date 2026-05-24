package com.app.notion_be.model;


import lombok.Data;

@Data
public class Block {
    private String id;

    private String type;

    private String content;

    private Integer position;
}
