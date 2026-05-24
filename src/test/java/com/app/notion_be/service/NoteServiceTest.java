package com.app.notion_be.service;


import com.app.notion_be.dto.UpdateNoteDTO;
import com.app.notion_be.model.Note;
import com.app.notion_be.repository.NoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private NoteService noteService;

    @Test
    void shouldUpdateNoteSuccessfully() {

        String noteId = "note123";

        String userId = "user123";

        UpdateNoteDTO request =
                new UpdateNoteDTO();

        request.setTitle("Updated Title");

        request.setContent(
                "Updated Content"
        );

        Note existingNote = new Note();

        existingNote.setId(noteId);

        existingNote.setOwnerId(userId);

        existingNote.setTitle("Old Title");

        existingNote.setContent("Old Content");

        when(
                noteRepository.save(any(Note.class))
        ).thenAnswer(
                invocation -> invocation.getArgument(0)
        );

        NoteService spyService = spy(noteService);

        doReturn(existingNote)
                .when(spyService)
                .getNoteByIdAndUserId(
                        noteId,
                        userId
                );

        Note updatedNote =
                spyService.updateNote(
                        noteId,
                        userId,
                        request
                );

        assertEquals(
                "Updated Title",
                updatedNote.getTitle()
        );

        assertEquals(
                "Updated Content",
                updatedNote.getContent()
        );

        assertEquals(
                userId,
                updatedNote.getLastEditedBy()
        );

        assertNotNull(
                updatedNote.getUpdatedAt()
        );

        verify(noteRepository)
                .save(existingNote);
    }


}
