package com.app.notion_be.service;

import com.app.notion_be.config.CustomCacheErrorHandler;
import com.app.notion_be.dto.NoteCollaboratorDto;
import com.app.notion_be.dto.NoteResponseDto;
import com.app.notion_be.enums.CollaboratorRole;
import com.app.notion_be.exception.ResourceNotFoundException;
import com.app.notion_be.mapper.NoteMapper;
import com.app.notion_be.model.Note;
import com.app.notion_be.repository.NoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NoteCacheTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private NoteMapper noteMapper;

    @InjectMocks
    private NoteService noteService;

    private NoteResponseDto mockNoteResponse;
    private Note mockNote;

    @BeforeEach
    void setUp() {
        mockNote = new Note();
        mockNote.setId("note123");
        mockNote.setOwnerId("owner123");
        mockNote.setUserId("owner123");
        mockNote.setTitle("Caching Test Note");

        NoteCollaboratorDto collaborator = new NoteCollaboratorDto();
        collaborator.setUserId("collab123");
        collaborator.setRole(CollaboratorRole.EDITOR);

        mockNoteResponse = new NoteResponseDto();
        mockNoteResponse.setId("note123");
        mockNoteResponse.setOwnerId("owner123");
        mockNoteResponse.setUserId("owner123");
        mockNoteResponse.setTitle("Caching Test Note");
        mockNoteResponse.setCollaborators(Collections.singletonList(collaborator));
    }

    @Test
    void shouldAllowOwnerAccessToCachedNote() {
        NoteService spyService = spy(noteService);
        doReturn(mockNoteResponse).when(spyService).getNoteDtoById("note123");

        NoteResponseDto result = spyService.getCachedNoteById("note123", "owner123");

        assertNotNull(result);
        assertEquals("note123", result.getId());
        assertEquals("owner123", result.getOwnerId());
    }

    @Test
    void shouldAllowCollaboratorAccessToCachedNote() {
        NoteService spyService = spy(noteService);
        doReturn(mockNoteResponse).when(spyService).getNoteDtoById("note123");

        NoteResponseDto result = spyService.getCachedNoteById("note123", "collab123");

        assertNotNull(result);
        assertEquals("note123", result.getId());
    }

    @Test
    void shouldDenyUnauthorizedAccessToCachedNote() {
        NoteService spyService = spy(noteService);
        doReturn(mockNoteResponse).when(spyService).getNoteDtoById("note123");

        assertThrows(ResourceNotFoundException.class, () -> {
            spyService.getCachedNoteById("note123", "attacker123");
        });
    }

    @Test
    void shouldRetrieveFromRepositoryAndMapOnCacheMiss() {
        when(noteRepository.findById("note123")).thenReturn(Optional.of(mockNote));
        when(noteMapper.toResponseDto(mockNote)).thenReturn(mockNoteResponse);

        NoteResponseDto result = noteService.getNoteDtoById("note123");

        assertNotNull(result);
        assertEquals("note123", result.getId());
        verify(noteRepository, times(1)).findById("note123");
        verify(noteMapper, times(1)).toResponseDto(mockNote);
    }

    @Test
    void shouldDenyAccessToCollaboratorsListForUnauthorizedUsers() {
        NoteService spyService = spy(noteService);
        doThrow(new ResourceNotFoundException("Note not found")).when(spyService).getCachedNoteById("note123", "attacker123");

        assertThrows(ResourceNotFoundException.class, () -> {
            spyService.getCollaboratorsOfNote("note123", "attacker123");
        });
    }

    @Test
    void shouldAllowAccessToCollaboratorsListForAuthorizedUsers() {
        NoteService spyService = spy(noteService);
        doReturn(mockNoteResponse).when(spyService).getCachedNoteById("note123", "owner123");
        doReturn(Collections.emptyList()).when(spyService).getCollaboratorsListCached("note123");

        List<?> result = spyService.getCollaboratorsOfNote("note123", "owner123");

        assertNotNull(result);
        verify(spyService, times(1)).getCachedNoteById("note123", "owner123");
        verify(spyService, times(1)).getCollaboratorsListCached("note123");
    }

    @Test
    void shouldHandleCacheErrorsGracefullyInCustomCacheErrorHandler() {
        CustomCacheErrorHandler errorHandler = new CustomCacheErrorHandler();
        Cache mockCache = mock(Cache.class);
        when(mockCache.getName()).thenReturn("test-cache");

        assertDoesNotThrow(() -> {
            errorHandler.handleCacheGetError(new RuntimeException("Redis connection timeout"), mockCache, "key123");
            errorHandler.handleCachePutError(new RuntimeException("Redis out of memory"), mockCache, "key123", "value123");
            errorHandler.handleCacheEvictError(new RuntimeException("Redis command failed"), mockCache, "key123");
            errorHandler.handleCacheClearError(new RuntimeException("Redis connection reset"), mockCache);
        });
    }
}
