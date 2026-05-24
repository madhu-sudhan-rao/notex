package com.app.notion_be.controller;


import com.app.notion_be.dto.NoteEditMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

@Controller
@CrossOrigin
public class NoteWebSocketController {
    @MessageMapping("/note/edit")

    @SendTo("/topic/notes")

    public NoteEditMessage handleEdit(
            NoteEditMessage message
    ) {
        return message;
    }
}
