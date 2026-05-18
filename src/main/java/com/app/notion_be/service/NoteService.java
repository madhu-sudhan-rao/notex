package com.app.notion_be.service;


import com.app.notion_be.dto.CreateNoteDTO;
import com.app.notion_be.exception.BadRequestException;
import com.app.notion_be.mapper.NoteMapper;
import com.app.notion_be.model.Note;
import com.app.notion_be.model.User;
import com.app.notion_be.repository.NoteRepository;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class NoteService {

    private static final int MAX_BULK_NOTES = 20;

    private final NoteRepository noteRepository;
    private final NoteMapper noteMapper;
    private final MongoTemplate mongoTemplate;

    public Page<Note> getAllNotesByUserId(String userId, String title, Date createdAfter, Date createdBefore, int page, int pageSize) {

        Query query = new Query();

        query.addCriteria(
                Criteria.where("userId").is(userId)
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
        note.setUserId(user.getId());
        note.setCreatedAt(createdAt);

        return note;
    }


    public List<Note> bulkCreateNote(List<CreateNoteDTO> createNoteDTOs, User user) {
        validateBulkRequestSize(createNoteDTOs);
        List<Note> notes = createNoteDTOs.stream()
                .map(dto -> buildNote(dto, user, new Date())).toList();


        return noteRepository.saveAll(notes);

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
