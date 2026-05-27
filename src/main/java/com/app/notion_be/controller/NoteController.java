package com.app.notion_be.controller;


import com.app.notion_be.dto.*;
import com.app.notion_be.enums.CollaboratorRole;
import com.app.notion_be.model.Collaborator;
import com.app.notion_be.model.Note;
import com.app.notion_be.model.User;
import com.app.notion_be.repository.NoteRepository;
import com.app.notion_be.repository.UserRepository;
import com.app.notion_be.service.NoteService;
import com.app.notion_be.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final UserService userService;
    private final NoteService noteService;

    @Autowired
    public NoteController(
            NoteRepository noteRepository,
            UserService userService,
            NoteService noteService
    ) {
        this.userService = userService;
        this.noteService = noteService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createNote(
            @RequestBody CreateNoteDTO createNoteDTO,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);

        Note savedNote = noteService.createNote(createNoteDTO, user);

        ApiResponse response = new ApiResponse(
                true,
                "Note created successfully",
                savedNote,
                HttpStatus.CREATED.value()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse> bulkCreateNotes(
            @RequestBody List<CreateNoteDTO> createNoteDTOS,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);

        List<Note> savedNotes = noteService.bulkCreateNote(createNoteDTOS, user);
        ApiResponse response = new ApiResponse(
                true,
                "Notes created successfully",
                savedNotes,
                HttpStatus.CREATED.value()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @PutMapping("/{noteId}")
    public ResponseEntity<ApiResponse> updateNote(
            @PathVariable String noteId,
            @RequestBody UpdateNoteDTO updateNoteDTO,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);

        Note note = noteService.updateNote(noteId, user.getId(), updateNoteDTO);

        ApiResponse response = new ApiResponse(
                true,
                "Data fetched successfully",
                note,
                HttpStatus.OK.value()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);

    }

    @GetMapping("/{noteId}")
    public ResponseEntity<ApiResponse> getNoteById(
            @PathVariable String noteId,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);

        NoteResponseDto noteResponse = noteService.getCachedNoteById(noteId, user.getId());

        ApiResponse response = new ApiResponse(
                true,
                "Note fetched successfully",
                noteResponse,
                HttpStatus.OK.value()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<ApiResponse> deleteNote(
            @PathVariable String noteId,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);

        noteService.deleteNote(noteId, user.getId());

        ApiResponse response = new ApiResponse(
                true,
                "Note deleted successfully",
                null,
                HttpStatus.OK.value()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }



    @GetMapping
    public ResponseEntity<ApiResponse> getMyNotes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Date createdAfter,
            @RequestParam(required = false) Date createdBefore,
            Authentication authentication) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);

        Page<Note> notes = noteService.getAllNotesByUserId(user.getId(), title, createdAfter, createdBefore, page, pageSize);

        ApiResponse response = new ApiResponse(
                true,
                "Data fetched successfully",
                notes,
                HttpStatus.OK.value()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{noteId}/collaborators")
    private ResponseEntity<ApiResponse> addCollaboratorsToNote(
            @PathVariable String noteId,
            @RequestBody List<AddCollaboratorsDTO> addCollaboratorsDTO,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.getUserByEmail(email);

        List<Collaborator> collaborators = noteService.addCollaboratorsToNote(addCollaboratorsDTO, noteId, user.getId());

        ApiResponse response = new ApiResponse(
                true,
                "Data fetched successfully",
                collaborators,
                HttpStatus.OK.value()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{noteId}/collaborators")
    private ResponseEntity<ApiResponse> getCollaboratorsOfNote(
            @PathVariable String noteId,
            @RequestHeader HttpHeaders headers
    ) {
        String email = headers.get("X-Email").get(0);
        System.out.println("Header " + email);

        User user = userService.getUserByEmail(email);

        List<GetCollaboratorsListDTO> collaborators = noteService.getCollaboratorsOfNote(noteId, user.getId());

        ApiResponse response = new ApiResponse(
                true,
                "Data fetched successfully",
                collaborators,
                HttpStatus.OK.value()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
