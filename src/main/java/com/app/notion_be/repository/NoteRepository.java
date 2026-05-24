package com.app.notion_be.repository;

import com.app.notion_be.model.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NoteRepository extends MongoRepository<Note, String> {

    Page<Note> findByUserId(String userId, Pageable pageable);

    Page<Note> findByUserIdAndTitleContainingIgnoreCase(
            String userId,
            String title,
            Pageable pageable
    );


    Note findByUserIdAndId(String userId, String id);
}
