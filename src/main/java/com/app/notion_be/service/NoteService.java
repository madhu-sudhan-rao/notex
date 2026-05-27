package com.app.notion_be.service;


import com.app.notion_be.dto.*;
import com.app.notion_be.enums.Visibility;
import com.app.notion_be.exception.BadRequestException;
import com.app.notion_be.exception.ResourceNotFoundException;
import com.app.notion_be.mapper.NoteMapper;
import com.app.notion_be.model.Collaborator;
import com.app.notion_be.model.Note;
import com.app.notion_be.model.User;
import com.app.notion_be.repository.NoteRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@AllArgsConstructor
public class NoteService {

    private static final int MAX_BULK_NOTES = 20;

    private final NoteRepository noteRepository;
    private final NoteMapper noteMapper;
    private final MongoTemplate mongoTemplate;
    private final UserService userService;

    public Page<Note> getAllNotesByUserId(String userId, String title, Date createdAfter, Date createdBefore, int page, int pageSize) {



        Query query = new Query();

        query.addCriteria(
                new Criteria().orOperator(
                        Criteria.where("ownerId").is(userId),
                        Criteria.where("collaborators.userId").is(userId)
                )
        );

        if(title != null && !title.isBlank()) {
            query.addCriteria(
                Criteria.where("title").regex(title, "i")
            );
        }

        if(createdAfter != null) {
            query.addCriteria(
                    Criteria.where("createdAfter").gte(createdAfter)
            );
        }

        if(createdBefore != null) {
            query.addCriteria(
                    Criteria.where("createdBefore").gte(createdBefore)
            );
        }

        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());

        query.with(pageable);

        List<Note> notes = mongoTemplate.find(query, Note.class);
        long total = mongoTemplate.count(query.skip(0).limit(0), Note.class);

        return new PageImpl<>(notes, pageable, total);
    }

    public Note createNote(CreateNoteDTO createNoteDTO, User user) {
        Note note = buildNote(createNoteDTO, user, new Date());
        return noteRepository.save(note);
    }

    private Note buildNote(CreateNoteDTO createNoteDTO, User user, Date createdAt) {
        Note note = noteMapper.toEntity(createNoteDTO);
        note.setOwnerId(user.getId());
        note.setVersion((long) 0.0);
        note.setVisibility(Visibility.valueOf("PRIVATE"));
        note.setUserId(user.getId());
        note.setCreatedAt(createdAt);
        note.setLastEditedBy(user.getId());

        return note;
    }

    public Note getNoteByIdAndUserId(String noteId, String userId) {
        Query query = new Query();
        query.addCriteria(
                new Criteria().andOperator(
                        Criteria.where("id").is(noteId),
                        new Criteria().orOperator(
                                Criteria.where("userId").is(userId),
                                Criteria.where("collaborators.userId").is(userId)
                        )
                )
        );

        Note note = Optional.ofNullable(mongoTemplate.findOne(query, Note.class)).orElseThrow(
                () -> new ResourceNotFoundException("Note not found")
        );
        return  note;

    }

    public NoteResponseDto getCachedNoteById(String noteId, String userId) {
        NoteResponseDto noteDto = getNoteDtoById(noteId);
        verifyNoteAccess(noteDto, userId);
        return noteDto;
    }

    @Cacheable(value = "notes:id", key = "#noteId", unless = "#result == null")
    public NoteResponseDto getNoteDtoById(String noteId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
        return noteMapper.toResponseDto(note);
    }

    private void verifyNoteAccess(NoteResponseDto note, String userId) {
        if (note.getUserId() != null && note.getUserId().equals(userId)) {
            return;
        }
        if (note.getOwnerId() != null && note.getOwnerId().equals(userId)) {
            return;
        }
        if (note.getCollaborators() != null) {
            boolean isCollaborator = note.getCollaborators().stream()
                    .anyMatch(c -> c.getUserId() != null && c.getUserId().equals(userId));
            if (isCollaborator) {
                return;
            }
        }
        throw new ResourceNotFoundException("Note not found");
    }

    @CacheEvict(value = "notes:id", key = "#noteId")
    public Note updateNote(String noteId, String userId , UpdateNoteDTO updateNoteDTO) {
        Note note = getNoteByIdAndUserId(noteId, userId);

        note.setTitle(updateNoteDTO.getTitle());
        note.setContent(updateNoteDTO.getContent());
        note.setUpdatedAt(new Date());
        note.setLastEditedBy(userId);

        return noteRepository.save(note);

    }

    @Caching(evict = {
        @CacheEvict(value = "notes:id", key = "#noteId"),
        @CacheEvict(value = "notes:collaborators", key = "#noteId")
    })
    public void deleteNote(String noteId, String userId) {
        Note note = getNoteByIdAndUserId(noteId, userId);
        if (note.getOwnerId() != null && !note.getOwnerId().equals(userId)) {
            throw new BadRequestException("Only the owner can delete this note");
        }
        noteRepository.delete(note);
    }


    public List<Note> bulkCreateNote(List<CreateNoteDTO> createNoteDTOs, User user) {
        validateBulkRequestSize(createNoteDTOs);
        List<Note> notes = createNoteDTOs.stream()
                .map(dto -> buildNote(dto, user, new Date())).toList();


        return noteRepository.saveAll(notes);

    }

    @Caching(evict = {
        @CacheEvict(value = "notes:id", key = "#noteId"),
        @CacheEvict(value = "notes:collaborators", key = "#noteId")
    })
    public List<Collaborator> addCollaboratorsToNote(
            List<AddCollaboratorsDTO> addCollaboratorsDTOS,
            String noteId,
            String userId
    ) {
        // for every dto
        // i need to fetch the collaborator's id
        // then attach to the note's collaborators list

        List<Collaborator> collaborators = addCollaboratorsDTOS.stream()

                .map(dto -> {
                    String collaboratorMail = dto.getEmail();
                    User existingUser = userService.getUserByEmail(collaboratorMail);

                    if(existingUser == null) {
                        return null;
                    }

                    String existingUserId = existingUser.getId();
                    Collaborator collaborator = new Collaborator();

                    collaborator.setRole(dto.getRole());
                    collaborator.setUserId(existingUserId);

                    return collaborator;
                })
                .filter(Objects::nonNull)
                .toList();

        // get the note by id
        Note note = noteRepository.findById(noteId).orElseThrow(() -> new BadRequestException("Note is not found."));

        note.setCollaborators(collaborators);
        noteRepository.save(note);

        return collaborators;
    }

    public List<GetCollaboratorsListDTO> getCollaboratorsOfNote(
            String noteId,
            String userId
    ) {
        // First check access permission via our secure cached note retrieval!
        getCachedNoteById(noteId, userId);

        // Fetch from cached list
        return getCollaboratorsListCached(noteId);
    }

    @Cacheable(value = "notes:collaborators", key = "#noteId", unless = "#result == null")
    public List<GetCollaboratorsListDTO> getCollaboratorsListCached(String noteId) {
        Note note = noteRepository.findById(noteId).orElseThrow(
                () -> new ResourceNotFoundException("Note not found")
        );

        if (note.getCollaborators() == null) {
            return Collections.emptyList();
        }

        return note.getCollaborators().stream().map(
                collaborator -> {
                    User user = userService.getUserById(collaborator.getUserId());
                    GetCollaboratorsListDTO collaboratorsListDTO = new GetCollaboratorsListDTO();
                    collaboratorsListDTO.setRole(collaborator.getRole());
                    collaboratorsListDTO.setName(user.getName());
                    collaboratorsListDTO.setEmail(user.getEmail());

                    return collaboratorsListDTO;
                }
        ).toList();
    }


    private void validateBulkRequestSize(
            List<CreateNoteDTO> requests
    ) {
        if(requests == null || requests.isEmpty()) {
            throw new BadRequestException("Notes payload cannot be empty");
        }

        if(requests.size() > MAX_BULK_NOTES) {
            throw new BadRequestException("Maximum " + MAX_BULK_NOTES + " notes allowed per request" );
        }
    }


}
